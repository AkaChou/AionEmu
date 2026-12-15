package com.aionemu.gameserver.ai.worlds.cygnea;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldPosition;

import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Cygnea 区域 NPC AI：Black Fin Shaman（@AIName "black_fin_shaman"），继承 AggressiveNpcAI2。
 * Cygnea zone NPC AI: Black Fin Shaman (@AIName "black_fin_shaman"), extends AggressiveNpcAI2.
 * @author Encom
 */
@AIName("black_fin_shaman")
public class Black_Fin_ShamanAI2 extends AggressiveNpcAI2
{
	private Future<?> phaseTask;
	private final AtomicBoolean isAggred = new AtomicBoolean(false);
	private final AtomicBoolean isStartedEvent = new AtomicBoolean(false);

	private static final int SHARK_SPECIES_NPC_ID = 235838;
	private static final int SHARK_SPAWN_DELAY_MILLIS = 1000;

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (isAggred.compareAndSet(false, true)) {
			NpcShoutsService.getInstance().sendMsg(getOwner(), 342739, getObjectId(), false, 0, 0);
		}
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage <= 95) {
			if (isStartedEvent.compareAndSet(false, true)) {
				startPhaseTask();
			}
		} if (hpPercentage <= 15) {
			if (isStartedEvent.compareAndSet(false, true)) {
				startPhaseTask();
			}
		}
	}

	private void startPhaseTask() {
		phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			} else {
				forEachRandomLivingPlayer(player ->
					spawnNpcAtPlayerWithDelay(player, SHARK_SPECIES_NPC_ID, SHARK_SPAWN_DELAY_MILLIS));
			}
		}, 3000, 15000);
	}

	private void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isDone()) {
			phaseTask.cancel(true);
		}
	}

	@Override
	protected void handleDespawned() {
		cancelPhaseTask();
		super.handleDespawned();
	}

	@Override
	protected void handleBackHome() {
		cancelPhaseTask();
		isStartedEvent.set(false);
		isAggred.set(false);
		super.handleBackHome();
	}

	@Override
	protected void handleDied() {
		final WorldPosition p = getPosition();
		if (p != null) {
			deleteNpcs(p.getWorldMapInstance().getNpcs(235838)); //LF5_P1_SharkSpecies_Wi_58_sum_Ah.
		}
		super.handleDied();
	}

}
