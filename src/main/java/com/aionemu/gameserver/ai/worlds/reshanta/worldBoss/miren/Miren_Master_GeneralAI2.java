package com.aionemu.gameserver.ai.worlds.reshanta.worldBoss.miren;


import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.World;

/**
 * Reshanta 区域 NPC AI：Miren Master General（@AIName "unsealed_miren"），继承 AggressiveNpcAI2。
 * Reshanta zone NPC AI: Miren Master General (@AIName "unsealed_miren"), extends AggressiveNpcAI2.
 *
 * @author Encom
 */
@AIName("unsealed_miren")
public class Miren_Master_GeneralAI2 extends AggressiveNpcAI2 {
	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		announceUnsealedMiren();
	}

	@Override
	protected void handleDied() {
		switch (getNpcId()) {
			// 米伦要塞 5.3 / Miren Fortress 5.3
			case 279247:
			case 279541:
			case 269911:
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

	private void announceUnsealedMiren() {
		World.getInstance().doOnAllPlayers(player -> {
			// 解封的米伦。 / Unsealed Miren.
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_Ab1_Lamiren_Named_Spawn);
			// 米伦龙族王子已出现！ / The Miren Balaur Prince has appeared!
			PacketSendUtility.playerSendPacketTime(player, SM_SYSTEM_MESSAGE.STR_MSG_1241_Boss_hide_Dispel, 30000);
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
