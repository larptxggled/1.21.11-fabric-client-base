package dev.clientbase;

import com.mojang.blaze3d.platform.InputConstants;
import dev.clientbase.gui.ClickGuiScreen;
import dev.clientbase.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The entry point. Fabric calls {@link #onInitializeClient()} once while the game starts. */
public final class ClientBase implements ClientModInitializer {
	/** Shown in the menu. Change this to the name of your client. */
	public static final String NAME = "Client Base";
	/** Must match the "id" in fabric.mod.json and the folder name in resources/assets. */
	public static final String ID = "clientbase";
	public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

	private static KeyMapping menuKey;

	@Override
	public void onInitializeClient() {
		ModuleManager.init();
		Config.load();

		// Shows up under Options > Controls, so players can rebind it there.
		menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.clientbase.menu", InputConstants.KEY_RSHIFT, KeyMapping.Category.register(id("main"))));

		ClientTickEvents.END_CLIENT_TICK.register(ClientBase::onTick);
		HudElementRegistry.addFirst(id("modules"), (graphics, deltaTracker) ->
				ModuleManager.onRenderHud(graphics, deltaTracker.getGameTimeDeltaPartialTick(true)));
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Config.save());
	}

	private static void onTick(Minecraft client) {
		while (menuKey.consumeClick()) {
			client.setScreen(new ClickGuiScreen());
		}
		ModuleManager.onTick();
	}

	public static KeyMapping menuKey() {
		return menuKey;
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}
}
