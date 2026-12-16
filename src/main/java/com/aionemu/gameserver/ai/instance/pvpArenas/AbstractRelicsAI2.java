package com.aionemu.gameserver.ai.instance.pvpArenas;

import java.util.Set;

import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;

/**
 * PvP 竞技场可拾取遗物共用的对话门槛、单次奖励和按 NPC 安排的重新刷新流程。
 * Shared dialog gate, one-time reward and per-NPC respawn flow for collectable relics in PvP arenas.
 */
public abstract class AbstractRelicsAI2 extends ActionItemNpcAI2 {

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
		AI2Actions.deleteOwner(this);
		AI2Actions.handleUseItemFinish(this, player);
		if (respawnNpcIds().contains(getNpcId())) {
			AI2Actions.scheduleRespawn(this);
		}
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

	/**
	 * 返回使用后需要重新安排刷新的 NPC ID。
	 * Returns the NPC IDs that schedule a new respawn after use.
	 */
	protected abstract Set<Integer> respawnNpcIds();
}
