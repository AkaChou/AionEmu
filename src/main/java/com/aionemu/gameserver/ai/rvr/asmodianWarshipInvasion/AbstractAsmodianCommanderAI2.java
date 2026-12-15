package com.aionemu.gameserver.ai.rvr.asmodianWarshipInvasion;

import java.util.List;

import com.aionemu.gameserver.ai.rvr.AbstractWarshipCommanderAI2;

/**
 * 魔族战舰入侵指挥官共用的 RvR 编号与四段喊话序列。
 * Shared RvR index and four-shout sequence for Asmodian warship invasion commanders.
 */
abstract class AbstractAsmodianCommanderAI2 extends AbstractWarshipCommanderAI2 {

	private static final List<BattleShout> SHOUTS = List.of(
		battleShout(1501534, 3000),
		battleShout(1501535, 9000),
		battleShout(1501536, 15000),
		battleShout(1501540, 21000));

	@Override
	protected int rvrIndex() {
		return 3;
	}

	@Override
	protected List<BattleShout> battleShouts() {
		return SHOUTS;
	}
}
