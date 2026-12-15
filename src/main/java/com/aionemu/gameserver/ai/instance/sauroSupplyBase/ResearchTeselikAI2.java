package com.aionemu.gameserver.ai.instance.sauroSupplyBase;

import com.aionemu.gameserver.ai.AbstractTyrhundSummonerAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 索罗补给基地的研究员特塞利克，出生时施加布里特拉之加护。
 * Research Teselik in Sauro Supply Base, gaining Beritra's Favor on spawn.
 */
@AIName("research_teselik")
public class ResearchTeselikAI2 extends AbstractTyrhundSummonerAI2 {

	private static final int SPAWN_FAVOR_LEVEL = 1;

	@Override
	protected void applySpawnBuffs() {
		castSelfSkill(BERITRA_FAVOR_SKILL_ID, SPAWN_FAVOR_LEVEL);
	}

	@Override
	protected SpawnPoint firstTyrhundSpawn() {
		return spawnPoint(482.25043f, 337.24167f, 181.71579f, (byte) 30);
	}

	@Override
	protected SpawnPoint secondTyrhundSpawn() {
		return spawnPoint(476.00104f, 337.45627f, 181.71579f, (byte) 30);
	}
}
