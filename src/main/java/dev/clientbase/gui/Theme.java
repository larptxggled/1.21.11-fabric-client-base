package dev.clientbase.gui;

/** All colors of the menu, as 0xAARRGGBB (alpha, red, green, blue). Change them to restyle it. */
public final class Theme {
	/** Switches, sliders, the selected tab and the ESP. The first thing to change for your own look. */
	public static final int ACCENT = 0xFFFFFFFF;
	/** Things that are drawn on top of the accent color. */
	public static final int ON_ACCENT = 0xFF000000;

	/** Darkens the game behind the menu. */
	public static final int BACKDROP = 0xA0000000;
	public static final int WINDOW = 0xFF000000;
	public static final int CARD = 0xFF0C0C0C;
	public static final int CARD_HOVER = 0xFF141414;
	public static final int BORDER = 0xFF222222;
	/** Switches that are off, the empty part of sliders and the scrollbar. */
	public static final int TRACK = 0xFF2C2C2C;

	public static final int TEXT = 0xFFF2F2F2;
	public static final int TEXT_MUTED = 0xFF8C8C8C;

	private Theme() {
	}
}
