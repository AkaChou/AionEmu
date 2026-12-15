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

/**
 * 核对 NPC AI 共用随机方向刷新助手的签名及全部调用方。
 * Verifies the shared random-direction spawn helper on NPC AI and all of its callers.
 */
class NpcAiRandomSpawnTest {

	private static final Path AI_ROOT = Path.of("src/main/java/com/aionemu/gameserver/ai");
	private static final List<String> RANDOM_SPAWN_CALLERS = List.of(
		"housing/AgrintAI2.java",
		"instance/beshmundirTemple/ManadarAI2.java",
		"instance/beshmundirTemple/ThePlaguebearerAI2.java",
		"instance/contaminedUnderpath/MAAD_SAI2.java",
		"instance/darkPoeta/TelepathyControllerAI2.java",
		"worlds/iluma/Tunes_Of_Splendor_ScoutAI2.java",
		"worlds/norsvold/Archon_Shadow_ScoutAI2.java",
		"worlds/panesterra/EnragedGuardianGeneralAI2.java",
		"worlds/panesterra/GuardianGeneralAI2.java",
		"worlds/reshanta/worldBoss/krotan/Krotan_Auxillary_GeneralAI2.java",
		"worlds/reshanta/worldBoss/kysis/Kysis_OverlordAI2.java",
		"worlds/reshanta/worldBoss/miren/Miren_Master_GeneralAI2.java");

	@Test
	void npcBaseExposesTheFinalProtectedSpawnHelper() throws ReflectiveOperationException {
		Method method = NpcAI2.class.getDeclaredMethod(
			"spawnAtRandomDirection", int.class, float.class);
		assertEquals(Npc.class, method.getReturnType());
		assertTrue(Modifier.isProtected(method.getModifiers()));
		assertTrue(Modifier.isFinal(method.getModifiers()));
	}

	@Test
	void migratedCallersUseTheSharedHelperWithoutLocalCopies() throws IOException {
		for (String relativePath : RANDOM_SPAWN_CALLERS) {
			String source = Files.readString(AI_ROOT.resolve(relativePath));
			assertTrue(source.contains("spawnAtRandomDirection("), relativePath);
			assertFalse(source.contains("rndSpawnInRange("), relativePath);
		}
	}
}
