package com.aionemu.gameserver.instance.handlers.scripts.pvparenas;

import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 混沌竞技场副本事件处理器。
 * Instance event handler for Arena Of Chaos.
 *
 * @author Encom
 */
@InstanceID(300350000)
public class ArenaOfChaosInstance extends PvPArenaInstance {
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		killBonus = 1000;
		deathFine = -125;
		super.onInstanceCreate(instance);
	}

	@Override
	protected float rewardRate(Player player) {
		return player.getRates().getChaosRewardRate();
	}

	@Override
	protected boolean awardsGatheringPoints() {
		return true;
	}
}
