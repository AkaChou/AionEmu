package com.aionemu.gameserver.ai.instance.crucibleChallenge;

import com.aionemu.gameserver.ai.AbstractKaligaAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 至高试炼场挑战副本的不义者卡利加 AI，使用挑战版周期喊话。
 * Kaliga the Unjust AI for Crucible Challenge, using the challenge periodic shout.
 * @author Encome
 */
@AIName("crucible_challenge_kaliga_the_unjust")
public class KaligaTheUnjustAI2 extends AbstractKaligaAI2 {

	private static final int PERIODIC_MESSAGE_ID = 1500175;
	private static final int BLOODWING_NPC_ID = 217112;

	@Override
	protected int periodicMessageId() {
		return PERIODIC_MESSAGE_ID;
	}

	@Override
	protected int bloodwingNpcId() {
		return BLOODWING_NPC_ID;
	}
}
