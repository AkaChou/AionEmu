package com.aionemu.gameserver.ai.instance.tiamatStronghold;


import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.NpcType;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldPosition;

import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tiamat Stronghold 副本 NPC AI：Brigade General Laksyaka（@AIName "brigadegenerallaksyaka"），继承 AggressiveNpcAI2。
 * Tiamat Stronghold instance NPC AI: Brigade General Laksyaka (@AIName "brigadegenerallaksyaka"), extends AggressiveNpcAI2.
 * @author Encom
 */
@AIName("brigadegenerallaksyaka")
public class BrigadeGeneralLaksyakaAI2 extends AggressiveNpcAI2
{
	private static final int OFFERING_NPC_ID = 283115;
	private static final int HELPER_SPAWN_DELAY_MILLIS = 3000;
	private static final int PLAYERS_FOR_RANDOM_SELECTION = 6;
	private static final int MINIMUM_RANDOM_SELECTIONS = 6;

	private boolean isFinalBuff;
	private Future<?> phaseTask;
	private Future<?> skeletonTask;
	private boolean canThink = true;
	private final AtomicBoolean isAggred = new AtomicBoolean(false);
	private final AtomicBoolean isStartedEvent = new AtomicBoolean(false);
	private final AtomicBoolean isStartedEvent2 = new AtomicBoolean(false);
	private final AtomicBoolean isStartedEvent3 = new AtomicBoolean(false);
	private final AtomicBoolean isStartedEvent4 = new AtomicBoolean(false);
	private final AtomicBoolean isStartedEvent5 = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (isAggred.compareAndSet(false, true)) {
			getPosition().getWorldMapInstance().getDoors().get(56).setOpen(false);
		} if (!isFinalBuff && getOwner().getLifeStats().getHpPercentage() <= 25) {
			isFinalBuff = true;
			AI2Actions.useSkill(this, 20731);
		}
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage <= 95) {
			if (isStartedEvent.compareAndSet(false, true)) {
				startPhaseTask();
			}
		} if (hpPercentage <= 70) {
			if (isStartedEvent2.compareAndSet(false, true)) {
				startSkillTask();
			}
		} if (hpPercentage <= 50) {
			if (isStartedEvent3.compareAndSet(false, true)) {
				startPhaseTask();
			}
		} if (hpPercentage <= 30) {
			if (isStartedEvent4.compareAndSet(false, true)) {
				startSkillTask();
			}
		} if (hpPercentage <= 10) {
			if (isStartedEvent5.compareAndSet(false, true)) {
				startPhaseTask();
			}
		}
	}

	private void startPhaseTask() {
		phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			} else {
				forEachLivingPlayerOrRandomSubset(PLAYERS_FOR_RANDOM_SELECTION, MINIMUM_RANDOM_SELECTIONS,
					this::spawnLaksyakaOffering);
			}
		}, 20000, 40000);
	}

	private void spawnLaksyakaOffering(Player player) {
		spawnNpcAtPlayerWithDelay(player, OFFERING_NPC_ID, HELPER_SPAWN_DELAY_MILLIS);
	}

	private void startSkillTask() {
		skeletonTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead())
				cancelTask();
			else {
				startSkeletonEvent();
			}
		}, 5000, 40000);
	}

	private void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isDone()) {
			phaseTask.cancel(true);
		}
	}

	private void cancelTask() {
		if (skeletonTask != null && !skeletonTask.isCancelled()) {
			skeletonTask.cancel(true);
		}
	}

	private void startSkeletonEvent() {
		Npc tiamatEye = getPosition().getWorldMapInstance().getNpc(283178); //Tiamat's Eye.
		List<Player> players = getLifedPlayers();
		Player player = !players.isEmpty() ? players.get(Rnd.get(players.size())) : null;
		SkillEngine.getInstance().applyEffectDirectly(20865, tiamatEye, player, 30000); //Body Snatch.
	}

	@Override
	public boolean canThink() {
		return canThink;
	}

	@Override
	protected void handleDied() {
		cancelTask();
		cancelPhaseTask();
		final WorldPosition p = getPosition();
		if (p != null) {
			deleteNpcs(p.getWorldMapInstance().getNpcs(OFFERING_NPC_ID));
		}
		super.handleDied();
	}


	@Override
	protected void handleSpawned() {
	    super.handleSpawned();
	    getOwner().setNpcType(NpcType.PEACE);
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		cancelPhaseTask();
		cancelTask();
	}

	@Override
	protected void handleBackHome() {
		super.handleBackHome();
		cancelTask();
		cancelPhaseTask();
		canThink = true;
		isAggred.set(false);
		isFinalBuff = false;
		isStartedEvent.set(false);
		isStartedEvent2.set(false);
		isStartedEvent3.set(false);
		isStartedEvent4.set(false);
		isStartedEvent5.set(false);
	}
}
