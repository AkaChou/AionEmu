package com.aionemu.gameserver.ai.instance.beshmundirTemple;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 巴什蒙迪尔神殿中施放束缚技能、消失并重新安排刷新的 NPC AI。
 * Beshmundir Temple NPC AI that casts its root skill, disappears and schedules its next respawn.
 */
@AIName("Explosive_Root")
public class ExplosiveRootAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 18900;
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
