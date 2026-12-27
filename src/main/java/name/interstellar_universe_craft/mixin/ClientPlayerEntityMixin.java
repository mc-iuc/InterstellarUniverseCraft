package name.interstellar_universe_craft.mixin;

import name.interstellar_universe_craft.integration.IntegrationChargeState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.input.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 集成大招 H 蓄力期间锁定玩家移动：不能走动 / 跳跃（可转动视角）。
 */
@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {
    @Shadow
    public Input input;

    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void lockMovementWhileIntegrationCharging(CallbackInfo ci) {
        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
        if (IntegrationChargeState.get(self).charging) {
            this.input.movementForward = 0.0f;
            this.input.movementSideways = 0.0f;
            this.input.jumping = false;
            this.input.sneaking = false;
            self.setVelocity(0.0, self.getVelocity().y, 0.0);
        }
    }
}
