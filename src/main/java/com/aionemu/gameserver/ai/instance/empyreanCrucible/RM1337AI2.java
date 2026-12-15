package com.aionemu.gameserver.ai.instance.empyreanCrucible;

import com.aionemu.gameserver.ai.AbstractShortCycleSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * 天界试炼场 RM1337 的首击、周期技能和火花生成流程。
 * First-aggro, periodic-skill and Sparks spawning flow for RM1337 in Empyrean Crucible.
 */
@AIName("rm_1337")
public class RM1337AI2 extends AbstractShortCycleSummonBossAI2 {

	private static final int FIRST_AGGRO_MESSAGE_ID = 1500229;
	private static final int PERIODIC_MESSAGE_ID = 1500230;
	private static final int DEATH_MESSAGE_ID = 1500231;
	private static final int PERIODIC_SKILL_ID = 19551;
	private static final int PERIODIC_SKILL_LEVEL = 10;
	private static final int SPARKS_NPC_ID = 282373;

	@Override
	protected void onFirstAggro() {
		sendBossMessage(FIRST_AGGRO_MESSAGE_ID);
	}

	@Override
	protected void runPhaseTick() {
		cancelCurrentSkill();
		sendBossMessage(PERIODIC_MESSAGE_ID);
		useBossSkill(PERIODIC_SKILL_ID, PERIODIC_SKILL_LEVEL);
		spawnPhaseHelpers(6, 1, this::spawnSparks);
	}

	private void spawnSparks(Player player) {
		spawnPhaseHelperAtPlayer(player, SPARKS_NPC_ID);
	}

	@Override
	protected void onPhaseDied() {
		sendBossMessage(DEATH_MESSAGE_ID);
	}
}
