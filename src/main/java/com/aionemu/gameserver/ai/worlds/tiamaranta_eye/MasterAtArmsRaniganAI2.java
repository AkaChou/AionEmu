package com.aionemu.gameserver.ai.worlds.tiamaranta_eye;

import com.aionemu.gameserver.ai.AbstractThresholdTransformAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 提亚玛兰塔之眼的军械大师拉尼甘，50% 生命值或死亡时转换为替代形态。
 * Master at Arms Ranigan in Tiamaranta Eye, transforming into its replacement form at 50% HP or on death.
 */
@AIName("Master_At_Arms_Ranigan")
public class MasterAtArmsRaniganAI2 extends AbstractThresholdTransformAI2 {

	@Override
	protected int transformedNpcId() {
		return 218558;
	}

	@Override
	protected int transformHpThreshold() {
		return 50;
	}
}
