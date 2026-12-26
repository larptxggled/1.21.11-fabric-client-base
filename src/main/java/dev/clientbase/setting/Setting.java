package dev.clientbase.setting;

import com.google.gson.JsonElement;

import java.util.function.BooleanSupplier;

/** One value of a module that can be changed in the menu and is saved in the config. */
public abstract class Setting<T> {
	private final String name;
	private T value;
	private BooleanSupplier visible = () -> true;

	protected Setting(String name, T defaultValue) {
		this.name = name;
		this.value = defaultValue;
	}

	public final String name() {
		return name;
	}

	public T get() {
		return value;
	}

	public void set(T value) {
		this.value = value;
	}

	/** Only show this setting in the menu while the condition is true. */
	public final void visibleWhen(BooleanSupplier condition) {
		this.visible = condition;
	}

	public final boolean isVisible() {
		return visible.getAsBoolean();
	}

	public abstract JsonElement toJson();

	public abstract void fromJson(JsonElement json);
}
