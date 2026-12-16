package com.aionemu.gameserver.ai.instance.bastionOfSouls;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 灵魂堡垒中施放大火并按配置消失的 NPC AI。
 * NPC AI in Bastion of Souls that casts Earthen Fire and expires according to its configuration.
 */
@AIName("IDAb1_Ere_Smigol_Area")
public class EarthenFireAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 17655;
	private static final int SKILL_LEVEL = 60;
	private static final int CAST_DELAY_MILLIS = 1_000;
	private static final int LIFETIME_MILLIS = 10_000;
	private static final boolean IMMOBILE = true;
	private static final boolean DELETE_OWNER_ON_DEATH = false;
	private static final OneShotEffect EFFECT = oneShotEffect(SKILL_ID, SKILL_LEVEL, CAST_DELAY_MILLIS,
		LIFETIME_MILLIS, IMMOBILE, DELETE_OWNER_ON_DEATH);

	@Override
	protected OneShotEffect effect() {
		return EFFECT;
	}
}
