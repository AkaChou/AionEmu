package com.aionemu.gameserver.ai.instance.kamarBattlefield;

import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;

/**
 * 卡马尔战场单次使用交互物共用的对话门槛、奖励触发和删除流程。
 * Shared dialog gate, one-time reward trigger and deletion flow for single-use interactables in Kamar Battlefield.
 */
public abstract class AbstractKamarBattlefieldInteractableAI2 extends ActionItemNpcAI2 {

	private boolean rewarded;

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
		InstanceReward<?> instance = getPosition().getWorldMapInstance().getInstanceHandler().getInstanceReward();
		if (instance != null && !instance.isStartProgress()) {
			return;
		}
		super.handleDialogStart(player);
	}

	@Override
	protected void handleUseItemFinish(Player player) {
		if (rewarded) {
			return;
		}
		rewarded = true;
		AI2Actions.handleUseItemFinish(this, player);
		AI2Actions.deleteOwner(this);
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
