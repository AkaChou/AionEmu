package com.aionemu.gameserver.ai.instance.fissureOfOblivion;

import java.util.List;

import com.aionemu.gameserver.ai.AbstractProximitySpawnAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 忘却之裂缝的陨落奥尔基亚要塞传送石，玩家接近后激活并广播可用公告。
 * Fallen Orkia Fortress teleport stone in Fissure of Oblivion, activated with a notice when a player approaches.
 */
@AIName("Fallen_Orkia_Fortress_Teleport_Stone")
public class FallenOrkiaFortressTeleportStoneAI2 extends AbstractProximitySpawnAI2 {

	private static final float X = 594.41882f;
	private static final float Y = 564.05542f;
	private static final float Z = 352.56454f;

	@Override
	protected List<ProximitySpawn> activationSpawns() {
		return List.of(
			at(ACTIVATION_NPC_ID, X, Y, Z, (byte) 0, 0),
			at(834189, X, Y, Z, (byte) 0, 58));
	}

	@Override
	protected SM_SYSTEM_MESSAGE spawnMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_IDTransform_SavePoint_02;
	}
}
