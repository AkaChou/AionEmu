package com.aionemu.gameserver.ai;

import java.util.List;

import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 3 秒后启动、每 15 秒执行一次的首领阶段基类，统一受击消息、增援延迟和清理行为。
 * Base for bosses that start after 3 seconds and run every 15 seconds, sharing aggro notices,
 * reinforcement delays and cleanup behavior.
 */
public abstract class AbstractShortCycleSummonBossAI2 extends AbstractPeriodicSummonBossAI2 {

	private static final int INITIAL_PHASE_DELAY_MILLIS = 3000;
	private static final int PHASE_PERIOD_MILLIS = 15000;

	@Override
	protected final int initialPhaseDelayMillis() {
		return INITIAL_PHASE_DELAY_MILLIS;
	}

	@Override
	protected final int phasePeriodMillis() {
		return PHASE_PERIOD_MILLIS;
	}

	@Override
	protected final boolean resetsFirstAggroOnBackHome() {
		return true;
	}

	@Override
	protected final boolean cleansUpPhaseHelpersOnBackHome() {
		return false;
	}

	@Override
	protected void deletePhaseHelpers(WorldMapInstance instance) {
		for (int npcId : phaseHelperNpcIds()) {
			deleteNpcs(instance.getNpcs(npcId));
		}
	}

	/**
	 * 返回死亡时需要清理的阶段增援 NPC ID。
	 * Returns the phase-helper NPC ids removed on death.
	 */
	protected List<Integer> phaseHelperNpcIds() {
		return List.of();
	}

	protected final void useBossSkill(int skillId, int skillLevel) {
		SkillEngine.getInstance().getSkill(getOwner(), skillId, skillLevel, getOwner()).useNoAnimationSkill();
	}

	protected final void cancelCurrentSkill() {
		getOwner().getController().cancelCurrentSkill();
	}

	protected final void sendBossMessage(int messageId) {
		NpcShoutsService.getInstance().sendMsg(getOwner(), messageId, getObjectId(), false, 0, 0);
	}

	/**
	 * 向当前地图实例发送延迟喊话。
	 * Sends a delayed shout to the current map instance.
	 */
	protected final void sendInstanceMessage(int messageId, int delayMillis) {
		NpcShoutsService.getInstance().sendMsg(getPosition().getWorldMapInstance(), messageId, getObjectId(), false, 0,
			delayMillis);
	}
}
