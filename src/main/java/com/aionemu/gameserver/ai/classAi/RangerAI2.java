package com.aionemu.gameserver.ai.classAi;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldPosition;

import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 游侠职业技能陷阱的血量阶段与随机陷阱召唤流程。
 * Health phases and random trap summon flow for the class-skill Ranger NPC.
 */
@AIName("ranger")
public class RangerAI2 extends AggressiveNpcAI2 {

	private static final int HIGH_HEALTH_THRESHOLD = 95;
	private static final int LOW_HEALTH_THRESHOLD = 15;
	private static final int PHASE_INITIAL_DELAY_MILLIS = 3000;
	private static final int PHASE_PERIOD_MILLIS = 15000;
	private static final int TRAP_SPAWN_DELAY_MILLIS = 1000;
	private static final int SPIKE_BITE_TRAP_NPC_ID = 282372;
	private static final int SLOWING_TRAP_NPC_ID = 294706;
	private static final int SLEEP_TRAP_NPC_ID = 294707;
	private static final int EXPLOSIVE_TRAP_NPC_ID = 294708;

	private int rangerPhase;
	private Future<?> phaseTask;
	private final AtomicBoolean isAggred = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		isAggred.compareAndSet(false, true);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage == HIGH_HEALTH_THRESHOLD && rangerPhase < 1) {
			rangerPhase = 1;
			startPhaseTask();
		}
		if (hpPercentage == LOW_HEALTH_THRESHOLD && rangerPhase < 2) {
			rangerPhase = 2;
			startPhaseTask();
		}
	}

	private void startPhaseTask() {
		phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			} else {
				forEachRandomLivingPlayer(this::scheduleTrapSpawn);
			}
		}, PHASE_INITIAL_DELAY_MILLIS, PHASE_PERIOD_MILLIS);
	}

	private void scheduleTrapSpawn(Player player) {
		spawnRandomNpcAtPlayerWithDelay(player, TRAP_SPAWN_DELAY_MILLIS,
			SPIKE_BITE_TRAP_NPC_ID, SLOWING_TRAP_NPC_ID, SLEEP_TRAP_NPC_ID, EXPLOSIVE_TRAP_NPC_ID);
	}

	private void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isDone()) {
			phaseTask.cancel(true);
		}
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		ClassAiSpawnSkills.apply(ClassAiSpawnSkills.Kind.RANGER, getOwner());
	}

	@Override
	protected void handleDespawned() {
		cancelPhaseTask();
		super.handleDespawned();
	}

	@Override
	protected void handleBackHome() {
		cancelPhaseTask();
		isAggred.set(false);
		super.handleBackHome();
	}

	@Override
	protected void handleDied() {
		WorldPosition position = getPosition();
		if (position != null) {
			deleteNpcs(position.getWorldMapInstance().getNpcs(SPIKE_BITE_TRAP_NPC_ID));
			deleteNpcs(position.getWorldMapInstance().getNpcs(SLOWING_TRAP_NPC_ID));
			deleteNpcs(position.getWorldMapInstance().getNpcs(SLEEP_TRAP_NPC_ID));
			deleteNpcs(position.getWorldMapInstance().getNpcs(EXPLOSIVE_TRAP_NPC_ID));
		}
		super.handleDied();
	}
}
