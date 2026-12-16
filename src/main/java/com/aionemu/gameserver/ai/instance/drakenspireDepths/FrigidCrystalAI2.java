package com.aionemu.gameserver.ai.instance.drakenspireDepths;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 龙脊深渊中立即施放冰封技能并按配置消失的 NPC AI。
 * NPC AI in Drakenspire Depths that immediately casts Frozen Blur and expires according to its configuration.
 */
@AIName("frigid_crystal")
public class FrigidCrystalAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 21638;
	private static final int SKILL_LEVEL = 46;
	private static final int CAST_DELAY_MILLIS = 0;
	private static final int LIFETIME_MILLIS = 2_500;
	private static final boolean IMMOBILE = true;
	private static final boolean DELETE_OWNER_ON_DEATH = true;
	private static final OneShotEffect EFFECT = oneShotEffect(SKILL_ID, SKILL_LEVEL, CAST_DELAY_MILLIS,
		LIFETIME_MILLIS, IMMOBILE, DELETE_OWNER_ON_DEATH);

	@Override
	protected OneShotEffect effect() {
		return EFFECT;
	}
}
