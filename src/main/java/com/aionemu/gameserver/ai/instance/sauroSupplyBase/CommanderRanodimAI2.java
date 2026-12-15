package com.aionemu.gameserver.ai.instance.sauroSupplyBase;

import com.aionemu.gameserver.ai.AbstractStageBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 索罗补给基地的指挥官拉诺迪姆，按 80%/50%/20% 血量循环施放吸血与压制技能。
 * Commander Ranodim in Sauro Supply Base, cycling blood-draining and suppression skills at 80%, 50% and 20% HP.
 */
@AIName("commander_ranodim")
public class CommanderRanodimAI2 extends AbstractStageBossAI2 {

	private static final int AREA_BLOOD_SUCKING_SKILL_ID = 20702;
	private static final int BLOOD_SUCKING_SKILL_ID = 20703;
	private static final int AREA_PRESS_SKILL_ID = 20704;
	private static final int SPAWN_SKILL_LEVEL = 1;
	private static final int STAGE_SKILL_LEVEL = 60;
	private static final int STAGE_INTERVAL_MILLIS = 25000;

	@Override
	protected void applySpawnBuffs() {
		castSelfSkill(BERITRA_FAVOR_SKILL_ID, SPAWN_SKILL_LEVEL);
	}

	@Override
	protected void checkPercentage(int hpPercentage) {
		if (hpPercentage <= 80 && stage() < 1) {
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
			castSelfSkill(AREA_BLOOD_SUCKING_SKILL_ID, STAGE_SKILL_LEVEL);
			scheduleStage1();
		}
	}

	private void stage2() {
		if (isAliveAndStarted()) {
			castSelfSkill(BLOOD_SUCKING_SKILL_ID, STAGE_SKILL_LEVEL);
			scheduleStage2();
		}
	}

	private void stage3() {
		if (isAliveAndStarted()) {
			castSelfSkill(AREA_PRESS_SKILL_ID, STAGE_SKILL_LEVEL);
			scheduleStage3();
		}
	}

	private void scheduleStage1() {
		if (isStarted() || isAlreadyDead()) {
			ThreadPoolManager.getInstance().schedule(this::stage1, STAGE_INTERVAL_MILLIS);
		}
	}

	private void scheduleStage2() {
		if (isStarted() || isAlreadyDead()) {
			ThreadPoolManager.getInstance().schedule(this::stage2, STAGE_INTERVAL_MILLIS);
		}
	}

	private void scheduleStage3() {
		if (isStarted() || isAlreadyDead()) {
			ThreadPoolManager.getInstance().schedule(this::stage3, STAGE_INTERVAL_MILLIS);
		}
	}
}
