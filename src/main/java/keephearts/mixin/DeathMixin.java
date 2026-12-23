package keephearts.mixin;

import keephearts.Hearts;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class DeathMixin {
	@Inject(method = "die", at = @At("HEAD"))
	private void keephearts$died(DamageSource source, CallbackInfo ci) {
		Hearts.died((ServerPlayer) (Object) this, source);
	}
}
