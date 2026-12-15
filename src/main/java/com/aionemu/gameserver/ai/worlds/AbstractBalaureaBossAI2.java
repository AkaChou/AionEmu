package com.aionemu.gameserver.ai.worlds;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIState;
import com.aionemu.gameserver.ai2.manager.EmoteManager;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.ThreadPoolManager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Balaurea 野外首领共用的阈值打断、延迟技能链和恢复思考流程。
 * Shared threshold interruption, delayed skill chain and thinking recovery for Balaurea field bosses.
 */
public abstract class AbstractBalaureaBossAI2 extends AggressiveNpcAI2 {

	private static final int SKILL_LEVEL = 60;
	private static final int ENGAGEMENT_MESSAGE_ID = 1500499;
	private static final int PHASE_MESSAGE_ID = 1500500;
	private static final int INTERRUPT_MESSAGE_ID = 1500501;
	private static final int SPECIAL_FINISH_MESSAGE_ID = 1500502;
	private static final int DEATH_MESSAGE_ID = 1500503;
	private static final int CRUSH_SKILL_ID = 20483;
	private static final int RETURN_SKILL_ID = 20216;
	private static final int PHASE_SKILL_ID = 20481;
	private static final int SPECIAL_FIRST_SKILL_ID = 20223;
	private static final int SPECIAL_REPEAT_SKILL_ID = 20224;
	private static final int SPECIAL_FINISH_SKILL_ID = 20480;
	private static final int CRUSH_RETURN_DELAY_MILLIS = 3500;
	private static final int PHASE_RETURN_DELAY_MILLIS = 4000;
	private static final int THINK_RECOVERY_DELAY_MILLIS = 20000;
	private static final int SPECIAL_START_DELAY_MILLIS = 12000;
	private static final int SPECIAL_SECOND_CAST_DELAY_MILLIS = 1500;
	private static final int SPECIAL_THIRD_CAST_DELAY_MILLIS = 3500;
	private static final int SPECIAL_FINISH_DELAY_MILLIS = 21000;
	private static final int SPECIAL_FINISH_HEALTH_PERCENT = 63;
	private static final List<Threshold> THRESHOLDS = List.of(
		new Threshold(90, ThresholdAction.INTERRUPT),
		new Threshold(84, ThresholdAction.PHASE),
		new Threshold(79, ThresholdAction.PHASE),
		new Threshold(75, ThresholdAction.PHASE),
		new Threshold(72, ThresholdAction.PHASE),
		new Threshold(70, ThresholdAction.INTERRUPT),
		new Threshold(67, ThresholdAction.PHASE),
		new Threshold(63, ThresholdAction.PHASE),
		new Threshold(59, ThresholdAction.PHASE),
		new Threshold(53, ThresholdAction.PHASE),
		new Threshold(47, ThresholdAction.PHASE),
		new Threshold(44, ThresholdAction.INTERRUPT),
		new Threshold(43, ThresholdAction.PHASE),
		new Threshold(39, ThresholdAction.PHASE),
		new Threshold(35, ThresholdAction.PHASE),
		new Threshold(30, ThresholdAction.PHASE),
		new Threshold(26, ThresholdAction.PHASE),
		new Threshold(23, ThresholdAction.INTERRUPT),
		new Threshold(21, ThresholdAction.PHASE),
		new Threshold(16, ThresholdAction.PHASE),
		new Threshold(11, ThresholdAction.PHASE),
		new Threshold(6, ThresholdAction.PHASE));

	private final List<Threshold> remainingThresholds = new ArrayList<>();
	private final AtomicBoolean isAggred = new AtomicBoolean(false);
	private Future<?> thinkTask;
	private Future<?> specialSkillTask;
	private boolean think = true;
	private int currentPercent = 100;

	/**
	 * 在出生时、初始化阈值后执行遭遇专属处理。
	 * Runs encounter-specific handling on spawn after the thresholds have been initialized.
	 */
	protected void onSpawnedEncounter() {
	}

	@Override
	public boolean canThink() {
		return think;
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		resetThresholds();
		onSpawnedEncounter();
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (isAggred.compareAndSet(false, true)) {
			startSpecialSkillTask();
			sendMessage(ENGAGEMENT_MESSAGE_ID);
		}
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private synchronized void checkPercentage(int hpPercentage) {
		currentPercent = hpPercentage;
		for (Iterator<Threshold> iterator = remainingThresholds.iterator(); iterator.hasNext();) {
			Threshold threshold = iterator.next();
			if (hpPercentage <= threshold.hpPercent()) {
				iterator.remove();
				applyThreshold(threshold.action());
				break;
			}
		}
	}

	private void applyThreshold(ThresholdAction action) {
		switch (action) {
			case INTERRUPT -> interruptAttack();
			case PHASE -> startPhaseTask();
		}
	}

	private void interruptAttack() {
		cancelSpecialSkillTask();
		think = false;
		EmoteManager.emoteStopAttacking(getOwner());
		useSkill(CRUSH_SKILL_ID);
		sendMessage(INTERRUPT_MESSAGE_ID);
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isAlreadyDead()) {
				useSkill(RETURN_SKILL_ID);
				startThinkTask();
			}
		}, CRUSH_RETURN_DELAY_MILLIS);
	}

	private void startThinkTask() {
		thinkTask = ThreadPoolManager.getInstance().schedule(() -> {
			if (!isAlreadyDead()) {
				think = true;
				Creature creature = getAggroList().getMostHated();
				if (creature == null || creature.getLifeStats().isAlreadyDead() || !getOwner().canSee(creature)) {
					setStateIfNot(AIState.FIGHT);
					think();
				} else {
					resumeAttackAgainst(creature);
					cancelSpecialSkillTask();
					startSpecialSkillTask();
				}
			}
		}, THINK_RECOVERY_DELAY_MILLIS);
	}

	private void startPhaseTask() {
		useSkill(PHASE_SKILL_ID);
		sendMessage(PHASE_MESSAGE_ID);
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isAlreadyDead()) {
				cancelSpecialSkillTask();
				startSpecialSkillTask();
			}
		}, PHASE_RETURN_DELAY_MILLIS);
	}

	private void startSpecialSkillTask() {
		scheduleSpecialSkill(SPECIAL_FIRST_SKILL_ID, SPECIAL_START_DELAY_MILLIS,
			() -> scheduleSpecialSkill(SPECIAL_REPEAT_SKILL_ID, SPECIAL_SECOND_CAST_DELAY_MILLIS,
				() -> scheduleSpecialSkill(SPECIAL_REPEAT_SKILL_ID, SPECIAL_THIRD_CAST_DELAY_MILLIS,
					this::scheduleSpecialFinisher)));
	}

	private void scheduleSpecialFinisher() {
		if (currentPercent <= SPECIAL_FINISH_HEALTH_PERCENT) {
			scheduleSpecialSkill(SPECIAL_FINISH_SKILL_ID, SPECIAL_FINISH_DELAY_MILLIS,
				() -> sendMessage(SPECIAL_FINISH_MESSAGE_ID));
		}
	}

	private void scheduleSpecialSkill(int skillId, int delayMillis, Runnable afterCast) {
		specialSkillTask = ThreadPoolManager.getInstance().schedule(() -> {
			if (!isAlreadyDead()) {
				useSkill(skillId);
				afterCast.run();
			}
		}, delayMillis);
	}

	private void cancelSpecialSkillTask() {
		cancelTask(specialSkillTask);
	}

	private void cancelThinkTask() {
		cancelTask(thinkTask);
	}

	private static void cancelTask(Future<?> task) {
		if (task != null && !task.isDone()) {
			task.cancel(true);
		}
	}

	private void resetThresholds() {
		remainingThresholds.clear();
		remainingThresholds.addAll(THRESHOLDS);
	}

	private void sendMessage(int messageId) {
		NpcShoutsService.getInstance().sendMsg(getOwner(), messageId, getObjectId(), false, 0, 0);
	}

	private void useSkill(int skillId) {
		SkillEngine.getInstance().getSkill(getOwner(), skillId, SKILL_LEVEL, getOwner()).useNoAnimationSkill();
	}

	@Override
	protected void handleDespawned() {
		cancelSpecialSkillTask();
		cancelThinkTask();
		remainingThresholds.clear();
		super.handleDespawned();
	}

	@Override
	protected void handleDied() {
		sendMessage(DEATH_MESSAGE_ID);
		cancelSpecialSkillTask();
		cancelThinkTask();
		remainingThresholds.clear();
		super.handleDied();
	}

	@Override
	protected void handleBackHome() {
		think = true;
		cancelSpecialSkillTask();
		cancelThinkTask();
		resetThresholds();
		currentPercent = 100;
		isAggred.set(false);
		super.handleBackHome();
	}

	/**
	 * 血量阈值触发的一类阶段动作。
	 * Kind of phase action triggered by a health threshold.
	 */
	private enum ThresholdAction {
		INTERRUPT,
		PHASE,
	}

	/**
	 * 一个按顺序消费的血量阈值及其动作。
	 * A health threshold consumed in order together with its action.
	 */
	private record Threshold(int hpPercent, ThresholdAction action) {
	}
}
