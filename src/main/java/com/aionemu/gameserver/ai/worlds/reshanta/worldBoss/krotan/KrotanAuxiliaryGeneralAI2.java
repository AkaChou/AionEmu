package com.aionemu.gameserver.ai.worlds.reshanta.worldBoss.krotan;

import java.util.Set;

import com.aionemu.gameserver.ai.worlds.reshanta.worldBoss.AbstractUnsealedWorldBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * Reshanta 区域 NPC AI：Krotan Auxiliary General（@AIName "unsealed_krotan"），
 * 继承 AbstractUnsealedWorldBossAI2。
 * Reshanta zone NPC AI: Krotan Auxiliary General (@AIName "unsealed_krotan"),
 * extends AbstractUnsealedWorldBossAI2.
 *
 * @author Encom
 */
@AIName("unsealed_krotan")
public class KrotanAuxiliaryGeneralAI2 extends AbstractUnsealedWorldBossAI2 {

	private static final Set<Integer> TREASURE_CHEST_NPC_IDS = Set.of(279149, 279443, 267811);

	@Override
	protected SM_SYSTEM_MESSAGE spawnMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_Ab1_Crotan_Named_Spawn;
	}

	@Override
	protected SM_SYSTEM_MESSAGE hideMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_1221_Boss_hide_Dispel;
	}

	@Override
	protected int hideDelayMillis() {
		return 10_000;
	}

	@Override
	protected Set<Integer> treasureChestNpcIds() {
		return TREASURE_CHEST_NPC_IDS;
	}
}
