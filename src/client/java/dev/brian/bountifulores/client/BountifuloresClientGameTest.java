package dev.brian.bountifulores.client;

import dev.brian.bountifulores.Bountifulores;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;

/**
 * Boots the client, creates a world, checks every overridden loot table loaded, and that the bonus
 * XP roll respects the correct-tool rule (wooden pickaxe on diamond ore: no XP, like vanilla).
 */
public class BountifuloresClientGameTest implements FabricClientGameTest {
	/** Every file in data/minecraft/loot_table/blocks (the gametest cannot read src/ at runtime). */
	private static final String[] OVERRIDDEN = {
		"coal_ore", "deepslate_coal_ore", "iron_ore", "deepslate_iron_ore", "gold_ore", "deepslate_gold_ore",
		"diamond_ore", "deepslate_diamond_ore", "emerald_ore", "deepslate_emerald_ore",
		"redstone_ore", "deepslate_redstone_ore", "lapis_ore", "deepslate_lapis_ore",
		"nether_gold_ore", "nether_quartz_ore"};
	private static final BlockPos ORE_POS = new BlockPos(3, 101, 5);
	/** Bonus chance for diamond is 0.5, so 20 breaks would miss a bug with odds 2^-20. */
	private static final int BREAKS = 20;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!FabricLoader.getInstance().isModLoaded(Bountifulores.MOD_ID)) {
			throw new AssertionError(Bountifulores.MOD_ID + " is not loaded");
		}
		context.waitForScreen(TitleScreen.class);

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(20);

			// (a) every override resolves to a real (non-empty) loot table, so a codec error cannot hide.
			List<String> broken = world.getServer().computeOnServer(server -> {
				List<String> bad = new ArrayList<>();
				for (String name : OVERRIDDEN) {
					var key = ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("blocks/" + name));
					if (server.reloadableRegistries().getLootTable(key) == LootTable.EMPTY) bad.add(name);
				}
				return bad;
			});
			expect(broken.isEmpty(), "loot tables failed to load: " + broken);
			pass("loot tables loaded");

			world.getServer().runCommand("gamemode survival @p");
			world.getServer().runCommand("fill 0 100 0 8 100 8 stone");
			world.getServer().runCommand("fill 0 101 0 8 104 8 air");
			world.getServer().runCommand("tp @p 3.5 101 3.5 0 0");
			context.waitTicks(5);

			// (b) wrong tool: vanilla gives no XP, and neither may the bonus roll.
			int wrongToolOrbs = breakDiamondOre(world, "minecraft:wooden_pickaxe");
			expect(wrongToolOrbs == 0, "wooden pickaxe on diamond ore spawned " + wrongToolOrbs + " XP orbs");
			pass("no XP with the wrong tool");

			// (c) control: the right tool does drop XP, so (b) is not passing vacuously.
			int rightToolOrbs = breakDiamondOre(world, "minecraft:iron_pickaxe");
			expect(rightToolOrbs > 0, "iron pickaxe on diamond ore spawned no XP orbs");
			pass("XP with the correct tool");
			context.takeScreenshot("after_ore_tests");
		}
	}

	/** Breaks diamond ore {@link #BREAKS} times through the player's game mode; returns XP orbs spawned. */
	private static int breakDiamondOre(TestSingleplayerContext world, String tool) {
		int orbs = 0;
		for (int i = 0; i < BREAKS; i++) {
			world.getServer().runCommand("kill @e[type=minecraft:experience_orb]");
			world.getServer().runCommand("kill @e[type=minecraft:item]");
			world.getServer().runCommand("item replace entity @p weapon.mainhand with " + tool);
			world.getServer().runCommand("setblock 3 101 5 minecraft:diamond_ore");
			orbs += world.getServer().computeOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				if (!player.gameMode.destroyBlock(ORE_POS)) throw new AssertionError("destroyBlock failed with " + tool);
				return server.overworld().getEntitiesOfClass(ExperienceOrb.class, new AABB(ORE_POS).inflate(3)).size();
			});
		}
		return orbs;
	}

	private static void pass(String step) {
		System.out.println("[bountifulores-gametest] PASS " + step);
	}

	private static void expect(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
