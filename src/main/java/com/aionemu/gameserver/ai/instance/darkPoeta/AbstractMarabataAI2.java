package com.aionemu.gameserver.ai.instance.darkPoeta;

import java.util.List;

import com.aionemu.gameserver.ai.AbstractShortCycleSummonBossAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * 黑暗诗人三种马拉巴塔首领共用的半血触发、随从生成和死亡清理流程。
 * Shared half-health trigger, companion spawning and death cleanup for the three Marabata bosses in Dark Poeta.
 */
public abstract class AbstractMarabataAI2 extends AbstractShortCycleSummonBossAI2 {

	@Override
	protected int phaseHealthPercent() {
		return 50;
	}

	@Override
	protected void runPhaseTick() {
		spawnPhaseHelpers(this::spawnCompanion);
	}

	private void spawnCompanion(Player player) {
		spawnPhaseHelperAtPlayer(player, companionNpcId());
	}

	@Override
	protected List<Integer> phaseHelperNpcIds() {
		return List.of(companionNpcId());
	}

	@Override
	protected boolean cancelsPhaseTaskBeforeHelperCleanup() {
		return false;
	}

	protected abstract int companionNpcId();
}
