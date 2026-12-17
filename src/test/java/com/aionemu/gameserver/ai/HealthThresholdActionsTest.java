package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

/**
 * 核对生命百分比阈值动作只触发一次、支持复位并保存阈值快照。
 * Verifies HP-percentage threshold actions fire once, support reset and retain a threshold snapshot.
 */
class HealthThresholdActionsTest {

	private static final Path AI_ROOT = Path.of("src/main/java/com/aionemu/gameserver/ai");

	@Test
	void triggersReachedThresholdsOnceAndRearmsAfterReset() {
		AtomicInteger calls = new AtomicInteger();
		AggressiveNpcAI2.HealthThresholdActions actions = new AggressiveNpcAI2.HealthThresholdActions(
			new int[] { 65, 45, 25 }, calls::incrementAndGet);

		actions.check(80);
		assertEquals(0, calls.get());
		actions.check(60);
		assertEquals(1, calls.get());
		actions.check(40);
		assertEquals(2, calls.get());
		actions.check(20);
		assertEquals(3, calls.get());
		actions.reset();
		actions.check(20);
		assertEquals(6, calls.get());
	}

	@Test
	void snapshotsTheThresholdArray() {
		int[] thresholds = { 65, 45 };
		AtomicInteger calls = new AtomicInteger();
		AggressiveNpcAI2.HealthThresholdActions actions =
			new AggressiveNpcAI2.HealthThresholdActions(thresholds, calls::incrementAndGet);

		thresholds[0] = 0;
		actions.check(70);
		assertEquals(0, calls.get());
		actions.check(50);
		assertEquals(1, calls.get());
	}

	@Test
	void bothAggressiveBossesUseTheSharedThresholdActions() throws IOException {
		List<String> sources = List.of(
			"instance/elementisForest/TualiAI2.java",
			"worlds/levinshor/Destoyer_FeldAI2.java");

		for (String relativePath : sources) {
			String source = Files.readString(AI_ROOT.resolve(relativePath));
			assertTrue(source.contains("HealthThresholdActions"));
		}
	}
}
