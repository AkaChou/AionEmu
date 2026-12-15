package com.aionemu.gameserver.ai.instance.tiamatStronghold;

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
 * Tiamat Stronghold 副本 NPC AI：Invincible Shabokan（@AIName "invincibleshabokan"），继承 AggressiveNpcAI2。
 * Tiamat Stronghold instance NPC AI: Invincible Shabokan (@AIName "invincibleshabokan"), extends AggressiveNpcAI2.
 * @author Rinzler
 * @author Ranastic (Encom)
 */
@AIName("invincibleshabokan")
public class InvincibleShabokanAI2 extends AggressiveNpcAI2
{
	private static final int EARTHQUAKE_NPC_ID = 283081;
	private static final int SINK_NPC_ID = 283083;
	private static final int HELPER_SPAWN_DELAY_MILLIS = 3000;
	private static final int PLAYERS_FOR_RANDOM_SELECTION = 6;
	private static final int MINIMUM_RANDOM_SELECTIONS = 6;

	private Future<?> phaseTask;
	private final AtomicBoolean isStartedEvent = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage <= 95 && isStartedEvent.compareAndSet(false, true)) {
			startPhaseTask();
		}
	}

	private void startPhaseTask() {
		phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			} else {
				sendMsg(1500702);
				spawn(EARTHQUAKE_NPC_ID, 1216.7513f, 1069.1871f, 491.32993f, (byte) 59);
				SkillEngine.getInstance().getSkill(getOwner(), 20717, 10, getOwner()).useNoAnimationSkill(); // 天罚之印 I / Tremor.
				forEachLivingPlayerOrRandomSubset(PLAYERS_FOR_RANDOM_SELECTION, MINIMUM_RANDOM_SELECTIONS,
					this::spawnShabokhanSink);
			}
		}, 20000, 40000);
	}

	private void spawnShabokhanSink(Player player) {
		spawnNpcAtPlayerWithDelay(player, SINK_NPC_ID, HELPER_SPAWN_DELAY_MILLIS);
	}

	private void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isDone()) {
			phaseTask.cancel(true);
		}
	}

	private void deleteHelpers() {
		WorldMapInstance instance = getPosition().getWorldMapInstance();
		if (instance != null) {
			deleteNpcs(instance.getNpcs(SINK_NPC_ID));
		}
	}

	@Override
	protected void handleDied() {
		cancelPhaseTask();
		final WorldPosition p = getPosition();
		if (p != null) {
			deleteNpcs(p.getWorldMapInstance().getNpcs(EARTHQUAKE_NPC_ID));
		}
		sendMsg(1500703);
		super.handleDied();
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
		isStartedEvent.set(false);
		super.handleBackHome();
	}
}
