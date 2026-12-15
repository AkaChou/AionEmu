package com.aionemu.gameserver.ai.instance.darkPoeta;

import java.util.List;

import com.aionemu.gameserver.ai.AbstractShortCycleSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * 黑暗诗人副本发电机的电击与五种发电机核心周期生成流程。
 * Electrocution and periodic spawning of the five generator cores in Dark Poeta.
 */
@AIName("power_generator")
public class PowerGeneratorAI2 extends AbstractShortCycleSummonBossAI2 {

	private static final int ELECTROCUTION_SKILL_ID = 18126;
	private static final int ELECTROCUTION_SKILL_LEVEL = 46;
	private static final int CORE_SPAWN_DELAY_MILLIS = 1000;
	private static final int[] CORE_NPC_IDS = {281088, 281089, 281090, 281091, 281092};

	@Override
	protected void runPhaseTick() {
		useBossSkill(ELECTROCUTION_SKILL_ID, ELECTROCUTION_SKILL_LEVEL);
		spawnPhaseHelpers(this::spawnGeneratorCore);
	}

	private void spawnGeneratorCore(Player player) {
		spawnRandomPhaseHelperAtPlayerWithDelay(player, CORE_SPAWN_DELAY_MILLIS, CORE_NPC_IDS);
	}

	@Override
	protected List<Integer> phaseHelperNpcIds() {
		return List.of(281088, 281089, 281090, 281091, 281092);
	}

	@Override
	protected boolean cancelsPhaseTaskBeforeHelperCleanup() {
		return false;
	}
}
