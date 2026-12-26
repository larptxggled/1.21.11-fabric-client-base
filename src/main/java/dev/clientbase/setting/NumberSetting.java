package dev.clientbase.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** A slider. Values always stay between min and max and snap to the step. */
public class NumberSetting extends Setting<Double> {
	private final double min;
	private final double max;
	private final double step;

	public NumberSetting(String name, double defaultValue, double min, double max, double step) {
		super(name, defaultValue);
		this.min = min;
		this.max = max;
		this.step = step;
	}

	@Override
	public void set(Double value) {
		double snapped = min + Math.round((value - min) / step) * step;
		// Cut off floating point noise like 0.30000000000000004.
		snapped = Math.round(snapped * 1000) / 1000.0;
		super.set(Math.clamp(snapped, min, max));
	}

	public int getInt() {
		return (int) Math.round(get());
	}

	public double min() {
		return min;
	}

	public double max() {
		return max;
	}

	/** The value as text, without ".0" on whole numbers. */
	public String display() {
		double value = get();
		return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}

	@Override
	public void fromJson(JsonElement json) {
		set(json.getAsDouble());
	}
}
