package com.aionemu.gameserver.ai.instance.fallenPoeta;

import com.aionemu.gameserver.ai.AbstractPeriodicSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * Fallen Poeta 克罗班领主的元素爆发、召唤与死亡通告流程。
 * Elemental burst, summon and death notice flow for Artifact Overlord Kroban in Fallen Poeta.
 */
@AIName("Artifact_Overlord_Kroban")
public class ArtifactOverlordKrobanAI2 extends AbstractPeriodicSummonBossAI2 {

	private static final int BOSS_NPC_ID = 243684;
	private static final int SUMMON_NPC_ID = 244038;
	private static final int SUMMON_MARKER_NPC_ID = 856597;
	private static final int GRAVITATIONAL_SHIFT_SKILL_ID = 19567;
	private static final int SKILL_LEVEL = 46;
	private static final int SUMMON_SPAWN_DELAY_MILLIS = 1000;

	@Override
	protected int phaseHealthPercent() {
		return 95;
	}

	@Override
	protected void onFirstAggro() {
		if (getNpcId() == BOSS_NPC_ID) {
			PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_Boss_Skill_02, 4000);
		}
	}

	@Override
	protected void onPhaseStarted() {
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_Boss_Skill_01, 0);
	}

	@Override
	protected void runPhaseTick() {
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_Boss_Skill_03, 0);
		SkillEngine.getInstance().getSkill(getOwner(), GRAVITATIONAL_SHIFT_SKILL_ID, SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
		spawnPhaseHelpers(this::spawnArtifactSummon);
	}

	private void spawnArtifactSummon(Player player) {
		spawnPhaseHelperGroupAtPlayer(player, SUMMON_SPAWN_DELAY_MILLIS, SUMMON_NPC_ID, SUMMON_MARKER_NPC_ID);
	}

	@Override
	protected void deletePhaseHelpers(WorldMapInstance instance) {
		deleteNpcs(instance.getNpcs(SUMMON_NPC_ID));
		deleteNpcs(instance.getNpcs(SUMMON_MARKER_NPC_ID));
	}

	@Override
	protected void onPhaseDied() {
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_End_01, 0);
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_End_02, 4000);
	}

	@Override
	protected boolean resetsFirstAggroOnBackHome() {
		return true;
	}
}
