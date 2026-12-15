package com.aionemu.gameserver.spawnengine;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 核对元素之森烟雾 NPC 统一走立即移除的刷怪入口。
 * Verifies that Elementis Forest smoke NPCs share the spawn-and-remove entry point.
 */
class SpawnEngineTransientNpcTest {

	private static final List<Path> CALLERS = List.of(
		Path.of("src/main/java/com/aionemu/gameserver/instance/handlers/scripts/ElementisForestInstance.java"),
		Path.of("src/main/java/com/aionemu/gameserver/ai/instance/elementisForest/SeedHetgolemAI2.java"),
		Path.of("src/main/java/com/aionemu/gameserver/ai/instance/elementisForest/RestoredHetgolemAI2.java"),
		Path.of("src/main/java/com/aionemu/gameserver/ai/instance/elementisForest/JurdinsIllusionAI2.java"));

	@Test
	void helperKeepsPublicStaticContract() throws NoSuchMethodException {
		Method helper = SpawnEngine.class.getDeclaredMethod("spawnTransientNpc", int.class, int.class,
			int.class, float.class, float.class, float.class, byte.class);

		assertTrue(Modifier.isPublic(helper.getModifiers()));
		assertTrue(Modifier.isStatic(helper.getModifiers()));
	}

	@Test
	void elementisEffectCallersUseTheSharedHelper() throws IOException {
		for (Path caller : CALLERS) {
			String source = Files.readString(caller);

			assertTrue(source.contains("SpawnEngine.spawnTransientNpc("), caller.toString());
			assertFalse(source.contains("spawn(282465"), caller.toString());
		}
	}
}
