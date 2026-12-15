package com.aionemu.gameserver.ai.instance.theobomosTestChamber;

import com.aionemu.gameserver.ai.AbstractPeriodicSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * Theobomos Test Chamber 副本 NPC AI：Desecrated Ifrit（@AIName "IDF6_Lap_GodElemental_67_Ah"），继承 AbstractPeriodicSummonBossAI2。
 * Theobomos Test Chamber instance NPC AI: Desecrated Ifrit (@AIName "IDF6_Lap_GodElemental_67_Ah"), extends AbstractPeriodicSummonBossAI2.
 * @author Rinzler
 * @author Ranastic (Encom)
 */
@AIName("IDF6_Lap_GodElemental_67_Ah")
public class Desecrated_IfritAI2 extends AbstractPeriodicSummonBossAI2 {
	private static final int BOSS_NPC_ID = 220426;
	private static final int SOUL_NPC_ID = 237252;
	private static final int LORDSHIP_SKILL_ID = 22744;
	private static final int EXPLOSION_SKILL_ID = 22743;
	private static final int EXPLOSION_SKILL_LEVEL = 10;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		SkillEngine.getInstance().getSkill(getOwner(), LORDSHIP_SKILL_ID, 1, getOwner()).useNoAnimationSkill();
	}

	@Override
	protected void onFirstAggro() {
		if (getNpcId() != BOSS_NPC_ID) {
			return;
		}
		// 你有 15 分钟找到辉煌元素，否则它将逃走。 / You have 15 minutes to find the Brilliant Elemental before it flees.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_TimeAttack_01, 0);
		// 破碎元素领主即将爆发。聚集在一起分摊伤害。 / Fractured Elemental Lord is boiling over. Gather together to spread the damage out.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_Boss_Skill_01, 20000);
		// 破碎元素正在积蓄力量。聚集在一起以分摊伤害。 / The Fractured Elemental is building up power. Gather together to disperse the damage.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_Boss_Skill_02, 40000);
	}

	@Override
	protected void runPhaseTick() {
		// 元素力量即将以毁灭性爆炸释放。 / A massive blast of elemental power will soon explode with destructive force.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_Boss_Skill_03, 0);
		SkillEngine.getInstance().getSkill(getOwner(), EXPLOSION_SKILL_ID, EXPLOSION_SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
		spawnPhaseHelpers(this::spawnSoul);
	}

	private void spawnSoul(Player player) {
		spawnPhaseHelperAtPlayer(player, SOUL_NPC_ID);
	}

	@Override
	protected void deletePhaseHelpers(WorldMapInstance instance) {
		deleteNpcs(instance.getNpcs(SOUL_NPC_ID));
	}

	@Override
	protected void onPhaseDied() {
		// 辉煌元素已消失。 / The Brilliant Elemental has disappeared.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_End_01, 0);
		// 辉煌元素未能找到力量焦点而消散。 / The Brilliant Elemental has failed to find a focus for its power and has faded.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_End_02, 10000);
	}
}
