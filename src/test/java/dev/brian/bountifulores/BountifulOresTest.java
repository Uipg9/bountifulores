package dev.brian.bountifulores;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class BountifulOresTest {
	private static final Path LOOT = Path.of("src/main/resources/data/minecraft/loot_table/blocks");

	@Test
	void boostedOresHaveSetCount() throws Exception {
		for (String ore : new String[] {"coal", "iron", "gold", "diamond", "emerald", "redstone", "lapis"}) {
			for (String name : new String[] {ore + "_ore", "deepslate_" + ore + "_ore"}) {
				String json = Files.readString(LOOT.resolve(name + ".json"));
				assertTrue(json.contains("minecraft:set_count"), name);
				assertTrue(json.indexOf("set_count") < json.indexOf("apply_bonus"), name + " count before fortune");
			}
		}
		assertFalse(Files.exists(LOOT.resolve("copper_ore.json")), "copper stays vanilla");
	}

	@Test
	void xpChanceMatchesOres() {
		assertEquals(0.5, XpBonus.chanceFor("deepslate_coal_ore"));
		assertEquals(0.5, XpBonus.chanceFor("diamond_ore"));
		assertEquals(0.0, XpBonus.chanceFor("iron_ore"));
		assertEquals(0.0, XpBonus.chanceFor("stone"));
	}
}
