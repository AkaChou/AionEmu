package com.aionemu.gameserver.ai.worlds.tiamaranta_eye;

import com.aionemu.gameserver.ai.AbstractThresholdTransformAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 提亚玛兰塔之眼的助手伊拉纳提，50% 生命值或死亡时转换为替代形态。
 * Aide Iranati in Tiamaranta Eye, transforming into its replacement form at 50% HP or on death.
 */
@AIName("Aide_Iranati")
public class AideIranatiAI2 extends AbstractThresholdTransformAI2 {

	@Override
	protected int transformedNpcId() {
		return 218555;
	}

	@Override
	protected int transformHpThreshold() {
		return 50;
	}
}
