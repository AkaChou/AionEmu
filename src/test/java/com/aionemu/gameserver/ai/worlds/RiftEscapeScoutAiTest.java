package com.aionemu.gameserver.ai.worlds;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;

/**
 * 核对伊鲁玛与诺斯沃德裂隙逃亡侦察兵的注册别名、裂隙目标和计时常量。
 * Verifies registration aliases, rift targets and timing constants for the Iluma and Norsvold rift-escape scouts.
 */
class RiftEscapeScoutAiTest {

	@Test
	void bothScoutsKeepTheirRegistrationAndRiftTable() throws ReflectiveOperationException {
		assertEquals("tunes_of_splendor_scout, archon_shadow_scout",
			RiftEscapeScoutAI2.class.getAnnotation(AIName.class).value());
		assertEquals(NpcAI2.class, RiftEscapeScoutAI2.class.getSuperclass());
		assertEquals(Map.of(806236, 701132, 806237, 701131), constant("RIFT_NPC_IDS"));
	}

	@Test
	void sharedConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(10_000, constant("OWNER_LIFETIME_MILLIS"));
		assertEquals(2_500, constant("RIFT_SPAWN_DELAY_MILLIS"));
		assertEquals(12_500, constant("RIFT_DESPAWN_DELAY_MILLIS"));
		assertEquals(5_000, constant("FIRST_SHOUT_DELAY_MILLIS"));
		assertEquals(8_000, constant("SECOND_SHOUT_DELAY_MILLIS"));
		assertEquals(1501533, constant("FIRST_SHOUT_MESSAGE_ID"));
		assertEquals(1501532, constant("SECOND_SHOUT_MESSAGE_ID"));
		assertEquals(1, constant("MIN_RANDOM_DIRECTION"));
		assertEquals(3, constant("MAX_RANDOM_DIRECTION"));
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = RiftEscapeScoutAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
