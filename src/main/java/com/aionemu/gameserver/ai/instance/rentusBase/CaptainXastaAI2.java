package com.aionemu.gameserver.ai.instance.rentusBase;

import com.aionemu.gameserver.ai.AbstractPeriodicSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * Rentus Base 夏斯塔队长的治疗、增援召唤和死亡通告流程。
 * Healing, reinforcement summon and death notice flow for Captain Xasta in Rentus Base.
 */
@AIName("captain_xasta")
public class CaptainXastaAI2 extends AbstractPeriodicSummonBossAI2 {

	private static final int INHIBITOR_SIKAR_NPC_ID = 282604;
	private static final int MANA_TREATMENT_SKILL_ID = 19729;
	private static final int SKILL_LEVEL = 60;
	private static final int ENGAGEMENT_MESSAGE_ID = 1500388;
	private static final int PHASE_MESSAGE_ID = 1500392;
	private static final int FIRST_DEATH_MESSAGE_ID = 1500390;
	private static final int SECOND_DEATH_MESSAGE_ID = 1500391;
	private static final int PLAYERS_FOR_RANDOM_SIKARS = 6;
	private static final int MINIMUM_RANDOM_SIKARS = 1;

	@Override
	protected int phaseHealthPercent() {
		return 90;
	}

	@Override
	protected void onFirstAggro() {
		sendMessage(ENGAGEMENT_MESSAGE_ID);
	}

	@Override
	protected void runPhaseTick() {
		SkillEngine.getInstance().getSkill(getOwner(), MANA_TREATMENT_SKILL_ID, SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
		sendMessage(PHASE_MESSAGE_ID);
		spawnPhaseHelpers(PLAYERS_FOR_RANDOM_SIKARS, MINIMUM_RANDOM_SIKARS, this::spawnInhibitorSikar);
	}

	private void spawnInhibitorSikar(Player player) {
		spawnPhaseHelperAtPlayer(player, INHIBITOR_SIKAR_NPC_ID);
	}

	@Override
	protected void deletePhaseHelpers(WorldMapInstance instance) {
		deleteNpcs(instance.getNpcs(INHIBITOR_SIKAR_NPC_ID));
	}

	@Override
	protected boolean cancelsPhaseTaskBeforeHelperCleanup() {
		return false;
	}

	@Override
	protected void onPhaseDied() {
		sendMessage(FIRST_DEATH_MESSAGE_ID);
		sendMessage(SECOND_DEATH_MESSAGE_ID);
	}

	@Override
	protected boolean resetsFirstAggroOnBackHome() {
		return true;
	}

	private void sendMessage(int messageId) {
		NpcShoutsService.getInstance().sendMsg(getOwner(), messageId, getObjectId(), 0, 0);
	}
}
