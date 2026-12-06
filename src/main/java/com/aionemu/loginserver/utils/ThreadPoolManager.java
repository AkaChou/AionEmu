package com.aionemu.loginserver.utils;


import com.aionemu.boot.i18n.I18n;
import com.aionemu.commons.utils.concurrent.AionRejectedExecutionHandler;
import com.aionemu.commons.utils.concurrent.PriorityThreadFactory;
import com.aionemu.commons.utils.concurrent.ServerThreadPools;
import com.aionemu.commons.utils.concurrent.RunnableWrapper;
import com.aionemu.commons.utils.concurrent.ScheduledFutureWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 登录服线程池管理器：提供调度、瞬时与长任务三类执行池。
 * Login-server thread-pool manager: provides scheduled, instant and long-running executor pools.
 * @author -Nemesiss-, NB4L1, MrPoke, lord_rex
 */
@Slf4j
@Component("loginThreadPoolManager")
@Lazy
public class ThreadPoolManager {

    /**
     * 任务运行超过该毫秒数时发出警告。
     * Warn when a runnable runs longer than this many milliseconds.
     */
    public static final long MAXIMUM_RUNTIME_IN_MILLISEC_WITHOUT_WARNING = 5000;
    private static final long MAX_DELAY = TimeUnit.NANOSECONDS.toMillis(Long.MAX_VALUE - System.nanoTime()) / 2;
    private static final long PURGE_INTERVAL_MS = 150_000;
    private final ScheduledThreadPoolExecutor scheduledPool;
    private final ThreadPoolExecutor instantPool;
    private final ThreadPoolExecutor longRunningPool;
    private final AtomicBoolean shutdownStarted = new AtomicBoolean();

    /**
     * 按 CPU 核数初始化三类线程池，并启动定期 purge。
     * Initializes the three pools based on CPU count and starts periodic purge.
     */
    public ThreadPoolManager() {

        int threadpoolsize = 2 + Runtime.getRuntime().availableProcessors() * 4;
        final int instantPoolSize = Math.max(1, threadpoolsize / 3);

        scheduledPool = new ScheduledThreadPoolExecutor(threadpoolsize - instantPoolSize);
        scheduledPool.setRejectedExecutionHandler(new AionRejectedExecutionHandler());
        scheduledPool.prestartAllCoreThreads();

        instantPool = new ThreadPoolExecutor(instantPoolSize, instantPoolSize, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(ServerThreadPools.INSTANT_QUEUE_CAPACITY));
        instantPool.setRejectedExecutionHandler(new AionRejectedExecutionHandler());
        instantPool.prestartAllCoreThreads();

        int longRunningPoolSize = longRunningPoolSize();
        longRunningPool = new ThreadPoolExecutor(longRunningPoolSize, longRunningPoolSize, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(ServerThreadPools.LONG_RUNNING_QUEUE_CAPACITY),
                new PriorityThreadFactory("LongRunningPool", Thread.NORM_PRIORITY));
        longRunningPool.setRejectedExecutionHandler(new AionRejectedExecutionHandler());
        longRunningPool.prestartAllCoreThreads();

        scheduleAtFixedRate(this::purge, PURGE_INTERVAL_MS, PURGE_INTERVAL_MS);

        log.info(I18n.get("log.17977a3c1da1", scheduledPool.getPoolSize(), instantPool.getPoolSize(), longRunningPool.getPoolSize()));
    }

    private long validate(long delay) {
        return Math.clamp(delay, 0, MAX_DELAY);
    }

    private int longRunningPoolSize() {
        return Math.max(2, Runtime.getRuntime().availableProcessors());
    }

    private static final class ThreadPoolRunnableWrapper extends RunnableWrapper {

        private ThreadPoolRunnableWrapper(Runnable runnable) {
            super(runnable, MAXIMUM_RUNTIME_IN_MILLISEC_WITHOUT_WARNING);
        }
    }

    /**
     * 延迟调度任务。
     * Schedules a runnable after the given delay.
     * @param r 任务 / runnable
     * @param delay 延迟毫秒 / delay in milliseconds
     * @return 可取消的 Future / cancellable future
     */
    public ScheduledFuture<?> schedule(Runnable r, long delay) {
        r = new ThreadPoolRunnableWrapper(r);
        delay = validate(delay);

        return new ScheduledFutureWrapper(scheduledPool.schedule(r, delay, TimeUnit.MILLISECONDS));
    }

    /**
     * 延迟调度效果类任务（等同 schedule）。
     * Schedules an effect-style task (delegates to schedule).
     * @param r 任务 / runnable
     * @param delay 延迟毫秒 / delay in milliseconds
     * @return 可取消的 Future / cancellable future
     */
    public ScheduledFuture<?> scheduleEffect(Runnable r, long delay) {
        return schedule(r, delay);
    }


    /**
     * 固定频率周期调度。
     * Schedules a runnable at a fixed rate.
     * @param r 任务 / runnable
     * @param delay 初始延迟毫秒 / initial delay in milliseconds
     * @param period 周期（毫秒） / period in milliseconds
     * @return 可取消的 Future / cancellable future
     */
    public ScheduledFuture<?> scheduleAtFixedRate(Runnable r, long delay, long period) {
        r = new ThreadPoolRunnableWrapper(r);
        delay = validate(delay);
        period = validate(period);

        return new ScheduledFutureWrapper(scheduledPool.scheduleAtFixedRate(r, delay, period, TimeUnit.MILLISECONDS));
    }

    /**
     * 固定频率调度效果类任务（等同 scheduleAtFixedRate）。
     * Schedules an effect-style task at a fixed rate (delegates to scheduleAtFixedRate).
     * @param r 任务 / runnable
     * @param delay 初始延迟毫秒 / initial delay in milliseconds
     * @param period 周期（毫秒） / period in milliseconds
     * @return 可取消的 Future / cancellable future
     */
    public ScheduledFuture<?> scheduleEffectAtFixedRate(Runnable r, long delay, long period) {
        return scheduleAtFixedRate(r, delay, period);
    }

    /**
     * 在瞬时线程池中执行任务。
     * Executes a runnable on the instant pool.
     * @param r 任务 / runnable
     */
    public void execute(Runnable r) {
        r = new ThreadPoolRunnableWrapper(r);

        instantPool.execute(r);
    }

    /**
     * 执行普通任务（等同 execute）。
     * Executes a general task (delegates to execute).
     * @param r 任务 / runnable
     */
    public void executeTask(Runnable r) {
        execute(r);
    }

    /**
     * 在长任务线程池中执行。
     * Executes a runnable on the long-running pool.
     * @param r 任务 / runnable
     */
    public void executeLongRunning(Runnable r) {
        r = new RunnableWrapper(r);

        longRunningPool.execute(r);
    }

    /**
     * 在长任务线程池中启动已有心跳循环（与游戏服同名入口同一语义：不改变慢任务告警阈值）。
     * Starts an existing heartbeat loop on the long-running pool (same semantics as the game-server entry:
     * the slow-task warning threshold is left alone).
     * @param heartbeat 已有心跳循环 / existing heartbeat loop
     */
    public void executeHeartbeat(Runnable heartbeat) {
        if (shutdownStarted.get()) {
            return;
        }
        longRunningPool.execute(heartbeat);
    }

    /**
     * 提交任务到瞬时线程池。
     * Submits a runnable to the instant pool.
     * @param r 任务 / runnable
     * @return 任务 Future / task future
     */
    public Future<?> submit(Runnable r) {
        r = new ThreadPoolRunnableWrapper(r);

        return instantPool.submit(r);
    }

    /**
     * 提交任务到长任务线程池。
     * Submits a runnable to the long-running pool.
     * @param r 任务 / runnable
     * @return 任务 Future / task future
     */
    public Future<?> submitLongRunning(Runnable r) {
        r = new RunnableWrapper(r);
        return longRunningPool.submit(r);
    }

    /**
     * 执行登录服数据包任务。
     * Executes a login-server packet task.
     * @param pkt 可运行的数据包任务 / runnable packet for Login Server
     */
    public void executeLsPacket(Runnable pkt) {
        execute(pkt);
    }

    /**
     * TaskManager 使用的延迟调度入口。
     * TaskManager delay scheduler entry point.
     * @param r 可运行任务 / runnable task
     * @param delay 执行前等待毫秒 / wait before task execution
     * @return 已调度任务 / scheduled task
     */
    public ScheduledFuture<?> scheduleTaskManager(Runnable r, long delay) {
        return schedule(r, delay);
    }

    /**
     * 清理各线程池中已取消的任务。
     * Purges cancelled tasks from all pools.
     */
    public void purge() {
        scheduledPool.purge();
        instantPool.purge();
        longRunningPool.purge();
    }

    /**
     * 关闭全部线程池并等待终止。
     * Shutdown all thread pools and wait for termination.
     */
    public void shutdown() {
        if (shutdownStarted.compareAndSet(false, true)) {
            pools().shutdown(log, "login");
        }
    }

    /** 收集各线程池的运行统计。 / Collects runtime statistics for each pool. */
    public List<String> getStats() {
        return pools().stats();
    }

    private ServerThreadPools pools() {
        return new ServerThreadPools(scheduledPool, instantPool, longRunningPool, null);
    }

}
