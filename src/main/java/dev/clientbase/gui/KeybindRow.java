package dev.clientbase.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.clientbase.module.Module;
import net.minecraft.client.gui.GuiGraphics;

/** The keybind of a module: click it, then press a key. Escape or Delete removes the keybind. */
final class KeybindRow extends Row {
	private final Module module;
	private boolean listening;

	KeybindRow(Module module) {
		this.module = module;
	}

	/** The name of the module's key, or an empty text if it has none. */
	static String keyName(Module module) {
		if (module.key() == Module.NO_KEY) return "";
		return InputConstants.Type.KEYSYM.getOrCreate(module.key()).getDisplayName().getString();
	}

	@Override
	void render(GuiGraphics graphics) {
		drawName(graphics, "Keybind");
		String key = keyName(module);
		String value = listening ? "Press a key..." : key.isEmpty() ? "None" : key;
		Draw.textRight(graphics, value, right(), y + 5, Theme.TEXT);
	}

	@Override
	void onClick(double mouseX, int button) {
		listening = !listening;
	}

	@Override
	boolean onKey(int key) {
		if (!listening) return false;
		boolean clear = key == InputConstants.KEY_ESCAPE || key == InputConstants.KEY_DELETE;
		module.setKey(clear ? Module.NO_KEY : key);
		listening = false;
		return true;
	}

	void stopListening() {
		listening = false;
	}
}
