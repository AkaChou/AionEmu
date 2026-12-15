package com.aionemu.gameserver.ai.instance.danuarReliquary;

import java.util.List;

/**
 * 莫多尔诅咒形态及其变体的共用五阶段传送、护卫召唤和分裂流程。
 * Shared five-phase teleport, bodyguard-summon and split flow for Cursed Modor and its variants.
 */
public abstract class AbstractCursedModorAI2 extends AbstractModorAI2 {

	private static final int SECONDARY_PERIODIC_SKILL_ID = 21229;
	private static final List<Integer> HEALTH_THRESHOLDS = List.of(75, 70, 65, 60, 50);
	protected static final List<SpawnPoint> BODYGUARD_SPAWNS = List.of(
		new SpawnPoint(284380, 244.12497f, 276.17401f, 242.625f, (byte) 0),
		new SpawnPoint(284381, 263.12497f, 276.17401f, 242.625f, (byte) 0),
		new SpawnPoint(284382, 253.12497f, 277.17401f, 242.625f, (byte) 0));

	@Override
	protected final List<Integer> healthThresholds() {
		return HEALTH_THRESHOLDS;
	}

	@Override
	protected final int secondaryPeriodicSkillId() {
		return SECONDARY_PERIODIC_SKILL_ID;
	}

	@Override
	protected final void onHealthThreshold(int hpPercent) {
		switch (hpPercent) {
			case 75 -> {
				onBodyguardThreshold();
				teleportWithBodyguards();
				afterHealthThreshold();
			}
			case 70 -> {
				teleportToRandomPosition();
				afterHealthThreshold();
			}
			case 65 -> {
				if (restartsPeriodicSkillTaskBeforeRingTeleport()) {
					startPeriodicSkillTask();
				}
				teleportToRingPosition();
				if (!restartsPeriodicSkillTaskBeforeRingTeleport()) {
					startPeriodicSkillTask();
				}
				afterHealthThreshold();
			}
			case 60 -> {
				teleportToFixedPosition();
				afterHealthThreshold();
			}
			case 50 -> {
				splitIntoMinions();
				afterHealthThreshold();
			}
		}
	}

	private void teleportWithBodyguards() {
		if (isAlreadyDead()) {
			return;
		}
		prepareBodyguardTeleport();
		scheduleTeleportActionWhileAlive(() -> {
			spawnAll(BODYGUARD_SPAWNS);
			moveTo(BODYGUARD_ARRIVAL_POINT);
		});
	}

	private void teleportToRandomPosition() {
		castSelfTeleportSkill();
		notifyRandomTeleport();
		moveRandomlyAfterDelay(THREE_POINT_TELEPORTS);
	}

	private void teleportToRingPosition() {
		castTeleportSkill();
		notifyRingTeleport();
		moveRandomlyAfterDelay(FIVE_POINT_TELEPORTS);
	}

	private void teleportToFixedPosition() {
		targetSelf();
		prepareFixedTeleport();
		moveToFixedPointAfterDelay();
	}

	private void splitIntoMinions() {
		targetSelf();
		prepareSplitTeleport();
		despawnAndSpawnAfterDelay(splitBossNpcId(), splitBossSpawns());
	}

	private void afterHealthThreshold() {
		if (announcesAnotherDimensionOnThreshold()) {
			announceAnotherDimension();
		}
	}

	protected void onBodyguardThreshold() {
	}

	protected abstract void prepareBodyguardTeleport();

	protected boolean restartsPeriodicSkillTaskBeforeRingTeleport() {
		return false;
	}

	protected void notifyRandomTeleport() {
	}

	protected void notifyRingTeleport() {
	}

	protected void prepareFixedTeleport() {
	}

	protected abstract void prepareSplitTeleport();

	protected abstract int splitBossNpcId();

	protected abstract List<SpawnPoint> splitBossSpawns();

	protected boolean announcesAnotherDimensionOnThreshold() {
		return true;
	}
}
