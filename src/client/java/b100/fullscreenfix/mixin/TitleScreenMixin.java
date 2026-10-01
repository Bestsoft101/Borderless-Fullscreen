package b100.fullscreenfix.mixin;

import org.lwjgl.sdl.SDLHints;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import b100.fullscreenfix.FullscreenFix;
import net.minecraft.client.gui.screens.TitleScreen;

@Mixin(value = TitleScreen.class)
public class TitleScreenMixin {

	@Inject(method = "tick", at = @At("TAIL"))
	private void postTick(CallbackInfo ci) {
		if(!FullscreenFix.gameStarted) {
			FullscreenFix.print("Game started");
			FullscreenFix.gameStarted = true;
			
			if(FullscreenFix.ENABLE_FULLSCREEN.getBoolean() && FullscreenFix.AUTO_MINIMIZE.getBoolean()) {
				FullscreenFix.print("Enable Auto Minimize");
				SDLHints.SDL_SetHint(SDLHints.SDL_HINT_VIDEO_MINIMIZE_ON_FOCUS_LOSS, "1");
			}
		}
	}
	
}
