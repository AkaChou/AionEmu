package com.aionemu.gameserver.ai.instance.engulfedOphidanBridge;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 被吞没的奥菲丹桥中先启动存活计时、再施放炸弹技能的 NPC AI。
 * Engulfed Ophidan Bridge NPC AI that starts its lifetime timer before casting its bomb skill.
 */
@AIName("Ophidan_Bomb")
public class OphidanBombAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 21709;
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

	@Override
	protected void castAndScheduleLifetime() {
		scheduleLifetime();
		castSelfSkill();
	}
}
