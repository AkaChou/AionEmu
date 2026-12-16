package com.aionemu.gameserver.ai.worlds.cygnea;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.poll.AIAnswer;
import com.aionemu.gameserver.ai2.poll.AIAnswers;
import com.aionemu.gameserver.ai2.poll.AIQuestion;

/**
 * 赛格尼亚中施放爆裂技能并按配置消失的爆炸珍珠 NPC AI。
 * Exploding Pearl NPC AI in Cygnea that casts its burst skill and expires according to its configuration.
 */
@AIName("exploding_pearl")
public class ExplodingPearlAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 19937;
	private static final int SKILL_LEVEL = 46;
	private static final int CAST_DELAY_MILLIS = 1_000;
	private static final int LIFETIME_MILLIS = 10_000;
	private static final boolean IMMOBILE = true;
	private static final boolean DELETE_OWNER_ON_DEATH = true;
	private static final OneShotEffect EFFECT = oneShotEffect(SKILL_ID, SKILL_LEVEL, CAST_DELAY_MILLIS,
		LIFETIME_MILLIS, IMMOBILE, DELETE_OWNER_ON_DEATH);

	@Override
	protected OneShotEffect effect() {
		return EFFECT;
	}

	@Override
	protected AIAnswer pollInstance(AIQuestion question) {
		return switch (question) {
			case SHOULD_DECAY, SHOULD_RESPAWN, SHOULD_REWARD -> AIAnswers.NEGATIVE;
			default -> null;
		};
	}
}
