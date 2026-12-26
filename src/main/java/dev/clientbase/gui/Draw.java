package dev.clientbase.gui;

import dev.clientbase.ClientBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;

/**
 * Small drawing helpers.
 *
 * <p>The menu does not use Minecraft's GUI scale. It has its own "units": one unit is
 * {@link #scale()} real pixels, so the menu has the same size for everyone and stays sharp.
 */
public final class Draw {
	private static final int MAX_SCALE = 4;
	/** One font per scale (assets/clientbase/font/inter_1.json and so on), rendered at exactly that size. */
	private static final Style[] FONTS = new Style[MAX_SCALE];

	static {
		for (int i = 0; i < MAX_SCALE; i++) {
			FONTS[i] = Style.EMPTY.withFont(new FontDescription.Resource(ClientBase.id("inter_" + (i + 1))));
		}
	}

	private Draw() {
	}

	/** Real pixels per unit: 2 on a 1080p screen, 3 on 1440p, 4 on 4K. */
	public static int scale() {
		return Math.clamp(Math.round(Minecraft.getInstance().getWindow().getHeight() / 540F), 1, MAX_SCALE);
	}

	/** From here on, coordinates are real pixels. Only call this on Minecraft's normal coordinates. */
	public static void pushPixels(GuiGraphics graphics) {
		float factor = 1F / Minecraft.getInstance().getWindow().getGuiScale();
		graphics.pose().pushMatrix();
		graphics.pose().scale(factor, factor);
	}

	/** From here on, coordinates are menu units. Only call this inside of {@link #pushPixels}. */
	public static void pushUnits(GuiGraphics graphics) {
		graphics.pose().pushMatrix();
		graphics.pose().scale(scale(), scale());
	}

	public static void pop(GuiGraphics graphics) {
		graphics.pose().popMatrix();
	}

	public static void rect(GuiGraphics graphics, int x, int y, int width, int height, int color) {
		graphics.fill(x, y, x + width, y + height, color);
	}

	public static void border(GuiGraphics graphics, int x, int y, int width, int height, int color) {
		rect(graphics, x, y, width, 1, color);
		rect(graphics, x, y + height - 1, width, 1, color);
		rect(graphics, x, y + 1, 1, height - 2, color);
		rect(graphics, x + width - 1, y + 1, 1, height - 2, color);
	}

	/** Text in the menu font. Capital letters are 7 units high. */
	public static void text(GuiGraphics graphics, String text, int x, int y, int color) {
		graphics.drawString(font(), styled(text), x, y, color, false);
	}

	public static void textRight(GuiGraphics graphics, String text, int right, int y, int color) {
		text(graphics, text, right - textWidth(text), y, color);
	}

	/** Text on a small black background, used for names in the world. */
	public static void label(GuiGraphics graphics, String text, int centerX, int bottom) {
		int width = textWidth(text) + 6;
		int left = centerX - width / 2;
		rect(graphics, left, bottom - 11, width, 11, Theme.BACKDROP);
		text(graphics, text, left + 3, bottom - 9, Theme.TEXT);
	}

	public static int textWidth(String text) {
		return font().width(styled(text));
	}

	private static Component styled(String text) {
		return Component.literal(text).withStyle(FONTS[scale() - 1]);
	}

	private static Font font() {
		return Minecraft.getInstance().font;
	}
}
