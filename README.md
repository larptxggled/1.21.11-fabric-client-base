# 1.21.11 Injectable Client Base

A small, clean starting point for your own Minecraft 1.21.11 client: just the menu, the module system and three basic modules. Free for everyone, no credit needed.

*[Deutsche Version](README.de.md)*

![The menu](docs/menu.png)

- Black in-game menu with tabs, switches, sliders and keybinds
- Three example modules: **Hover Totem**, **Trigger Bot** and **ESP**
- Settings and keybinds are saved automatically
- A new module is one class and one line of code

**How it loads:** it is a Fabric mod. Fabric puts it into the game at startup from your `mods` folder. There is no separate injector program that attaches to a running game.

## Getting started

You need a [Java 21 JDK](https://adoptium.net/temurin/releases/?version=21) and an editor, for example [IntelliJ IDEA](https://www.jetbrains.com/idea/download/).

1. Download or clone this repository and open the folder in your editor.
2. Start the game with `./gradlew runClient` (Windows: `.\gradlew runClient`). The first start downloads Minecraft and takes a few minutes.
3. Join a world and press **Right Shift**.

In the menu, **left click** turns a module on or off and **right click** opens its settings. The menu key can be changed under Options > Controls.

To build the mod, run `./gradlew build`. The finished file is `build/libs/client-base-1.0.0.jar`. Put it into your `mods` folder together with [Fabric API](https://modrinth.com/mod/fabric-api).

## Adding a module

As an example, this module shows your FPS and your position in the top left corner.

**1. Create the class** `src/main/java/dev/clientbase/module/render/InfoHud.java`:

```java
package dev.clientbase.module.render;

import dev.clientbase.module.Category;
import dev.clientbase.module.Module;
import dev.clientbase.setting.BooleanSetting;
import net.minecraft.client.gui.GuiGraphics;

public class InfoHud extends Module {
	private final BooleanSetting position = add(new BooleanSetting("Position", true));

	public InfoHud() {
		super("Info HUD", "Shows your FPS and position", Category.RENDER);
	}

	@Override
	public void onRenderHud(GuiGraphics graphics, float tickDelta) {
		graphics.drawString(mc.font, mc.getFps() + " FPS", 6, 6, 0xFFFFFFFF);
		if (position.get()) {
			graphics.drawString(mc.font, mc.player.blockPosition().toShortString(), 6, 18, 0xFFFFFFFF);
		}
	}
}
```

**2. Register it** in `ModuleManager.init()`:

```java
add(new InfoHud());
```

That's it. The module is in the Render tab, and its switch, keybind and saved settings already work. Tabs come from `Category.java`; a tab without modules is hidden.

### What a module can do

| Method | When it is called |
| --- | --- |
| `onEnable()` / `onDisable()` | The module is turned on or off. There may be no world yet, so check `mc.player` for `null`. |
| `onTick()` | 20 times per second, while you are in a world |
| `onRenderHud(graphics, tickDelta)` | Every frame, for drawing on the screen |

### Settings

```java
private final BooleanSetting mobs = add(new BooleanSetting("Mobs", false));
private final NumberSetting range = add(new NumberSetting("Range", 4, 1, 6, 0.5)); // default, min, max, step
private final ModeSetting<Style> style = add(new ModeSetting<>("Style", Style.BOX)); // any enum
```

Read them with `mobs.get()`, `range.get()`, `range.getInt()` or `style.is(Style.BOX)`. With `range.visibleWhen(mobs::get)` a setting is only shown while another one is on.

The name of a module or setting is also its key in the config file. If you rename it, its saved value is lost.

## Making it yours

| What | Where |
| --- | --- |
| Name in the menu | `NAME` in `ClientBase.java` |
| Name in the mod list, description, authors | `fabric.mod.json` |
| Name in the controls | `assets/clientbase/lang/` |
| Colors | `gui/Theme.java`. Start with `ACCENT`. |
| Version and file name | `gradle.properties` |

To change the mod id `clientbase` as well, change it in all of these places: `ClientBase.ID`, `fabric.mod.json`, the folder `assets/clientbase`, the file `clientbase.mixins.json`, the keys in the `lang` files and the font path in `font/inter_*.json`.

## Where to find what

```
src/main/java/dev/clientbase
├── ClientBase.java    Entry point: connects the mod to the game
├── Config.java        Saves and loads .minecraft/config/clientbase.json
├── module/            Module, ModuleManager and the modules themselves
├── setting/           Setting types: switch, slider, choice
├── gui/               The menu, its colors and drawing helpers
├── mixin/             The four places where the mod reaches into Minecraft's code
└── util/              WorldToScreen: world position to screen position, used by the ESP
```

To look something up in Minecraft's own code, run `./gradlew genSources` once.

## Before you use it online

Trigger Bot and ESP count as cheating on most servers and can get you banned. Use them in single player, on your own server or where they are allowed. This project does not contain anything to get around anti-cheats, and pull requests for that are not accepted.

## License

Public domain ([Unlicense](LICENSE)): use it, change it, publish it or sell it, however you like. You don't have to credit anyone.

The only exception is the font [Inter](https://github.com/rsms/inter), which is not part of this project. It has its own license, the [SIL Open Font License](src/main/resources/assets/clientbase/font/inter-license.txt): keep the file `inter-license.txt` next to the font, or use a different font.

Not affiliated with Mojang or Microsoft.
