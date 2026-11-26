package dev.brian.bountifulores;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;

/** Ores drop more (data/minecraft/loot_table overrides); this adds matching bonus XP. */
public class Bountifulores implements ModInitializer {
	public static final String MOD_ID = "bountifulores";

	@Override
	public void onInitialize() {
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!(level instanceof ServerLevel server) || player.isCreative()) return;
			double chance = XpBonus.chanceFor(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath());
			if (chance > 0 && server.getRandom().nextDouble() < chance) {
				// Re-runs the ore's own XP roll; vanilla skips it for Silk Touch.
				state.spawnAfterBreak(server, pos, player.getMainHandItem(), true);
			}
		});
	}
}
