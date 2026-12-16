package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.instance.beshmundirTemple.IsbariyaServantsAI2;
import com.aionemu.gameserver.ai.instance.drakenspireDepths.TornadoAI2;
import com.aionemu.gameserver.ai.instance.tiamatStronghold.LaksyakaOfferingAI2;
import com.aionemu.gameserver.ai.instance.tiamatStronghold.TimeAcceleratorAI2;
import com.aionemu.gameserver.ai.instance.tiamatStronghold.TimeSlowAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对延迟删除 NPC 的注册名、计时起点、存活时间、移动与死亡清理配置。
 * Verifies registration names, timing, lifetimes, movement and death cleanup settings for delayed-despawn NPCs.
 */
class DelayedDespawnAiTest {

	@Test
	void timeAcceleratorSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(TimeAcceleratorAI2.class, "timeaccelerator", 0, 283086, 20_000, 10_000, true, false);
	}

	@Test
	void timeSlowSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(TimeSlowAI2.class, "timeslow", 0, 283088, 20_000, 10_000, true, false);
	}

	@Test
	void isbariyaServantSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(IsbariyaServantsAI2.class, "isbariyaServants", 0, 281659, 20_000, 10_000, false, false);
	}

	@Test
	void tornadoSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(TornadoAI2.class, "tornado", 1_000, 0, 20_000, 20_000, false, false);
	}

	@Test
	void laksyakaOfferingSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(LaksyakaOfferingAI2.class, "laksyakaoffering", 1_000, 0, 30_000, 30_000, true, true);
	}

	private static <T extends AbstractDelayedDespawnAI2> void assertNpc(Class<T> type, String registrationName,
		int initialDelayMillis, int extendedLifetimeNpcId, int extendedLifetimeMillis, int defaultLifetimeMillis,
		boolean immobile, boolean deleteOwnerOnDeath) throws ReflectiveOperationException {
		T ai = type.getDeclaredConstructor().newInstance();
		assertEquals(AbstractDelayedDespawnAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		assertEquals(initialDelayMillis, ai.initialDelayMillis());
		assertEquals(extendedLifetimeMillis, ai.lifetimeMillis(extendedLifetimeNpcId));
		assertEquals(defaultLifetimeMillis, ai.lifetimeMillis(-1));
		assertEquals(immobile, ai.immobile());
		assertEquals(deleteOwnerOnDeath, ai.deleteOwnerOnDeath());
	}
}
