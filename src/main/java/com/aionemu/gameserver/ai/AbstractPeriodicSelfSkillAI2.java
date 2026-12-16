package com.aionemu.gameserver.ai;

import java.util.concurrent.Future;

import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 周期性对自身施放无动画技能的 NPC 共用生命周期和调度。
 * Shared lifecycle and scheduling for NPCs that periodically cast a non-animation skill on themselves.
 */
public abstract class AbstractPeriodicSelfSkillAI2 extends AggressiveNpcAI2 {

	private static final int DEFAULT_INITIAL_DELAY_MILLIS = 1_000;
	private static final int DEFAULT_PERIOD_MILLIS = 1_000;

	private Future<?> skillTask;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		startSkillTask();
	}

	@Override
	protected void handleDied() {
		cancelSkillTask();
		super.handleDied();
	}

	@Override
	protected void handleDespawned() {
		cancelSkillTask();
		super.handleDespawned();
	}

	private void startSkillTask() {
		skillTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelSkillTask();
			} else {
				SkillEngine.getInstance().getSkill(getOwner(), skillId(), skillLevel(), getOwner())
					.useNoAnimationSkill();
			}
		}, initialDelayMillis(), periodMillis());
	}

	private void cancelSkillTask() {
		if (skillTask != null && !skillTask.isDone()) {
			skillTask.cancel(true);
		}
	}

	/**
	 * 返回周期施放的技能 ID。
	 * Returns the skill ID cast periodically.
	 */
	protected abstract int skillId();

	/**
	 * 返回周期施放的技能等级。
	 * Returns the level of the skill cast periodically.
	 */
	protected abstract int skillLevel();

	/**
	 * 返回首次施放前的延迟毫秒数。
	 * Returns the delay before the first cast in milliseconds.
	 */
	protected int initialDelayMillis() {
		return DEFAULT_INITIAL_DELAY_MILLIS;
	}

	/**
	 * 返回相邻两次施放之间的周期毫秒数。
	 * Returns the period between consecutive casts in milliseconds.
	 */
	protected int periodMillis() {
		return DEFAULT_PERIOD_MILLIS;
	}
}
