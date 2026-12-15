package com.aionemu.gameserver.ai.instance.darkPoeta;

import com.aionemu.gameserver.ai.AbstractThresholdTransformAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 黑暗波塔的疯狂伤痕，75% 生命值或死亡时转换为替代形态。
 * Crazy Scar in Dark Poeta, transforming into its replacement form at 75% HP or on death.
 */
@AIName("crazy_scar")
public class CrazyScarAI2 extends AbstractThresholdTransformAI2 {

	@Override
	protected int transformedNpcId() {
		return 281116;
	}

	@Override
	protected int transformHpThreshold() {
		return 75;
	}
}
