package com.aionemu.gameserver.instance.handlers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.FutureTask;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.instance.handlers.scripts.DarkPoetaInstance;

/** 区分准备任务完成和取消时的开门行为。 / Checks door behavior after timer completion and cancellation. */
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
}
