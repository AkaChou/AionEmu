package com.aionemu.gameserver.utils;


import com.aionemu.boot.i18n.I18n;
import com.aionemu.commons.network.util.ThreadUncaughtExceptionHandler;
import com.aionemu.commons.utils.concurrent.AionRejectedExecutionHandler;
import com.aionemu.commons.utils.concurrent.PriorityThreadFactory;
import com.aionemu.commons.utils.concurrent.ServerThreadPools;
import com.aionemu.commons.utils.concurrent.RunnableWrapper;
import com.aionemu.gameserver.configs.main.ThreadConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.ForkJoinPool.ForkJoinWorkerThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 游戏服线程池管理器：调度、即时、长任务与工作窃取池的统一入口。
 * Game-server thread-pool manager: unified entry for scheduled, instant, long-running, and work-stealing pools.
 */
@Slf4j
public final class ThreadPoolManager {

	/** 可调度延迟上限（毫秒） / Maximum schedulable delay in milliseconds */
	private static final long MAX_DELAY = TimeUnit.NANOSECONDS.toMillis(Long.MAX_VALUE - System.nanoTime()) / 2;
	private static final long PURGE_INTERVAL_MS = 1_000_000;

	/** 可选 Spring 实例提供者 / Optional Spring instance provider */
	private static volatile ObjectProvider<ThreadPoolManager> instanceProvider;
	private static volatile ThreadPoolManager resolvedInstance;

	/** 定时任务池 / Scheduled task pool */
	private final ScheduledThreadPoolExecutor scheduledPool;

	/** 即时任务池 / Instant task pool */
	private final ThreadPoolExecutor instantPool;

	/** 长时任务池 / Long-running task pool */
	private final ThreadPoolExecutor longRunningPool;

	/** 工作窃取（ForkJoin）线程池 / Work-stealing (ForkJoin) pool */
	private final ForkJoinPool workStealingPool;

	/** 无警告的最大运行时长（毫秒） / Max runtime without warning (ms) */
	private final long maxRuntimeInMillisWithoutWarning;
	private final AtomicBoolean shutdownStarted = new AtomicBoolean();

	/**
	 * 以遗留静态门面初始化各线程池（非 Bean 回退路径与既有测试使用）。
	 * Initialize the pools from the legacy static facade (non-bean fallback path and existing tests).
	 */
	public ThreadPoolManager() {
		this(new ThreadConfig());
	}

	/**
	 * 以注入的线程配置初始化各线程池并启动周期性 purge。
	 * Initialize pools from an injected thread configuration and start periodic purge.
	 * @param config 线程配置 / thread configuration
	 */
	public ThreadPoolManager(ThreadConfig config) {
		this.maxRuntimeInMillisWithoutWarning = config.getRuntime();
		final int instantPoolSize = instantPoolSize(config.getThreadPoolSize());
		instantPool = new ThreadPoolExecutor(instantPoolSize, instantPoolSize, 0, TimeUnit.SECONDS,
			new ArrayBlockingQueue<>(ServerThreadPools.INSTANT_QUEUE_CAPACITY),
				new PriorityThreadFactory("InstantPool", config.isUsepriority() ? 7 : Thread.NORM_PRIORITY));
		instantPool.setRejectedExecutionHandler(new AionRejectedExecutionHandler());
		instantPool.prestartAllCoreThreads();
		scheduledPool = new ScheduledThreadPoolExecutor(
				Math.max(1, config.getThreadpercore()) * Runtime.getRuntime().availableProcessors());
		scheduledPool.setRejectedExecutionHandler(new AionRejectedExecutionHandler());
		scheduledPool.prestartAllCoreThreads();
		int longRunningPoolSize = longRunningPoolSize();
		longRunningPool = new ThreadPoolExecutor(longRunningPoolSize, longRunningPoolSize, 0, TimeUnit.SECONDS,
			new ArrayBlockingQueue<>(ServerThreadPools.LONG_RUNNING_QUEUE_CAPACITY),
				new PriorityThreadFactory("LongRunningPool", Thread.NORM_PRIORITY));
		longRunningPool.setRejectedExecutionHandler(new AionRejectedExecutionHandler());
		longRunningPool.prestartAllCoreThreads();
		WorkStealThreadFactory forkJoinThreadFactory = new WorkStealThreadFactory("ForkJoinPool");
		workStealingPool = new ForkJoinPool(Runtime.getRuntime().availableProcessors(), forkJoinThreadFactory,
				new ThreadUncaughtExceptionHandler(), true);
		forkJoinThreadFactory.setDefaultPool(workStealingPool);
		scheduleAtFixedRate(this::purge, PURGE_INTERVAL_MS, PURGE_INTERVAL_MS);
	}

	static int instantPoolSize(int configuredPoolSize) {
		return Math.max(1, configuredPoolSize);
	}

	/**
	 * 将延迟钳制到 [0, MAX_DELAY]。
	 * Clamp delay into [0, MAX_DELAY].
	 * @param delay 原始延迟（毫秒） / Raw delay in milliseconds
	 * @return 校验后的延迟 / Validated delay
	 */
	private long validate(long delay) {
		return Math.clamp(delay, 0, MAX_DELAY);
	}

	/**
	 * 计算长时任务池大小（至少 2，默认 CPU 核数）。
	 * Compute long-running pool size (at least 2, default = CPU count).
	 * @return 池大小 / Pool size
	 */
	private int longRunningPoolSize() {
		return Math.max(2, Runtime.getRuntime().availableProcessors());
	}

	/**
	 * 使用线程配置超时阈值的 Runnable 包装器。
	 * Runnable wrapper using thread-config warning threshold.
	 */
	private final class ThreadPoolRunnableWrapper extends RunnableWrapper {
		private ThreadPoolRunnableWrapper(Runnable runnable) {
			super(runnable, maxRuntimeInMillisWithoutWarning);
		}
	}

	/**
	 * 延迟执行一次任务。
	 * Schedule a one-shot delayed task.
	 * @param r 任务 / Task
	 * @param delay 延迟毫秒 / Delay in milliseconds
	 * @return 调度的 future / Scheduled future
	 */
	public ScheduledFuture<?> schedule(Runnable r, long delay) {
		r = new ThreadPoolRunnableWrapper(r);
		delay = validate(delay);
		return scheduledPool.schedule(r, delay, TimeUnit.MILLISECONDS);
	}

	/**
	 * 以固定频率周期性执行任务。
	 * Schedule a fixed-rate periodic task.
	 * @param r 任务 / Task
	 * @param delay 首次延迟毫秒 / Initial delay in milliseconds
	 * 周期（毫秒） / Period in milliseconds
	 * @param period 调度的 future / Scheduled future
	 */
	public ScheduledFuture<?> scheduleAtFixedRate(Runnable r, long delay, long period) {
		r = new ThreadPoolRunnableWrapper(r);
		delay = validate(delay);
		period = validate(period);
		return scheduledPool.scheduleAtFixedRate(r, delay, period, TimeUnit.MILLISECONDS);
	}

	/**
	 * 获取工作窃取（ForkJoin）池。
	 * Get the work-stealing (ForkJoin) pool.
	 * @return ForkJoin 池 / ForkJoin pool
	 */
	public ForkJoinPool getForkingPool() {
		return workStealingPool;
	}

	/**
	 * 在长任务池中启动已有心跳循环，不改变该池的慢任务告警阈值。
	 * Starts an existing heartbeat loop on the long-running pool without changing its slow-task warning threshold.
	 * @param heartbeat 已有心跳循环 / existing heartbeat loop
	 */
	public void executeHeartbeat(Runnable heartbeat) {
		if (shutdownStarted.get()) {
			return;
		}
		longRunningPool.execute(heartbeat);
	}

	/**
	 * 在即时池中执行任务。
	 * Execute a task on the instant pool.
	 * @param r 任务 / Task
	 */
	public void execute(Runnable r) {
		r = new ThreadPoolRunnableWrapper(r);
		instantPool.execute(r);
	}

	/**
	 * 在长时任务池中执行任务。
	 * Execute a task on the long-running pool.
	 * @param r 任务 / Task
	 */
	public void executeLongRunning(Runnable r) {
		r = new RunnableWrapper(r);
		longRunningPool.execute(r);
	}

	/**
	 * 向即时池提交任务并返回 Future。
	 * Submit a task to the instant pool and return a Future.
	 * @param r 任务 / Task
	 * @return Future 句柄 / Future handle
	 */
	public Future<?> submit(Runnable r) {
		r = new ThreadPoolRunnableWrapper(r);
		return instantPool.submit(r);
	}

	/**
	 * 向长时任务池提交任务并返回 Future。
	 * Submit a task to the long-running pool and return a Future.
	 * @param r 任务 / Task
	 * @return Future 句柄 / Future handle
	 */
	public Future<?> submitLongRunning(Runnable r) {
		r = new RunnableWrapper(r);
		return longRunningPool.submit(r);
	}

	/**
	 * 执行登录服相关数据包任务（委托即时池）。
	 * Execute a login-server packet task (delegates to the instant pool).
	 * @param pkt 数据包任务 / Packet task
	 */
	public void executeLsPacket(Runnable pkt) {
		execute(pkt);
	}

	/**
	 * 清理各线程池已取消任务。
	 * Purge cancelled tasks from all pools.
	 */
	public void purge() {
		scheduledPool.purge();
		instantPool.purge();
		longRunningPool.purge();
	}

	/**
	 * 优雅关闭全部线程池并记录队列状态。
	 * Gracefully shut down all pools and log queue state.
	 */
	public void shutdown() {
		if (shutdownStarted.compareAndSet(false, true)) {
			pools().shutdown(log, "game");
		}
	}

	/** 收集各线程池的运行统计。 / Collects runtime statistics for each pool. */
	public List<String> getStats() {
		return pools().stats();
	}

	private ServerThreadPools pools() {
		return new ServerThreadPools(scheduledPool, instantPool, longRunningPool, workStealingPool);
	}

	/**
	 * 获取实例：必须由 Spring 提供（{@link #setInstanceProvider(ObjectProvider)}）。
	 * Returns the instance, which must be supplied by Spring.
	 * <p>双源静态兜底已退役：缺少 provider 时直接 fail-fast，避免在容器之外静默创建第二套实例。
	 * The legacy static fallback is retired: a missing provider now fails fast instead of silently
	 * creating a second instance outside the container.</p>
	 * @return 由 Spring 提供的实例 / the Spring-provided instance
	 * @throws IllegalStateException provider 未注入或容器中没有该 Bean /
	 *         when no provider or bean is available
	 */
	public static ThreadPoolManager getInstance() {
		ThreadPoolManager resolved = resolvedInstance;
		if (resolved != null) {
			return resolved;
		}
		ObjectProvider<ThreadPoolManager> provider = instanceProvider;
		resolved = provider == null ? null : provider.getIfAvailable();
		if (resolved == null) {
			throw new IllegalStateException("ThreadPoolManager 未由 Spring 提供："
				+ (provider == null ? "instanceProvider 未注入" : "容器中不存在该 Bean")
				+ "（静态兜底已退役，见 LegacySingletonFallbackAuditTest）");
		}
		resolvedInstance = resolved;
		return resolved;
	}

	/**
	 * 注入 Spring 实例提供者。
	 * Inject a Spring instance provider.
	 * @param instanceProvider Spring ObjectProvider / Spring ObjectProvider
	 */
	public static void setInstanceProvider(ObjectProvider<ThreadPoolManager> instanceProvider) {
		ThreadPoolManager.instanceProvider = instanceProvider;
		resolvedInstance = null;
	}

	/**
	 * 支持工作窃取（ForkJoin）的优先级线程工厂。
	 * Priority thread factory that produces work-stealing (ForkJoin) worker threads.
	 */
	private static final class WorkStealThreadFactory extends PriorityThreadFactory
			implements ForkJoinWorkerThreadFactory {

		/**
		 * 使用给定名称前缀与普通优先级创建工厂。
		 * Creates a factory with the given name prefix and normal priority.
		 * @param namePrefix 线程名前缀 / Thread name prefix
		 */
		private WorkStealThreadFactory(String namePrefix) {
			super(namePrefix, Thread.NORM_PRIORITY);
		}

		/**
		 * 设置默认 ForkJoin 池；若为 null 则使用公共池。
		 * Sets the default ForkJoin pool; uses the common pool when null.
		 * @param pool ForkJoin 池 / ForkJoin pool
		 */
		private void setDefaultPool(ForkJoinPool pool) {
			if (pool == null) {
				pool = ForkJoinPool.commonPool();
			}
			super.setDefaultPool(pool);
		}

		/**
		 * 为指定池创建工作窃取线程。
		 * Creates a work-stealing worker thread for the given pool.
		 * @param pool ForkJoin 池 / ForkJoin pool
		 * @return 工作线程 / Worker thread
		 */
		@Override
		public ForkJoinWorkerThread newThread(ForkJoinPool pool) {
			return new WorkStealThread(pool);
		}
	}

	/**
	 * 工作窃取线程，终止时记录异常。
	 * Work-stealing thread that logs exceptions on termination.
	 */
	@Slf4j
	private static final class WorkStealThread extends ForkJoinWorkerThread {

		/**
		 * 绑定到指定池创建工作线程。
		 * Creates a worker thread bound to the given pool.
		 * @param pool ForkJoin 池 / ForkJoin pool
		 */
		private WorkStealThread(ForkJoinPool pool) {
			super(pool);
		}

		/**
		 * 线程终止钩子；若有异常则记录。
		 * Thread termination hook; logs any terminating exception.
		 * @param exception 终止异常，可为 null / Termination exception, may be null
		 */
		@Override
		protected void onTermination(Throwable exception) {
			if (exception != null) {
				log.error(I18n.get("log.07f358910e11", this.getName()), exception);
			}
			super.onTermination(exception);
		}
	}
}
