package com.aionemu.gameserver.ai.wealhtheowKeep;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 维尔索要塞中立即施放爆炸牺牲技能并按配置自毁的 NPC AI。
 * Wealhtheow Keep NPC AI that immediately casts Explosive Sacrifice and self-destructs on schedule.
 */
@AIName("explosive_sacrifice")
public class ExplosiveSacrificeAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 21760;
	private static final int SKILL_LEVEL = 46;
	private static final int CAST_DELAY_MILLIS = 0;
	private static final int LIFETIME_MILLIS = 5_000;
	private static final boolean IMMOBILE = true;
	private static final boolean DELETE_OWNER_ON_DEATH = true;
	private static final OneShotEffect EFFECT = oneShotEffect(SKILL_ID, SKILL_LEVEL, CAST_DELAY_MILLIS,
		LIFETIME_MILLIS, IMMOBILE, DELETE_OWNER_ON_DEATH);

	@Override
	protected OneShotEffect effect() {
		return EFFECT;
	}
}
