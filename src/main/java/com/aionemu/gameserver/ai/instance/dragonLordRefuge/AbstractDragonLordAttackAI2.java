package com.aionemu.gameserver.ai.instance.dragonLordRefuge;

import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldPosition;

/**
 * 龙主避难所攻击型从属 NPC 共用的阶段技能、召唤物清理和广播。
 * Shared phase skill, helper cleanup and broadcasts for attack minions in Dragon Lord Refuge.
 */
public abstract class AbstractDragonLordAttackAI2 extends AggressiveNpcAI2 {

	private static final int MAX_TARGET_SPAWNS = 6;
	private static final int AGGRO_MESSAGE = 1401152;
	private static final int PHASE_MESSAGE = 1401154;
	private static final int DEATH_MESSAGE = 1401141;
	private static final int DEATH_END_MESSAGE = 1401151;

	private final int attackSkillId;
	private final int[] helperNpcIds;
	private Future<?> phaseTask;
	private final AtomicBoolean aggroNotified = new AtomicBoolean(false);
	private final AtomicBoolean phaseStarted = new AtomicBoolean(false);

	/**
	 * 固定该从属 NPC 使用的阶段技能和同时生成的召唤物。
	 * Fixes the phase skill and helpers spawned together by this minion.
	 *
	 * @param attackSkillId 阶段技能 ID / phase skill id
	 * @param helperNpcIds 召唤物 NPC ID / helper NPC ids
	 */
	protected AbstractDragonLordAttackAI2(int attackSkillId, int... helperNpcIds) {
		this.attackSkillId = attackSkillId;
		this.helperNpcIds = helperNpcIds.clone();
	}

	@Override
	protected void handleDespawned() {
		cancelPhaseTask();
		super.handleDespawned();
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (aggroNotified.compareAndSet(false, true)) {
			sendMessage(AGGRO_MESSAGE);
		}
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage <= 95 && phaseStarted.compareAndSet(false, true)) {
			sendMessage(PHASE_MESSAGE);
			startPhaseTask();
		}
	}

	private void startPhaseTask() {
		phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			} else {
				SkillEngine.getInstance().getSkill(getOwner(), attackSkillId, 60, getOwner()).useNoAnimationSkill();
				forEachLivingPlayerOrRandomSubset(MAX_TARGET_SPAWNS, MAX_TARGET_SPAWNS,
					this::scheduleHelperSpawns);
			}
		}, 3000, 15000);
	}

	private void scheduleHelperSpawns(Player player) {
		spawnNpcGroupAtPlayerWithDelay(player, 3000, helperNpcIds);
	}

	private void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isDone()) {
			phaseTask.cancel(true);
		}
	}

	@Override
	protected void handleBackHome() {
		cancelPhaseTask();
		phaseStarted.set(false);
		aggroNotified.set(false);
		super.handleBackHome();
	}

	@Override
	protected void handleDied() {
		WorldPosition position = getPosition();
		if (position != null) {
			for (int helperNpcId : helperNpcIds) {
				deleteNpcs(position.getWorldMapInstance().getNpcs(helperNpcId));
			}
		}
		cancelPhaseTask();
		sendMessage(DEATH_MESSAGE);
		sendMessage(DEATH_END_MESSAGE);
		super.handleDied();
	}

	private void sendMessage(int messageId) {
		NpcShoutsService.getInstance().sendMsg(getOwner(), messageId, getObjectId(), false, 0, 0);
	}
}
