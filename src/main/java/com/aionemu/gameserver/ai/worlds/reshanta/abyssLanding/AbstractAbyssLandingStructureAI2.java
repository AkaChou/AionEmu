package com.aionemu.gameserver.ai.worlds.reshanta.abyssLanding;

import java.util.function.BiConsumer;

import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.services.AbyssLandingService;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.world.World;

/**
 * 雷珊塔深渊降临点设施与纪念碑共用的死亡奖励范围检测和资源删除流程。
 * Shared death-reward range check and resource removal flow for Reshanta Abyss Landing facilities and monuments.
 */
abstract class AbstractAbyssLandingStructureAI2 extends NpcAI2 {

	private static final int REWARD_RANGE = 20;

	@Override
	protected void handleDied() {
		applyDeathReward(getNpcId());
		super.handleDied();
		AI2Actions.deleteOwner(this);
	}

	/**
	 * 根据死亡 NPC 的模板 ID 发放对应设施或纪念碑奖励。
	 * Grants the matching facility or monument reward for the dead NPC template id.
	 */
	protected abstract void applyDeathReward(int npcId);

	/**
	 * 向 20 米内存在最仇恨目标的获胜种族发放设施奖励。
	 * Grants a facility reward to the winning race when the most-hated target is within 20 meters.
	 */
	protected final void rewardFacility(int points) {
		applyReward((race, service) -> service.onRewardFacility(race, points));
	}

	/**
	 * 向 20 米内存在最仇恨目标的获胜种族发放纪念碑奖励。
	 * Grants a monument reward to the winning race when the most-hated target is within 20 meters.
	 */
	protected final void rewardMonument(int monumentId, int points) {
		applyReward((race, service) -> service.onDieMonuments(race, monumentId, points));
	}

	private void applyReward(BiConsumer<Race, AbyssLandingService> reward) {
		World.getInstance().doOnAllPlayers(_ -> {
			if (MathUtil.isIn3dRange(getOwner().getAggroList().getMostHated(), getOwner(), REWARD_RANGE)) {
				Race winnerRace = getOwner().getAggroList().getPlayerWinnerRace();
				if (winnerRace == Race.ASMODIANS || winnerRace == Race.ELYOS) {
					reward.accept(winnerRace, AbyssLandingService.getInstance());
				}
			}
		});
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
