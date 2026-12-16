package com.aionemu.gameserver.ai.instance.pvpArenas;

import java.util.Set;

import com.aionemu.gameserver.ai2.AIName;

/**
 * PvP 竞技场中使用后给予诅咒并重新刷新的遗物。
 * PvP arena relic that applies a curse and schedules its next respawn after use.
 */
@AIName("cursed_relics")
public class CursedRelicsAI2 extends AbstractRelicsAI2 {

	private static final Set<Integer> RESPAWN_NPC_IDS = Set.of(701174, 701188, 701202, 701835);

	@Override
	protected Set<Integer> respawnNpcIds() {
		return RESPAWN_NPC_IDS;
	}
}
