package dev.clientbase.module.render;

import dev.clientbase.gui.Draw;
import dev.clientbase.gui.Theme;
import dev.clientbase.module.Category;
import dev.clientbase.module.Module;
import dev.clientbase.setting.BooleanSetting;
import dev.clientbase.setting.ModeSetting;
import dev.clientbase.util.WorldToScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/** Draws a 2D frame around players and mobs, also through walls. */
public class Esp extends Module {
	private enum Style { BOX, CORNERS }

	private static final int LINE = Theme.ACCENT;
	private static final int OUTLINE = 0xC0000000;

	private final ModeSetting<Style> style = add(new ModeSetting<>("Style", Style.BOX));
	private final BooleanSetting players = add(new BooleanSetting("Players", true));
	private final BooleanSetting mobs = add(new BooleanSetting("Mobs", false));
	private final BooleanSetting names = add(new BooleanSetting("Names", true));

	public Esp() {
		super("ESP", "Frames players and mobs through walls", Category.RENDER);
	}

	@Override
	public void onRenderHud(GuiGraphics graphics, float tickDelta) {
		// Draw in real screen pixels: the frames stay thin and move smoothly at every GUI scale.
		Draw.pushPixels(graphics);
		for (Entity entity : mc.level.entitiesForRendering()) {
			if (!isTarget(entity)) continue;
			WorldToScreen.Box box = WorldToScreen.box(entity, tickDelta);
			if (box != null) draw(graphics, entity, box);
		}
		Draw.pop(graphics);
	}

	private boolean isTarget(Entity entity) {
		if (entity == mc.player || entity == mc.getCameraEntity() || !entity.isAlive()) return false;
		return entity instanceof Player && players.get() || entity instanceof Mob && mobs.get();
	}

	private void draw(GuiGraphics graphics, Entity entity, WorldToScreen.Box box) {
		int thickness = Draw.scale();
		// A dark frame that is one pixel bigger on both sides keeps the line visible on bright ground.
		frame(graphics, box, thickness + 2, 1, OUTLINE);
		frame(graphics, box, thickness, 0, LINE);

		if (names.get()) {
			Draw.pushUnits(graphics);
			int centerX = (box.left() + box.right()) / 2 / Draw.scale();
			int bottom = box.top() / Draw.scale() - 4;
			Draw.label(graphics, entity.getName().getString(), centerX, bottom);
			Draw.pop(graphics);
		}
	}

	private void frame(GuiGraphics graphics, WorldToScreen.Box box, int thickness, int grow, int color) {
		int left = box.left() - grow;
		int top = box.top() - grow;
		int right = box.right() + grow;
		int bottom = box.bottom() + grow;
		int width = right - left;
		int height = bottom - top;
		if (width < thickness * 2 || height < thickness * 2) return;

		// Box: every line runs the full side. Corners: only the first quarter from each corner.
		int lineX = style.is(Style.BOX) ? width : width / 4 + grow;
		int lineY = (style.is(Style.BOX) ? height : height / 4 + grow) - thickness;

		Draw.rect(graphics, left, top, lineX, thickness, color);
		Draw.rect(graphics, left, bottom - thickness, lineX, thickness, color);
		Draw.rect(graphics, left, top + thickness, thickness, lineY, color);
		Draw.rect(graphics, right - thickness, top + thickness, thickness, lineY, color);
		if (style.is(Style.CORNERS)) {
			Draw.rect(graphics, right - lineX, top, lineX, thickness, color);
			Draw.rect(graphics, right - lineX, bottom - thickness, lineX, thickness, color);
			Draw.rect(graphics, left, bottom - thickness - lineY, thickness, lineY, color);
			Draw.rect(graphics, right - thickness, bottom - thickness - lineY, thickness, lineY, color);
		}
	}
}
