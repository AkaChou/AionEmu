package com.aionemu.gameserver.ai.instance.drakenspireDepths;

import com.aionemu.gameserver.ai.AbstractPeriodicSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 龙脊深渊周期性施放爆炸火焰技能的 NPC 配置。
 * Periodic exploding-flame skill configuration for Drakenspire Depths.
 */
@AIName("exploding_flame")
public class ExplodingFlameAI2 extends AbstractPeriodicSelfSkillAI2 {

	private static final int SKILL_ID = 21516;
	private static final int SKILL_LEVEL = 46;
	private static final int INITIAL_DELAY_MILLIS = 3_000;
	private static final int PERIOD_MILLIS = 8_000;

	@Override
	protected int skillId() {
		return SKILL_ID;
	}

	@Override
	protected int skillLevel() {
		return SKILL_LEVEL;
	}

	@Override
	protected int initialDelayMillis() {
		return INITIAL_DELAY_MILLIS;
	}

	@Override
	protected int periodMillis() {
		return PERIOD_MILLIS;
	}
}
