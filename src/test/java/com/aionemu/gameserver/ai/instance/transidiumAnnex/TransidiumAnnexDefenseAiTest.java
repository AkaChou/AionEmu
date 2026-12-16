package com.aionemu.gameserver.ai.instance.transidiumAnnex;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 核对 Transidium Annex 两类防御物的注册别名、受击消息和固定位置属性。
 * Verifies registration aliases, attack messages and fixed-position behavior for both Transidium Annex defenses.
 */
class TransidiumAnnexDefenseAiTest {

	@Test
	void defensesShareRegistrationsAndKeepAllAttackMessages() throws ReflectiveOperationException {
		String registrations = TransidiumAnnexDefenseAI2.class.getAnnotation(AIName.class).value();
		assertEquals(List.of("advance_corridor_shield", "hangar_controller"),
			Arrays.stream(registrations.split(",")).map(String::trim).toList());
		assertEquals(8, attackMessages().size());
		assertMessage(297306, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_PORTAL_DEST_69_ATTACKED);
		assertMessage(297307, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_PORTAL_DEST_70_ATTACKED);
		assertMessage(297308, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_PORTAL_DEST_71_ATTACKED);
		assertMessage(297309, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_PORTAL_DEST_72_ATTACKED);
		assertMessage(297310, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_TANK_A_ATTACKED);
		assertMessage(297311, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_TANK_B_ATTACKED);
		assertMessage(297312, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_TANK_C_ATTACKED);
		assertMessage(297313, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_TANK_D_ATTACKED);
	}

	@Test
	void sharedDefenseDoesNotMove() {
		assertFalse(new TransidiumAnnexDefenseAI2().isMoveSupported());
	}

	private static void assertMessage(int npcId, SM_SYSTEM_MESSAGE expected) throws ReflectiveOperationException {
		assertSame(expected, attackMessages().get(npcId));
	}

	@SuppressWarnings("unchecked")
	private static Map<Integer, SM_SYSTEM_MESSAGE> attackMessages() throws ReflectiveOperationException {
		Field field = TransidiumAnnexDefenseAI2.class.getDeclaredField("ATTACK_MESSAGES");
		field.setAccessible(true);
		return (Map<Integer, SM_SYSTEM_MESSAGE>) field.get(null);
	}
}
