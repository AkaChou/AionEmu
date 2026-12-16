package com.aionemu.gameserver.ai.instance.fireTemple;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 火之神殿中施放逆风技能并按配置消失的 NPC AI。
 * Fire Temple NPC AI that casts Strong Contrary Wind and expires according to its configuration.
 */
@AIName("stickytrap")
public class StickyTrapAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 16675;
	private static final int SKILL_LEVEL = 10;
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
