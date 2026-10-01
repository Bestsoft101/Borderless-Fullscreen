package b100.fullscreenfix.mixin.access;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.mojang.blaze3d.platform.Window;

@Mixin(value = Window.class)
public interface WindowAccess {
	
	@Invoker("updateWindowMouseGrab")
	public void doOpdateWindowMouseGrab();

}
