package com.aionemu.gameserver.ai.instance.engulfedOphidanBridge;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import com.aionemu.gameserver.ai2.NpcAI2;

/**
 * 核对吞噬的奥菲丹桥后援别名、卷轴检查、传送表和消耗顺序。
 * Verifies Engulfed Ophidan Bridge rearguard aliases, scroll checks, teleport table and consume order.
 */
class EngulfedOphidanRearguardAiTest {

	private static final Path SOURCE_PATH = Path.of(
		"src/main/java/com/aionemu/gameserver/ai/instance/engulfedOphidanBridge/EngulfedOphidanRearguardAI2.java");

	@Test
	void oneImplementationKeepsAllFourRegistrations() {
		assertEquals(NpcAI2.class, EngulfedOphidanRearguardAI2.class.getSuperclass());
		List<String> registrations = Arrays.stream(EngulfedOphidanRearguardAI2.class
			.getAnnotation(AIName.class).value().split(","))
			.map(String::trim)
			.toList();
		assertEquals(List.of(
			"archon_of_dusk_rearguard",
			"daeva_of_zephyr_rearguard",
			"rearguard_freidr",
			"rearguard_telekesis"), registrations);
	}

	@Test
	void scrollAndTeleportConstantsStayExact() throws ReflectiveOperationException {
		assertEquals(164000279, staticField("ADVANCE_ROUTE_SCROLL_ITEM_ID"));
		assertEquals(1, staticField("SCROLL_ITEM_COUNT"));
		assertEquals(1011, staticField("SCROLL_AVAILABLE_DIALOG_ID"));
		assertEquals(27, staticField("SCROLL_MISSING_DIALOG_ID"));
		assertEquals(1402004, staticField("SCROLL_MISSING_MESSAGE_ID"));
		assertEquals(1352, staticField("LEAVE_DIALOG_ID"));
		assertEquals(301210000, staticField("ROUTE_WORLD_ID"));
		@SuppressWarnings("unchecked")
		List<Object> routes = (List<Object>) staticField("ROUTE_TELEPORTS");
		assertEquals(4, routes.size());
		int[] dialogIds = {10000, 10001, 10002, 10003};
		float[][] coordinates = {
			{692.0453f, 485.75558f, 599.91113f},
			{535.967f, 458.2419f, 619.88727f},
			{597.6529f, 571.45654f, 590.91034f},
			{475.34265f, 522.1061f, 597.375f}};
		byte[] headings = {71, 85, 100, 15};
		for (int index = 0; index < routes.size(); index++) {
			Object route = routes.get(index);
			assertEquals(dialogIds[index], recordValue(route, "dialogId"));
			assertEquals(coordinates[index][0], recordValue(route, "x"));
			assertEquals(coordinates[index][1], recordValue(route, "y"));
			assertEquals(coordinates[index][2], recordValue(route, "z"));
			assertEquals(headings[index], recordValue(route, "heading"));
		}
	}

	@Test
	void sharedFlowKeepsThePromptAndConsumeOrder() throws IOException {
		String source = Files.readString(SOURCE_PATH);
		String dialogStart = methodBody(source, "protected void handleDialogStart(Player player)");
		assertTrue(dialogStart.indexOf("new SM_SYSTEM_MESSAGE(SCROLL_MISSING_MESSAGE_ID)")
			< dialogStart.indexOf("new SM_DIALOG_WINDOW(getObjectId(), SCROLL_MISSING_DIALOG_ID)"));
		String dialogSelect = methodBody(source,
			"public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex)");
		assertTrue(dialogSelect.indexOf("decreaseByItemId(") < dialogSelect.indexOf("TeleportService2.teleportTo("));
	}

	private static Object staticField(String name) throws ReflectiveOperationException {
		Field field = EngulfedOphidanRearguardAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private static Object recordValue(Object record, String accessor) throws ReflectiveOperationException {
		Method method = record.getClass().getDeclaredMethod(accessor);
		method.setAccessible(true);
		return method.invoke(record);
	}

	private static String methodBody(String source, String signature) {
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
