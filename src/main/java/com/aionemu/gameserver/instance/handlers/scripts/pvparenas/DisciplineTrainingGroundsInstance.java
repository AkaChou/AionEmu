package com.aionemu.gameserver.instance.handlers.scripts.pvparenas;

import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 纪律训练场副本事件处理器。
 * Instance event handler for Discipline Training Grounds.
 *
 * @author Encom
 */
@InstanceID(300430000)
public class DisciplineTrainingGroundsInstance extends PvPArenaInstance {
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		killBonus = 200;
		deathFine = -100;
		super.onInstanceCreate(instance);
	}

	@Override
	protected float rewardRate(Player player) {
		return player.getRates().getDisciplineRewardRate();
	}

	@Override
	protected boolean awardsGatheringPoints() {
		return true;
	}

}
