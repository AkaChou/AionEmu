package com.aionemu.gameserver.ai.instance.pvpArenas;

import java.util.Set;

import com.aionemu.gameserver.ai2.AIName;

/**
 * PvP 竞技场中使用后给予祝福并重新刷新的遗物。
 * PvP arena relic that grants a blessing and schedules its next respawn after use.
 */
@AIName("blessed_relics")
public class BlessedRelicsAI2 extends AbstractRelicsAI2 {

	private static final Set<Integer> RESPAWN_NPC_IDS = Set.of(701173, 701187, 701201, 701834);

	@Override
	protected Set<Integer> respawnNpcIds() {
		return RESPAWN_NPC_IDS;
	}
}
