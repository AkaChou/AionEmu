package com.aionemu.gameserver.instance.handlers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.FutureTask;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.instance.handlers.scripts.DarkPoetaInstance;
import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.instancereward.DarkPoetaReward;

/** 核对准备倒计时与开战计时状态。 / Verifies preparation and battle clock state. */
class TimedScoreInstanceTest {
	@Test
	void doorCanStartBattleAfterNormalCompletionButNotAfterCancellation() {
		var instance = new DarkPoetaInstance();
		assertFalse(instance.canStartBattleFromDoor());
		FutureTask<Void> timer = new FutureTask<>(() -> null);
		instance.preparationTask = timer;
		assertTrue(instance.canStartBattleFromDoor());
		timer.run();
		assertTrue(instance.canStartBattleFromDoor());
		instance.cancelRunningPreparation();
		assertFalse(timer.isCancelled());

		FutureTask<Void> pending = new FutureTask<>(() -> null);
		instance.preparationTask = pending;
		instance.cancelPreparationOnDestroy();
		assertTrue(pending.isCancelled());
		assertFalse(instance.canStartBattleFromDoor());
		assertSame(pending, instance.preparationTask);
	}

	@Test
	void battleClockCancelsPreparationAndStartsScoring() {
		var instance = new DarkPoetaInstance();
		instance.instanceReward = new DarkPoetaReward(300040000, 1);
		FutureTask<Void> pending = new FutureTask<>(() -> null);
		instance.preparationTask = pending;

		assertFalse(instance.hasBattleStarted());
		instance.beginBattleClock();

		assertTrue(pending.isCancelled());
		assertTrue(instance.hasBattleStarted());
		assertTrue(instance.elapsedSinceBattleStart() >= 0);
		assertEquals(InstanceScoreType.START_PROGRESS, instance.instanceReward.getInstanceScoreType());
	}

	@Test
	void remainingTimeUsesTheInstanceDuration() {
		var instance = new DarkPoetaInstance();
		instance.instanceReward = new DarkPoetaReward(300040000, 1);
		instance.beginBattleClock();

		int remaining = instance.remainingTime(14_400_000);

		assertTrue(remaining <= 14_400_000);
		assertTrue(remaining > 14_399_000);
	}
}
