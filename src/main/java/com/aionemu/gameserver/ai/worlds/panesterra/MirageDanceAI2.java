package com.aionemu.gameserver.ai.worlds.panesterra;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 潘斯特拉中激活后施放海市蜃楼之舞的神器。
 * Panesterra artifact that casts Mirage Dance after activation.
 */
@AIName("mirage_dance")
public class MirageDanceAI2 extends AbstractPanesterraArtifactAI2 {

	private static final int SKILL_ID = 21746;

	@Override
	protected int skillId() {
		return SKILL_ID;
	}
}
