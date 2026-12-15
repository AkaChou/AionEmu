package com.aionemu.gameserver.ai.instance.sauroSupplyBase;

import com.aionemu.gameserver.ai.AbstractStageBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 索罗补给基地的首席枪手库尔玛塔，出生时获得钢铁守护与布里特拉之加护。
 * Chief Gunner Kurmata in Sauro Supply Base, gaining Iron Guardian and Beritra's Favor on spawn.
 */
@AIName("chief_gunner_kurmata")
public class ChiefGunnerKurmataAI2 extends AbstractStageBossAI2 {

	private static final int BLESSING_OF_BLOOD_SKILL_ID = 20701;
	private static final int THUNDER_CRASH_FALLOUT_SKILL_ID = 20858;
	private static final int IRON_GUARDIAN_SKILL_ID = 21194;
	private static final int SPAWN_SKILL_LEVEL = 1;
	private static final int STAGE_SKILL_LEVEL = 60;
	private static final int STAGE_TWO_INTERVAL_MILLIS = 20000;

	@Override
	protected void applySpawnBuffs() {
		castSelfSkill(IRON_GUARDIAN_SKILL_ID, SPAWN_SKILL_LEVEL);
		castSelfSkill(BERITRA_FAVOR_SKILL_ID, SPAWN_SKILL_LEVEL);
	}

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
	}

	private void stage1() {
		if (isAliveAndStarted()) {
			castSelfSkill(BLESSING_OF_BLOOD_SKILL_ID, STAGE_SKILL_LEVEL);
		}
	}

	private void stage2() {
		if (isAliveAndStarted()) {
			castSelfSkill(THUNDER_CRASH_FALLOUT_SKILL_ID, STAGE_SKILL_LEVEL);
			scheduleStage2();
		}
	}

	private void scheduleStage2() {
		if (isStarted() || isAlreadyDead()) {
			ThreadPoolManager.getInstance().schedule(this::stage2, STAGE_TWO_INTERVAL_MILLIS);
		}
	}
}
