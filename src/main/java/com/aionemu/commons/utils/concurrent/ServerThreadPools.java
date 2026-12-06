package com.aionemu.commons.utils.concurrent;

import com.aionemu.boot.i18n.I18n;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 登录服和游戏服三个执行池以及可选工作窃取池的统计与关闭。
 * Reports and shuts down the login and game executors, including the optional work-stealing pool.
 */
public record ServerThreadPools(ScheduledThreadPoolExecutor scheduled, ThreadPoolExecutor instant,
		ThreadPoolExecutor longRunning, ForkJoinPool workStealing) {
	public static final int INSTANT_QUEUE_CAPACITY = 100_000;
	public static final int LONG_RUNNING_QUEUE_CAPACITY = 100_000;
	private static final long GRACE_PERIOD_MS = 5_000;
	private static final long FINAL_WAIT_MS = 10_000;
	private static final long POLL_MS = 10;
	private static final String SEPARATOR = "=================================================";

	/** 按池类型与既定行序报告使用量。 / Reports pool usage in the established display order. */
	public List<String> stats() {
		List<String> lines = new ArrayList<>();
		appendStats(lines, "Scheduled pool:", scheduled);
		appendStats(lines, "Instant pool:", instant);
		appendStats(lines, "Long running pool:", longRunning);
		lines.add("");
		if (workStealing != null) {
			lines.add("Work forking pool:");
			lines.add(SEPARATOR);
			lines.add("\tgetActiveCount: ...... " + workStealing.getActiveThreadCount());
			lines.add("\tgetPoolSize: ......... " + workStealing.getPoolSize());
			lines.add("\tgetStealCount: ........" + workStealing.getStealCount());
			lines.add("\tgetQueuedTaskCount: .. " + workStealing.getQueuedTaskCount());
			lines.add("\tgetRunningThreadCount: " + workStealing.getRunningThreadCount());
		}
		return lines;
	}

	private static void appendStats(List<String> lines, String title, ThreadPoolExecutor pool) {
		lines.add("");
		lines.add(title);
		lines.add(SEPARATOR);
		lines.add("\tgetActiveCount: ...... " + pool.getActiveCount());
		lines.add("\tgetCorePoolSize: ..... " + pool.getCorePoolSize());
		lines.add("\tgetPoolSize: ......... " + pool.getPoolSize());
		lines.add("\tgetLargestPoolSize: .. " + pool.getLargestPoolSize());
		lines.add("\tgetMaximumPoolSize: .. " + pool.getMaximumPoolSize());
		lines.add("\tgetCompletedTaskCount: " + pool.getCompletedTaskCount());
		lines.add("\tgetQueuedTaskCount: .. " + pool.getQueue().size());
		lines.add("\tgetTaskCount: ........ " + pool.getTaskCount());
	}

	/** 发起关闭并汇总两阶段等待结果。 / Initiates shutdown and reports the two-phase wait result. */
	public void shutdown(Logger log, String service) {
		long begin = System.nanoTime();
		log.debug(I18n.get("threadpool.shutdown.before", service, taskCount(scheduled), taskCount(instant),
			taskCount(longRunning), forkTasks()));
		boolean success = shutdownPool(scheduled, log, service, "scheduled");
		success &= shutdownPool(instant, log, service, "instant");
		success &= shutdownPool(longRunning, log, service, "long-running");
		if (workStealing != null) {
			success &= shutdownPool(workStealing, log, service, "work-stealing");
		}
		boolean terminated = drainScheduledTasks(log);
		int scheduledTasks = taskCount(scheduled);
		int instantTasks = taskCount(instant);
		int longTasks = taskCount(longRunning);
		long fork = forkTasks();
		success &= terminated && scheduledTasks == 0 && instantTasks == 0 && longTasks == 0 && fork == 0;
		success &= scheduled.isTerminated() && instant.isTerminated() && longRunning.isTerminated()
			&& (workStealing == null || workStealing.isTerminated());
		long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - begin);
		String summary = I18n.get("threadpool.shutdown.result", service, success, elapsed,
			scheduledTasks, instantTasks, longTasks, fork);
		if (success) {
			log.info(summary);
		} else {
			log.warn(summary);
		}
		if (workStealing != null) {
			workStealing.shutdownNow();
		}
	}

	/** 记录单池关闭失败的原因，允许后续池继续关闭。 / Logs one pool's shutdown failure and allows cleanup to continue. */
	public static boolean shutdownPool(ExecutorService pool, Logger log, String service, String name) {
		try {
			pool.shutdown();
			return true;
		} catch (RuntimeException e) {
			log.error(I18n.get("threadpool.shutdown.pool_failed", service, name), e);
			return false;
		}
	}

	/** 统计等待与执行中的任务。 / Counts queued and running tasks. */
	public static int taskCount(ThreadPoolExecutor pool) {
		return pool.getQueue().size() + pool.getActiveCount();
	}

	private long forkTasks() {
		return workStealing == null ? 0 : workStealing.getQueuedTaskCount() + workStealing.getQueuedSubmissionCount()
			+ workStealing.getActiveThreadCount();
	}

	private boolean drainScheduledTasks(Logger log) {
		try {
			awaitTermination(GRACE_PERIOD_MS);
			discardScheduledTasks();
			return awaitTermination(FINAL_WAIT_MS);
		} catch (InterruptedException e) {
			log.warn(I18n.get("log.8f2ed10ffefe"), e);
			Thread.currentThread().interrupt();
			return false;
		} finally {
			discardScheduledTasks();
		}
	}

	private void discardScheduledTasks() {
		scheduled.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
		scheduled.setContinueExistingPeriodicTasksAfterShutdownPolicy(false);
	}

	private boolean awaitTermination(long timeoutMs) throws InterruptedException {
		long begin = System.currentTimeMillis();
		while (System.currentTimeMillis() - begin < timeoutMs) {
			if (isBusy(scheduled) || isBusy(instant)) {
				continue;
			}
			if (workStealing != null && !workStealing.awaitTermination(POLL_MS, TimeUnit.MILLISECONDS)
					&& workStealing.getActiveThreadCount() > 0) {
				continue;
			}
			if (!isBusy(longRunning)) {
				return true;
			}
		}
		return false;
	}

	private static boolean isBusy(ThreadPoolExecutor pool) throws InterruptedException {
		return !pool.awaitTermination(POLL_MS, TimeUnit.MILLISECONDS) && pool.getActiveCount() > 0;
	}
}
