package com.aionemu.gameserver.instance.handlers.scripts.pvparenas;

import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 团结训练场副本事件处理器。
 * Instance event handler for Unity Training Ground.
 *
 * @author Encom
 */
@InstanceID(301100000)
public class UnityTrainingGroundInstance extends AbstractHarmonyTrainingGroundInstance {
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		killBonus = 1000;
		deathFine = -150;
		super.onInstanceCreate(instance);
	}
}
