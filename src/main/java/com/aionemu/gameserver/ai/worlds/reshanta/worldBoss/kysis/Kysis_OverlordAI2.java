package com.aionemu.gameserver.ai.worlds.reshanta.worldBoss.kysis;


import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.World;

/**
 * Reshanta 区域 NPC AI：Kysis Overlord（@AIName "unsealed_kysis"），继承 AggressiveNpcAI2。
 * Reshanta zone NPC AI: Kysis Overlord (@AIName "unsealed_kysis"), extends AggressiveNpcAI2.
 *
 * @author Encom
 */
@AIName("unsealed_kysis")
public class Kysis_OverlordAI2 extends AggressiveNpcAI2 {
	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		announceUnsealedKysis();
	}

	@Override
	protected void handleDied() {
		switch (getNpcId()) {
			// 基西斯要塞 5.3 / Kysis Fortress 5.3
			case 279345:
			case 279639:
			case 269011:
				treasureChest();
				ThreadPoolManager.getInstance().schedule(() -> spawnTreasureChest(701481), 10000);
				break;
		}
		super.handleDied();
	}

	private void treasureChest() {
		getPosition().getWorldMapInstance().doOnAllPlayers(player -> {
			// 出现了一个宝箱。 / A treasure chest has appeared.
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_IDAbRe_Core_NmdC_BoxSpawn);
		});
	}

	private void announceUnsealedKysis() {
		World.getInstance().doOnAllPlayers(player -> {
			// 解封的基西斯。 / Unsealed Kysis.
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_Ab1_Dkisas_Named_Spawn);
			// 基西斯龙族王子已出现！ / The Kysis Balaur Prince has appeared!
			PacketSendUtility.playerSendPacketTime(player, SM_SYSTEM_MESSAGE.STR_MSG_1231_Boss_hide_Dispel, 20000);
		});
	}

	private void spawnTreasureChest(int npcId) {
		spawnAtRandomDirection(npcId, Rnd.get(1, 4));
		spawnAtRandomDirection(npcId, Rnd.get(1, 4));
		spawnAtRandomDirection(npcId, Rnd.get(1, 4));
		spawnAtRandomDirection(npcId, Rnd.get(1, 4));
		spawnAtRandomDirection(npcId, Rnd.get(1, 4));
		spawnAtRandomDirection(npcId, Rnd.get(1, 4));
	}
}
