package com.aionemu.gameserver.ai.instance.drakenspireDepths;

import com.aionemu.gameserver.ai.AbstractThresholdTransformAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 龙脊深渊的不朽奥里萨，80% 生命值或死亡时生成虚脱的奥里萨任务目标。
 * Immortal Orissan in Drakenspire Depths, spawning the exhausted Orissan quest target at 80% HP or on death.
 */
@AIName("immortal_orissan_quest")
public class ImmortalOrissanAI2 extends AbstractThresholdTransformAI2 {

	@Override
	protected int transformedNpcId() {
		return 237231;
	}

	@Override
	protected int transformHpThreshold() {
		return 80;
	}
}
