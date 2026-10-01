package b100.fullscreenfix.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.renderpearl.api.device.GpuDevice;

import b100.fullscreenfix.FullscreenFix;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

@Mixin(value = Minecraft.class)
public class MinecraftMixin {
	
	@Shadow Options options;
	
	@WrapOperation(
		method = "<init>",
		at = @At(value = "INVOKE", target = "com/mojang/blaze3d/systems/RenderSystem.initRenderer(Lcom/mojang/renderpearl/api/device/GpuDevice;)V")
	)
	private void onInitRenderer(GpuDevice device, Operation<Void> original) {
		original.call(device);
		FullscreenFix.debugPrint("Loading config...");
		FullscreenFix.CONFIG.load();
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
