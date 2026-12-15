package com.aionemu.gameserver.ai.worlds.cygnea;

import java.util.List;

import com.aionemu.gameserver.ai.AbstractShortCycleSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * 锡格尼亚区域凶暴沙鬃虎的黑暗领主祝福与克隆西格里克周期生成流程。
 * Dark Lord's Blessing and periodic Cloned Seagric spawning for Fierce Sandmane Tigric in Cygnea.
 */
@AIName("fierce_sandmane_tigric")
public class FierceSandmaneTigricAI2 extends AbstractShortCycleSummonBossAI2 {

	private static final int DARK_LORD_BLESSING_SKILL_ID = 22664;
	private static final int DARK_LORD_BLESSING_SKILL_LEVEL = 1;
	private static final int CLONED_SEAGRIC_NPC_ID = 235974;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		useBossSkill(DARK_LORD_BLESSING_SKILL_ID, DARK_LORD_BLESSING_SKILL_LEVEL);
	}

	@Override
	protected void runPhaseTick() {
		spawnPhaseHelpers(this::spawnClonedSeagric);
	}

	private void spawnClonedSeagric(Player player) {
		spawnPhaseHelperAtPlayer(player, CLONED_SEAGRIC_NPC_ID);
	}

	@Override
	protected List<Integer> phaseHelperNpcIds() {
		return List.of(CLONED_SEAGRIC_NPC_ID);
	}

	@Override
	protected boolean cancelsPhaseTaskBeforeHelperCleanup() {
		return false;
	}
}
