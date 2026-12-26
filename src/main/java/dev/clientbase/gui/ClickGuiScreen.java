package dev.clientbase.gui;

import dev.clientbase.ClientBase;
import dev.clientbase.Config;
import dev.clientbase.module.Category;
import dev.clientbase.module.Module;
import dev.clientbase.module.ModuleManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.Arrays;
import java.util.List;

/** The menu: categories on the left, the modules of the selected category on the right. */
public final class ClickGuiScreen extends Screen {
	private static final int WIDTH = 440;
	private static final int HEIGHT = 280;
	private static final int SIDEBAR = 110;
	private static final int TAB_HEIGHT = 20;
	private static final int TABS_TOP = 40;
	private static final int PADDING = 12;
	private static final int FOOTER = 22;
	private static final int GAP = 6;

	/** Static, so the menu opens on the tab where you left it. */
	private static Category selected;

	private final List<Category> categories = Arrays.stream(Category.values())
			.filter(category -> !ModuleManager.in(category).isEmpty())
			.toList();
	private List<ModuleCard> cards;
	private Row dragged;
	private double scroll;
	/** The top left corner of the window, in menu units. */
	private int left;
	private int top;

	public ClickGuiScreen() {
		super(Component.literal(ClientBase.NAME));
		select(selected != null ? selected : categories.getFirst());
	}

	private void select(Category category) {
		selected = category;
		cards = ModuleManager.in(category).stream().map(ModuleCard::new).toList();
		scroll = 0;
	}

	// ---------------------------------------------------------------- drawing

	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float tickDelta) {
		graphics.fill(0, 0, width, height, Theme.BACKDROP);
	}

	@Override
	public void render(GuiGraphics graphics, int guiMouseX, int guiMouseY, float tickDelta) {
		double mouseX = toUnits(guiMouseX);
		double mouseY = toUnits(guiMouseY);
		left = (minecraft.getWindow().getWidth() / Draw.scale() - WIDTH) / 2;
		top = (minecraft.getWindow().getHeight() / Draw.scale() - HEIGHT) / 2;

		Draw.pushPixels(graphics);
		Draw.pushUnits(graphics);
		Draw.rect(graphics, left, top, WIDTH, HEIGHT, Theme.WINDOW);
		Draw.border(graphics, left, top, WIDTH, HEIGHT, Theme.BORDER);
		renderSidebar(graphics, mouseX, mouseY);
		renderCards(graphics, mouseX, mouseY);
		Draw.pop(graphics);
		Draw.pop(graphics);
	}

	private void renderSidebar(GuiGraphics graphics, double mouseX, double mouseY) {
		Draw.rect(graphics, left + SIDEBAR, top + 1, 1, HEIGHT - 2, Theme.BORDER);
		Draw.text(graphics, ClientBase.NAME, left + PADDING, top + 16, Theme.TEXT);

		int y = top + TABS_TOP;
		for (Category category : categories) {
			boolean active = category == selected;
			boolean hovered = category == tabAt(mouseX, mouseY);
			if (active) {
				Draw.rect(graphics, left + 1, y, SIDEBAR - 1, TAB_HEIGHT, Theme.CARD_HOVER);
				Draw.rect(graphics, left + 1, y, 2, TAB_HEIGHT, Theme.ACCENT);
			}
			Draw.text(graphics, category.title(), left + PADDING, y + 7, active || hovered ? Theme.TEXT : Theme.TEXT_MUTED);
			y += TAB_HEIGHT;
		}
	}

	private void renderCards(GuiGraphics graphics, double mouseX, double mouseY) {
		int x = left + SIDEBAR + PADDING;
		int viewTop = top + PADDING;
		int cardWidth = WIDTH - SIDEBAR - PADDING * 2;
		scroll = Mth.clamp(scroll, 0, maxScroll());

		// Only cut off the top and bottom. Minecraft rounds this area, so it has to be wider than the cards.
		graphics.enableScissor(left + SIDEBAR, viewTop, left + WIDTH, viewTop + viewHeight());
		int y = viewTop - (int) scroll;
		boolean inView = isInView(mouseX, mouseY);
		for (ModuleCard card : cards) {
			card.render(graphics, x, y, cardWidth, inView ? mouseX : -1, inView ? mouseY : -1);
			y += card.height() + GAP;
		}
		graphics.disableScissor();

		if (maxScroll() > 0) {
			int barHeight = viewHeight() * viewHeight() / contentHeight();
			int barY = viewTop + (int) (scroll / maxScroll() * (viewHeight() - barHeight));
			Draw.rect(graphics, x + cardWidth + 5, barY, 2, barHeight, Theme.TRACK);
		}
		Draw.text(graphics, "Left click: on/off    Right click: settings", x, top + HEIGHT - 15, Theme.TEXT_MUTED);
	}

	// ---------------------------------------------------------------- layout

	private int viewHeight() {
		return HEIGHT - PADDING - FOOTER;
	}

	private int contentHeight() {
		return cards.stream().mapToInt(card -> card.height() + GAP).sum() - GAP;
	}

	private int maxScroll() {
		return Math.max(0, contentHeight() - viewHeight());
	}

	private boolean isInView(double mouseX, double mouseY) {
		return mouseX >= left + SIDEBAR && mouseX < left + WIDTH
				&& mouseY >= top + PADDING && mouseY < top + PADDING + viewHeight();
	}

	private Category tabAt(double mouseX, double mouseY) {
		if (mouseX < left || mouseX >= left + SIDEBAR || mouseY < top + TABS_TOP) return null;
		int index = (int) (mouseY - top - TABS_TOP) / TAB_HEIGHT;
		return index < categories.size() ? categories.get(index) : null;
	}

	/** Minecraft reports the mouse in its GUI scale, the menu uses its own (see {@link Draw}). */
	private double toUnits(double gui) {
		return gui * minecraft.getWindow().getGuiScale() / Draw.scale();
	}

	// ---------------------------------------------------------------- input

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mouseX = toUnits(event.x());
		double mouseY = toUnits(event.y());
		if (event.button() > 1) return false;

		Category tab = tabAt(mouseX, mouseY);
		if (tab != null) {
			select(tab);
		} else if (isInView(mouseX, mouseY)) {
			for (ModuleCard card : cards) {
				Row row = card.onClick(mouseX, mouseY, event.button());
				if (row != null) dragged = row;
			}
		}
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
		if (dragged != null) dragged.onDrag(toUnits(event.x()));
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragged = null;
		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		scroll -= scrollY * 20;
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		for (ModuleCard card : cards) {
			if (card.onKey(event.key())) return true;
		}
		if (ClientBase.menuKey().matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	/** Called whenever the menu disappears, no matter how it was closed. */
	@Override
	public void removed() {
		Config.save();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
