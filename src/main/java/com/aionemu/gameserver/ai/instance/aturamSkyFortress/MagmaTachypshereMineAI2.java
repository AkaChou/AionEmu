package com.aionemu.gameserver.ai.instance.aturamSkyFortress;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 阿图拉姆空中要塞中施放岩浆爆破并按配置消失的 NPC AI。
 * Aturam Sky Fortress NPC AI that casts Magma Tachypshere Mine and expires according to its configuration.
 */
@AIName("magma_mine")
public class MagmaTachypshereMineAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 21804;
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
