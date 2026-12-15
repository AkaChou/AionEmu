package com.aionemu.gameserver.ai.worlds.reshanta.worldBoss.miren;

import java.util.Set;

import com.aionemu.gameserver.ai.worlds.reshanta.worldBoss.AbstractUnsealedWorldBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * Reshanta 区域 NPC AI：Miren Master General（@AIName "unsealed_miren"），继承 AbstractUnsealedWorldBossAI2。
 * Reshanta zone NPC AI: Miren Master General (@AIName "unsealed_miren"), extends AbstractUnsealedWorldBossAI2.
 *
 * @author Encom
 */
@AIName("unsealed_miren")
public class MirenMasterGeneralAI2 extends AbstractUnsealedWorldBossAI2 {

	private static final Set<Integer> TREASURE_CHEST_NPC_IDS = Set.of(279247, 279541, 269911);

	@Override
	protected SM_SYSTEM_MESSAGE spawnMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_Ab1_Lamiren_Named_Spawn;
	}

	@Override
	protected SM_SYSTEM_MESSAGE hideMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_1241_Boss_hide_Dispel;
	}

	@Override
	protected int hideDelayMillis() {
		return 30_000;
	}

	@Override
	protected Set<Integer> treasureChestNpcIds() {
		return TREASURE_CHEST_NPC_IDS;
	}
}
