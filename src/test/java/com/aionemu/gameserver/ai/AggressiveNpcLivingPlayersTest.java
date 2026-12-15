package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 核对主动攻击型 NPC 共用存活玩家查询，不再各自维护副本。
 * Verifies that aggressive NPCs share the living-player lookup without local copies.
 */
class AggressiveNpcLivingPlayersTest {

	private static final Path AI_ROOT = Path.of("src/main/java/com/aionemu/gameserver/ai");
	private static final Path AGGRESSIVE_AI = Path.of(
		"src/main/java/com/aionemu/gameserver/ai/AggressiveNpcAI2.java");

	@Test
	void aggressiveSubclassesInheritLivingPlayerLookup() throws IOException {
		String base = Files.readString(AGGRESSIVE_AI);
		assertTrue(base.contains("protected final List<Player> getLifedPlayers()"));
		assertTrue(base.contains("if (!PlayerActions.isAlreadyDead(player))"));

		List<Path> aiSources;
		try (var paths = Files.walk(AI_ROOT)) {
			aiSources = paths.filter(path -> path.toString().endsWith(".java")).toList();
		}
		for (Path source : aiSources) {
			if (source.equals(AGGRESSIVE_AI)) {
				continue;
			}
			assertFalse(Files.readString(source).contains("List<Player> getLifedPlayers()"), source.toString());
		}
	}
}
