package com.aionemu.gameserver.ai;

import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.utils.MathUtil;

/**
 * 由进入范围的存活玩家触发的 NPC AI 共用接近检测流程。
 * Shared proximity detection flow for NPC AIs triggered by a living player entering range.
 */
public abstract class AbstractProximityTriggerAI2 extends NpcAI2 {

	@Override
	protected void handleCreatureSee(Creature creature) {
		triggerIfNearbyPlayer(creature);
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		triggerIfNearbyPlayer(creature);
	}

	private void triggerIfNearbyPlayer(Creature creature) {
		if (!(creature instanceof Player player) || player.getLifeStats().isAlreadyDead()) {
			return;
		}
		if (MathUtil.isIn3dRange(getOwner(), player, activationRange())) {
			activate(player);
		}
	}

	/**
	 * 返回触发激活的距离。
	 * Returns the activation distance.
	 */
	protected abstract float activationRange();

	/**
	 * 在存活玩家进入触发范围时执行对应行为。
	 * Performs the activation behavior when a living player enters the trigger range.
	 */
	protected abstract void activate(Player player);

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
