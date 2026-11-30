package de.crystallimit;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelResource;
import net.minecraft.world.level.block.Blocks;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Speichert pro Dimension und Obsidian-Position, wie viele End-Kristalle dort
 * schon platziert wurden. Wird im Weltordner als crystal_limit.json abgelegt.
 * Alles laeuft auf dem Server-Thread, daher keine Synchronisierung noetig.
 */
public final class CrystalLimitData {
	public static final int LIMIT = 2;

	private static final Gson GSON = new Gson();
	private static final Type TYPE = new TypeToken<Map<String, Map<String, Integer>>>() {}.getType();

	// Dimension -> (BlockPos als long -> Anzahl platzierter Kristalle)
	private static final Map<String, Map<Long, Integer>> DATA = new HashMap<>();
	private static Path file;
	private static boolean dirty;

	private CrystalLimitData() {}

	private static String key(Level level) {
		return level.dimension().toString();
	}

	public static int get(Level level, BlockPos pos) {
		Map<Long, Integer> map = DATA.get(key(level));
		if (map == null) return 0;
		return map.getOrDefault(pos.asLong(), 0);
	}

	public static void increment(Level level, BlockPos pos) {
		DATA.computeIfAbsent(key(level), k -> new HashMap<>()).merge(pos.asLong(), 1, Integer::sum);
		dirty = true;
	}

	/** Setzt den Zaehler zurueck (z.B. wenn der Obsidian abgebaut wurde). */
	public static void reset(Level level, BlockPos pos) {
		Map<Long, Integer> map = DATA.get(key(level));
		if (map != null && map.remove(pos.asLong()) != null) {
			dirty = true;
		}
	}

	/** Entfernt Eintraege, auf denen kein Obsidian mehr liegt (Explosionen, Commands, ...). */
	public static void cleanup(MinecraftServer server) {
		for (ServerLevel level : server.getAllLevels()) {
			Map<Long, Integer> map = DATA.get(key(level));
			if (map == null || map.isEmpty()) continue;
			Iterator<Long> it = map.keySet().iterator();
			while (it.hasNext()) {
				BlockPos pos = BlockPos.of(it.next());
				if (level.isLoaded(pos) && !level.getBlockState(pos).is(Blocks.OBSIDIAN)) {
					it.remove();
					dirty = true;
				}
			}
		}
	}

	public static void load(MinecraftServer server) {
		DATA.clear();
		dirty = false;
		file = server.getWorldPath(LevelResource.ROOT).resolve("crystal_limit.json");
		if (!Files.exists(file)) return;
		try (Reader reader = Files.newBufferedReader(file)) {
			Map<String, Map<String, Integer>> raw = GSON.fromJson(reader, TYPE);
			if (raw == null) return;
			raw.forEach((dim, entries) -> {
				Map<Long, Integer> map = new HashMap<>();
				entries.forEach((p, c) -> map.put(Long.parseLong(p), c));
				DATA.put(dim, map);
			});
		} catch (IOException | RuntimeException e) {
			CrystalLimitMod.LOGGER.error("Konnte crystal_limit.json nicht laden", e);
		}
	}

	public static void save() {
		if (!dirty || file == null) return;
		Map<String, Map<String, Integer>> raw = new HashMap<>();
		DATA.forEach((dim, map) -> {
			Map<String, Integer> entries = new HashMap<>();
			map.forEach((p, c) -> entries.put(Long.toString(p), c));
			if (!entries.isEmpty()) raw.put(dim, entries);
		});
		try (Writer writer = Files.newBufferedWriter(file)) {
			GSON.toJson(raw, TYPE, writer);
			dirty = false;
		} catch (IOException e) {
			CrystalLimitMod.LOGGER.error("Konnte crystal_limit.json nicht speichern", e);
		}
	}
}
