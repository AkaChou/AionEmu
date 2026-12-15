package com.aionemu.gameserver.ai;

import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 周期性施放召唤仪式并延迟刷新两只 Sheban Mystical Tyrhund 的首领共用流程。
 * Shared flow for bosses that periodically cast Summoning Ritual and spawn two Sheban Mystical Tyrhunds after
 * a delay.
 */
public abstract class AbstractTyrhundSummonerAI2 extends AbstractStageBossAI2 {

	private static final int TYRHUND_NPC_ID = 284455;
	private static final int SUMMONING_RITUAL_SKILL_ID = 20657;
	private static final int SUMMONING_RITUAL_SKILL_LEVEL = 1;
	private static final int STAGE_ONE_INTERVAL_MILLIS = 50000;
	private static final int TYRHUND_SPAWN_DELAY_MILLIS = 3000;

	@Override
	protected void checkPercentage(int hpPercentage) {
		if (hpPercentage <= 90 && stage() < 1) {
			stage1();
			setStage(1);
		}
	}

	private void stage1() {
		if (isAliveAndStarted()) {
			castSelfSkill(SUMMONING_RITUAL_SKILL_ID, SUMMONING_RITUAL_SKILL_LEVEL);
			scheduleTyrhundSpawn();
			scheduleStage1();
		}
	}

	private void scheduleTyrhundSpawn() {
		if (!isAlreadyDead()) {
			ThreadPoolManager.getInstance().schedule(() -> {
				if (!isAlreadyDead()) {
					SpawnPoint first = firstTyrhundSpawn();
					SpawnPoint second = secondTyrhundSpawn();
					spawn(TYRHUND_NPC_ID, first.x(), first.y(), first.z(), first.heading());
					spawn(TYRHUND_NPC_ID, second.x(), second.y(), second.z(), second.heading());
				}
			}, TYRHUND_SPAWN_DELAY_MILLIS);
		}
	}

	private void scheduleStage1() {
		if (isStarted() || isAlreadyDead()) {
			ThreadPoolManager.getInstance().schedule(this::stage1, STAGE_ONE_INTERVAL_MILLIS);
		}
	}

	@Override
	protected void onReset() {
		despawnNpc(TYRHUND_NPC_ID);
	}

	/**
	 * 返回第一只提尔洪德的刷新点。
	 * Returns the spawn point of the first Tyrhund.
	 */
	protected abstract SpawnPoint firstTyrhundSpawn();

	/**
	 * 返回第二只提尔洪德的刷新点。
	 * Returns the spawn point of the second Tyrhund.
	 */
	protected abstract SpawnPoint secondTyrhundSpawn();

	/**
	 * 创建提尔洪德刷新点。
	 * Creates a Tyrhund spawn point.
	 */
	protected static SpawnPoint spawnPoint(float x, float y, float z, byte heading) {
		return new SpawnPoint(x, y, z, heading);
	}

	/**
	 * 提尔洪德刷新点。
	 * Spawn point for a Tyrhund.
	 */
	protected record SpawnPoint(float x, float y, float z, byte heading) {
	}
}
