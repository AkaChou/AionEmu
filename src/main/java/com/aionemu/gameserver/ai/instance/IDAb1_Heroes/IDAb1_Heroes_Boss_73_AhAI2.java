package com.aionemu.gameserver.ai.instance.IDAb1_Heroes;

import com.aionemu.gameserver.ai.AbstractPeriodicSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * ID Ab1 Heroes 副本 NPC AI：ID Ab1 Heroes Boss 73 Ah（@AIName "IDAb1_Heroes_Boss_73_Ah"），继承 AbstractPeriodicSummonBossAI2。
 * ID Ab1 Heroes instance NPC AI: ID Ab1 Heroes Boss 73 Ah (@AIName "IDAb1_Heroes_Boss_73_Ah"), extends AbstractPeriodicSummonBossAI2.
 * @author Rinzler
 * @author Ranastic (Encom)
 */
@AIName("IDAb1_Heroes_Boss_73_Ah")
public class IDAb1_Heroes_Boss_73_AhAI2 extends AbstractPeriodicSummonBossAI2 {
	private static final int SHIELD_SUMMON_SKILL_ID = 18100;
	private static final int SHIELD_SUMMON_SKILL_LEVEL = 60;
	private static final int[] SUMMON_NPC_IDS = {248026, 248027, 248028, 248029};

	@Override
	protected void runPhaseTick() {
		SkillEngine.getInstance().getSkill(getOwner(), SHIELD_SUMMON_SKILL_ID,
			SHIELD_SUMMON_SKILL_LEVEL, getOwner()).useNoAnimationSkill();
		spawnPhaseHelpers(this::spawnSummon);
	}

	private void spawnSummon(Player player) {
		spawnRandomPhaseHelperAtPlayer(player, SUMMON_NPC_IDS);
	}

	@Override
	protected void deletePhaseHelpers(WorldMapInstance instance) {
		for (int npcId : SUMMON_NPC_IDS) {
			deleteNpcs(instance.getNpcs(npcId));
		}
	}
}
