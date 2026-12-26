package dev.clientbase.gui;

import dev.clientbase.setting.BooleanSetting;
import dev.clientbase.setting.ModeSetting;
import dev.clientbase.setting.NumberSetting;
import dev.clientbase.setting.Setting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

/** How each type of setting looks and reacts in the menu. */
final class SettingRows {
	private SettingRows() {
	}

	/** New setting type? Write a row for it below and add it here. */
	static Row create(Setting<?> setting) {
		return switch (setting) {
			case BooleanSetting bool -> new BooleanRow(bool);
			case NumberSetting number -> new NumberRow(number);
			case ModeSetting<?> mode -> new ModeRow(mode);
			default -> throw new IllegalArgumentException("No menu row for " + setting.getClass().getName());
		};
	}

	private abstract static class SettingRow<S extends Setting<?>> extends Row {
		protected final S setting;

		SettingRow(S setting) {
			this.setting = setting;
		}

		@Override
		boolean isVisible() {
			return setting.isVisible();
		}
	}

	private static final class BooleanRow extends SettingRow<BooleanSetting> {
		BooleanRow(BooleanSetting setting) {
			super(setting);
		}

		@Override
		void render(GuiGraphics graphics) {
			drawName(graphics, setting.name());
			drawSwitch(graphics, right() - SWITCH_WIDTH, y + 4, setting.get());
		}

		@Override
		void onClick(double mouseX, int button) {
			setting.toggle();
		}
	}

	private static final class NumberRow extends SettingRow<NumberSetting> {
		private static final int SLIDER_WIDTH = 100;
		private static final int VALUE_WIDTH = 26;

		private boolean dragging;

		NumberRow(NumberSetting setting) {
			super(setting);
		}

		private int sliderLeft() {
			return right() - VALUE_WIDTH - SLIDER_WIDTH;
		}

		@Override
		void render(GuiGraphics graphics) {
			drawName(graphics, setting.name());
			double progress = (setting.get() - setting.min()) / (setting.max() - setting.min());
			int filled = (int) Math.round(progress * SLIDER_WIDTH);
			Draw.rect(graphics, sliderLeft(), y + 7, SLIDER_WIDTH, 2, Theme.TRACK);
			Draw.rect(graphics, sliderLeft(), y + 7, filled, 2, Theme.ACCENT);
			Draw.rect(graphics, sliderLeft() + Math.min(filled, SLIDER_WIDTH - 3), y + 4, 3, 8, Theme.ACCENT);
			Draw.textRight(graphics, setting.display(), right(), y + 5, Theme.TEXT);
		}

		@Override
		void onClick(double mouseX, int button) {
			// A click on the name should not throw the slider to its minimum.
			dragging = mouseX >= sliderLeft() - 4;
			onDrag(mouseX);
		}

		@Override
		void onDrag(double mouseX) {
			if (!dragging) return;
			double progress = Mth.clamp((mouseX - sliderLeft()) / SLIDER_WIDTH, 0, 1);
			setting.set(setting.min() + progress * (setting.max() - setting.min()));
		}
	}

	private static final class ModeRow extends SettingRow<ModeSetting<?>> {
		ModeRow(ModeSetting<?> setting) {
			super(setting);
		}

		@Override
		void render(GuiGraphics graphics) {
			drawName(graphics, setting.name());
			Draw.textRight(graphics, "<  " + setting.display() + "  >", right(), y + 5, Theme.TEXT);
		}

		@Override
		void onClick(double mouseX, int button) {
			// Left click: next option, right click: previous option.
			setting.cycle(button == 0 ? 1 : -1);
		}
	}

	static final int SWITCH_WIDTH = 16;

	static void drawSwitch(GuiGraphics graphics, int x, int y, boolean on) {
		Draw.rect(graphics, x, y, SWITCH_WIDTH, 8, on ? Theme.ACCENT : Theme.TRACK);
		Draw.rect(graphics, on ? x + SWITCH_WIDTH - 7 : x + 1, y + 1, 6, 6, on ? Theme.ON_ACCENT : Theme.TEXT_MUTED);
	}
}
