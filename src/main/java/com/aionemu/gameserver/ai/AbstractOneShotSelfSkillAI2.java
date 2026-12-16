package com.aionemu.gameserver.ai;

import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 出生后一次性对自身施放技能并按配置删除的 NPC 共用流程。
 * Shared flow for NPCs that cast one self-skill after spawning and are deleted according to their configuration.
 */
public abstract class AbstractOneShotSelfSkillAI2 extends AggressiveNpcAI2 {

	@Override
	public void think() {
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		OneShotEffect effect = effect();
		if (effect.castDelayMillis() == 0) {
			castAndScheduleLifetime();
		} else {
			ThreadPoolManager.getInstance().schedule(this::castAndScheduleLifetime, effect.castDelayMillis());
		}
	}

	/**
	 * 执行一次性技能并开始存活计时。
	 * Casts the one-shot skill and starts the lifetime timer.
	 */
	protected void castAndScheduleLifetime() {
		castSelfSkill();
		scheduleLifetime();
	}

	/**
	 * 对自身施放配置的技能。
	 * Casts the configured skill on this NPC.
	 */
	protected void castSelfSkill() {
		OneShotEffect effect = effect();
		SkillEngine.getInstance().getSkill(getOwner(), effect.skillId(), effect.skillLevel(), getOwner())
			.useNoAnimationSkill();
	}

	/**
	 * 按配置的存活时间安排过期处理。
	 * Schedules lifetime expiry using the configured lifetime.
	 */
	protected void scheduleLifetime() {
		ThreadPoolManager.getInstance().schedule(this::deleteAfterLifetime, effect().lifetimeMillis());
	}

	/**
	 * 在存活时间结束时删除自身，供需要额外收尾的实现覆写。
	 * Deletes this NPC when its lifetime expires, for implementations that need additional teardown.
	 */
	protected void deleteAfterLifetime() {
		AI2Actions.deleteOwner(this);
	}

	@Override
	protected void handleDied() {
		super.handleDied();
		if (effect().deleteOwnerOnDeath()) {
			AI2Actions.deleteOwner(this);
		}
	}

	@Override
	public boolean isMoveSupported() {
		return !effect().immobile() && super.isMoveSupported();
	}

	/**
	 * 返回一次性技能与生命周期配置。
	 * Returns the one-shot skill and lifetime configuration.
	 */
	protected abstract OneShotEffect effect();

	/**
	 * 创建一次性自施法配置。
	 * Creates a one-shot self-skill configuration.
	 */
	protected static OneShotEffect oneShotEffect(int skillId, int skillLevel, int castDelayMillis, int lifetimeMillis,
		boolean immobile, boolean deleteOwnerOnDeath) {
		return new OneShotEffect(skillId, skillLevel, castDelayMillis, lifetimeMillis, immobile, deleteOwnerOnDeath);
	}

	/**
	 * 一次性自施法 NPC 的技能、计时和清理配置。
	 * Skill, timing and cleanup configuration for a one-shot self-skill NPC.
	 */
	protected record OneShotEffect(int skillId, int skillLevel, int castDelayMillis, int lifetimeMillis,
		boolean immobile, boolean deleteOwnerOnDeath) {
	}
}
