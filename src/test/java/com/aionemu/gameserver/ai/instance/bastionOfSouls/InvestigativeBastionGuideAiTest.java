package com.aionemu.gameserver.ai.instance.bastionOfSouls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对灵魂堡垒调查官的注册、NPC ID、延迟释放和共享调查流程。
 * Verifies registrations, NPC IDs, delayed release and shared investigation flow for Bastion of Souls
 * investigators.
 */
class InvestigativeBastionGuideAiTest {

	private static final Path BASE_PATH = Path.of(
		"src/main/java/com/aionemu/gameserver/ai/instance/bastionOfSouls/AbstractInvestigativeBastionGuideAI2.java");

	@Test
	void investigatorsKeepTheirRegistrationsAndNpcIds() throws ReflectiveOperationException {
		assertInvestigator(InvestigativeBastielAI2.class, "Bastiel", 806583);
		assertInvestigator(InvestigativeBatiskanAI2.class, "Vatiskhan", 806592);
		for (Class<?> type : List.of(InvestigativeBastielAI2.class, InvestigativeBatiskanAI2.class)) {
			List<String> methods = Arrays.stream(type.getDeclaredMethods())
				.filter(method -> !method.isSynthetic())
				.map(Method::getName)
				.toList();
			assertEquals(List.of("guideNpcId"), methods);
		}
	}

	@Test
	void sharedBaseKeepsItsDialogRangeAndReleaseTiming() throws ReflectiveOperationException {
		assertEquals(45, staticField("TRIGGER_RANGE"));
		assertEquals(1011, staticField("FALLBACK_DIALOG_ID"));
		assertEquals(1012, staticField("CLOSE_DIALOG_ID"));
		assertEquals(0, staticField("NO_QUEST_ID"));
		assertEquals(1, staticField("EMOTE_STATE"));
		assertEquals(731795, staticField("PRISON_DOOR_NPC_ID"));
		assertEquals(302340000, staticField("BASTION_OF_SOULS_MAP_ID"));
		assertEquals(80_000, staticField("DOOR_RELEASE_DELAY_MILLIS"));
		assertEquals("3023400001", staticField("WALKER_ID"));
	}

	@Test
	void movementFlowKeepsItsWalkBroadcastAndReleaseOrder() throws IOException {
		String source = Files.readString(BASE_PATH);
		String movement = movementBody(source);
		assertTrue(movement.indexOf("canThink = false") < movement.indexOf("WalkManager.startWalking(this)"));
		assertTrue(movement.indexOf("WalkManager.startWalking(this)")
			< movement.indexOf("PacketSendUtility.broadcastPacket("));
		assertTrue(movement.indexOf("PacketSendUtility.broadcastPacket(")
			< movement.indexOf("DOOR_RELEASE_DELAY_MILLIS"));
		assertTrue(movement.indexOf("worldPosition.isInstanceMap()")
			< movement.indexOf("worldPosition.getMapId() == BASTION_OF_SOULS_MAP_ID"));
		assertTrue(movement.indexOf("worldPosition.getMapId() == BASTION_OF_SOULS_MAP_ID")
			< movement.indexOf("killNpcs("));
		assertFalse(movement.contains("instanceId"));
	}

	private static void assertInvestigator(Class<?> type, String registrationName, int npcId)
		throws ReflectiveOperationException {
		assertSame(AbstractInvestigativeBastionGuideAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		AbstractInvestigativeBastionGuideAI2 guide =
			(AbstractInvestigativeBastionGuideAI2) type.getDeclaredConstructor().newInstance();
		assertEquals(npcId, guide.guideNpcId());
	}

	private static Object staticField(String name) throws ReflectiveOperationException {
		Field field = AbstractInvestigativeBastionGuideAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private static String movementBody(String source) {
		String signature = "protected void handleCreatureMoved(Creature creature)";
		int start = source.indexOf(signature);
		assertTrue(start >= 0, signature + " must exist");
		int brace = source.indexOf('{', start);
		int depth = 0;
		for (int i = brace; i < source.length(); i++) {
			char ch = source.charAt(i);
			if (ch == '{') {
				depth++;
			} else if (ch == '}') {
				depth--;
				if (depth == 0) {
					return source.substring(brace + 1, i);
				}
			}
		}
		throw new AssertionError(signature + " was not closed");
	}
}
