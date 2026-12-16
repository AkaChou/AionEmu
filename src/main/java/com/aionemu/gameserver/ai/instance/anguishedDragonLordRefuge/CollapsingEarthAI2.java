package com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 苦痛龙主避难所中施放坍缩大地并按配置消失的 NPC AI。
 * NPC AI in Anguished Dragon Lord Refuge that casts Collapsing Earth and expires according to its configuration.
 */
@AIName("anguished_dragon_lord_refuge_collapsing_earth")
public class CollapsingEarthAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 20172;
	private static final int SKILL_LEVEL = 60;
	private static final int CAST_DELAY_MILLIS = 1_000;
	private static final int LIFETIME_MILLIS = 9_000;
	private static final boolean IMMOBILE = true;
	private static final boolean DELETE_OWNER_ON_DEATH = true;
	private static final OneShotEffect EFFECT = oneShotEffect(SKILL_ID, SKILL_LEVEL, CAST_DELAY_MILLIS,
		LIFETIME_MILLIS, IMMOBILE, DELETE_OWNER_ON_DEATH);

	@Override
	protected OneShotEffect effect() {
		return EFFECT;
	}
}
