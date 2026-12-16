package com.aionemu.gameserver.ai.worlds.reshanta.abyssLanding;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.skillengine.SkillEngine;

/**
 * 阿比斯降临中出生时施加守护圣所图标与力场、死亡后删除自身的 NPC。
 * Abyss Landing NPC that applies the Guardian Sanctuary icon and field on spawn and deletes itself on death.
 */
@AIName("harbinger_protection_icon, redemption_protection_icon")
public class AbyssLandingProtectionIconAI2 extends AggressiveNpcAI2 {

	private static final int SANCTUARY_ICON_SKILL_ID = 22781;
	private static final int SANCTUARY_FIELD_SKILL_ID = 22783;
	private static final int SELF_SKILL_LEVEL = 1;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		SkillEngine.getInstance().getSkill(getOwner(), SANCTUARY_ICON_SKILL_ID, SELF_SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
		SkillEngine.getInstance().getSkill(getOwner(), SANCTUARY_FIELD_SKILL_ID, SELF_SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

	@Override
	protected void handleDied() {
		super.handleDied();
		AI2Actions.deleteOwner(this);
	}
}
