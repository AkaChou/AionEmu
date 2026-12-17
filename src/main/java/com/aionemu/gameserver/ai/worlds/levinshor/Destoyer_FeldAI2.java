package com.aionemu.gameserver.ai.worlds.levinshor;



import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;

import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * Levinshor 区域 NPC AI：Destoyer Feld（@AIName "destoyer_feld"），继承 AggressiveNpcAI2。
 * Levinshor zone NPC AI: Destoyer Feld (@AIName "destoyer_feld"), extends AggressiveNpcAI2.
 * @author Encom
 */
@AIName("destoyer_feld")
public class Destoyer_FeldAI2 extends AggressiveNpcAI2
{
	private static final int PERIODIC_SKILL_ID = 19348;
	private static final int PERIODIC_SKILL_LEVEL = 60;
	private static final int SECONDARY_PERIODIC_SKILL_ID = 19512;
	private static final int SECONDARY_PERIODIC_SKILL_LEVEL = 1;
	private static final int PERIODIC_INITIAL_DELAY_MILLIS = 20_000;
	private static final int PERIODIC_INTERVAL_MILLIS = 50_000;
	private static final int BUFF_SKILL_ID = 19511;
	private static final int BUFF_SKILL_LEVEL = 60;
	private static final int[] BUFF_THRESHOLDS = { 85, 65, 45, 25 };

	private Future<?> task;
	private final AtomicBoolean isStart = new AtomicBoolean(false);
	private final HealthThresholdActions healthThresholdActions =
		new HealthThresholdActions(BUFF_THRESHOLDS, this::buff);

	@Override
	public void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (isStart.compareAndSet(false, true)) {
			task = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
				if (!isAlreadyDead()) {
					SkillEngine.getInstance().getSkill(getOwner(), PERIODIC_SKILL_ID, PERIODIC_SKILL_LEVEL, getOwner())
						.useNoAnimationSkill();
					SkillEngine.getInstance()
						.getSkill(getOwner(), SECONDARY_PERIODIC_SKILL_ID, SECONDARY_PERIODIC_SKILL_LEVEL, getOwner())
						.useNoAnimationSkill();
				}
			}, PERIODIC_INITIAL_DELAY_MILLIS, PERIODIC_INTERVAL_MILLIS);
		}
		healthThresholdActions.check(getLifeStats().getHpPercentage());
	}

	private void buff() {
		SkillEngine.getInstance().getSkill(getOwner(), BUFF_SKILL_ID, BUFF_SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
	}

	@Override
	public void handleDied() {
		cancelTask();
		super.handleDied();
	}

	private void cancelTask() {
		if (task != null && !task.isDone()) {
			task.cancel(true);
		}
	}

	@Override
	protected void handleDespawned() {
		cancelTask();
		super.handleDespawned();
	}

	@Override
	public void handleBackHome() {
		cancelTask();
		super.handleBackHome();
		healthThresholdActions.reset();
		isStart.set(false);
	}
}
