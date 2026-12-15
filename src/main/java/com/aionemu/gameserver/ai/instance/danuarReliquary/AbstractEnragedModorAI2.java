package com.aionemu.gameserver.ai.instance.danuarReliquary;

import java.util.List;

/**
 * 莫多尔狂怒形态及其变体的共用高频阶段、复仇球、恐惧和召唤流程。
 * Shared dense-phase, revenge-orb, fear and summon flow for Enraged Modor and its variants.
 */
public abstract class AbstractEnragedModorAI2 extends AbstractModorAI2 {

	private static final int PERIODIC_SECONDARY_SKILL_ID = 21176;
	private static final int ORB_SKILL_ID = 21177;
	private static final int ORB_SKILL_LEVEL = 1;
	private static final int FEAR_SKILL_ID = 21268;
	private static final int FEAR_CAST_DELAY_MILLIS = 3000;
	private static final int SPAWN_BUFF_SKILL_ID = 21169;
	private static final int SPAWN_BUFF_SKILL_LEVEL = 1;
	private static final int INITIAL_SKILL_DELAY_MILLIS = 4000;
	private static final List<Integer> HEALTH_THRESHOLDS =
		List.of(90, 85, 75, 70, 65, 60, 50, 45, 40, 35, 30, 25, 20, 15, 10, 5);
	protected static final List<SpawnPoint> ORB_SPAWNS = List.of(
		new SpawnPoint(284443, 256.45197f, 257.91986f, 241.78688f, (byte) 90));

	@Override
	protected final List<Integer> healthThresholds() {
		return HEALTH_THRESHOLDS;
	}

	@Override
	protected final int secondaryPeriodicSkillId() {
		return PERIODIC_SECONDARY_SKILL_ID;
	}

	@Override
	protected final int initialSkillDelayMillis() {
		return INITIAL_SKILL_DELAY_MILLIS;
	}

	@Override
	protected final boolean cancelsSkillTaskOnReset() {
		return true;
	}

	@Override
	protected final void onSpawnedAfterThresholds() {
		castSkill(SPAWN_BUFF_SKILL_ID, SPAWN_BUFF_SKILL_LEVEL);
	}

	@Override
	protected final void onHealthThreshold(int hpPercent) {
		switch (hpPercent) {
			case 90 -> {
				riseToArrival();
				afterHealthThreshold(true);
			}
			case 85, 70, 60, 45, 35, 25, 15 -> {
				triggerOrb();
				afterHealthThreshold(false);
			}
			case 75, 30, 10 -> {
				teleportToRandomPosition(hpPercent);
				afterHealthThreshold(true);
			}
			case 65 -> {
				teleportToCenter();
				afterHealthThreshold(true);
			}
			case 50 -> {
				castFear();
				afterHealthThreshold(false);
			}
			case 40 -> {
				riseToCenter(firstSummonGroup());
				afterHealthThreshold(true);
			}
			case 20, 5 -> {
				riseToCenter(secondSummonGroup());
				afterHealthThreshold(true);
			}
		}
	}

	protected static List<SpawnPoint> summonGroup(int firstNpcId, int secondNpcId, int thirdNpcId, int fourthNpcId) {
		return List.of(
			new SpawnPoint(firstNpcId, 271.12497f, 247.17401f, 242.625f, (byte) 90),
			new SpawnPoint(secondNpcId, 244.12497f, 245.17401f, 242.625f, (byte) 90),
			new SpawnPoint(thirdNpcId, 243.12497f, 270.17401f, 242.625f, (byte) 90),
			new SpawnPoint(fourthNpcId, 268.12497f, 271.17401f, 242.625f, (byte) 90));
	}

	private void triggerOrb() {
		castSelfSkill(ORB_SKILL_ID, ORB_SKILL_LEVEL);
		scheduleAfterDelay(ORB_SPAWN_DELAY_MILLIS, () -> {
			if (!isAlreadyDead()) {
				spawnAll(ORB_SPAWNS);
			}
		});
	}

	private void riseToArrival() {
		prepareRiseTeleport(false);
		moveAfterDelay(ENRAGED_ARRIVAL_POINT, () -> spawnAllAfterSummonDelay(firstSummonGroup()));
	}

	private void riseToCenter(List<SpawnPoint> summons) {
		prepareRiseTeleport(true);
		moveAfterDelay(CENTER_TELEPORT_POINT, () -> spawnAllAfterSummonDelay(summons));
	}

	private void teleportToRandomPosition(int hpPercent) {
		castSelfTeleportSkill();
		notifyRandomTeleport(hpPercent);
		moveRandomlyAfterDelay(THREE_POINT_TELEPORTS);
	}

	private void teleportToCenter() {
		castSelfTeleportSkill();
		notifyCenterTeleport();
		moveAfterDelay(CENTER_TELEPORT_POINT, () -> spawnAllAfterSummonDelay(firstSummonGroup()));
	}

	private void castFear() {
		castSelfSkill(FEAR_SKILL_ID, SKILL_LEVEL);
		scheduleAfterDelay(FEAR_CAST_DELAY_MILLIS, () -> {
			castSelfTeleportSkill();
			scheduleAfterDelay(TELEPORT_DELAY_MILLIS, () -> moveTo(FEAR_TELEPORT_POINT));
		});
	}

	protected abstract List<SpawnPoint> firstSummonGroup();

	protected abstract List<SpawnPoint> secondSummonGroup();

	protected void afterHealthThreshold(boolean teleportStep) {
	}

	protected void prepareRiseTeleport(boolean centerTeleport) {
	}

	protected void notifyRandomTeleport(int hpPercent) {
	}

	protected void notifyCenterTeleport() {
	}
}
