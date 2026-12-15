package com.aionemu.gameserver.ai.siege;

import com.aionemu.gameserver.ai.AbstractPassableGateAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 攻城战期间可由高等级玩家穿过并会被摧毁的城门。
 * Castle gate that high-level players may pass through and that broadcasts its destruction during sieges.
 */
@AIName("castle_gate")
public class CastleGateAI2 extends AbstractPassableGateAI2 {

	private static final int REQUIRED_LEVEL = 45;
	private static final double TRAVEL_DISTANCE = 10.0D;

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
