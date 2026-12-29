package dev.brian.bountifulores;

import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/** Ores drop more (data/minecraft/loot_table overrides); this adds matching bonus XP. */
public class Bountifulores implements ModInitializer {
	public static final String MOD_ID = "bountifulores";

	/** Main-hand stack copied before the break, so a tool that breaks on this use still counts (server thread only). */
	private static final Map<Player, ItemStack> TOOL_BEFORE_BREAK = new WeakHashMap<>();

	@Override
	public void onInitialize() {
		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
			if (level instanceof ServerLevel) TOOL_BEFORE_BREAK.put(player, player.getMainHandItem().copy());
			return true;
		});
		PlayerBlockBreakEvents.CANCELED.register((level, player, pos, state, blockEntity) -> {
			if (level instanceof ServerLevel) TOOL_BEFORE_BREAK.remove(player);
		});
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!(level instanceof ServerLevel server)) return;
			ItemStack tool = TOOL_BEFORE_BREAK.remove(player);
			if (tool == null) tool = player.getMainHandItem();
			// Same check as Player#hasCorrectToolForDrops, but on the pre-break snapshot.
			boolean correctTool = !state.requiresCorrectToolForDrops() || tool.isCorrectToolForDrops(state);
			boolean silkTouch = EnchantmentHelper.getItemEnchantmentLevel(
				server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), tool) > 0;
			Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
			double chance = XpBonus.bonusChance(player.isCreative(), correctTool, silkTouch,
				id.getNamespace(), id.getPath());
			if (chance > 0 && server.getRandom().nextDouble() < chance) {
				// Re-runs the ore's own XP roll (Fortune etc. apply as for the real break).
				state.spawnAfterBreak(server, pos, tool, true, player);
			}
		});
	}
}
