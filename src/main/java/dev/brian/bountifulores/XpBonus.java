package dev.brian.bountifulores;

import java.util.Map;

/**
 * Extra-XP chance per ore, so XP scales with the boosted drops.
 * Chance = (new average drop / vanilla average drop) - 1; when it hits, the ore's vanilla XP roll runs once more.
 * Iron, gold and copper ores drop no XP when mined (it comes from smelting, which already scales with more raw ore).
 */
public final class XpBonus {
	private static final Map<String, Double> CHANCES = Map.of(
		"coal", 0.5,           // 1 -> 1-2
		"diamond", 0.5,        // 1 -> 1-2
		"emerald", 0.5,        // 1 -> 1-2
		"nether_quartz", 0.5,  // 1 -> 1-2
		"redstone", 1.0 / 3,   // 4-5 -> 5-7
		"lapis", 0.38,         // 4-9 -> 6-12
		"nether_gold", 0.375); // 2-6 -> 3-8

	private XpBonus() {}

	/** @param blockPath block id path, e.g. {@code deepslate_coal_ore}; returns 0 for non-boosted blocks. */
	public static double chanceFor(String blockPath) {
		if (!blockPath.endsWith("_ore")) return 0;
		String key = blockPath.replaceFirst("^deepslate_", "").replaceFirst("_ore$", "");
		return CHANCES.getOrDefault(key, 0.0);
	}
}
