package com.aionemu.gameserver.ai.instance.drakenspireDepths;

import com.aionemu.gameserver.ai.AbstractThresholdTransformAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 龙脊深渊的无泉热风守卫，30% 生命值或死亡时转换并安排原 NPC 重生。
 * Fountless Heatvent Protector in Drakenspire Depths, transforming at 30% HP or on death and scheduling the
 * original NPC to respawn.
 */
@AIName("fountless_heatvent_protector")
public class FountlessHeatventProtectorAI2 extends AbstractThresholdTransformAI2 {

	@Override
	protected int transformedNpcId() {
		return 236228;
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
