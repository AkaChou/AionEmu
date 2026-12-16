package com.aionemu.gameserver.ai.instance.ophidanWarpath;

import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 奥菲丹战线武器测试部件共用的对话门槛、单次奖励和定时删除流程。
 * Shared dialog gate, one-time reward and timed deletion flow for Ophidan Warpath weapon test parts.
 */
public abstract class AbstractMechanicalWeaponTestPartAI2 extends ActionItemNpcAI2 {

	private static final int LIFETIME_MILLIS = 59_000;

	private boolean rewarded;

	@Override
	protected void handleDialogStart(Player player) {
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
	protected void handleSpawned() {
		super.handleSpawned();
		ThreadPoolManager.getInstance().schedule(() -> AI2Actions.deleteOwner(this), lifetimeMillis());
	}

	/**
	 * 返回部件从出生到自动删除的存活毫秒数。
	 * Returns the lifetime in milliseconds from spawn to automatic deletion.
	 */
	protected int lifetimeMillis() {
		return LIFETIME_MILLIS;
	}
}
