package com.aionemu.gameserver.ai.worlds.panesterra;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 潘斯特拉中激活后施放混乱之风的神器。
 * Panesterra artifact that casts Chaos Wind after activation.
 */
@AIName("chaos_wind")
public class ChaosWindAI2 extends AbstractPanesterraArtifactAI2 {

	private static final int SKILL_ID = 21747;

	@Override
	protected int skillId() {
		return SKILL_ID;
	}
}
