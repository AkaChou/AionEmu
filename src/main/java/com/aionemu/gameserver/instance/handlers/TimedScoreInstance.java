package com.aionemu.gameserver.instance.handlers;

import java.util.concurrent.Future;

import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 带准备倒计时与计分状态的副本基类。
 * Base class for instances with a preparation countdown and a scored battle clock.
 */
public abstract class TimedScoreInstance<R extends InstanceReward<?>> extends GeneralInstanceHandler {
	protected R instanceReward;
	protected Future<?> preparationTask;
	private long battleStartedAtMs;

	/** 首次登记开战任务，每次入场均广播准备时间。 / Schedules battle start once and broadcasts on every entry. */
	protected final void startPreparationTimer(int delayMs, Runnable startBattle) {
		if (preparationTask == null) {
			preparationTask = ThreadPoolManager.getInstance().schedule(startBattle, delayMs);
		}
		instance.doOnAllPlayers(member -> PacketSendUtility.sendPacket(member,
			new SM_INSTANCE_SCORE(delayMs, instanceReward, null)));
	}

	/** 开门时可否启动正赛计时。 / Whether opening the door may start the battle clock. */
	protected final boolean canStartBattleFromDoor() {
		return preparationTask != null && (!preparationTask.isDone() || !preparationTask.isCancelled());
	}

	protected final void cancelRunningPreparation() {
		if (!preparationTask.isDone()) {
			preparationTask.cancel(false);
		}
	}

	protected final void cancelPreparationOnDestroy() {
		if (preparationTask != null) {
			preparationTask.cancel(false);
		}
	}

	/**
	 * 取消准备倒计时，登记开战时刻并切换为进行中。
	 * Cancels the preparation countdown, records the battle start and switches to in-progress.
	 */
	protected final void beginBattleClock() {
		cancelRunningPreparation();
		battleStartedAtMs = System.currentTimeMillis();
		instanceReward.setInstanceScoreType(InstanceScoreType.START_PROGRESS);
	}

	/** 自开战起经过的毫秒数。 / Milliseconds elapsed since the start. */
	protected final long elapsedSinceBattleStart() {
		return System.currentTimeMillis() - battleStartedAtMs;
	}

	/** 开战是否已登记。 / Whether the battle start has been recorded. */
	protected final boolean hasBattleStarted() {
		return battleStartedAtMs != 0;
	}
}
