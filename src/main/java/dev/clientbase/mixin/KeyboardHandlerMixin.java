package dev.clientbase.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.clientbase.module.ModuleManager;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells the modules about key presses, for their keybinds. */
@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "keyPress", at = @At("HEAD"))
	private void clientbase$onKeyPress(long window, int action, KeyEvent event, CallbackInfo info) {
		if (action == InputConstants.PRESS && minecraft.screen == null) {
			ModuleManager.onKeyPressed(event.key());
		}
	}
}
