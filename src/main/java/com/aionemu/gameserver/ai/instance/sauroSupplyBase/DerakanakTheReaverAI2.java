package com.aionemu.gameserver.ai.instance.sauroSupplyBase;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AbstractStageBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 索罗补给基地的掠夺者德拉卡纳克，80% 与 40% 血量触发循环技能。
 * Derakanak the Reaver in Sauro Supply Base, triggering repeating skills at 80% and 40% HP.
 */
@AIName("derakanak_the_reaver")
public class DerakanakTheReaverAI2 extends AbstractStageBossAI2 {

	private static final int FEAR_CASTING_SKILL_ID = 17888;
	private static final int FLAME_SPURT_SKILL_ID = 16918;
	private static final int MAGIC_MISSILE_SKILL_ID = 16881;
	private static final int SPAWN_SKILL_LEVEL = 1;
	private static final int STAGE_SKILL_LEVEL = 60;
	private static final int STAGE_ONE_INTERVAL_MILLIS = 45000;
	private static final int STAGE_TWO_INTERVAL_MILLIS = 15000;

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
		// 保留原实现：40% 阈值再次触发 stage1，而不是 stage2。 / Preserve the original 40% threshold behavior.
		if (hpPercentage <= 40 && stage() < 2) {
			stage1();
			setStage(2);
		}
	}

	private void stage1() {
		if (isAliveAndStarted()) {
			castSelfSkill(FEAR_CASTING_SKILL_ID, STAGE_SKILL_LEVEL);
			scheduleStage1();
		}
	}

	private void stage2() {
		if (isAliveAndStarted()) {
			int skillId = Rnd.get(2) == 0 ? FLAME_SPURT_SKILL_ID : MAGIC_MISSILE_SKILL_ID;
			SkillEngine.getInstance().getSkill(getOwner(), skillId, STAGE_SKILL_LEVEL, getTarget())
				.useNoAnimationSkill();
			scheduleStage2();
		}
	}

	private void scheduleStage1() {
		if (isStarted() || isAlreadyDead()) {
			ThreadPoolManager.getInstance().schedule(this::stage1, STAGE_ONE_INTERVAL_MILLIS);
		}
	}

	private void scheduleStage2() {
		if (isStarted() || isAlreadyDead()) {
			ThreadPoolManager.getInstance().schedule(this::stage2, STAGE_TWO_INTERVAL_MILLIS);
		}
	}
}
