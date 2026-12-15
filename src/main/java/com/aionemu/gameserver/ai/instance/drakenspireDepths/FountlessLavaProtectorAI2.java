package com.aionemu.gameserver.ai.instance.drakenspireDepths;

import com.aionemu.gameserver.ai.AbstractThresholdTransformAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 龙脊深渊的无泉熔岩守卫，30% 生命值或死亡时转换并安排原 NPC 重生。
 * Fountless Lava Protector in Drakenspire Depths, transforming at 30% HP or on death and scheduling the
 * original NPC to respawn.
 */
@AIName("fountless_lava_protector")
public class FountlessLavaProtectorAI2 extends AbstractThresholdTransformAI2 {

	@Override
	protected int transformedNpcId() {
		return 236227;
	}

	@Override
	protected int transformHpThreshold() {
		return 30;
	}

	@Override
	protected boolean respawnsOwner() {
		return true;
	}
}
