package com.aionemu.gameserver.ai.instance.cradleOfEternity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 核对永恒神域两阵营精英战斗法师的注册别名、防线消息映射和交互顺序。
 * Verifies registration aliases, defense-message mappings and interaction order for both Cradle elite mages.
 */
class EliteCombatMageAiTest {

	@Test
	void bothFactionsShareOneRegistrationAndDefenseMapping() throws ReflectiveOperationException {
		String registrations = EliteCombatMageAI2.class.getAnnotation(AIName.class).value();
		assertEquals(List.of("Asmodian_Elite_Combat_Mage", "Elyos_Elite_Combat_Mage"),
			Arrays.stream(registrations.split(",")).map(String::trim).toList());
		assertEquals(8, defenseMessages().size());
		assertMessage(220574, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_01);
		assertMessage(220575, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_01);
		assertMessage(220576, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_02);
		assertMessage(220577, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_02);
		assertMessage(220578, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_03);
		assertMessage(220579, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_03);
		assertMessage(220580, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_04);
		assertMessage(220581, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_04);
	}

	@Test
	void sharedDialogAndAnnouncementConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(10_000, constant("BATTLE_DIALOG_ID"));
		assertEquals(1011, constant("AVAILABLE_DIALOG_ID"));
		assertEquals(27, constant("UNAVAILABLE_DIALOG_ID"));
		assertEquals(0, constant("CLOSE_DIALOG_ID"));
		assertEquals(0, constant("BREACH_ANNOUNCEMENT_DELAY_MILLIS"));
		assertEquals(5_000, constant("PURSUIT_ANNOUNCEMENT_DELAY_MILLIS"));
	}

	@Test
	void dialogDeletesOwnerBeforeClosingTheWindow() throws Exception {
		String source = Files.readString(Path.of(
			"src/main/java/com/aionemu/gameserver/ai/instance/cradleOfEternity/EliteCombatMageAI2.java"));
		int announcement = source.indexOf("announceDefenseBreach(");
		int deletion = source.indexOf("AI2Actions.deleteOwner(this);");
		int close = source.indexOf("new SM_DIALOG_WINDOW(getObjectId(), CLOSE_DIALOG_ID)");

		assertTrue(announcement >= 0);
		assertTrue(announcement < deletion);
		assertTrue(deletion < close);
	}

	private static void assertMessage(int npcId, SM_SYSTEM_MESSAGE expected) throws ReflectiveOperationException {
		assertSame(expected, defenseMessages().get(npcId));
	}

	@SuppressWarnings("unchecked")
	private static Map<Integer, SM_SYSTEM_MESSAGE> defenseMessages() throws ReflectiveOperationException {
		Field field = EliteCombatMageAI2.class.getDeclaredField("DEFENSE_MESSAGES");
		field.setAccessible(true);
		return (Map<Integer, SM_SYSTEM_MESSAGE>) field.get(null);
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = EliteCombatMageAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
