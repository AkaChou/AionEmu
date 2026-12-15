package com.aionemu.gameserver.ai.worlds.tiamaranta_eye;

import com.aionemu.gameserver.ai.AbstractThresholdTransformAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 提亚玛兰塔之眼的 60 级命名龙族西卡拉，50% 生命值或死亡时转换为替代形态。
 * Level 60 named Drakan Sikara in Tiamaranta Eye, transforming into its replacement form at 50% HP or on death.
 */
@AIName("TDown_M_Drakan_Sikara_Named_60_Ae")
public class DrakanSikaraNamed60AI2 extends AbstractThresholdTransformAI2 {

	@Override
	protected int transformedNpcId() {
		return 249102;
	}

	@Override
	protected int transformHpThreshold() {
		return 50;
	}
}
