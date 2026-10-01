package b100.fullscreenfix.mixin;

import org.lwjgl.sdl.SDLHints;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.sdl.SDL_DisplayMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Monitor;
import com.mojang.blaze3d.platform.Window;

import b100.fullscreenfix.FullscreenFix;
import b100.fullscreenfix.VideoMode;
import b100.fullscreenfix.mixin.access.WindowAccess;

@Mixin(value = Window.class)
public abstract class WindowMixin implements WindowAccess {
	
	@Shadow long handle;
	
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
	
	@Inject(method = "applyExclusiveFullscreen", at = @At(value = "HEAD"), cancellable = true)
	private void fixFullscreenMode(CallbackInfoReturnable<Boolean> cir) {
		VideoMode videoMode = FullscreenFix.FULLSCREEN_VIDEO_MODE.get();
		if(videoMode != null) {
			SDLVideo.SDL_SetWindowFullscreenMode(handle, videoMode.mode);
		}else {
			Monitor monitor = findBestMonitor();
			int display;
			if(monitor != null) {
				display = monitor.id();
			}else {
				display = SDLVideo.SDL_GetPrimaryDisplay();
			}
			SDL_DisplayMode mode = SDLVideo.SDL_GetCurrentDisplayMode(display);
			SDLVideo.SDL_SetWindowFullscreenMode(handle, mode);
		}
		cir.setReturnValue(true);
	}

	@Shadow public abstract Monitor findBestMonitor();
	
}
