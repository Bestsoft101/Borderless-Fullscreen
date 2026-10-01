package b100.fullscreenfix.mixin;

import org.lwjgl.sdl.SDLHints;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Window;

import b100.fullscreenfix.FullscreenFix;
import b100.fullscreenfix.mixin.access.WindowAccess;

@Mixin(value = Window.class)
public abstract class WindowMixin implements WindowAccess {

	@WrapOperation(method = "updateWindowMouseGrab", at = @At(value = "INVOKE", target = "com/mojang/blaze3d/platform/Window.isExclusiveFullscreen()Z"))
	private boolean modifyMouseGrab(Window window, Operation<Boolean> original) {
		return FullscreenFix.CAPTURE_CURSOR.getBoolean();
	}
	
	@Inject(method = "setMode", at = @At("HEAD"))
	private void beforeSetMode(CallbackInfo ci) {
		if(FullscreenFix.gameStarted) {
			if(FullscreenFix.AUTO_MINIMIZE.getBoolean() && FullscreenFix.ENABLE_FULLSCREEN.getBoolean()) {
				SDLHints.SDL_SetHint(SDLHints.SDL_HINT_VIDEO_MINIMIZE_ON_FOCUS_LOSS, "1");
			}else {
				SDLHints.SDL_SetHint(SDLHints.SDL_HINT_VIDEO_MINIMIZE_ON_FOCUS_LOSS, "0");
			}
		}
	}
	
}
