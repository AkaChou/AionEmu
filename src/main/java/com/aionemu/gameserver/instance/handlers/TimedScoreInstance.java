package com.aionemu.gameserver.instance.handlers;

import java.util.concurrent.Future;

import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/** 管理计分副本的准备倒计时。 / Manages the preparation countdown for scored instances. */
public abstract class TimedScoreInstance<R extends InstanceReward<?>> extends GeneralInstanceHandler {
	protected R instanceReward;
	protected Future<?> preparationTask;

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
}
