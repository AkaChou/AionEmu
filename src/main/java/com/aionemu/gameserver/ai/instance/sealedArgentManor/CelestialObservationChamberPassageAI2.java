package com.aionemu.gameserver.ai.instance.sealedArgentManor;

import com.aionemu.gameserver.ai.AbstractProximityTriggerAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * 封禁的亚根庄园观星室通道，玩家接近后移除触发物并开启 210 号门。
 * Celestial Observation Chamber passage in Sealed Argent Manor, removing the trigger and opening door 210
 * when a player approaches.
 */
@AIName("Celestial_Observation_Chamber_Passage")
public class CelestialObservationChamberPassageAI2 extends AbstractProximityTriggerAI2 {

	private static final int CHAMBER_DOOR_ID = 210;

	@Override
	protected float activationRange() {
		return 15;
	}

	@Override
	protected void activate(Player player) {
		AI2Actions.deleteOwner(this);
		getPosition().getWorldMapInstance().getDoors().get(CHAMBER_DOOR_ID).setOpen(true);
	}
}
