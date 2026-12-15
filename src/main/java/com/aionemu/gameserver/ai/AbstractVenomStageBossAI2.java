package com.aionemu.gameserver.ai;

import java.util.ArrayList;
import java.util.List;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.model.actions.PlayerActions;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 以毒爆、毒性持续伤害和周期性重选目标为核心的五个毒系阶段首领共用流程。
 * Shared flow for the five venom stage bosses featuring venom bursts, delayed virulence damage and periodic
 * random retargeting.
 */
public abstract class AbstractVenomStageBossAI2 extends AbstractStageBossAI2 {

	private static final int WRATHFUL_VENOM_BURST_SKILL_ID = 18158;
	private static final int VIRULENCE_SKILL_ID = 18160;
	private static final int VENOM_SKILL_LEVEL = 100;
	private static final int FAVOR_SKILL_LEVEL = 60;
	private static final int STAGE_TWO_INTERVAL_MILLIS = 35000;
	private static final int DELAYED_VIRULENCE_MILLIS = 4000;
	private static final int STAGE_THREE_INTERVAL_MILLIS = 15000;
	private static final int RETARGET_RANGE = 16;

	@Override
	protected void checkPercentage(int hpPercentage) {
		if (hpPercentage <= 90 && stage() < 1) {
			stage1();
			setStage(1);
		}
		if (hpPercentage <= 50 && stage() < 2) {
			stage2();
			setStage(2);
		}
		if (hpPercentage <= 20 && stage() < 3) {
			stage3();
			setStage(3);
		}
	}

	private void stage1() {
		if (isAliveAndStarted()) {
			castSelfSkill(BERITRA_FAVOR_SKILL_ID, FAVOR_SKILL_LEVEL);
		}
	}

	private void stage2() {
		if (isAliveAndStarted()) {
			castSelfSkill(WRATHFUL_VENOM_BURST_SKILL_ID, VENOM_SKILL_LEVEL);
			ThreadPoolManager.getInstance().schedule(
				() -> castSelfSkill(VIRULENCE_SKILL_ID, VENOM_SKILL_LEVEL), DELAYED_VIRULENCE_MILLIS);
			scheduleStage2();
		}
	}

	private void scheduleStage2() {
		if (isStarted() || isAlreadyDead()) {
			ThreadPoolManager.getInstance().schedule(this::stage2, STAGE_TWO_INTERVAL_MILLIS);
		}
	}

	private void stage3() {
		if (isAliveAndStarted()) {
			scheduleStage3();
		}
	}

	private void scheduleStage3() {
		if (isStarted() || isAlreadyDead()) {
			ThreadPoolManager.getInstance().schedule(() -> {
				selectRandomTarget();
				stage3();
			}, STAGE_THREE_INTERVAL_MILLIS);
		}
	}

	private void selectRandomTarget() {
		List<Player> players = new ArrayList<>();
		for (Player player : getKnownList().getKnownPlayers().values()) {
			if (!PlayerActions.isAlreadyDead(player) && MathUtil.isIn3dRange(player, getOwner(), RETARGET_RANGE)) {
				players.add(player);
			}
		}
		if (players.isEmpty()) {
			return;
		}
		getAggroList().clear();
		getAggroList().startHate(players.get(Rnd.get(0, players.size() - 1)));
	}
}
