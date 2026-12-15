package com.aionemu.gameserver.ai.instance.darkPoeta;

import com.aionemu.gameserver.ai.AbstractPeriodicSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * Dark Poeta 炼狱恶魔的血量阶段、引力位移与次元入侵者召唤流程。
 * Health phase, Gravitational Shift and dimensional intruder summon flow for the Dark Poeta Inferno Demon.
 */
@AIName("inferno_demon")
public class InfernoDemonAI2 extends AbstractPeriodicSummonBossAI2 {

	private static final int MUTATED_INTRUDER_NPC_ID = 237374;
	private static final int WARY_INTRUDER_NPC_ID = 237381;
	private static final int INTRUDER_SUMMON_NPC_ID = 856597;
	private static final int GRAVITATIONAL_SHIFT_SKILL_ID = 19567;
	private static final int GRAVITATIONAL_SHIFT_SKILL_LEVEL = 46;
	private static final int INTRUDER_SPAWN_DELAY_MILLIS = 1000;

	@Override
	protected int phaseHealthPercent() {
		return 95;
	}

	@Override
	protected void onFirstAggro() {
		// 你有 15 分钟找到辉煌元素，否则它将逃走。 / You have 15 minutes to find the Brilliant Elemental before it flees.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_TimeAttack_01, 0);
		// 破碎元素正在积蓄力量。聚集在一起以分摊伤害。 / The Fractured Elemental is building up power. Gather together to disperse the damage.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_Boss_Skill_02, 4000);
	}

	@Override
	protected void runPhaseTick() {
		// 元素力量即将以毁灭性爆炸释放。 / A massive blast of elemental power will soon explode with destructive force.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_Boss_Skill_03, 0);
		SkillEngine.getInstance()
			.getSkill(getOwner(), GRAVITATIONAL_SHIFT_SKILL_ID, GRAVITATIONAL_SHIFT_SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
		spawnPhaseHelpers(this::spawnDimensionalIntruder);
	}

	private void spawnDimensionalIntruder(Player player) {
		spawnRandomPhaseHelperAtPlayerWithDelay(player, INTRUDER_SPAWN_DELAY_MILLIS,
			MUTATED_INTRUDER_NPC_ID, WARY_INTRUDER_NPC_ID);
		spawnPhaseHelperAtPlayer(player, INTRUDER_SUMMON_NPC_ID, INTRUDER_SPAWN_DELAY_MILLIS);
	}

	@Override
	protected void deletePhaseHelpers(WorldMapInstance instance) {
		deleteNpcs(instance.getNpcs(MUTATED_INTRUDER_NPC_ID));
		deleteNpcs(instance.getNpcs(WARY_INTRUDER_NPC_ID));
		deleteNpcs(instance.getNpcs(INTRUDER_SUMMON_NPC_ID));
	}

	@Override
	protected void onPhaseDied() {
		// 辉煌元素已消失。 / The Brilliant Elemental has disappeared.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_End_01, 0);
		// 辉煌元素未能找到力量焦点而消散。 / The Brilliant Elemental has failed to find a focus for its power and has faded.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_End_02, 4000);
	}

	@Override
	protected boolean resetsFirstAggroOnBackHome() {
		return true;
	}
}
