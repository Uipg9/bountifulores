package dev.brian.bountifulores.client;

import dev.brian.bountifulores.Bountifulores;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.TitleScreen;

/** Boot smoke test: the mod loads and the client reaches the title screen. */
public class BountifuloresClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (!FabricLoader.getInstance().isModLoaded(Bountifulores.MOD_ID)) {
			throw new AssertionError(Bountifulores.MOD_ID + " is not loaded");
		}
		context.waitForScreen(TitleScreen.class);
	}
}
