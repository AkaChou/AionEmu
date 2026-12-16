package com.aionemu.gameserver.ai.instance.rentusBase;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 伦图斯基地中施放束缚咒并按配置消失的 NPC AI。
 * Rentus Base NPC AI that casts Restraint Charm and expires according to its configuration.
 */
@AIName("xastatrap")
public class XastaTrapAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 19922;
	private static final int SKILL_LEVEL = 60;
	private static final int CAST_DELAY_MILLIS = 1_000;
	private static final int LIFETIME_MILLIS = 15_000;
	private static final boolean IMMOBILE = true;
	private static final boolean DELETE_OWNER_ON_DEATH = true;
	private static final OneShotEffect EFFECT = oneShotEffect(SKILL_ID, SKILL_LEVEL, CAST_DELAY_MILLIS,
		LIFETIME_MILLIS, IMMOBILE, DELETE_OWNER_ON_DEATH);

	@Override
	protected OneShotEffect effect() {
		return EFFECT;
	}
}
