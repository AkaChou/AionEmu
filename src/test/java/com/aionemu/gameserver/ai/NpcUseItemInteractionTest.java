package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 核对交互物进度条流程由 NPC 基类统一提供，各 NPC 不再复制实现。
 * Verifies that the NPC base class owns the use-item progress flow without copied implementations.
 */
class NpcUseItemInteractionTest {

	private static final Path AI_ROOT = Path.of("src/main/java/com/aionemu/gameserver/ai");
	private static final Path NPC_AI = Path.of(
		"src/main/java/com/aionemu/gameserver/ai2/NpcAI2.java");

	@Test
	void npcSubclassesInheritUseItemProgressFlow() throws IOException {
		String base = Files.readString(NPC_AI);
		assertTrue(base.contains("protected void handleUseItemStart(final Player player)"));
		assertTrue(base.contains("protected void handleUseItemFinish(Player player)"));
		assertTrue(base.contains("protected int getTalkDelay()"));

		List<Path> aiSources;
		try (var paths = Files.walk(AI_ROOT)) {
			aiSources = paths.filter(path -> path.toString().endsWith(".java")).toList();
		}
		for (Path source : aiSources) {
			String text = Files.readString(source);
			assertFalse(text.contains("protected void handleUseItemStart(final Player player) {"), source.toString());
			assertFalse(text.contains("protected int getTalkDelay()"), source.toString());
		}
	}
}
