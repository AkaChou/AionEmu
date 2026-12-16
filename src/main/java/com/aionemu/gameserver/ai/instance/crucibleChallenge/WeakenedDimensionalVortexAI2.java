package com.aionemu.gameserver.ai.instance.crucibleChallenge;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 试炼挑战中施放次元旋涡并按配置消失的 NPC AI。
 * Crucible Challenge NPC AI that casts Dimensional Vortex and expires according to its configuration.
 */
@AIName("weakened_dimensional_vortex")
public class WeakenedDimensionalVortexAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 19570;
	private static final int SKILL_LEVEL = 46;
	private static final int CAST_DELAY_MILLIS = 1_000;
	private static final int LIFETIME_MILLIS = 15_000;
	private static final boolean IMMOBILE = false;
	private static final boolean DELETE_OWNER_ON_DEATH = true;
	private static final OneShotEffect EFFECT = oneShotEffect(SKILL_ID, SKILL_LEVEL, CAST_DELAY_MILLIS,
		LIFETIME_MILLIS, IMMOBILE, DELETE_OWNER_ON_DEATH);

	@Override
	protected OneShotEffect effect() {
		return EFFECT;
	}
}
