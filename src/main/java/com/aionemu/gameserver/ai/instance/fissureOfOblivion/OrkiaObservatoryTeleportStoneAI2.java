package com.aionemu.gameserver.ai.instance.fissureOfOblivion;

import java.util.List;

import com.aionemu.gameserver.ai.AbstractProximitySpawnAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 忘却之裂缝的奥尔基亚奥德力场观景广场传送石，玩家接近后激活并广播可用公告。
 * Orkia Aetheric Field observatory square teleport stone, activated with a notice when a player approaches.
 */
@AIName("OAFOSTS")
public class OrkiaObservatoryTeleportStoneAI2 extends AbstractProximitySpawnAI2 {

	private static final float X = 855.54144f;
	private static final float Y = 465.55255f;
	private static final float Z = 351.57367f;

	@Override
	protected List<ProximitySpawn> activationSpawns() {
		return List.of(
			at(ACTIVATION_NPC_ID, X, Y, Z, (byte) 0, 0),
			at(834188, X, Y, Z, (byte) 0, 54));
	}

	@Override
	protected SM_SYSTEM_MESSAGE spawnMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_IDTransform_SavePoint_01;
	}
}
