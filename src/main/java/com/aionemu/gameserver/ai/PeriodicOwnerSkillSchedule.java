package com.aionemu.gameserver.ai;

import java.util.concurrent.Future;

import com.aionemu.gameserver.ai2.AbstractAI;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 立即开始周期施放持有者技能并在短暂存活后删除持有者的调度器。
 * Scheduler that immediately starts periodic skill casts on the owner and deletes the owner after a short
 * lifetime.
 */
public final class PeriodicOwnerSkillSchedule {

	private static final int INITIAL_DELAY_MILLIS = 0;
	private static final int PERIOD_MILLIS = 2_000;
	private static final int LIFETIME_MILLIS = 1_000;

	private final AbstractAI owner;
	private final int skillId;
	private Future<?> task;

	/**
	 * 创建面向指定持有者与技能的调度器。
	 * Creates a scheduler for the given owner and skill.
	 */
	public PeriodicOwnerSkillSchedule(AbstractAI owner, int skillId) {
		this.owner = owner;
		this.skillId = skillId;
	}

	/**
	 * 开始周期施放技能并安排持有者删除。
	 * Starts periodic skill casting and schedules owner deletion.
	 */
	public void start() {
		task = ThreadPoolManager.getInstance().scheduleAtFixedRate(
			() -> AI2Actions.useSkill(owner, skillId), INITIAL_DELAY_MILLIS, PERIOD_MILLIS);
		ThreadPoolManager.getInstance().schedule(() -> AI2Actions.deleteOwner(owner), LIFETIME_MILLIS);
	}

	/**
	 * 取消尚未结束的周期技能任务。
	 * Cancels the unfinished periodic skill task.
	 */
	public void cancel() {
		if (task != null && !task.isDone()) {
			task.cancel(true);
		}
	}
}
