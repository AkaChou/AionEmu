package com.aionemu.gameserver.ai.instance.ironWallWarfront;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 核对铁壁战场两位族长的注册别名及 20 个军官受击消息映射。
 * Verifies both registration aliases and all 20 officer attack-message mappings for Iron Wall Warfront chiefs.
 */
class IronWallWarfrontChiefAiTest {

	@Test
	void chiefsShareRegistrationsAndKeepEveryOfficerMessage() throws ReflectiveOperationException {
		String registrations = IronWallWarfrontChiefAI2.class.getAnnotation(AIName.class).value();
		assertEquals(List.of("IDF5TDWar_chief_d", "IDF5TDWar_chief_l"),
			Arrays.stream(registrations.split(",")).map(String::trim).toList());

		List<MessageMapping> expected = List.of(
			new MessageMapping(233498, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_01),
			new MessageMapping(233499, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_02),
			new MessageMapping(233500, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_03),
			new MessageMapping(233501, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_04),
			new MessageMapping(233502, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_05),
			new MessageMapping(233503, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_06),
			new MessageMapping(233504, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_07),
			new MessageMapping(233505, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_08),
			new MessageMapping(233506, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_09),
			new MessageMapping(233507, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_10),
			new MessageMapping(233518, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_01),
			new MessageMapping(233519, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_02),
			new MessageMapping(233520, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_03),
			new MessageMapping(233521, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_04),
			new MessageMapping(233522, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_05),
			new MessageMapping(233523, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_06),
			new MessageMapping(233524, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_07),
			new MessageMapping(233525, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_08),
			new MessageMapping(233526, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_09),
			new MessageMapping(233527, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_10));

		Map<?, ?> messages = attackMessages();
		assertEquals(expected.size(), messages.size());
		for (MessageMapping mapping : expected) {
			assertSame(mapping.message(), messages.get(mapping.npcId()));
		}
	}

	private static Map<?, ?> attackMessages() throws ReflectiveOperationException {
		Field field = IronWallWarfrontChiefAI2.class.getDeclaredField("OFFICER_ATTACK_MESSAGES");
		field.setAccessible(true);
		return (Map<?, ?>) field.get(null);
	}

	private record MessageMapping(int npcId, SM_SYSTEM_MESSAGE message) {
	}
}
