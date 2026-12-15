package com.aionemu.gameserver.ai.instance.drakenseerLair;

import com.aionemu.gameserver.ai.AbstractPeriodicSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * Drakenseer Lair 副本 NPC AI：Akhal The Oracle（@AIName "IDF6_Dragon_Messenger_69_Ah"），继承 AbstractPeriodicSummonBossAI2。
 * Drakenseer Lair instance NPC AI: Akhal The Oracle (@AIName "IDF6_Dragon_Messenger_69_Ah"), extends AbstractPeriodicSummonBossAI2.
 * @author Rinzler
 * @author Ranastic (Encom)
 */
@AIName("IDF6_Dragon_Messenger_69_Ah")
public class Akhal_The_OracleAI2 extends AbstractPeriodicSummonBossAI2 {
	private static final int STONE_SKIN_SKILL_ID = 22772;
	private static final int STONE_SKIN_SKILL_LEVEL = 60;
	private static final int[] SUMMON_NPC_IDS = {220452, 220453};

	@Override
	protected void runPhaseTick() {
		SkillEngine.getInstance().getSkill(getOwner(), STONE_SKIN_SKILL_ID,
			STONE_SKIN_SKILL_LEVEL, getOwner()).useNoAnimationSkill();
		spawnPhaseHelpers(this::spawnDarkMessengerAssaulter);
	}

	private void spawnDarkMessengerAssaulter(Player player) {
		spawnRandomPhaseHelperAtPlayer(player, SUMMON_NPC_IDS);
	}

	@Override
	protected void deletePhaseHelpers(WorldMapInstance instance) {
		for (int npcId : SUMMON_NPC_IDS) {
			deleteNpcs(instance.getNpcs(npcId));
		}
	}
}
