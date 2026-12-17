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

/**
 * 核对 NPC AI 共用的世界实例喊话助手及迁移后的全部调用方。
 * Verifies the shared world-instance shout helper on NPC AI and all migrated callers.
 */
class NpcAiShoutHelperTest {

	private static final Path AI_ROOT = Path.of("src/main/java/com/aionemu/gameserver/ai");
	private static final List<String> SHOUT_CALLERS = List.of(
		"DeliveryManAI2.java",
		"instance/archivesOfEternity/Leibo_StewardAI2.java",
		"instance/crucibleChallenge/RecordkeeperAI2.java",
		"instance/draupnirCave/Akhal_PhantasmAI2.java",
		"instance/empyreanCrucible/EmpyreanAdministratorArminosAI2.java",
		"instance/empyreanCrucible/Empyrean_Record_Keeper2AI2.java",
		"instance/empyreanCrucible/Empyrean_Record_KeeperAI2.java",
		"instance/empyreanCrucible/RecordKeeperRewardAI2.java",
		"instance/esoterrace/Captain_MuruganAI2.java",
		"instance/esoterrace/Esoterrace_AlarmAI2.java",
		"instance/esoterrace/Warden_SuramaAI2.java",
		"rvr/Archon_ScoutAI2.java",
		"rvr/Guardian_ScoutAI2.java",
		"worlds/iluma/Carniverous_VinesAI2.java");

	@Test
	void npcBaseExposesTheFinalProtectedShoutHelper() throws ReflectiveOperationException {
		Method method = NpcAI2.class.getDeclaredMethod("sendMsg", int.class, int.class, boolean.class, int.class);
		assertEquals(void.class, method.getReturnType());
		assertTrue(Modifier.isProtected(method.getModifiers()));
		assertTrue(Modifier.isFinal(method.getModifiers()));
	}

	@Test
	void migratedCallersUseTheInheritedHelperWithoutLocalCopies() throws IOException {
		for (String relativePath : SHOUT_CALLERS) {
			String source = Files.readString(AI_ROOT.resolve(relativePath));
			assertTrue(source.contains("sendMsg("), relativePath);
			assertFalse(source.contains("private void sendMsg(int msg, int Obj, boolean isShout, int time)"),
				relativePath);
		}
	}
}
