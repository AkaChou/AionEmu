package com.aionemu.gameserver.ai.instance.pvpArenas;

import com.aionemu.gameserver.ai.AbstractPeriodicSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * Pvp Arenas 副本 NPC AI：Crater（@AIName "crater"），继承 AggressiveNpcAI2。
 * Pvp Arenas instance NPC AI: Crater (@AIName "crater"), extends AggressiveNpcAI2.
 * @author Encom
 */
@AIName("crater")
public class CraterAI2 extends AbstractPeriodicSelfSkillAI2 {

	private static final int SKILL_ID = 20070;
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
