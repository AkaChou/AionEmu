package com.aionemu.gameserver.ai.instance.dredgionDefense;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 德雷得奇安防御战中施放炸弹技能、消失并重新安排刷新的 NPC AI。
 * Dredgion Defense NPC AI that casts its bomb skill, disappears and schedules its next respawn.
 */
@AIName("Eresukigal_Bomb")
public class EresukigalBombAI2 extends AbstractOneShotSelfSkillAI2 {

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
	protected void deleteAfterLifetime() {
		super.deleteAfterLifetime();
		AI2Actions.scheduleRespawn(this);
	}
}
