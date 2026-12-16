package com.aionemu.gameserver.ai.portals;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.TeleportAnimation;

/**
 * 核对学院与修道院传送门的双阵营别名、主城与房产传送目标。
 * Verifies both faction aliases and the capital and housing teleport targets of the academy and priory portals.
 */
class AcademyToCapitalPortalAiTest {

	@Test
	void bothPortalsKeepTheirRegistrationAndDestinations() throws ReflectiveOperationException {
		assertEquals("kats, mptp", AcademyToCapitalPortalAI2.class.getAnnotation(AIName.class).value());
		assertEquals(NpcAI2.class, AcademyToCapitalPortalAI2.class.getSuperclass());

		Map<?, ?> destinations = (Map<?, ?>) constant("DESTINATIONS");
		assertEquals(2, destinations.size());
		Object kaisinel = destinations.get(730424);
		Object marchutan = destinations.get(730427);
		assertNotNull(kaisinel);
		assertNotNull(marchutan);
		assertDestination(kaisinel, 110010000, 1366.7853f, 1539.8356f, 569.0382f, (byte) 91, 10521,
			210100000, 1451.8922f, 1297.8304f, 335.6076f, (byte) 65);
		assertDestination(marchutan, 120010000, 1605.1316f, 1389.4412f, 193.12852f, (byte) 4, 20521,
			220110000, 1760.1392f, 2007.7195f, 196.34007f, (byte) 110);
	}

	@Test
	void sharedConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(10, constant("REQUIRED_LEVEL"));
		assertEquals(1011, constant("OPEN_DIALOG_ID"));
		assertEquals(10000, constant("CAPITAL_DIALOG_ID"));
		assertEquals(10001, constant("HOUSING_DIALOG_ID"));
		assertEquals(TeleportAnimation.BEAM_ANIMATION, constant("TELEPORT_ANIMATION"));
	}

	private static void assertDestination(Object destination, int capitalWorldId, float capitalX, float capitalY,
		float capitalZ, byte capitalHeading, int housingQuestId, int housingWorldId, float housingX, float housingY,
		float housingZ, byte housingHeading) throws ReflectiveOperationException {
		assertTarget(property(destination, "capitalTarget"), capitalWorldId, capitalX, capitalY, capitalZ,
			capitalHeading);
		assertEquals(housingQuestId, property(destination, "housingQuestId"));
		assertTarget(property(destination, "housingTarget"), housingWorldId, housingX, housingY, housingZ,
			housingHeading);
	}

	private static void assertTarget(Object target, int worldId, float x, float y, float z, byte heading)
		throws ReflectiveOperationException {
		assertEquals(worldId, property(target, "worldId"));
		assertEquals(x, property(target, "x"));
		assertEquals(y, property(target, "y"));
		assertEquals(z, property(target, "z"));
		assertEquals(heading, property(target, "heading"));
	}

	private static Object property(Object value, String name) throws ReflectiveOperationException {
		Method accessor = value.getClass().getDeclaredMethod(name);
		accessor.setAccessible(true);
		return accessor.invoke(value);
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = AcademyToCapitalPortalAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
