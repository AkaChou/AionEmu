package com.aionemu.gameserver.ai.instance.pvpArenas;

import com.aionemu.gameserver.ai.AbstractPeriodicSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * Pvp Arenas 副本 NPC AI：Lava Floor（@AIName "lava_floor"），继承 AggressiveNpcAI2。
 * Pvp Arenas instance NPC AI: Lava Floor (@AIName "lava_floor"), extends AggressiveNpcAI2.
 * @author Encom
 */
@AIName("lava_floor")
public class LavaFloorAI2 extends AbstractPeriodicSelfSkillAI2 {

	private static final int SKILL_ID = 20069;
	private static final int SKILL_LEVEL = 1;

	@Override
	protected int skillId() {
		return SKILL_ID;
	}

	@Override
	protected int skillLevel() {
		return SKILL_LEVEL;
	}
}
