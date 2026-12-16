package com.aionemu.gameserver.ai.instance.pvpArenas;

import com.aionemu.gameserver.ai.AbstractPeriodicSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * Pvp Arenas 副本 NPC AI：Aether Vortex（@AIName "aether_vortex"），继承 AggressiveNpcAI2。
 * Pvp Arenas instance NPC AI: Aether Vortex (@AIName "aether_vortex"), extends AggressiveNpcAI2.
 * @author Encom
 */
@AIName("aether_vortex")
public class AetherVortexAI2 extends AbstractPeriodicSelfSkillAI2 {

	private static final int SKILL_ID = 20059;
	private static final int SKILL_LEVEL = 60;

	@Override
	protected int skillId() {
		return SKILL_ID;
	}

	@Override
	protected int skillLevel() {
		return SKILL_LEVEL;
	}
}
