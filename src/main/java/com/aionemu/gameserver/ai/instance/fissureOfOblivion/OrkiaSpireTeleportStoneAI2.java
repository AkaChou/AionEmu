package com.aionemu.gameserver.ai.instance.fissureOfOblivion;

import java.util.List;

import com.aionemu.gameserver.ai.AbstractProximitySpawnAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 忘却之裂缝的奥尔基亚尖塔传送石，玩家接近后激活并广播可用公告。
 * Orkia Spire teleport stone in Fissure of Oblivion, activated with a notice when a player approaches.
 */
@AIName("Orkia_Spire_Teleport_Stone")
public class OrkiaSpireTeleportStoneAI2 extends AbstractProximitySpawnAI2 {

	private static final float X = 522.48053f;
	private static final float Y = 573.51971f;
	private static final float Z = 321.80389f;

	@Override
	protected List<ProximitySpawn> activationSpawns() {
		return List.of(
			at(ACTIVATION_NPC_ID, X, Y, Z, (byte) 0, 0),
			at(834190, X, Y, Z, (byte) 0, 55));
	}

	@Override
	protected SM_SYSTEM_MESSAGE spawnMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_IDTransform_SavePoint_03;
	}
}
