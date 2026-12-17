package com.aionemu.gameserver.ai.worlds.cygnea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;

/**
 * 核对 Cygnea 守卫岗发电机 AI 的注册名、站点表和延迟恢复配置。
 * Verifies the Cygnea Guard Post Generator AI registration, site table and delayed restoration configuration.
 */
class GuardPostGeneratorAiTest {

	@Test
	void keepsRegistrationAndMovementPolicy() {
		assertEquals(NpcAI2.class, GuardPostGeneratorAI2.class.getSuperclass());
		assertEquals("vritra_power_device", GuardPostGeneratorAI2.class.getAnnotation(AIName.class).value());
		assertFalse(new GuardPostGeneratorAI2().isMoveSupported());
	}

	@Test
	void keepsBothGeneratorSitesAndTheirEntityIds() throws ReflectiveOperationException {
		Field field = GuardPostGeneratorAI2.class.getDeclaredField("GENERATOR_SITES");
		field.setAccessible(true);
		Map<?, ?> sites = (Map<?, ?>) field.get(null);

		assertEquals(2, sites.size());
		assertSite(sites.get(230413), 230413, 1513.6941f, 2400.3616f, 190.09221f, 951, 953);
		assertSite(sites.get(230416), 230416, 1755.8412f, 1714.2434f, 199.66138f, 1192, 1191);
	}

	private static void assertSite(Object site, int npcId, float x, float y, float z, int brokenEntityId,
		int restoredEntityId) throws ReflectiveOperationException {
		assertEquals(npcId, property(site, "npcId"));
		assertEquals(x, property(site, "x"));
		assertEquals(y, property(site, "y"));
		assertEquals(z, property(site, "z"));
		assertEquals(brokenEntityId, property(site, "brokenEntityId"));
		assertEquals(restoredEntityId, property(site, "restoredEntityId"));
	}

	private static Object property(Object target, String name) throws ReflectiveOperationException {
		Method method = target.getClass().getDeclaredMethod(name);
		method.setAccessible(true);
		return method.invoke(target);
	}
}
