package com.aionemu.gameserver.ai.instance.cradleOfEternity;

import java.util.List;

import com.aionemu.gameserver.ai.AbstractProximitySpawnAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 永恒摇篮的花园神殿绑定点，玩家接近后激活并广播开启公告。
 * Garden Temple bind point in Cradle of Eternity, activated with a spawn notice when a player approaches.
 */
@AIName("Garden_Temple_Bind_Point")
public class GardenTempleBindPointAI2 extends AbstractProximitySpawnAI2 {

	@Override
	protected List<ProximitySpawn> activationSpawns() {
		return List.of(atOwner(ACTIVATION_NPC_ID), atOwner(834043));
	}

	@Override
	protected SM_SYSTEM_MESSAGE spawnMessage() {
		return SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_12;
	}
}
