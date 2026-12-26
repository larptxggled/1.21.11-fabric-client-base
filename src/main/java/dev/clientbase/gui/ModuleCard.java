package dev.clientbase.gui;

import dev.clientbase.module.Module;
import dev.clientbase.setting.Setting;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** A module in the list. Left click turns it on or off, right click shows its settings. */
final class ModuleCard {
	private static final int HEADER = 30;

	private final Module module;
	private final List<Row> rows = new ArrayList<>();
	private final KeybindRow keybind;
	private boolean open;
	private int x;
	private int y;
	private int width;

	ModuleCard(Module module) {
		this.module = module;
		this.keybind = new KeybindRow(module);
		for (Setting<?> setting : module.settings()) {
			rows.add(SettingRows.create(setting));
		}
		rows.add(keybind);
	}

	int height() {
		if (!open) return HEADER;
		return HEADER + 4 + (int) rows.stream().filter(Row::isVisible).count() * Row.HEIGHT + 4;
	}

	void render(GuiGraphics graphics, int x, int y, int width, double mouseX, double mouseY) {
		this.x = x;
		this.y = y;
		this.width = width;

		Draw.rect(graphics, x, y, width, height(), isOnHeader(mouseX, mouseY) ? Theme.CARD_HOVER : Theme.CARD);
		Draw.border(graphics, x, y, width, height(), Theme.BORDER);
		Draw.text(graphics, module.name(), x + Row.PADDING, y + 6, Theme.TEXT);
		Draw.text(graphics, module.description(), x + Row.PADDING, y + 17, Theme.TEXT_MUTED);

		int switchX = x + width - Row.PADDING - SettingRows.SWITCH_WIDTH;
		SettingRows.drawSwitch(graphics, switchX, y + 11, module.isEnabled());
		Draw.textRight(graphics, KeybindRow.keyName(module), switchX - 8, y + 12, Theme.TEXT_MUTED);

		if (!open) return;
		Draw.rect(graphics, x + 1, y + HEADER, width - 2, 1, Theme.BORDER);
		int rowY = y + HEADER + 4;
		for (Row row : rows) {
			if (!row.isVisible()) continue;
			row.place(x, rowY, width);
			row.render(graphics);
			rowY += Row.HEIGHT;
		}
	}

	private boolean isOnHeader(double mouseX, double mouseY) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + HEADER;
	}

	/** Returns the row that was clicked, so the menu can send it mouse movements while dragging. */
	Row onClick(double mouseX, double mouseY, int button) {
		if (isOnHeader(mouseX, mouseY)) {
			if (button == 0) module.toggle();
			else open = !open;
			keybind.stopListening();
			return null;
		}
		if (!open) return null;
		if (!keybind.contains(mouseX, mouseY)) keybind.stopListening();
		for (Row row : rows) {
			if (row.isVisible() && row.contains(mouseX, mouseY)) {
				row.onClick(mouseX, button);
				return row;
			}
		}
		return null;
	}

	boolean onKey(int key) {
		return keybind.onKey(key);
	}
}
