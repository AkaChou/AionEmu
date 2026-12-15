package com.aionemu.gameserver.ai.worlds.brusthonin;

import com.aionemu.gameserver.ai.AbstractThresholdTransformAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 布鲁斯特霍宁的不忠努塔姆，50% 生命值或死亡时转换为替代形态。
 * Unfaithful Ntuamu in Brusthonin, transforming into its replacement form at 50% HP or on death.
 */
@AIName("unfaithfulntuamu")
public class UnfaithfulNtuamuAI2 extends AbstractThresholdTransformAI2 {

	@Override
	protected int transformedNpcId() {
		return 214583;
	}

	@Override
	protected int transformHpThreshold() {
		return 50;
	}
}
