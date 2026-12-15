package com.aionemu.gameserver.ai.instance.trialsOfEternity;

import java.util.List;

import com.aionemu.gameserver.ai.AbstractProximitySpawnAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 永恒试炼的 E 号传送石，玩家接近后激活并广播开启公告。
 * Teleport stone E in Trials of Eternity, activated with a notice when a player approaches.
 */
@AIName("IDEternity_03_E_Save_Point")
public class ActivatedKiskEAI2 extends AbstractProximitySpawnAI2 {

	@Override
	protected float activationRange() {
		return 15;
	}

	@Override
	protected List<ProximitySpawn> activationSpawns() {
		return List.of(atOwner(ACTIVATION_NPC_ID), atOwner(731735));
	}

	@Override
	protected SM_SYSTEM_MESSAGE activationMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_03_teleporter_5;
	}
}
