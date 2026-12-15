package com.aionemu.gameserver.ai;

import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 狄奥波莫斯两种伊夫利特首领共用的入场增益、周期爆炸、灵魂生成和死亡广播流程。
 * Shared spawn buff, periodic explosion, soul spawning and death broadcasts for both Theobomos Ifrit bosses.
 */
public abstract class AbstractIfritAI2 extends AbstractPeriodicSummonBossAI2 {

	private static final int SOUL_NPC_ID = 237252;
	private static final int LORDSHIP_SKILL_ID = 22744;
	private static final int LORDSHIP_SKILL_LEVEL = 1;
	private static final int EXPLOSION_SKILL_ID = 22743;
	private static final int EXPLOSION_SKILL_LEVEL = 10;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		SkillEngine.getInstance().getSkill(getOwner(), LORDSHIP_SKILL_ID, LORDSHIP_SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
	}

	@Override
	protected void onFirstAggro() {
		if (getNpcId() != bossNpcId()) {
			return;
		}
		// 你有 15 分钟找到辉煌元素，否则它将逃走。
		// You have 15 minutes to find the Brilliant Elemental before it flees.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_TimeAttack_01, 0);
		// 破碎元素领主即将爆发。聚集在一起分摊伤害。
		// Fractured Elemental Lord is boiling over. Gather together to spread the damage out.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_Boss_Skill_01, 20000);
		// 破碎元素正在积蓄力量。聚集在一起以分摊伤害。
		// The Fractured Elemental is building up power. Gather together to disperse the damage.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_Boss_Skill_02, 40000);
	}

	@Override
	protected void runPhaseTick() {
		// 元素力量即将以毁灭性爆炸释放。
		// A massive blast of elemental power will soon explode with destructive force.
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
		// 辉煌元素未能找到力量焦点而消散。
		// The Brilliant Elemental has failed to find a focus for its power and has faded.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_Teo_T_End_02, 10000);
	}

	/**
	 * 返回仅对该 NPC ID 播放首次受击对白的首领标识。
	 * Returns the boss id that receives the first-aggro dialogue.
	 */
	protected abstract int bossNpcId();
}
