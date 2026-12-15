package com.aionemu.gameserver.ai;

import java.util.List;

import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * 两种万克特里斯特首领共用的 75% 阶段、重力偏移和次元漩涡生成流程。
 * Shared 75% phase, Gravitational Shift and Dimensional Vortex spawning for both Vanktrist bosses.
 */
public abstract class AbstractVanktristAI2 extends AbstractShortCycleSummonBossAI2 {

	private static final int GRAVITATIONAL_SHIFT_SKILL_ID = 19567;
	private static final int GRAVITATIONAL_SHIFT_SKILL_LEVEL = 46;
	private static final int VORTEX_NPC_ID = 217804;

	@Override
	protected int phaseHealthPercent() {
		return 75;
	}

	@Override
	protected void runPhaseTick() {
		// 重力偏移 / Gravitational Shift.
		useBossSkill(GRAVITATIONAL_SHIFT_SKILL_ID, GRAVITATIONAL_SHIFT_SKILL_LEVEL);
		spawnRandomPhaseHelpers(this::spawnWeakenedDimensionalVortex);
	}

	private void spawnWeakenedDimensionalVortex(Player player) {
		spawnPhaseHelperAtPlayer(player, VORTEX_NPC_ID);
	}

	@Override
	protected List<Integer> phaseHelperNpcIds() {
		return List.of(VORTEX_NPC_ID);
	}

	@Override
	protected boolean cancelsPhaseTaskBeforeHelperCleanup() {
		return false;
	}
}
