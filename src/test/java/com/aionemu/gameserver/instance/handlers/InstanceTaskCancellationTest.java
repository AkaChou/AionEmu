package com.aionemu.gameserver.instance.handlers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;

import org.junit.jupiter.api.Test;

/** 核对副本销毁时的调度取消契约。 / Verifies task cancellation during instance teardown. */
class InstanceTaskCancellationTest {
	@Test
	void requestsInterruptionInOrderIncludingCompletedAndRepeatedTasks() {
		List<String> calls = new ArrayList<>();
		FutureTask<Void> first = task("first", calls);
		FutureTask<Void> completed = task("completed", calls);
		completed.run();
		List<Future<?>> tasks = Arrays.asList(first, null, completed, first);

		GeneralInstanceHandler.cancelScheduledTasks(tasks);

		assertEquals(List.of("first true", "completed true", "first true"), calls);
		assertEquals(Arrays.asList(first, null, completed, first), tasks);
		assertTrue(first.isCancelled());
		assertFalse(completed.isCancelled());
	}

	private static FutureTask<Void> task(String name, List<String> calls) {
		return new FutureTask<>(() -> null) {
			@Override
			public boolean cancel(boolean mayInterruptIfRunning) {
				calls.add(name + " " + mayInterruptIfRunning);
				return super.cancel(mayInterruptIfRunning);
			}
		};
	}
}
