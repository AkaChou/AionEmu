package com.aionemu.gameserver.ai.worlds.panesterra;

import com.aionemu.gameserver.ai.AbstractPassableGateAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * Panesterra 区域神殿门的通行流程。
 * Passage flow for a temple gate in Panesterra.
 */
@AIName("Temple_Gate")
public class TempleGateAI2 extends AbstractPassableGateAI2 {

	private static final int REQUIRED_LEVEL = 65;
	private static final double TRAVEL_DISTANCE = 18.0D;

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
		return false;
	}
}
