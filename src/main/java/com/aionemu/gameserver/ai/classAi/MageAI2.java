package com.aionemu.gameserver.ai.classAi;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.utils.ThreadPoolManager;

import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 法师职业技能召唤物的血量阶段与元素精灵召唤流程。
 * Health phases and elemental spirit summon flow for the class-skill Mage NPC.
 */
@AIName("mage")
public class MageAI2 extends AggressiveNpcAI2 {

	private static final int HIGH_HEALTH_THRESHOLD = 95;
	private static final int LOW_HEALTH_THRESHOLD = 15;
	private static final int PHASE_INITIAL_DELAY_MILLIS = 3000;
	private static final int PHASE_PERIOD_MILLIS = 15000;
	private static final int SPIRIT_SPAWN_DELAY_MILLIS = 1000;
	private static final int WATER_SPIRIT_NPC_ID = 285470;
	private static final int FIRE_SPIRIT_NPC_ID = 285473;
	private static final int EARTH_SPIRIT_NPC_ID = 285469;
	private static final int WIND_SPIRIT_NPC_ID = 285471;

	private int magePhase;
	private Future<?> phaseTask;
	private final AtomicBoolean isAggred = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		isAggred.compareAndSet(false, true);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage == HIGH_HEALTH_THRESHOLD && magePhase < 1) {
			magePhase = 1;
			startPhaseTask();
		}
		if (hpPercentage == LOW_HEALTH_THRESHOLD && magePhase < 2) {
			magePhase = 2;
			startPhaseTask();
		}
	}

	private void startPhaseTask() {
		phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			} else {
				forEachRandomLivingPlayer(this::scheduleSpiritSpawn);
			}
		}, PHASE_INITIAL_DELAY_MILLIS, PHASE_PERIOD_MILLIS);
	}

	private void scheduleSpiritSpawn(Player player) {
		spawnRandomNpcAtPlayerWithDelay(player, SPIRIT_SPAWN_DELAY_MILLIS,
			WATER_SPIRIT_NPC_ID, FIRE_SPIRIT_NPC_ID, EARTH_SPIRIT_NPC_ID, WIND_SPIRIT_NPC_ID);
	}

	private void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isDone()) {
			phaseTask.cancel(true);
		}
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		ClassAiSpawnSkills.apply(ClassAiSpawnSkills.Kind.MAGE, getOwner());
	}

	@Override
	protected void handleDespawned() {
		cancelPhaseTask();
		super.handleDespawned();
	}

	@Override
	protected void handleBackHome() {
		deleteHelpers();
		cancelPhaseTask();
		isAggred.set(false);
		super.handleBackHome();
	}

	private void deleteHelpers() {
		despawnNpc(WATER_SPIRIT_NPC_ID);
		despawnNpc(FIRE_SPIRIT_NPC_ID);
		despawnNpc(EARTH_SPIRIT_NPC_ID);
		despawnNpc(WIND_SPIRIT_NPC_ID);
	}

	@Override
	protected void handleDied() {
		deleteHelpers();
		cancelPhaseTask();
		super.handleDied();
	}
}
