package com.aionemu.gameserver.ai.instance.illuminaryObelisk;

import com.aionemu.gameserver.ai.AbstractPeriodicSummonBossAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.List;
import java.util.concurrent.Future;

/**
 * Illuminary Obelisk 迪纳图姆变体共用的引爆倒计时、维护装置召唤和清理流程。
 * Shared detonation countdown, maintenance device summon and cleanup flow for Dynatoum variants.
 */
public abstract class AbstractDynatoumAI2 extends AbstractPeriodicSummonBossAI2 {

	private static final int MAINTENANCE_DEVICE_NPC_ID = 284861;

	private Future<?> detonationTask;

	/**
	 * 返回按触发顺序排列的倒计时通告。
	 * Returns the countdown notices in trigger order.
	 */
	protected abstract List<CountdownNotice> countdownNotices();

	/**
	 * 返回引爆并删除首领前的总等待时间。
	 * Returns the total delay before detonation removes the boss.
	 */
	protected abstract int detonationDelayMillis();

	@Override
	protected int phaseHealthPercent() {
		return 85;
	}

	@Override
	protected void onFirstAggro() {
		for (CountdownNotice notice : countdownNotices()) {
			NpcShoutsService.getInstance().sendMsg(getOwner(), notice.messageId(), notice.elapsedMillis());
		}
		detonationTask = ThreadPoolManager.getInstance()
			.schedule(() -> AI2Actions.deleteOwner(this), detonationDelayMillis());
	}

	@Override
	protected void runPhaseTick() {
		spawnPhaseHelpers(this::spawnMaintenanceDevice);
	}

	private void spawnMaintenanceDevice(Player player) {
		spawnPhaseHelperAtPlayer(player, MAINTENANCE_DEVICE_NPC_ID);
	}

	@Override
	protected void deletePhaseHelpers(WorldMapInstance instance) {
		deleteNpcs(instance.getNpcs(MAINTENANCE_DEVICE_NPC_ID));
	}

	@Override
	protected boolean resetsFirstAggroOnBackHome() {
		return true;
	}

	@Override
	protected void beforePhaseCleanupOnDeath() {
		cancelDetonationTask();
	}

	@Override
	protected void onPhaseBackHome() {
		cancelDetonationTask();
	}

	@Override
	protected void onPhaseDespawned() {
		cancelDetonationTask();
	}

	private void cancelDetonationTask() {
		if (detonationTask != null && !detonationTask.isDone()) {
			detonationTask.cancel(true);
		}
	}

	/**
	 * 首领首次受击后延后发送的一条倒计时通告。
	 * A countdown notice sent after a delay once the boss receives its first attack.
	 */
	protected record CountdownNotice(int messageId, int elapsedMillis) {
	}
}
