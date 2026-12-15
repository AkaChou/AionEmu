package com.aionemu.gameserver.ai;

import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.skillengine.SkillEngine;

/**
 * 采用“仇恨唤醒、按血量推进阶段、离开或死亡复位”骨架的副本首领共用流程。
 * Shared flow for instance bosses using an aggro wake-up, HP-driven stages and leave/death reset lifecycle.
 */
public abstract class AbstractStageBossAI2 extends AggressiveNpcAI2 {

	/** 布里特拉之加护技能 ID。 / Beritra's Favor skill id. */
	protected static final int BERITRA_FAVOR_SKILL_ID = 21135;

	private int stage;
	private boolean started;

	@Override
	protected void handleCreatureAggro(Creature creature) {
		super.handleCreatureAggro(creature);
		started = true;
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		applySpawnBuffs();
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
		started = true;
	}

	@Override
	protected void handleBackHome() {
		super.handleBackHome();
		onReset();
		reset();
	}

	@Override
	protected void handleDied() {
		super.handleDied();
		onReset();
		reset();
	}

	private void reset() {
		started = false;
		stage = 0;
	}

	/**
	 * 判断首领是否已经进入战斗状态。
	 * Returns whether the boss has entered combat.
	 */
	protected final boolean isStarted() {
		return started;
	}

	/**
	 * 判断首领是否存活且处于战斗状态。
	 * Returns whether the boss is alive and in combat.
	 */
	protected final boolean isAliveAndStarted() {
		return !isAlreadyDead() && started;
	}

	/**
	 * 返回当前阶段编号。
	 * Returns the current stage number.
	 */
	protected final int stage() {
		return stage;
	}

	/**
	 * 更新当前阶段编号。
	 * Updates the current stage number.
	 */
	protected final void setStage(int stage) {
		this.stage = stage;
	}

	/**
	 * 对自身施放技能。
	 * Casts a skill on the owner.
	 */
	protected final void castSelfSkill(int skillId, int skillLevel) {
		SkillEngine.getInstance().getSkill(getOwner(), skillId, skillLevel, getOwner()).useNoAnimationSkill();
	}

	/**
	 * 根据当前生命值百分比推进阶段。
	 * Advances stages according to the current HP percentage.
	 */
	protected abstract void checkPercentage(int hpPercentage);

	/**
	 * 出生时施加的增益效果，默认没有。
	 * Applies spawn buffs; none by default.
	 */
	protected void applySpawnBuffs() {
	}

	/**
	 * 复位阶段状态前的清理，默认没有。
	 * Performs cleanup before resetting stage state; no-op by default.
	 */
	protected void onReset() {
	}
}
