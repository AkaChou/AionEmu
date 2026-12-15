package com.aionemu.gameserver.ai2;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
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

/**
 * 核对 NPC AI 静默击杀助手及其全部迁移调用方。
 * Verifies the silent-kill helper on NPC AI and all migrated callers.
 */
class NpcAiKillHelperTest {

	private static final Path AI_ROOT = Path.of("src/main/java/com/aionemu/gameserver/ai");
	private static final List<String> CALLERS = List.of(
		"instance/bastionOfSouls/Investigative_BastielAI2.java",
		"instance/bastionOfSouls/Investigative_BatiskanAI2.java",
		"instance/bastionOfSouls/Lever_Of_The_Sorting_RoomAI2.java",
		"instance/secretMunitionsFactory/Azurespark_ApparatusAI2.java",
		"instance/secretMunitionsFactory/Goldenspark_ApparatusAI2.java",
		"instance/secretMunitionsFactory/Mechaturerk_CannonAI2.java",
		"instance/seizedDanuarSanctuary/SiegeDrillAI2.java",
		"instance/seizedDanuarSanctuary/SteelRoseCannonAI2.java",
		"instance/steelRake/Main_Deck_Mobile_CannonAI2.java",
		"instance/trialsOfEternity/Blue_Energy_AltarAI2.java",
		"instance/trialsOfEternity/Dark_Energy_AltarAI2.java",
		"instance/trialsOfEternity/Red_Energy_AltarAI2.java",
		"instance/trialsOfEternity/Yellow_Energy_AltarAI2.java");

	@Test
	void npcBaseExposesBothProtectedKillOverloads() throws ReflectiveOperationException {
		Method byNpcId = NpcAI2.class.getDeclaredMethod("killNpcs", int.class);
		Method byList = NpcAI2.class.getDeclaredMethod("killNpcs", List.class);
		for (Method method : List.of(byNpcId, byList)) {
			assertEquals(void.class, method.getReturnType());
			assertTrue(Modifier.isProtected(method.getModifiers()));
			assertFalse(Modifier.isStatic(method.getModifiers()));
		}
		NpcAI2 ai = new NpcAI2();
		assertDoesNotThrow(() -> ai.killNpcs(null));
		assertDoesNotThrow(() -> ai.killNpcs(List.of()));
	}

	@Test
	void migratedCallersUseTheSharedHelperWithoutLocalCopies() throws IOException {
		for (String relativePath : CALLERS) {
			String source = Files.readString(AI_ROOT.resolve(relativePath));
			assertTrue(source.contains("killNpcs("), relativePath);
			assertFalse(source.contains("private void killNpc("), relativePath);
			assertFalse(source.contains("private void despawnNpcSilently("), relativePath);
			assertFalse(source.contains("AI2Actions.killSilently(this, npc)"), relativePath);
		}
	}
}
