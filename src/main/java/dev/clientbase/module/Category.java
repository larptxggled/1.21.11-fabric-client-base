package dev.clientbase.module;

/** The tabs of the menu. A category without modules is not shown. */
public enum Category {
	COMBAT("Combat"),
	MOVEMENT("Movement"),
	RENDER("Render"),
	MISC("Misc");

	private final String title;

	Category(String title) {
		this.title = title;
	}

	public String title() {
		return title;
	}
}
