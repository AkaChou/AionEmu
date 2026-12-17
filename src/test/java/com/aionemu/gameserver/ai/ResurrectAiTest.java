package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * 核对复活点 AI 的两条绑定路径共用同一请求流程并保留距离与世界 ID。
 * Verifies both Resurrect AI binding paths share one request flow while preserving distances and world IDs.
 */
class ResurrectAiTest {

	private static final Path SOURCE = Path.of("src/main/java/com/aionemu/gameserver/ai/ResurrectAI2.java");

	@Test
	void keepsTheOriginalBindRangesAndWorldIds() throws ReflectiveOperationException {
		assertEquals(20, constant("RESURRECT_POINT_RANGE"));
		assertEquals(10, constant("CURRENT_LOCATION_BIND_DISTANCE"));
		assertEquals(15, constant("NPC_LOCATION_BIND_DISTANCE"));
		assertEquals(600090000, constant("KALDOR_WORLD_ID"));
		assertEquals(600100000, constant("LEVINSHOR_WORLD_ID"));
	}

	@Test
	void bothBindingPathsUseOneRequestImplementation() throws IOException {
		String source = Files.readString(SOURCE);

		assertTrue(source.contains("requestNpcLocationBinding(player, bindPointTemplate);"));
		assertTrue(source.contains("requestCurrentLocationBinding(player, bindPointTemplate);"));
		int requestStart = source.indexOf("new AI2Request()");
		assertTrue(requestStart >= 0);
		assertEquals(-1, source.indexOf("new AI2Request()", requestStart + 1));
		assertFalse(source.contains("private void bindHere("));
		assertFalse(source.contains("private void newBind("));
	}

	private static int constant(String name) throws ReflectiveOperationException {
		Field field = ResurrectAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.getInt(null);
	}
}
