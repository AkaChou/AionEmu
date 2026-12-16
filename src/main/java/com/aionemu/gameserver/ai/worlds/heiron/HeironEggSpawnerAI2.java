package com.aionemu.gameserver.ai.worlds.heiron;

import java.util.Map;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.GeneralNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;

/**
 * 海洛恩两处受击时概率孵化对应 NPC 并静默死亡的卵。
 * Heiron eggs that hatch a matching NPC on hit with a fixed chance and then die silently.
 */
@AIName("GojiraEgg, klawspawn")
public class HeironEggSpawnerAI2 extends GeneralNpcAI2 {

	private static final int MIN_SPAWN_ROLL = 0;
	private static final int MAX_SPAWN_ROLL = 100;
	private static final int SPAWN_ROLL_THRESHOLD = 10;
	private static final int FIXED_DAMAGE = 1;
	private static final Map<Integer, Integer> HATCHED_NPC_IDS = Map.of(
		700192, 212142,
		700209, 212120);

	@Override
	public boolean canThink() {
		return false;
	}

	/**
	 * 受击处理：当对应 NPC 不存在且命中固定概率时，生成 NPC 并静默死亡。
	 * Attack handler: spawns the NPC when absent and the fixed roll succeeds, then dies silently.
	 */
	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		Integer hatchedNpcId = HATCHED_NPC_IDS.get(getNpcId());
		if (hatchedNpcId == null) {
			return;
		}
		Npc npc = getOwner().getPosition().getWorldMapInstance().getNpc(hatchedNpcId);
		if (npc == null && Rnd.get(MIN_SPAWN_ROLL, MAX_SPAWN_ROLL) < SPAWN_ROLL_THRESHOLD) {
			spawn(hatchedNpcId, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0);
			AI2Actions.dieSilently(this, creature);
		}
	}

	@Override
	public int modifyDamage(int damage) {
		return FIXED_DAMAGE;
	}

	@Override
	protected void handleDied() {
		super.handleDied();
		AI2Actions.deleteOwner(this);
	}
}
