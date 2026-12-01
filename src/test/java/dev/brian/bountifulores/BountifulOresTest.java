package dev.brian.bountifulores;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class BountifulOresTest {
	private static final Path LOOT = Path.of("src/main/resources/data/minecraft/loot_table/blocks");

	@Test
	void boostedOresHaveSetCount() throws Exception {
		// Overworld ores come in stone + deepslate; nether ores have no deepslate variant.
		for (String ore : new String[] {"coal", "iron", "gold", "diamond", "emerald", "redstone", "lapis"}) {
			assertSetCountBeforeFortune(ore + "_ore");
			assertSetCountBeforeFortune("deepslate_" + ore + "_ore");
		}
		assertSetCountBeforeFortune("nether_gold_ore");
		assertSetCountBeforeFortune("nether_quartz_ore");
		assertFalse(Files.exists(LOOT.resolve("copper_ore.json")), "copper stays vanilla");
	}

	private static void assertSetCountBeforeFortune(String name) throws Exception {
		String json = Files.readString(LOOT.resolve(name + ".json"));
		assertTrue(json.contains("minecraft:set_count"), name);
		assertTrue(json.indexOf("set_count") < json.indexOf("apply_bonus"), name + " count before fortune");
	}

	@Test
	void xpChanceMatchesOres() {
		assertEquals(0.5, XpBonus.chanceFor("minecraft", "deepslate_coal_ore"));
		assertEquals(0.5, XpBonus.chanceFor("minecraft", "diamond_ore"));
		assertEquals(0.5, XpBonus.chanceFor("minecraft", "nether_quartz_ore"));
		assertEquals(0.375, XpBonus.chanceFor("minecraft", "nether_gold_ore"));
		assertEquals(1.0 / 3, XpBonus.chanceFor("minecraft", "redstone_ore"));
		assertEquals(1.0 / 3, XpBonus.chanceFor("minecraft", "deepslate_redstone_ore"));
		assertEquals(0.38, XpBonus.chanceFor("minecraft", "lapis_ore"));
		assertEquals(0.38, XpBonus.chanceFor("minecraft", "deepslate_lapis_ore"));
		assertEquals(0.0, XpBonus.chanceFor("minecraft", "iron_ore"));
		assertEquals(0.0, XpBonus.chanceFor("minecraft", "stone"));
	}

	@Test
	void xpChanceIgnoresOtherNamespaces() {
		assertEquals(0.0, XpBonus.chanceFor("othermod", "deepslate_diamond_ore"));
		assertEquals(0.0, XpBonus.chanceFor("othermod", "coal_ore"));
	}

	@Test
	void bonusOnlyForSurvivalCorrectToolWithoutSilkTouch() {
		assertEquals(0.5, XpBonus.bonusChance(false, true, false, "minecraft", "diamond_ore"));
		assertEquals(0.0, XpBonus.bonusChance(true, true, false, "minecraft", "diamond_ore"), "creative");
		assertEquals(0.0, XpBonus.bonusChance(false, false, false, "minecraft", "diamond_ore"), "wrong tool");
		assertEquals(0.0, XpBonus.bonusChance(false, true, true, "minecraft", "diamond_ore"), "silk touch");
		assertEquals(0.0, XpBonus.bonusChance(false, true, false, "othermod", "diamond_ore"), "other namespace");
	}
}
