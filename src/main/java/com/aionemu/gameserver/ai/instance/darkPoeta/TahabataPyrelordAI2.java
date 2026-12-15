package com.aionemu.gameserver.ai.instance.darkPoeta;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;
import com.aionemu.gameserver.world.WorldPosition;

import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Dark Poeta 副本 NPC AI：Tahabata Pyrelord（@AIName "tahabatapyrelord"），继承 AggressiveNpcAI2。
 * Dark Poeta instance NPC AI: Tahabata Pyrelord (@AIName "tahabatapyrelord"), extends AggressiveNpcAI2.
 * @author Encom
 */
@AIName("tahabatapyrelord")
public class TahabataPyrelordAI2 extends AggressiveNpcAI2
{
	private static final int FAITHFUL_SUBORDINATE_NPC_ID = 281258;
	private static final int HELPER_SPAWN_DELAY_MILLIS = 3000;
	private static final int PLAYERS_FOR_RANDOM_SELECTION = 6;
	private static final int MINIMUM_RANDOM_SELECTIONS = 6;

	private Future<?> phaseTask;
	private boolean canThink = true;
	private final AtomicBoolean isAggred = new AtomicBoolean(false);
	private final AtomicBoolean isStartedEvent = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (isAggred.compareAndSet(false, true)) {
		    sendMsg(1401152);
		}
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage <= 95) {
			if (isStartedEvent.compareAndSet(false, true)) {
				sendMsg(1401154);
				startPhaseTask();
			}
		} if (hpPercentage <= 70) {
			if (isStartedEvent.compareAndSet(false, true)) {
				sendMsg(1401154);
				startPhaseTask();
			}
		} if (hpPercentage <= 50) {
			if (isStartedEvent.compareAndSet(false, true)) {
				sendMsg(1401154);
				startPhaseTask();
			}
		} if (hpPercentage <= 30) {
			if (isStartedEvent.compareAndSet(false, true)) {
				sendMsg(1401154);
				startPhaseTask();
			}
		} if (hpPercentage <= 10) {
			if (isStartedEvent.compareAndSet(false, true)) {
				sendMsg(1401154);
				startPhaseTask();
			}
		}
	}

	private void startPhaseTask() {
		phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			} else {
				SkillEngine.getInstance().getSkill(getOwner(), 18217, 10, getOwner()).useNoAnimationSkill();
				forEachLivingPlayerOrRandomSubset(PLAYERS_FOR_RANDOM_SELECTION, MINIMUM_RANDOM_SELECTIONS,
					this::spawnFaithfulSubordinate);
			}
		}, 20000, 40000);
	}

	private void spawnFaithfulSubordinate(Player player) {
		spawnNpcAtPlayerWithDelay(player, FAITHFUL_SUBORDINATE_NPC_ID, HELPER_SPAWN_DELAY_MILLIS);
	}

	@Override
	public boolean canThink() {
		return canThink;
	}

	private void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isDone()) {
			phaseTask.cancel(true);
		}
	}

	private void sendMsg(int msg) {
		NpcShoutsService.getInstance().sendMsg(getOwner(), msg, getObjectId(), false, 0, 0);
	}

	private void deleteHelpers() {
		WorldMapInstance instance = getPosition().getWorldMapInstance();
		if (instance != null) {
			deleteNpcs(instance.getNpcs(FAITHFUL_SUBORDINATE_NPC_ID));
		}
	}

	@Override
	protected void handleDied() {
		cancelPhaseTask();
		sendMsg(1401141);
		sendMsg(1401151);
		final WorldPosition p = getPosition();
		if (p != null) {
			deleteNpcs(p.getWorldMapInstance().getNpcs(FAITHFUL_SUBORDINATE_NPC_ID));
		}
		super.handleDied();
	}


	@Override
	protected void handleDespawned() {
		cancelPhaseTask();
		super.handleDespawned();
	}

	@Override
	protected void handleBackHome() {
		canThink = true;
		cancelPhaseTask();
		deleteHelpers();
		isAggred.set(false);
		isStartedEvent.set(false);
		super.handleBackHome();
	}
}
