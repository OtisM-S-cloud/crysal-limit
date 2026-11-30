package de.crystallimit;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CrystalLimitMod implements ModInitializer {
	public static final String MOD_ID = "crystallimit";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private int tickCounter = 0;

	@Override
	public void onInitialize() {
		ServerLifecycleEvents.SERVER_STARTED.register(CrystalLimitData::load);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> CrystalLimitData.save());

		// Obsidian vom Spieler abgebaut -> Zaehler zuruecksetzen
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!level.isClientSide() && state.is(Blocks.OBSIDIAN)) {
				CrystalLimitData.reset(level, pos);
			}
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			tickCounter++;
			if (tickCounter % 10 == 0) {
				CrystalLimitData.cleanup(server);
			}
			if (tickCounter % 6000 == 0) {
				CrystalLimitData.save();
			}
		});
	}
}
