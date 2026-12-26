package dev.clientbase.gui;

import net.minecraft.client.gui.GuiGraphics;

/** One line under a module: a setting or the keybind. Extend it to show a new type of setting. */
abstract class Row {
	static final int HEIGHT = 16;
	static final int PADDING = 10;

	protected int x;
	protected int y;
	protected int width;

	/** Called before every draw, because rows move while scrolling. */
	final void place(int x, int y, int width) {
		this.x = x;
		this.y = y;
		this.width = width;
	}

	final boolean contains(double mouseX, double mouseY) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + HEIGHT;
	}

	/** The right edge for values, switches and sliders. */
	protected final int right() {
		return x + width - PADDING;
	}

	protected final void drawName(GuiGraphics graphics, String name) {
		Draw.text(graphics, name, x + PADDING, y + 5, Theme.TEXT_MUTED);
	}

	boolean isVisible() {
		return true;
	}

	abstract void render(GuiGraphics graphics);

	/** The mouse was pressed on this row. Button 0 is left, 1 is right. */
	abstract void onClick(double mouseX, int button);

	/** The mouse moved with the button still held after {@link #onClick}. */
	void onDrag(double mouseX) {
	}

	/** Return true if the row used the key, so that nothing else reacts to it. */
	boolean onKey(int key) {
		return false;
	}
}
