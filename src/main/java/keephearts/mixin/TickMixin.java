package keephearts.mixin;

import keephearts.Hearts;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public class TickMixin {
	@Inject(method = "tickServer", at = @At("TAIL"))
	private void keephearts$tick(CallbackInfo ci) {
		Hearts.tick((MinecraftServer) (Object) this);
	}

	@Inject(method = "stopServer", at = @At("HEAD"))
	private void keephearts$stop(CallbackInfo ci) {
		Hearts.clear();
	}
}
