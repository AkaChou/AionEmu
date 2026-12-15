package com.aionemu.gameserver.ai.worlds.reshanta.abyssLanding;

import com.aionemu.gameserver.skillengine.SkillEngine;

/**
 * 拥有八档连续 NPC 模板的深渊降临点设施共用死亡积分映射与出生增益流程。
 * Shared death-point mapping and spawn buff flow for Abyss Landing facilities with eight consecutive NPC templates.
 */
abstract class AbstractAbyssLandingFacilityAI2 extends AbstractAbyssLandingStructureAI2 {

	private static final int FIRST_TIER_POINTS = 6000;
	private static final int SECOND_TIER_POINTS = 10000;
	private static final int THIRD_TIER_POINTS = 16000;
	private static final int FOURTH_TIER_POINTS = 30000;
	private static final int GUARDIAN_SANCTUARY_ICON_SKILL_ID = 22781;
	private static final int GUARDIAN_SANCTUARY_FIELD_SKILL_ID = 22783;
	private static final int SPAWN_SKILL_LEVEL = 1;

	/**
	 * 返回该设施八档连续模板的第一个 NPC ID。
	 * Returns the first NPC id of this facility's eight consecutive templates.
	 */
	protected abstract int firstNpcId();

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		applySpawnBuffs();
	}

	@Override
	protected void applyDeathReward(int npcId) {
		int points = deathPoints(npcId);
		if (points > 0) {
			rewardFacility(points);
		}
	}

	/**
	 * 返回指定 NPC 模板的死亡积分，未映射的模板返回 0。
	 * Returns the death points for an NPC template, or 0 when the template is unmapped.
	 */
	protected final int deathPoints(int npcId) {
		return switch (npcId - firstNpcId()) {
			case 0, 1, 2 -> FIRST_TIER_POINTS;
			case 3, 4 -> SECOND_TIER_POINTS;
			case 5, 6 -> THIRD_TIER_POINTS;
			case 7 -> FOURTH_TIER_POINTS;
			default -> 0;
		};
	}

	/**
	 * 出生时施加的增益效果，默认没有。
	 * Applies spawn buffs; none by default.
	 */
	protected void applySpawnBuffs() {
	}

	/**
	 * 施加守卫圣域图标与领域效果。
	 * Applies the Guardian Sanctuary icon and field effects.
	 */
	protected final void applyGuardianSanctuaryBuffs() {
		castSelfSkill(GUARDIAN_SANCTUARY_ICON_SKILL_ID);
		castSelfSkill(GUARDIAN_SANCTUARY_FIELD_SKILL_ID);
	}

	private void castSelfSkill(int skillId) {
		SkillEngine.getInstance().getSkill(getOwner(), skillId, SPAWN_SKILL_LEVEL, getOwner()).useNoAnimationSkill();
	}
}
