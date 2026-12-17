package com.aionemu.gameserver.ai2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.templates.spawns.SpawnTemplate;

/**
 * 核对 NPC AI 共用随机方向刷新助手的签名及全部调用方。
 * Verifies the shared random-direction spawn helper on NPC AI and all of its callers.
 */
class NpcAiRandomSpawnTest {

	private static final Path AI_ROOT = Path.of("src/main/java/com/aionemu/gameserver/ai");
	private static final List<String> RANDOM_SPAWN_CALLERS = List.of(
		"SummonerAI2.java",
		"housing/AgrintAI2.java",
		"instance/beshmundirTemple/ManadarAI2.java",
		"instance/beshmundirTemple/IsbariyaTheResoluteAI2.java",
		"instance/beshmundirTemple/ThePlaguebearerAI2.java",
		"instance/contaminedUnderpath/MAAD_SAI2.java",
		"instance/darkPoeta/CalindiFlamelordAI2.java",
		"instance/dragonLordRefuge/AbstractCalindiAI2.java",
		"instance/elementisForest/RestoredHetgolemAI2.java",
		"instance/elementisForest/TualiAI2.java",
		"instance/darkPoeta/TelepathyControllerAI2.java",
		"instance/rentusBase/AbstractKuharaTheVolatileAI2.java",
		"instance/theobomosLab/Watcher_Silikor_Of_MemoryAI2.java",
		"worlds/heiron/BollvigAI2.java",
		"worlds/kaldor/Berserk_AnohaAI2.java",
		"worlds/RiftEscapeScoutAI2.java");

	@Test
	void npcBaseExposesTheFinalProtectedSpawnHelper() throws ReflectiveOperationException {
		Method method = NpcAI2.class.getDeclaredMethod(
			"spawnAtRandomDirection", int.class, float.class);
		assertEquals(Npc.class, method.getReturnType());
		assertTrue(Modifier.isProtected(method.getModifiers()));
		assertTrue(Modifier.isFinal(method.getModifiers()));
		assertEquals(Npc.class, NpcAI2.class.getDeclaredMethod(
			"spawnAtRandomDirection", int.class, float.class, byte.class).getReturnType());
		assertEquals(Npc.class, NpcAI2.class.getDeclaredMethod(
			"spawnAtRandomDirection", int.class, float.class, float.class, float.class, float.class, byte.class)
			.getReturnType());
		assertEquals(SpawnTemplate.class, NpcAI2.class.getDeclaredMethod(
			"createRandomDirectionSpawnTemplate", int.class, float.class).getReturnType());
		assertEquals(NpcAI2.RandomOffset.class, NpcAI2.class.getDeclaredMethod(
			"randomDirectionOffset", float.class).getReturnType());
	}

	@Test
	void migratedCallersUseTheSharedHelperWithoutLocalCopies() throws IOException {
		for (String relativePath : RANDOM_SPAWN_CALLERS) {
			String source = Files.readString(AI_ROOT.resolve(relativePath));
			assertTrue(source.contains("spawnAtRandomDirection(")
				|| source.contains("createRandomDirectionSpawnTemplate(")
				|| source.contains("randomDirectionOffset("), relativePath);
			assertFalse(source.contains("Rnd.get(0, 199)"), relativePath);
		}
	}
}
