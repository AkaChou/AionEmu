package com.aionemu.gameserver.ai.worlds.kaldor;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 卡尔多中立即施放火焰爆炸并按配置消失的阿诺哈熔岩 NPC AI。
 * Anoha Lava NPC AI in Kaldor that immediately casts Infernal Flame Explosion and expires on schedule.
 */
@AIName("anoha_lava")
public class AnohaLavaAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 21767;
	private static final int SKILL_LEVEL = 46;
	private static final int CAST_DELAY_MILLIS = 0;
	private static final int LIFETIME_MILLIS = 4_000;
	private static final boolean IMMOBILE = true;
	private static final boolean DELETE_OWNER_ON_DEATH = true;
	private static final OneShotEffect EFFECT = oneShotEffect(SKILL_ID, SKILL_LEVEL, CAST_DELAY_MILLIS,
		LIFETIME_MILLIS, IMMOBILE, DELETE_OWNER_ON_DEATH);

	@Override
	protected OneShotEffect effect() {
		return EFFECT;
	}
}
