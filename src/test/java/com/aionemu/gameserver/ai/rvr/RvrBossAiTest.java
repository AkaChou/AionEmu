package com.aionemu.gameserver.ai.rvr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.Field;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 核对 RvR 十二位将军与军官的注册别名、死亡公告和共享常量。
 * Verifies registration aliases, death notices and shared constants for the twelve RvR generals and officers.
 */
class RvrBossAiTest {

	@Test
	void allRvrBossesKeepTheirRegistrationAndDeathNotices() throws ReflectiveOperationException {
		assertEquals("rvr_general, rvr_officer", RvrBossAI2.class.getAnnotation(AIName.class).value());
		assertEquals(AggressiveNpcAI2.class, RvrBossAI2.class.getSuperclass());

		Map<?, ?> notices = (Map<?, ?>) constant("DEATH_NOTICES");
		assertEquals(12, notices.size());
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_RVR_LF3_BOSS_HEAL_NOTICE_01, notices.get(857733));
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_RVR_LF3_BOSS_HEAL_NOTICE_02, notices.get(857734));
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_RVR_LF3_BOSS_HEAL_NOTICE_03, notices.get(857735));
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_RVR_DF3_BOSS_HEAL_NOTICE_01, notices.get(857740));
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_RVR_DF3_BOSS_HEAL_NOTICE_02, notices.get(857741));
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_RVR_DF3_BOSS_HEAL_NOTICE_03, notices.get(857742));
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_RVR_LF3_BOSS_KILL_NOTICE_01, notices.get(857737));
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_RVR_LF3_BOSS_KILL_NOTICE_02, notices.get(857738));
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_RVR_LF3_BOSS_KILL_NOTICE_03, notices.get(857739));
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_RVR_DF3_BOSS_KILL_NOTICE_01, notices.get(857744));
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_RVR_DF3_BOSS_KILL_NOTICE_02, notices.get(857745));
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_RVR_DF3_BOSS_KILL_NOTICE_03, notices.get(857746));
	}

	@Test
	void sharedConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(15, constant("GUIDE_RANGE"));
		assertEquals(3_540_000, constant("LIFETIME_MILLIS"));
		assertEquals("Rvr_Guide", constant("GUIDE_HTML"));
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = RvrBossAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
