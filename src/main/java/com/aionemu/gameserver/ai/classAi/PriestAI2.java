package com.aionemu.gameserver.ai.classAi;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.Servant;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.templates.spawns.SpawnTemplate;
import com.aionemu.gameserver.spawnengine.SpawnEngine;
import com.aionemu.gameserver.spawnengine.VisibleObjectSpawner;
import com.aionemu.gameserver.utils.ThreadPoolManager;

import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 祭司职业技能召唤物的血量阶段与从者召唤流程。
 * Health phases and servant summon flow for the class-skill Priest NPC.
 */
@AIName("priest")
public class PriestAI2 extends AggressiveNpcAI2 {

	private static final int HIGH_HEALTH_THRESHOLD = 95;
	private static final int LOW_HEALTH_THRESHOLD = 15;
	private static final int PHASE_INITIAL_DELAY_MILLIS = 3000;
	private static final int PHASE_PERIOD_MILLIS = 15000;

	private int priestPhase;
	private Future<?> phaseTask;
	private final Object servantLock = new Object();
	private boolean canSpawnServants;
	private final AtomicBoolean isAggred = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		isAggred.compareAndSet(false, true);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (getServantNpcId(getNpcId()) == 0) {
			return;
		}
		if (hpPercentage == HIGH_HEALTH_THRESHOLD && priestPhase < 1) {
			priestPhase = 1;
			startPhaseTask();
		}
		if (hpPercentage == LOW_HEALTH_THRESHOLD && priestPhase < 2) {
			priestPhase = 2;
			startPhaseTask();
		}
	}

	private void startPhaseTask() {
		synchronized (servantLock) {
			canSpawnServants = true;
			if (phaseTask != null && !phaseTask.isDone()) {
				return;
			}
			phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
				if (isAlreadyDead()) {
					cancelPhaseTask();
				} else {
					forEachRandomLivingPlayer(this::spawnServant);
				}
			}, PHASE_INITIAL_DELAY_MILLIS, PHASE_PERIOD_MILLIS);
		}
	}

	private void spawnServant(Player player) {
		synchronized (servantLock) {
			int servantNpcId = getServantNpcId(getNpcId());
			if (canSpawnServants && servantNpcId != 0 && !isAlreadyDead()
				&& player.getX() > 0 && player.getY() > 0 && player.getZ() > 0) {
				SpawnTemplate template = SpawnEngine.addNewSingleTimeSpawn(getOwner().getWorldId(), servantNpcId,
					player.getX(), player.getY(), player.getZ(), (byte) 0);
				VisibleObjectSpawner.spawnEnemyServant(template, getOwner().getInstanceId(), getOwner(),
					getOwner().getLevel());
			}
		}
	}

	static int getServantNpcId(int priestNpcId) {
		return switch (priestNpcId) {
			case 280635 -> 280638;
			case 280636 -> 280639;
			case 280637 -> 280640;
			case 281300 -> 281301;
			default -> 0;
		};
	}

	private void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isDone()) {
			phaseTask.cancel(true);
		}
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		ClassAiSpawnSkills.apply(ClassAiSpawnSkills.Kind.PRIEST, getOwner());
	}

	@Override
	protected void handleDespawned() {
		stopPhaseAndDeleteHelpers();
		super.handleDespawned();
	}

	@Override
	protected void handleBackHome() {
		stopPhaseAndDeleteHelpers();
		isAggred.set(false);
		super.handleBackHome();
	}

	private void stopPhaseAndDeleteHelpers() {
		synchronized (servantLock) {
			canSpawnServants = false;
			cancelPhaseTask();
			deleteHelpers();
		}
	}

	private void deleteHelpers() {
		for (Npc npc : getPosition().getWorldMapInstance().getNpcs()) {
			if (isOwnedServant(npc, getOwner())) {
				npc.getController().onDelete();
			}
		}
	}

	static boolean isOwnedServant(Npc npc, Npc owner) {
		return npc instanceof Servant && owner.equals(((Servant) npc).getCreator());
	}

	@Override
	protected void handleDied() {
		stopPhaseAndDeleteHelpers();
		super.handleDied();
	}
}
