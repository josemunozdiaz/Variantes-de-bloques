package dev.variantes;

import net.fabricmc.api.ModInitializer;

public class Variantes implements ModInitializer {
	public static final String MOD_ID = "variantes";

	@Override
	public void onInitialize() {
		ModBlocks.init();
	}
}
