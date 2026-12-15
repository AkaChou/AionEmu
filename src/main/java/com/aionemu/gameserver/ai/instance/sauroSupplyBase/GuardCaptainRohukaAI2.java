package com.aionemu.gameserver.ai.instance.sauroSupplyBase;

import com.aionemu.gameserver.ai.AbstractVenomStageBossAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 索罗补给基地的洛胡卡守卫队长，出生时施加布里特拉之加护。
 * Guard Captain Rohuka in Sauro Supply Base, gaining Beritra's Favor on spawn.
 */
@AIName("guard_captain_rohuka")
public class GuardCaptainRohukaAI2 extends AbstractVenomStageBossAI2 {

	private static final int SPAWN_FAVOR_LEVEL = 1;

	@Override
	protected void applySpawnBuffs() {
		castSelfSkill(BERITRA_FAVOR_SKILL_ID, SPAWN_FAVOR_LEVEL);
	}
}
