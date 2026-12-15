package com.aionemu.gameserver.ai.instance.archivesOfEternity;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AbstractProximitySpawnAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 时光档案室的保存点，玩家接近后随机激活四种档案室传送装置之一并广播对应公告。
 * Archives of Eternity save point that activates one of four archive teleporters randomly when a player
 * approaches and broadcasts the matching notice.
 */
@AIName("IDEternity01Teleporter")
public class ArchivesTeleporterAI2 extends AbstractProximitySpawnAI2 {

	private static final int FIRST_TELEPORTER_NPC_ID = 731809;
	private static final int TELEPORTER_VARIANTS = 4;

	/** 传送点只允许一个玩家触发一次。 / The save point may be activated only once. */
	private final AtomicBoolean activated = new AtomicBoolean();

	@Override
	protected void activate(Player player) {
		if (!activated.compareAndSet(false, true)) {
			return;
		}
		super.activate(player);
	}

	@Override
	protected List<ProximitySpawn> activationSpawns() {
		int teleporterNpcId = FIRST_TELEPORTER_NPC_ID + Rnd.get(0, TELEPORTER_VARIANTS - 1);
		return List.of(atOwner(ACTIVATION_NPC_ID), atOwner(teleporterNpcId));
	}

	@Override
	protected SM_SYSTEM_MESSAGE spawnMessage() {
		return switch (getNpcId()) {
			case 731809 -> SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_Teleport_MSG_01;
			case 731810 -> SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_Teleport_MSG_02;
			case 731811 -> SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_Teleport_MSG_03;
			case 731812 -> SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_Teleport_MSG_04;
			default -> null;
		};
	}
}
