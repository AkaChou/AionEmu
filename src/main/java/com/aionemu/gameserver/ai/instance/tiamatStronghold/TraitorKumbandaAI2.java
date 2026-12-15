package com.aionemu.gameserver.ai.instance.tiamatStronghold;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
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
 * Tiamat Stronghold 副本 NPC AI：Traitor Kumbanda（@AIName "traitor_kumbanda"），继承 AggressiveNpcAI2。
 * Tiamat Stronghold instance NPC AI: Traitor Kumbanda (@AIName "traitor_kumbanda"), extends AggressiveNpcAI2.
 * @author Ranastic (Encom)
 */
@AIName("traitor_kumbanda")
public class TraitorKumbandaAI2 extends AggressiveNpcAI2
{
	private static final int TIME_ACCELERATOR_NPC_ID = 283086;
	private static final int TIME_SLOW_NPC_ID = 283088;
	private static final int HELPER_SPAWN_DELAY_MILLIS = 3000;
	private static final int PLAYERS_FOR_RANDOM_SELECTION = 6;
	private static final int MINIMUM_RANDOM_SELECTIONS = 6;

	private int phase = 0;
	private Future<?> phaseTask;
	private final AtomicBoolean isAggred = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (isAggred.compareAndSet(false, true)) {
			spawn(TIME_SLOW_NPC_ID, 880.1549f, 1319.4822f, 394.534f, (byte) 60);
			getPosition().getWorldMapInstance().getDoors().get(369).setOpen(false);
		}
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage == 95 && phase < 1) {
			phase = 1;
			sendMsg(1500708);
			startPhaseTask();
		} if (hpPercentage == 50 && phase < 2) {
			phase = 2;
			timeSlow(); //Time Slow.
			sendMsg(1500708);
			scheduleSlow();
		} if (hpPercentage == 30 && phase < 3) {
			phase = 3;
			timeStop(); //Time Stop.
			sendMsg(1500708);
			scheduleStop();
		} if (hpPercentage == 10 && phase < 4) {
			phase = 4;
			timeRush(); //Time Rush.
			sendMsg(1500708);
			scheduleRush();
		}
	}

	private void startPhaseTask() {
		phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			} else {
				sendMsg(1500708);
				SkillEngine.getInstance().getSkill(getOwner(), 20726, 10, getOwner()).useNoAnimationSkill(); //Time Speed.
				forEachLivingPlayerOrRandomSubset(PLAYERS_FOR_RANDOM_SELECTION, MINIMUM_RANDOM_SELECTIONS,
					this::spawnTimeAccelerator);
			}
		}, 20000, 40000);
	}

	private void spawnTimeAccelerator(Player player) {
		spawnNpcAtPlayerWithDelay(player, TIME_ACCELERATOR_NPC_ID, HELPER_SPAWN_DELAY_MILLIS);
	}

	private void deleteHelpers() {
		WorldMapInstance instance = getPosition().getWorldMapInstance();
		if (instance != null) {
			deleteNpcs(instance.getNpcs(TIME_ACCELERATOR_NPC_ID));
		}
	}

	private void timeStop() {
		AI2Actions.useSkill(this, 20725); //Time Stop.
	}

	private void timeRush() {
		AI2Actions.useSkill(this, 20727); //Time Rush.
	}

	private void timeSlow() {
		AI2Actions.useSkill(this, 20728); //Time Slow.
	}

	private void scheduleStop() {
		ThreadPoolManager.getInstance().schedule(this::timeStop, 5000);
	}

	private void scheduleRush() {
		ThreadPoolManager.getInstance().schedule(this::timeRush, 5000);
	}

	private void scheduleSlow() {
		ThreadPoolManager.getInstance().schedule(this::timeSlow, 5000);
	}

	@Override
	protected void handleDied() {
		cancelPhaseTask();
		sendMsg(1500709);
		final WorldPosition p = getPosition();
		if (p != null) {
			deleteNpcs(p.getWorldMapInstance().getNpcs(TIME_ACCELERATOR_NPC_ID));
			deleteNpcs(p.getWorldMapInstance().getNpcs(TIME_SLOW_NPC_ID));
			p.getWorldMapInstance().getDoors().get(369).setOpen(true);
		}
		super.handleDied();
	}

	private void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isDone()) {
			phaseTask.cancel(true);
		}
	}


	private void sendMsg(int msg) {
		NpcShoutsService.getInstance().sendMsg(getOwner(), msg, getObjectId(), 0, 0);
	}

	@Override
	protected void handleDespawned() {
		cancelPhaseTask();
		super.handleDespawned();
	}

	@Override
	protected void handleBackHome() {
		cancelPhaseTask();
		deleteHelpers();
		isAggred.set(false);
		super.handleBackHome();
	}
}
