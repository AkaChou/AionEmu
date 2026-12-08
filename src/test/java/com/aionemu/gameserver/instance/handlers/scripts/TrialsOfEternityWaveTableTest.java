package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 核对永恒试炼八波传送门表、调度间隔与唯一刷出路径。
 * Verifies the eight Trials of Eternity portal waves, their cadence and the single spawn path.
 */
class TrialsOfEternityWaveTableTest {
	private static final Path SOURCE = Path.of(
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/TrialsOfEternityInstance.java");

	@Test
	void eightWavesKeepTheirOriginalPortalComposition() throws ReflectiveOperationException {
		int[][] waves = waveTables();

		assertEquals(8, waves.length);
		assertArrayEquals(new int[] { 246439, 246439, 246439, 246439, 246439, 246439, 0, 0, 0 }, waves[0]);
		assertArrayEquals(new int[] { 246437, 246437, 246437, 246439, 246439, 246439, 0, 0, 0 }, waves[1]);
		assertArrayEquals(new int[] { 246437, 246437, 246437, 246437, 246437, 246437, 246437, 246437, 246437 },
			waves[2]);
		assertArrayEquals(new int[] { 246437, 246437, 246437, 246437, 246437, 246437, 0, 0, 0 }, waves[3]);
		assertArrayEquals(new int[] { 246439, 246439, 246439, 0, 246438, 0, 246437, 246437, 246437 }, waves[4]);
		assertArrayEquals(new int[] { 246439, 246439, 246439, 0, 246438, 0, 246439, 246439, 246439 }, waves[5]);
		assertArrayEquals(new int[] { 246439, 246439, 246439, 246437, 246437, 246437, 246439, 246438, 246439 },
			waves[6]);
		assertArrayEquals(new int[] { 246437, 246437, 246437, 246437, 246438, 246437, 246437, 246438, 246437 },
			waves[7]);
	}

	@Test
	void waveCadenceKeepsNinePortalSlotsAndMinuteBasedSchedule() throws ReflectiveOperationException {
		Field delays = TrialsOfEternityInstance.class.getDeclaredField("WAVE_START_DELAYS_MS");
		delays.setAccessible(true);

		assertArrayEquals(new int[] { 90_000, 180_000, 300_000, 420_000, 540_000, 660_000, 780_000, 900_000 },
			(int[]) delays.get(null));
		assertEquals(9, portalPositions().size());
	}

	@Test
	void allWavesUseTheSharedPortalSpawnPath() throws IOException {
		String source = Files.readString(SOURCE);

		assertTrue(source.contains("WAVE_PORTAL_NPCS = {"));
		assertFalse(source.contains("startTrialsOfEternityA"));
		assertTrue(source.contains("spawnPortalWave(waveIndex)"));
	}

	private static int[][] waveTables() throws ReflectiveOperationException {
		Field field = TrialsOfEternityInstance.class.getDeclaredField("WAVE_PORTAL_NPCS");
		field.setAccessible(true);
		return (int[][]) field.get(null);
	}

	private static List<?> portalPositions() throws ReflectiveOperationException {
		Field field = TrialsOfEternityInstance.class.getDeclaredField("PORTAL_POSITIONS");
		field.setAccessible(true);
		return (List<?>) field.get(null);
	}
}
