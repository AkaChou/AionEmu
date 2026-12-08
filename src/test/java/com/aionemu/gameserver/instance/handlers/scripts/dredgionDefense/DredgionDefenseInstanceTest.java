package com.aionemu.gameserver.instance.handlers.scripts.dredgionDefense;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 核对圣所与伏魔殿防御战的注册和共享基类边界。
 * Verifies registration and shared-base boundaries for the Sanctum and Pandaemonium defenses.
 */
class DredgionDefenseInstanceTest {
	@Test
	void concreteHandlersKeepTheirInstanceIds() {
		assertEquals(302200000, SanctumInstance.class.getAnnotation(InstanceID.class).value());
		assertEquals(302300000, PandaemoniumInstance.class.getAnnotation(InstanceID.class).value());
	}

	@Test
	void sharedBaseIsAbstractAndNotRegistered() {
		assertTrue(Modifier.isAbstract(AbstractDredgionDefenseInstance.class.getModifiers()));
		assertNull(AbstractDredgionDefenseInstance.class.getAnnotation(InstanceID.class));
	}

	@Test
	void eachMapKeepsItsDestructionCutscene() {
		assertEquals(949, new SanctumInstance().destructionMovieId());
		assertEquals(950, new PandaemoniumInstance().destructionMovieId());
	}

	@Test
	void sharedDeathBranchesLiveOnlyInTheBase() throws IOException {
		String base = source("AbstractDredgionDefenseInstance.java");

		for (String sharedCase : new String[] {
			"220768", "220966", "220967", "220705", "220766", "220767",
			"220869", "220870", "220871", "220872", "220873", "220874"}) {
			assertFalse(source("PandaemoniumInstance.java").contains("case " + sharedCase + ":"), sharedCase);
			assertFalse(source("SanctumInstance.java").contains("case " + sharedCase + ":"), sharedCase);
		}
		assertTrue(base.contains("npcId =="));
		assertTrue(base.contains("FIRST_BARRIER_CORE_NPC_ID"));
		assertTrue(base.contains("SECOND_BARRIER_CORE_START_NPC_ID"));
	}

	@Test
	void eachMapKeepsItsEmergencyExitNpc() {
		assertEquals(834857, new SanctumInstance().emergencyExitNpcId());
		assertEquals(834858, new PandaemoniumInstance().emergencyExitNpcId());
	}

	@Test
	void eachMapKeepsFiveOverseerWavesAndTheirUniqueNpc() throws IOException {
		assertOverseerWaves("PandaemoniumInstance.java");
		assertOverseerWaves("SanctumInstance.java");
	}

	@Test
	void eachMapKeepsThreeCommanderEscortGroups() throws IOException {
		assertCommanderEscorts("PandaemoniumInstance.java");
		assertCommanderEscorts("SanctumInstance.java");
	}

	@Test
	void eachMapKeepsFourTurretGeneratorsAndTwoChariots() throws IOException {
		assertGeneratorAndChariotTables("PandaemoniumInstance.java", "TURRET_GENERATOR_NPC_ID = 220783;",
			220826, 220827);
		assertGeneratorAndChariotTables("SanctumInstance.java", "TURRET_GENERATOR_NPC_ID = 220782;",
			220822, 220823);
	}

	private static void assertOverseerWaves(String fileName) throws IOException {
		int[] overseerIds = {220729, 221015, 221016, 221017, 221018};
		String source = source(fileName);
		for (int overseerId : overseerIds) {
			assertTrue(source.contains("new OverseerWave(" + overseerId + ","), fileName + " " + overseerId);
		}
		assertEquals(5, countOccurrences(source, "new OverseerWave("));
	}

	private static void assertCommanderEscorts(String fileName) throws IOException {
		int[] commanderIds = {220716, 220717, 220718};
		String source = source(fileName);
		for (int commanderId : commanderIds) {
			assertTrue(source.contains("new CommanderEscort(" + commanderId + ","), fileName + " " + commanderId);
		}
		assertEquals(3, countOccurrences(source, "new CommanderEscort("));
	}

	private static void assertGeneratorAndChariotTables(String fileName, String mainGeneratorDeclaration,
			int firstChariotId, int secondChariotId) throws IOException {
		String source = source(fileName);
		assertTrue(source.contains(mainGeneratorDeclaration), fileName + " main generator");
		assertTrue(source.contains("FIRST_TURRET_GENERATOR_NPC_ID = 221019;"), fileName + " generator 2");
		assertTrue(source.contains("SECOND_TURRET_GENERATOR_NPC_ID = 221020;"), fileName + " generator 3");
		assertTrue(source.contains("THIRD_TURRET_GENERATOR_NPC_ID = 221021;"), fileName + " generator 4");
		assertEquals(4, countOccurrences(source, "new TurretGeneratorActivation("));
		assertEquals(2, countOccurrences(source, "new ChariotActivation("));
		assertTrue(source.contains("FIRST_CHARIOT_NPC_ID = " + firstChariotId + ";"),
			fileName + " " + firstChariotId);
		assertTrue(source.contains("SECOND_CHARIOT_NPC_ID = " + secondChariotId + ";"),
			fileName + " " + secondChariotId);
	}

	private static int countOccurrences(String source, String needle) {
		int count = 0;
		int index = source.indexOf(needle);
		while (index >= 0) {
			count++;
			index = source.indexOf(needle, index + needle.length());
		}
		return count;
	}

	@Test
	void templeRespawnsKeepEverySpawnAndItsBoss() throws IOException {
		assertEightTempleRespawns("PandaemoniumInstance.java", "CAPITOL_RESPAWNS",
			"GOLD_TEMPLE_RESPAWNS", "GREAT_TEMPLE_RESPAWNS");
		assertEightTempleRespawns("SanctumInstance.java", "LYCEUM_RESPAWNS",
			"PROSPERITY_HALL_RESPAWNS", "PROTECTORS_HALL_RESPAWNS");
	}

	private static void assertEightTempleRespawns(String fileName, String... tableNames) throws IOException {
		String source = source(fileName);
		assertEquals(8, countRespawnPoints(section(source, tableNames[0])));
		assertEquals(8, countRespawnPoints(section(source, tableNames[1])));
		assertEquals(8, countRespawnPoints(section(source, tableNames[2])));
	}

	private static String section(String source, String tableName) {
		int start = source.indexOf(tableName + " = List.of(");
		assertTrue(start >= 0, tableName + " must exist");
		int end = source.indexOf(");", start);
		assertTrue(end > start, tableName + " must be closed");
		return source.substring(start, end);
	}

	private static int countRespawnPoints(String section) {
		int matches = 0;
		String prefix = "new RespawnPoint(";
		int index = section.indexOf(prefix);
		while (index >= 0) {
			matches++;
			index = section.indexOf(prefix, index + prefix.length());
		}
		return matches;
	}

	private static String source(String fileName) throws IOException {
		return Files.readString(Path.of(
			"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/dredgionDefense/" + fileName));
	}
}
