package dev.clientbase.module;

import dev.clientbase.module.combat.HoverTotem;
import dev.clientbase.module.combat.TriggerBot;
import dev.clientbase.module.render.Esp;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Knows all modules and passes game events on to the ones that are turned on. */
public final class ModuleManager {
	private static final List<Module> MODULES = new ArrayList<>();

	private ModuleManager() {
	}

	/** Every module needs one line here. */
	public static void init() {
		add(new HoverTotem());
		add(new TriggerBot());
		add(new Esp());
	}

	private static void add(Module module) {
		MODULES.add(module);
	}

	public static List<Module> all() {
		return Collections.unmodifiableList(MODULES);
	}

	public static List<Module> in(Category category) {
		return MODULES.stream().filter(module -> module.category() == category).toList();
	}

	public static void onTick() {
		if (!inWorld()) return;
		for (Module module : MODULES) {
			if (module.isEnabled()) module.onTick();
		}
	}

	public static void onRenderHud(GuiGraphics graphics, float tickDelta) {
		if (!inWorld()) return;
		for (Module module : MODULES) {
			if (module.isEnabled()) module.onRenderHud(graphics, tickDelta);
		}
	}

	/** A key was pressed in the game, outside of any menu or chat. */
	public static void onKeyPressed(int key) {
		if (key == Module.NO_KEY || !inWorld()) return;
		for (Module module : MODULES) {
			if (module.key() != key) continue;
			module.toggle();
			String state = module.isEnabled() ? " on" : " off";
			Minecraft.getInstance().player.displayClientMessage(Component.literal(module.name() + state), true);
		}
	}

	private static boolean inWorld() {
		Minecraft client = Minecraft.getInstance();
		return client.player != null && client.level != null;
	}
}
