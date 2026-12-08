package com.aionemu.gameserver.instance.handlers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 核对副本处理器复用 NpcAI2 风格的多 NPC 删除助手。
 * Verifies instance handlers reuse the multi-NPC deletion helpers instead of private copies.
 */
class SharedInstanceNpcDeletionTest {
	private static final String SCRIPTS = "src/main/java/com/aionemu/gameserver/instance/handlers/scripts/";
	private static final List<String> HANDLERS = List.of(
		"AbstractRingStartedStoreroomInstance.java",
		"CarpusIsleStoreroomInstance.java",
		"FissureOfOblivionInstance.java",
		"HamateIsleStoreroomInstance.java",
		"KromedesTrialInstance.java",
		"LinkgateFoundryInstance.java",
		"SealedDanuarMysticariumInstance.java",
		"TrialsOfEternityInstance.java");

	@Test
	void everyHandlerUsesTheSharedBatchDeletion() throws IOException {
		for (String handler : HANDLERS) {
			String sourcePath = SCRIPTS + handler;
			String source = Files.readString(Path.of(sourcePath));

			boolean sharedBase = handler.equals("CarpusIsleStoreroomInstance.java")
				|| handler.equals("HamateIsleStoreroomInstance.java");
			assertTrue(source.contains("deleteNpcs(") || sharedBase && source.contains(
				"extends AbstractRingStartedStoreroomInstance"), sourcePath);
			assertFalse(source.contains("private void deleteNpcs(int npcId)"), sourcePath);
			assertFalse(source.contains("get(0).getController().onDelete()"), sourcePath);
		}
	}
}
