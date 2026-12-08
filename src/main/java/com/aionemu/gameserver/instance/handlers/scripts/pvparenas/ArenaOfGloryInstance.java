package com.aionemu.gameserver.instance.handlers.scripts.pvparenas;

import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 荣耀竞技场副本事件处理器。
 * Instance event handler for Arena Of Glory.
 *
 * @author Encom
 */
@InstanceID(300550000)
public class ArenaOfGloryInstance extends PvPArenaInstance {
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		killBonus = 1000;
		deathFine = -200;
		super.onInstanceCreate(instance);
	}

	@Override
	protected float rewardRate(Player player) {
		return player.getRates().getGloryRewardRate();
	}

}
