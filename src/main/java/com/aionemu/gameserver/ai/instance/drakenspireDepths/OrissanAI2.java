package com.aionemu.gameserver.ai.instance.drakenspireDepths;


import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.ThreadPoolManager;

import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Drakenspire Depths 副本 NPC AI：Orissan（@AIName "orissan"），继承 AggressiveNpcAI2。
 * Drakenspire Depths instance NPC AI: Orissan (@AIName "orissan"), extends AggressiveNpcAI2.
 * @author Encom
 */
@AIName("orissan")
public class OrissanAI2 extends AggressiveNpcAI2
{
	private static final int FRIGID_CRYSTAL_NPC_ID = 855699;
	private static final int HELPER_SPAWN_DELAY_MILLIS = 3000;
	private static final int PLAYERS_FOR_RANDOM_SELECTION = 6;
	private static final int MINIMUM_RANDOM_SELECTIONS = 6;

	private int orissanPhase = 0;
	private Future<?> crystalTask;
	private boolean canThink = true;
	private final AtomicBoolean isAggred = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		isAggred.compareAndSet(false, true);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage == 95 && orissanPhase < 1) {
			orissanPhase = 1;
			startCrystalTask();
		} if (hpPercentage == 75 && orissanPhase < 2) {
			orissanPhase = 2;
			startCrystalTask();
		} if (hpPercentage == 55 && orissanPhase < 3) {
			orissanPhase = 3;
			startCrystalTask();
		} if (hpPercentage == 35 && orissanPhase < 4) {
			orissanPhase = 4;
			startCrystalTask();
		} if (hpPercentage == 15 && orissanPhase < 5) {
			orissanPhase = 5;
			startCrystalTask();
		}
	}

	private void startCrystalTask() {
		crystalTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			} else {
				SkillEngine.getInstance().getSkill(getOwner(), 21635, 46, getOwner()).useNoAnimationSkill(); //Summon Crystal.
				forEachLivingPlayerOrRandomSubset(PLAYERS_FOR_RANDOM_SELECTION, MINIMUM_RANDOM_SELECTIONS,
					this::spawnFrigidCrystal);
			}
		}, 20000, 40000);
	}

	private void spawnFrigidCrystal(Player player) {
		spawnNpcAtPlayerWithDelay(player, FRIGID_CRYSTAL_NPC_ID, HELPER_SPAWN_DELAY_MILLIS);
	}

	private void cancelPhaseTask() {
		if (crystalTask != null && !crystalTask.isDone()) {
			crystalTask.cancel(true);
		}
	}

	@Override
	protected void handleDespawned() {
		cancelPhaseTask();
		super.handleDespawned();
	}

	@Override
	protected void handleDied() {
		super.handleDied();
	}

	@Override
	public boolean canThink() {
		return canThink;
	}

	@Override
	protected void handleBackHome() {
		canThink = true;
		cancelPhaseTask();
		isAggred.set(false);
		super.handleBackHome();
	}
}
