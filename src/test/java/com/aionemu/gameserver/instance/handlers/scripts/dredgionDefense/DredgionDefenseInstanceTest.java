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
