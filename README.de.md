# 1.21.11 Injectable Client Base

Eine kleine, saubere Grundlage für deinen eigenen Client für Minecraft 1.21.11: nur das Menü, das Modul-System und drei einfache Module. Frei für alle, ohne Credit.

*[English version](README.md)*

![Das Menü](docs/menu.png)

- Schwarzes Menü im Spiel mit Tabs, Schaltern, Slidern und Tastenbelegung
- Drei Beispiel-Module: **Hover Totem**, **Trigger Bot** und **ESP**
- Einstellungen und Tasten werden automatisch gespeichert
- Ein neues Modul ist eine Klasse und eine Zeile Code

**So wird sie geladen:** als Fabric-Mod. Fabric lädt sie beim Start aus deinem `mods`-Ordner ins Spiel. Es gibt kein eigenes Injector-Programm, das sich an ein laufendes Spiel hängt.

## Loslegen

Du brauchst ein [Java 21 JDK](https://adoptium.net/temurin/releases/?version=21) und einen Editor, zum Beispiel [IntelliJ IDEA](https://www.jetbrains.com/idea/download/).

1. Lade dieses Repository herunter oder klone es und öffne den Ordner in deinem Editor.
2. Starte das Spiel mit `.\gradlew runClient` (Linux und macOS: `./gradlew runClient`). Der erste Start lädt Minecraft herunter und dauert ein paar Minuten.
3. Betritt eine Welt und drücke die **rechte Umschalttaste**.

Im Menü schaltet ein **Linksklick** ein Modul an oder aus, ein **Rechtsklick** öffnet seine Einstellungen. Die Taste für das Menü änderst du unter Optionen > Steuerung.

Zum Bauen des Mods führst du `.\gradlew build` aus. Die fertige Datei ist `build/libs/client-base-1.0.0.jar`. Lege sie zusammen mit der [Fabric API](https://modrinth.com/mod/fabric-api) in deinen `mods`-Ordner.

## Ein Modul hinzufügen

Als Beispiel ein Modul, das oben links deine FPS und deine Position anzeigt.

**1. Lege die Klasse an:** `src/main/java/dev/clientbase/module/render/InfoHud.java`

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

**2. Trage es ein**, in `ModuleManager.init()`:

```java
add(new InfoHud());
```

Fertig. Das Modul steht im Tab „Render“, und Schalter, Taste und gespeicherte Einstellungen funktionieren schon. Die Tabs kommen aus `Category.java`, ein Tab ohne Module wird ausgeblendet.

### Was ein Modul kann

| Methode | Wann sie aufgerufen wird |
| --- | --- |
| `onEnable()` / `onDisable()` | Das Modul wird an- oder ausgeschaltet. Eventuell gibt es noch keine Welt, prüfe also `mc.player` auf `null`. |
| `onTick()` | 20-mal pro Sekunde, solange du in einer Welt bist |
| `onRenderHud(graphics, tickDelta)` | In jedem Bild, um etwas auf den Bildschirm zu zeichnen |

### Einstellungen

```java
private final BooleanSetting mobs = add(new BooleanSetting("Mobs", false));
private final NumberSetting range = add(new NumberSetting("Range", 4, 1, 6, 0.5)); // Standard, Minimum, Maximum, Schritt
private final ModeSetting<Style> style = add(new ModeSetting<>("Style", Style.BOX)); // ein beliebiges Enum
```

Du liest sie mit `mobs.get()`, `range.get()`, `range.getInt()` oder `style.is(Style.BOX)`. Mit `range.visibleWhen(mobs::get)` erscheint eine Einstellung nur, solange eine andere an ist.

Der Name eines Moduls oder einer Einstellung ist auch sein Schlüssel in der Config-Datei. Wenn du ihn änderst, geht der gespeicherte Wert verloren.

## Mach es zu deinem Client

| Was | Wo |
| --- | --- |
| Name im Menü | `NAME` in `ClientBase.java` |
| Name in der Mod-Liste, Beschreibung, Autoren | `fabric.mod.json` |
| Name in der Steuerung | `assets/clientbase/lang/` |
| Farben | `gui/Theme.java`. Fang mit `ACCENT` an. |
| Version und Dateiname | `gradle.properties` |

Willst du auch die Mod-ID `clientbase` ändern, dann an all diesen Stellen: `ClientBase.ID`, `fabric.mod.json`, der Ordner `assets/clientbase`, die Datei `clientbase.mixins.json`, die Schlüssel in den `lang`-Dateien und der Schriftpfad in `font/inter_*.json`.

## Was liegt wo

```
src/main/java/dev/clientbase
├── ClientBase.java    Einstiegspunkt: verbindet den Mod mit dem Spiel
├── Config.java        Speichert und lädt .minecraft/config/clientbase.json
├── module/            Module, ModuleManager und die Module selbst
├── setting/           Arten von Einstellungen: Schalter, Slider, Auswahl
├── gui/               Das Menü, seine Farben und Zeichenhilfen
├── mixin/             Die vier Stellen, an denen der Mod in Minecrafts Code eingreift
└── util/              WorldToScreen: Position in der Welt zu Position auf dem Bildschirm, für das ESP
```

Um in Minecrafts eigenem Code etwas nachzuschlagen, führe einmal `.\gradlew genSources` aus.

## Bevor du online spielst

Trigger Bot und ESP gelten auf den meisten Servern als Cheats und können zu einem Bann führen. Nutze sie im Einzelspieler, auf deinem eigenen Server oder dort, wo sie erlaubt sind. Dieses Projekt enthält nichts, um Anti-Cheats zu umgehen, und Pull Requests dafür werden nicht angenommen.

## Lizenz

Gemeinfrei ([Unlicense](LICENSE)): Du darfst alles nutzen, ändern, veröffentlichen und verkaufen, wie du willst. Du musst niemanden nennen.

Die einzige Ausnahme ist die Schrift [Inter](https://github.com/rsms/inter). Sie gehört nicht zu diesem Projekt und hat eine eigene Lizenz, die [SIL Open Font License](src/main/resources/assets/clientbase/font/inter-license.txt): Lass die Datei `inter-license.txt` bei der Schrift liegen oder nimm eine andere Schrift.

Keine Verbindung zu Mojang oder Microsoft.
