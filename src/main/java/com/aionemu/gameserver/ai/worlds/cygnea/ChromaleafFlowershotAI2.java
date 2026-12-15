package com.aionemu.gameserver.ai.worlds.cygnea;

import java.util.List;

import com.aionemu.gameserver.ai.AbstractShortCycleSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * 锡格尼亚区域花冠射手的黑暗领主祝福与爆炸珍珠周期生成流程。
 * Dark Lord's Blessing and periodic Exploding Pearl spawning for Chromaleaf Flowershot in Cygnea.
 */
@AIName("chromaleaf_flowershot")
public class ChromaleafFlowershotAI2 extends AbstractShortCycleSummonBossAI2 {

	private static final int DARK_LORD_BLESSING_SKILL_ID = 22664;
	private static final int DARK_LORD_BLESSING_SKILL_LEVEL = 1;
	private static final int EXPLODING_PEARL_NPC_ID = 235964;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		useBossSkill(DARK_LORD_BLESSING_SKILL_ID, DARK_LORD_BLESSING_SKILL_LEVEL);
	}

	@Override
	protected void runPhaseTick() {
		spawnPhaseHelpers(this::spawnExplodingPearl);
	}

	private void spawnExplodingPearl(Player player) {
		spawnPhaseHelperAtPlayer(player, EXPLODING_PEARL_NPC_ID);
	}

	@Override
	protected List<Integer> phaseHelperNpcIds() {
		return List.of(EXPLODING_PEARL_NPC_ID);
	}

	@Override
	protected boolean cancelsPhaseTaskBeforeHelperCleanup() {
		return false;
	}
}
