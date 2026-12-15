package com.aionemu.gameserver.ai.instance.contaminedUnderpath;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;

/**
 * Contamined Underpath 副本 NPC AI：MAAD S（@AIName "maad_s"），继承 AggressiveNpcAI2。
 * Contamined Underpath instance NPC AI: MAAD S (@AIName "maad_s"), extends AggressiveNpcAI2.
 *
 * @author Encom
 */
@AIName("maad_s")
public class MAAD_SAI2 extends AggressiveNpcAI2 {
	private static final int SPAWN_COUNT = 6;
	private static final int MIN_SPAWN_DISTANCE = 1;
	private static final int MAX_SPAWN_DISTANCE = 5;

	private final boolean canThink = true;

	@Override
	public boolean canThink() {
		return canThink;
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
	}

	@Override
	protected void handleDied() {
		if (getNpcId() == 245575 || getNpcId() == 248525) {
			//MAAD-S.
			//IDEvent_Def_ZombieKing_65.
			spawnMAD99SCore(246352);
		}
		super.handleDied();
	}

	/**
	 * 死亡后在附近随机生成 6 个 MAD99S 核心。
	 * Spawn 6 MAD99S cores at random nearby positions on death.
	 *
	 * @param npcId 核心 NPC ID / core NPC ID
	 */
	private void spawnMAD99SCore(int npcId) {
		for (int i = 0; i < SPAWN_COUNT; i++) {
			spawnAtRandomDirection(npcId, Rnd.get(MIN_SPAWN_DISTANCE, MAX_SPAWN_DISTANCE));
		}
	}
}
