package dev.clientbase.module;

import com.mojang.blaze3d.platform.InputConstants;
import dev.clientbase.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The parent of every module. Extend it, override the callbacks you need and register the new
 * class in {@link ModuleManager#init()}. The menu, the keybind and the config work by themselves.
 */
public abstract class Module {
	/** The key value of a module without a keybind. */
	public static final int NO_KEY = InputConstants.UNKNOWN.getValue();

	protected static final Minecraft mc = Minecraft.getInstance();

	private final String name;
	private final String description;
	private final Category category;
	private final List<Setting<?>> settings = new ArrayList<>();
	private boolean enabled;
	private int key = NO_KEY;

	protected Module(String name, String description, Category category) {
		this.name = name;
		this.description = description;
		this.category = category;
	}

	/** Adds a setting to the menu and the config. Returns it, so it can be stored in a field. */
	protected final <S extends Setting<?>> S add(S setting) {
		settings.add(setting);
		return setting;
	}

	/** Called when the module is turned on. There may be no world yet: check mc.player for null. */
	protected void onEnable() {
	}

	/** Called when the module is turned off. Undo here what the module changed. */
	protected void onDisable() {
	}

	/** Called 20 times per second while the module is on and you are in a world. */
	public void onTick() {
	}

	/** Called every frame while the module is on and you are in a world. Draw on the HUD here. */
	public void onRenderHud(GuiGraphics graphics, float tickDelta) {
	}

	public final void setEnabled(boolean enabled) {
		if (this.enabled == enabled) return;
		this.enabled = enabled;
		if (enabled) onEnable();
		else onDisable();
	}

	public final void toggle() {
		setEnabled(!enabled);
	}

	public final boolean isEnabled() {
		return enabled;
	}

	public final String name() {
		return name;
	}

	public final String description() {
		return description;
	}

	public final Category category() {
		return category;
	}

	public final List<Setting<?>> settings() {
		return Collections.unmodifiableList(settings);
	}

	public final int key() {
		return key;
	}

	public final void setKey(int key) {
		this.key = key;
	}
}
