package com.aionemu.gameserver.ai.instance.cradleOfEternity;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 永恒摇篮中施放提芬污染物并按配置消失的 NPC AI。
 * NPC AI in Cradle of Eternity that casts Typhon's Pollutant and expires according to its configuration.
 */
@AIName("Fiery_Typhon")
public class FieryTyphonAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 23035;
	private static final int SKILL_LEVEL = 60;
	private static final int CAST_DELAY_MILLIS = 0;
	private static final int LIFETIME_MILLIS = 10_000;
	private static final boolean IMMOBILE = true;
	private static final boolean DELETE_OWNER_ON_DEATH = false;
	private static final OneShotEffect EFFECT = oneShotEffect(SKILL_ID, SKILL_LEVEL, CAST_DELAY_MILLIS,
		LIFETIME_MILLIS, IMMOBILE, DELETE_OWNER_ON_DEATH);

	@Override
	protected OneShotEffect effect() {
		return EFFECT;
	}
}
