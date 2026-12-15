package com.aionemu.gameserver.ai.worlds.levinshor;

import com.aionemu.gameserver.ai.AbstractShortCycleSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 莱文绍区域残忍拉米亚的首击、周期技能与死亡喊话流程。
 * First-aggro, periodic-skill and death-dialogue flow for Cruel Lamia in Levinshor.
 */
@AIName("cruel_lamia")
public class CruelLamiaAI2 extends AbstractShortCycleSummonBossAI2 {

	private static final int FIRST_AGGRO_MESSAGE_ID = 1500229;
	private static final int PERIODIC_MESSAGE_ID = 1500230;
	private static final int DEATH_MESSAGE_ID = 1500231;
	private static final int PERIODIC_SKILL_ID = 19551;
	private static final int PERIODIC_SKILL_LEVEL = 60;

	@Override
	protected void onFirstAggro() {
		sendBossMessage(FIRST_AGGRO_MESSAGE_ID);
	}

	@Override
	protected void runPhaseTick() {
		cancelCurrentSkill();
		sendBossMessage(PERIODIC_MESSAGE_ID);
		useBossSkill(PERIODIC_SKILL_ID, PERIODIC_SKILL_LEVEL);
	}

	@Override
	protected void onPhaseDied() {
		sendBossMessage(DEATH_MESSAGE_ID);
	}
}
