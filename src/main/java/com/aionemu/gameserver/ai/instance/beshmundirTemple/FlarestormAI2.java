package com.aionemu.gameserver.ai.instance.beshmundirTemple;

import com.aionemu.gameserver.ai.AbstractShortCycleSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * 贝斯穆恩迪尔神殿炎风暴的湮灭之球与灾厄周期生成流程。
 * Orb of Annihilation and periodic Calamity spawning flow for Flarestorm in Beshmundir Temple.
 */
@AIName("flarestorm")
public class FlarestormAI2 extends AbstractShortCycleSummonBossAI2 {

	private static final int ORB_OF_ANNIHILATION_SKILL_ID = 18911;
	private static final int ORB_OF_ANNIHILATION_SKILL_LEVEL = 1;
	private static final int CALAMITY_NPC_ID = 281646;

	@Override
	protected void runPhaseTick() {
		useBossSkill(ORB_OF_ANNIHILATION_SKILL_ID, ORB_OF_ANNIHILATION_SKILL_LEVEL);
		spawnPhaseHelpers(4, 1, this::spawnCalamity);
	}

	private void spawnCalamity(Player player) {
		spawnPhaseHelperAtPlayer(player, CALAMITY_NPC_ID);
	}
}
