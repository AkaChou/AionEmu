package com.aionemu.gameserver.ai.rvr.elyosWarshipInvasion;

import java.util.List;

import com.aionemu.gameserver.ai.rvr.AbstractWarshipCommanderAI2;

/**
 * 天族战舰入侵指挥官共用的 RvR 编号与四段喊话序列。
 * Shared RvR index and four-shout sequence for Elyos warship invasion commanders.
 */
abstract class AbstractElyosCommanderAI2 extends AbstractWarshipCommanderAI2 {

	private static final List<BattleShout> SHOUTS = List.of(
		battleShout(1501537, 3000),
		battleShout(1501538, 9000),
		battleShout(1501539, 15000),
		battleShout(1501541, 21000));

	@Override
	protected int rvrIndex() {
		return 4;
	}

	@Override
	protected List<BattleShout> battleShouts() {
		return SHOUTS;
	}
}
