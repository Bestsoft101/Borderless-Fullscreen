package b100.fullscreenfix.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.InputConstants;

import b100.fullscreenfix.FullscreenFix;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.main.GameConfig;

@Mixin(value = Minecraft.class)
public class MinecraftMixin {
	
	@Shadow Options options;
	
	@Inject(method = "<init>", at = @At(value = "INVOKE", target = "net/minecraft/client/Options.save()V"))
	private void preInit(GameConfig gameConfig, CallbackInfo ci) {
		if(!FullscreenFix.START_IN_FULLSCREEN.getBoolean() && options.fullscreen().get()) {
			FullscreenFix.print("Start in fullscreen is disabled, turning off fullscreen");
			options.fullscreen().set(false);
		}
	}
	
	@WrapOperation(
		method = "handleGlobalKeyPress",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/Minecraft;toggleFullscreen()V"
		)
	)
	private void openMenuInsteadOfTogglingFullscreen(Minecraft instance, Operation<Void> original, @Local(argsOnly = true) InputConstants.Key key, @Local(argsOnly = true) boolean controlDown) {
		if(controlDown && FullscreenFix.CONFIG_SCREEN_HOTKEY_ENABLED.getBoolean()) {
			FullscreenFix.openConfigScreen();
			return;
		}
		original.call(instance);
	}
	
}
