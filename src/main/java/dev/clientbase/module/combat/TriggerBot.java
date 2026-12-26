package dev.clientbase.module.combat;

import dev.clientbase.mixin.MinecraftInvoker;
import dev.clientbase.module.Category;
import dev.clientbase.module.Module;
import dev.clientbase.setting.BooleanSetting;
import dev.clientbase.setting.NumberSetting;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

/** Attacks what is under your crosshair as soon as your attack is charged. You still aim yourself. */
public class TriggerBot extends Module {
	private final NumberSetting charge = add(new NumberSetting("Min charge (%)", 100, 10, 100, 5));
	private final NumberSetting delay = add(new NumberSetting("Delay (ticks)", 0, 0, 10, 1));
	private final BooleanSetting weaponsOnly = add(new BooleanSetting("Weapons only", true));
	private final BooleanSetting players = add(new BooleanSetting("Players", true));
	private final BooleanSetting mobs = add(new BooleanSetting("Mobs", false));

	/** How long an attack has been possible. */
	private int readyTicks;

	public TriggerBot() {
		super("Trigger Bot", "Attacks the target under your crosshair", Category.COMBAT);
	}

	@Override
	public void onTick() {
		if (!canAttack()) {
			readyTicks = 0;
			return;
		}
		if (readyTicks++ < delay.getInt()) return;

		readyTicks = 0;
		// Runs the game's own left click, so reach, cooldown and weapon rules are the normal ones.
		((MinecraftInvoker) mc).clientbase$startAttack();
	}

	private boolean canAttack() {
		if (mc.screen != null || mc.player.isUsingItem()) return false;
		if (!(mc.hitResult instanceof EntityHitResult hit) || !isTarget(hit.getEntity())) return false;
		if (weaponsOnly.get() && !isWeapon(mc.player.getMainHandItem())) return false;
		return mc.player.getAttackStrengthScale(0.5F) * 100 >= charge.get();
	}

	private boolean isTarget(Entity entity) {
		if (!entity.isAlive()) return false;
		return entity instanceof Player && players.get() || entity instanceof Mob && mobs.get();
	}

	private static boolean isWeapon(ItemStack stack) {
		return stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SPEARS)
				|| stack.is(Items.MACE) || stack.is(Items.TRIDENT);
	}

	@Override
	protected void onDisable() {
		readyTicks = 0;
	}
}
