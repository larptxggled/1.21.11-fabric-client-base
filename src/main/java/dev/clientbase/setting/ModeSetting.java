package dev.clientbase.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Locale;

/** A choice between the constants of an enum. */
public class ModeSetting<E extends Enum<E>> extends Setting<E> {
	private final E[] options;

	public ModeSetting(String name, E defaultValue) {
		super(name, defaultValue);
		this.options = defaultValue.getDeclaringClass().getEnumConstants();
	}

	public boolean is(E option) {
		return get() == option;
	}

	/** Moves on by the given number of options: 1 is the next one, -1 the previous one. */
	public void cycle(int offset) {
		set(options[Math.floorMod(get().ordinal() + offset, options.length)]);
	}

	/** FULL_BOX becomes "Full box". */
	public String display() {
		String text = get().name().toLowerCase(Locale.ROOT).replace('_', ' ');
		return Character.toUpperCase(text.charAt(0)) + text.substring(1);
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get().name());
	}

	@Override
	public void fromJson(JsonElement json) {
		for (E option : options) {
			if (option.name().equals(json.getAsString())) set(option);
		}
	}
}
