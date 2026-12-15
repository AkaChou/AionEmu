package com.aionemu.gameserver.ai.worlds.reshanta.worldBoss.kysis;

import java.util.Set;

import com.aionemu.gameserver.ai.worlds.reshanta.worldBoss.AbstractUnsealedWorldBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * Reshanta 区域 NPC AI：Kysis Overlord（@AIName "unsealed_kysis"），继承 AbstractUnsealedWorldBossAI2。
 * Reshanta zone NPC AI: Kysis Overlord (@AIName "unsealed_kysis"), extends AbstractUnsealedWorldBossAI2.
 *
 * @author Encom
 */
@AIName("unsealed_kysis")
public class KysisOverlordAI2 extends AbstractUnsealedWorldBossAI2 {

	private static final Set<Integer> TREASURE_CHEST_NPC_IDS = Set.of(279345, 279639, 269011);

	@Override
	protected SM_SYSTEM_MESSAGE spawnMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_Ab1_Dkisas_Named_Spawn;
	}

	@Override
	protected SM_SYSTEM_MESSAGE hideMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_1231_Boss_hide_Dispel;
	}

	@Override
	protected int hideDelayMillis() {
		return 20_000;
	}

	@Override
	protected Set<Integer> treasureChestNpcIds() {
		return TREASURE_CHEST_NPC_IDS;
	}
}
