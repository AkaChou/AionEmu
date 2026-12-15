package com.aionemu.gameserver.ai.worlds.cygnea;

import com.aionemu.gameserver.ai.worlds.AbstractBalaureaBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.skillengine.SkillEngine;

/**
 * Cygnea 奥瑞利安·达达尔的出生祝福与公共阶段流程。
 * Spawn blessing and shared phase flow for Aurelian Dadar in Cygnea.
 */
@AIName("aurelian_dadar")
public class AurelianDadarAI2 extends AbstractBalaureaBossAI2 {

	private static final int DARK_LORD_BLESSING_SKILL_ID = 22664;

	@Override
	protected void onSpawnedEncounter() {
		// 黑暗之主的祝福 / Dark Lord's Blessing.
		SkillEngine.getInstance().getSkill(getOwner(), DARK_LORD_BLESSING_SKILL_ID, 1, getOwner()).useNoAnimationSkill();
	}
}
