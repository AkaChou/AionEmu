package com.aionemu.gameserver.ai.instance.tiamatStronghold;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 提亚马特要塞中施放重力削减并按配置消失的 NPC AI。
 * Tiamat Stronghold NPC AI that casts Gravity Reduction and expires according to its configuration.
 */
@AIName("blackhole")
public class BlackHoleAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 20738;
	private static final int SKILL_LEVEL = 1;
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
