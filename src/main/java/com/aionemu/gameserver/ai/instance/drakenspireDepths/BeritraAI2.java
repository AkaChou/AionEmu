package com.aionemu.gameserver.ai.instance.drakenspireDepths;

import com.aionemu.gameserver.ai.AbstractPeriodicSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * Drakenspire Depths 副本 NPC AI：Beritra（@AIName "beritra"），继承 AbstractPeriodicSummonBossAI2。
 * Drakenspire Depths instance NPC AI: Beritra (@AIName "beritra"), extends AbstractPeriodicSummonBossAI2.
 * @author Encom
 */
@AIName("beritra")
public class BeritraAI2 extends AbstractPeriodicSummonBossAI2 {
	private static final int[] SPAWN_SKILL_IDS = {21610, 21611, 21612};
	private static final int SPAWN_SKILL_LEVEL = 60;
	private static final int[] SUMMON_NPC_IDS = {855444, 855445, 855446};

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		for (int skillId : SPAWN_SKILL_IDS) {
			SkillEngine.getInstance().getSkill(getOwner(), skillId, SPAWN_SKILL_LEVEL, getOwner())
				.useNoAnimationSkill();
		}
	}

	@Override
	protected void onFirstAggro() {
		switch (getNpcId()) {
			case 236244, 236245, 236246 -> {
				// 若不解除其力量，无法击败贝里特拉。 / Unless his Power is deactivated, Beritra cannot be vanquished.
				PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDSeal_Vritra_Human_02, 60000);
				// 贝里特拉使用不朽活力完全恢复生命。 / Beritra uses Immortal Vitality to recover his health completely.
				PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDSeal_Vritra_Human_03, 120000);
				// 龙主遗物提取即将完成。提取完毕后贝里特拉将消失。 / The extraction of the Dragon Lord's Relic will soon be complete. Beritra will disappear when the relic is completely extracted.
				PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDSeal_Vritra_Human_04, 240000);
			}
			default -> {
			}
		}
	}

	@Override
	protected void runPhaseTick() {
		// 贝里特拉使用其力量。 / Beritra uses his Power.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDSeal_Vritra_Human_01, 0);
		spawnPhaseHelpers(this::spawnSummon);
	}

	private void spawnSummon(Player player) {
		spawnRandomPhaseHelperAtPlayer(player, SUMMON_NPC_IDS);
	}

	@Override
	protected void deletePhaseHelpers(WorldMapInstance instance) {
		for (int npcId : SUMMON_NPC_IDS) {
			deleteNpcs(instance.getNpcs(npcId));
		}
	}
}
