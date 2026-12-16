package com.aionemu.gameserver.ai.beritraInvasion;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 贝里特拉入侵中施放炮弹技能并按配置消失的 NPC AI。
 * Beritra invasion NPC AI that casts Cannon Ball and expires according to its configuration.
 */
@AIName("cannon_ball")
public class CannonBallAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 21709;
	private static final int SKILL_LEVEL = 60;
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
}
