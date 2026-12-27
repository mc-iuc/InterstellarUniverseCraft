# Gradle 构建问题处理说明

> 记录日期：2026-12-18
> 问题：运行 `./gradlew compileJava` 时，Gradle Wrapper 下载发行版失败，报 `PKIX path building failed` / `unable to find valid certification path to requested target`。

## 一、问题原因

本机环境有两个证书相关问题：

1. **Java 25 的 cacerts 不信任下载链路证书**：Wrapper 用 Java 自身的 HTTPS 客户端下载 `gradle-8.7-bin.zip`，证书链校验失败（`sun.security.validator.ValidatorException`）。
2. **Windows Schannel 吊销检查失败**：改用系统 `curl` 时又报 `CRYPT_E_REVOCATION_OFFLINE (0x80092013)`，因为吊销服务器离线。

两者叠加导致 Wrapper 和 curl 的默认下载方式都失败。

## 二、已采用的处理方式（手动下载发行版）

用 curl 的 `--ssl-no-revoke` 跳过吊销检查，手动把发行版放进 Wrapper 缓存目录：

```bash
DIST="$HOME/.gradle/wrapper/dists/gradle-8.7-bin/bhs2wmbdwecv87pi65oeuq5iu"
rm -f "$DIST/gradle-8.7-bin.zip.part" "$DIST/gradle-8.7-bin.zip.lck"
curl -L --ssl-no-revoke --retry 3 \
  -o "$DIST/gradle-8.7-bin.zip" \
  "https://services.gradle.org/distributions/gradle-8.7-bin.zip"
```

下载后 Wrapper 会自动解压 zip。系统默认的 Java 25 不被 Gradle 8.7 支持（报 `Unsupported class file major version 69`），必须切换到 JDK 21。该配置**已持久化，无需每次手动设置**：

- 项目 `gradle.properties` 中已写入 `org.gradle.java.home=D:/Program Files/Java/jdk-21.0.10`，任何终端运行 `./gradlew` 都会自动使用 JDK 21；
- `~/.bashrc` 中已写入 `JAVA_HOME` 和 `PATH`，交互式终端的 `java` 命令也是 21。

验证结果：不带任何环境变量直接运行 `./gradlew compileJava`，`BUILD SUCCESSFUL in 2s`（首次构建 2m 5s 是下载依赖，之后很快）。

其它可选做法：

- **方案 B：让 Java 信任证书**。把下载站点的 CA 证书导入 JDK 的 `cacerts`：
  ```bash
  keytool -importcert -alias gradle-ca -file ca.crt \
    -keystore "$JAVA_HOME/lib/security/cacerts" -storepass changeit
  ```
- **方案 C：用 IDEA 自带 Gradle**。Settings → Build Tools → Gradle → Gradle user home 指向已有发行版，或在"Gradle JDK"里选一个证书正常的 JDK（如 JDK 17）。
- **方案 D：给 Gradle 的 JVM 加信任参数**（仅绕过，不推荐长期使用）：
  ```bash
  ./gradlew compileJava -Djavax.net.ssl.trustStore=... -Djavax.net.ssl.trustStorePassword=...
  ```

## 三、构建时可能再次遇到的证书问题

即使 Gradle 本身装好，构建还要从 `maven.fabricmc.net`、`mavenCentral` 等下载 Minecraft 与 Fabric 依赖，Java 的 HTTPS 校验可能再次失败。届时同样可以用上面的方案 B/C/D 处理。

## 四、项目自身的两个已知问题（建议一并修复）

1. **MC 版本冲突**：`gradle.properties` 为 `minecraft_version=1.20.4`，而 `fabric.mod.json` 写的是 `"minecraft": "~1.20.1"`。建议改成 `~1.20.4`，否则加载器版本校验可能失败。
2. **Java 版本**：`build.gradle` 设置 `release = 17` 且 source/target 为 17；Gradle 8.7 不支持 Java 25（`major version 69`）。本机 JDK 21 位于 `/d/Program Files/Java/jdk-21.0.10`，用它运行 Gradle 即可；在 IDEA 中也可把 Gradle JDK 设为该路径。

## 五、常用命令

```bash
./gradlew compileJava      # 仅编译 Java
./gradlew build            # 完整构建（含 remap、生成 jar）
./gradlew runClient        # 启动测试客户端（首次会下载 Minecraft 资源，较慢）
./gradlew tasks            # 查看所有可用任务
```

## 六、IDEA 同步报错 `Problems.forNamespace`

现象：IDEA 的 Gradle 同步报 `Failed to apply plugin 'fabric-loom'` → `'org.gradle.api.problems.Problems.forNamespace(java.lang.String)'`，但命令行 `./gradlew build` 正常。

真正原因：`gradle/wrapper/gradle-wrapper.properties` 的 `distributionUrl` 被改成了 **Gradle 8.14.9**（IDEA 的 Gradle wrapper 自动升级导致），而 Loom 1.6-SNAPSHOT 与 8.14.9 不兼容，调用 `Problems.forNamespace(String)` 时抛 `NoSuchMethodError`。

处理：
- 把 `gradle-wrapper.properties` 的 `distributionUrl` 改回 `gradle-8.7-bin.zip`（Loom 1.6 兼容 8.7）。
- `.idea/gradle.xml` 加入 `<option name="distributionType" value="DEFAULT_WRAPPED" />`，让 IDEA 使用 wrapper；`.idea/misc.xml` 项目 JDK 从 20 改为 21。

验证：命令行 `./gradlew build` 已 `BUILD SUCCESSFUL`。

操作：在 IDEA 中点击 Gradle 工具窗口的刷新按钮重新同步即可；IDEA 会按 wrapper 使用 8.7，错误应消失。
