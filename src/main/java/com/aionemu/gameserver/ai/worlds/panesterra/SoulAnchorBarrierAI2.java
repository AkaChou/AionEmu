package com.aionemu.gameserver.ai.worlds.panesterra;

import com.aionemu.gameserver.ai.AbstractPassableGateAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * Panesterra 区域灵魂锚点屏障的通行与摧毁流程。
 * Passage and destruction flow for a Soul Anchor Barrier in Panesterra.
 */
@AIName("Soul_Anchor_Barrier")
public class SoulAnchorBarrierAI2 extends AbstractPassableGateAI2 {

	private static final int REQUIRED_LEVEL = 65;
	private static final double TRAVEL_DISTANCE = 35.0D;

	@Override
	protected int requiredLevel() {
		return REQUIRED_LEVEL;
	}

	@Override
	protected double travelDistance() {
		return TRAVEL_DISTANCE;
	}

	@Override
	protected boolean broadcastsDestruction() {
		return true;
	}
}
