package com.aionemu.gameserver.ai.instance.danuarReliquary;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_FORCED_MOVE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.World;
import com.aionemu.gameserver.world.WorldPosition;

/**
 * 丹努亚尔圣物匣及其变体中莫多尔首领 AI 的共用血量阶段、定时技能和传送流程。
 * Shared health-phase, periodic-skill and teleport flow for Modor bosses in Danuar Reliquary and its variants.
 */
public abstract class AbstractModorAI2 extends AggressiveNpcAI2 {

	protected static final int SKILL_LEVEL = 60;
	protected static final int TELEPORT_DELAY_MILLIS = 2000;
	protected static final int SUMMON_DELAY_MILLIS = 4000;
	protected static final int ORB_SPAWN_DELAY_MILLIS = 11000;

	private static final int TELEPORT_SKILL_ID = 21165;
	private static final int PERIODIC_SKILL_ID = 21171;
	private static final int PERIODIC_SKILL_INTERVAL_MILLIS = 30000;
	private static final int DEFAULT_INITIAL_SKILL_DELAY_MILLIS = 5000;
	private static final int APPROACH_SKILL_ID = 19246;
	private static final int APPROACH_DISTANCE = 25;
	private static final int APPROACH_MESSAGE_1 = 1500737;
	private static final int APPROACH_MESSAGE_2 = 1500738;
	private static final int APPROACH_MESSAGE_3 = 1500740;

	protected static final List<TeleportPoint> THREE_POINT_TELEPORTS = List.of(
		new TeleportPoint(232.426f, 263.818f, 248.6419f, (byte) 115),
		new TeleportPoint(271.426f, 230.243f, 250.9022f, (byte) 38),
		new TeleportPoint(240.130f, 235.219f, 251.1553f, (byte) 17));
	protected static final List<TeleportPoint> FIVE_POINT_TELEPORTS = List.of(
		new TeleportPoint(245.426f, 261.818f, 242.1f, (byte) 114),
		new TeleportPoint(251.426f, 247.243f, 242.1f, (byte) 20),
		new TeleportPoint(261.130f, 247.219f, 242.1f, (byte) 40),
		new TeleportPoint(267.426f, 260.243f, 242.1f, (byte) 65),
		new TeleportPoint(256.426f, 269.243f, 242.1f, (byte) 90));
	protected static final TeleportPoint FIXED_TELEPORT_POINT =
		new TeleportPoint(256.4457f, 257.6867f, 242.30f, (byte) 115);
	protected static final TeleportPoint CENTER_TELEPORT_POINT =
		new TeleportPoint(256, 258, 242, (byte) 10);
	protected static final TeleportPoint FEAR_TELEPORT_POINT =
		new TeleportPoint(232, 263, 249, (byte) 115);
	protected static final TeleportPoint BODYGUARD_ARRIVAL_POINT =
		new TeleportPoint(284.34036f, 262.9162f, 248.851f, (byte) 63);
	protected static final TeleportPoint ENRAGED_ARRIVAL_POINT =
		new TeleportPoint(284, 262, 249, (byte) 63);

	private final AtomicBoolean isHome = new AtomicBoolean(true);
	private final AtomicBoolean approachDialogueStarted = new AtomicBoolean(false);
	private final List<Integer> remainingHealthThresholds = new ArrayList<>();
	private Future<?> skillTask;

	@Override
	protected void handleCreatureMoved(Creature creature) {
		if (!playsApproachDialogue()) {
			super.handleCreatureMoved(creature);
			return;
		}
		if (creature instanceof Player player && MathUtil.getDistance(getOwner(), player) <= APPROACH_DISTANCE
			&& approachDialogueStarted.compareAndSet(false, true)) {
			castSkill(APPROACH_SKILL_ID, SKILL_LEVEL);
			sendInstanceMessage(APPROACH_MESSAGE_1, 3000);
			sendInstanceMessage(APPROACH_MESSAGE_2, 6000);
			sendInstanceMessage(APPROACH_MESSAGE_3, 9000);
		}
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		checkHealthThresholds(getLifeStats().getHpPercentage());
		if (isHome.compareAndSet(true, false)) {
			onFirstAggro();
			startPeriodicSkillTask();
		}
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		resetHealthThresholds();
		onSpawnedAfterThresholds();
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		remainingHealthThresholds.clear();
		onReset();
	}

	@Override
	protected void handleBackHome() {
		resetHealthThresholds();
		if (announcesBossReset()) {
			announceBossReset();
		}
		super.handleBackHome();
		isHome.set(true);
		onReset();
	}

	@Override
	protected void handleDied() {
		List<Integer> summonNpcIds = deathSummonNpcIds();
		if (summonNpcIds.isEmpty()) {
			super.handleDied();
			return;
		}
		WorldPosition position = getPosition();
		if (position != null) {
			for (int npcId : summonNpcIds) {
				deleteNpcs(position.getWorldMapInstance().getNpcs(npcId));
			}
		}
		super.handleDied();
		AI2Actions.deleteOwner(this);
	}

	private void checkHealthThresholds(int hpPercentage) {
		for (Integer percent : remainingHealthThresholds) {
			if (hpPercentage <= percent) {
				onHealthThreshold(percent);
				remainingHealthThresholds.remove(percent);
				return;
			}
		}
	}

	private void resetHealthThresholds() {
		remainingHealthThresholds.clear();
		remainingHealthThresholds.addAll(healthThresholds());
	}

	protected final void startPeriodicSkillTask() {
		skillTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPeriodicSkillTask();
			} else {
				choosePeriodicSkillEvent();
			}
		}, initialSkillDelayMillis(), PERIODIC_SKILL_INTERVAL_MILLIS);
	}

	protected final void cancelPeriodicSkillTask() {
		if (skillTask != null && !skillTask.isCancelled()) {
			skillTask.cancel(true);
		}
	}

	private void choosePeriodicSkillEvent() {
		if (Rnd.get(1, 2) == 1) {
			castSelfSkill(PERIODIC_SKILL_ID, SKILL_LEVEL);
			return;
		}
		int messageId = periodicSkillMessageId();
		if (messageId > 0) {
			sendOwnerMessage(messageId);
		}
		castSelfSkill(secondaryPeriodicSkillId(), SKILL_LEVEL);
	}

	protected final void castSkill(int skillId, int skillLevel) {
		SkillEngine.getInstance().getSkill(getOwner(), skillId, skillLevel, getOwner()).useNoAnimationSkill();
	}

	protected final void castSelfSkill(int skillId, int skillLevel) {
		targetSelf();
		castSkill(skillId, skillLevel);
	}

	protected final void targetSelf() {
		AI2Actions.targetSelf(this);
	}

	protected final void castTeleportSkill() {
		castSkill(TELEPORT_SKILL_ID, SKILL_LEVEL);
	}

	protected final void castSelfTeleportSkill() {
		castSelfSkill(TELEPORT_SKILL_ID, SKILL_LEVEL);
	}

	protected final void sendInstanceMessage(int messageId, int delayMillis) {
		NpcShoutsService.getInstance().sendMsg(getPosition().getWorldMapInstance(), messageId, getObjectId(), false, 0,
			delayMillis);
	}

	protected final void sendOwnerMessage(int messageId) {
		NpcShoutsService.getInstance().sendMsg(getOwner(), messageId, getObjectId(), 0, 0);
	}

	protected final void announceAnotherDimension() {
		broadcastToInstance(SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_Under_Rune_User_Kill);
	}

	private void announceBossReset() {
		broadcastToInstance(SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_Under_Rune_Boss_Reset_Nor);
	}

	private void broadcastToInstance(SM_SYSTEM_MESSAGE message) {
		getPosition().getWorldMapInstance().doOnAllPlayers(player -> {
			if (player.isOnline()) {
				PacketSendUtility.sendPacket(player, message);
			}
		});
	}

	protected final void moveTo(TeleportPoint point) {
		World.getInstance().updatePosition(getOwner(), point.x(), point.y(), point.z(), point.heading());
		PacketSendUtility.broadcastPacketAndReceive(getOwner(), new SM_FORCED_MOVE(getOwner(), getOwner()));
	}

	protected final void moveToFixedPointAfterDelay() {
		scheduleAfterDelay(TELEPORT_DELAY_MILLIS, () -> moveTo(FIXED_TELEPORT_POINT));
	}

	protected final void moveAfterDelay(TeleportPoint point, Runnable beforeMove) {
		scheduleAfterDelay(TELEPORT_DELAY_MILLIS, () -> {
			beforeMove.run();
			moveTo(point);
		});
	}

	protected final void moveRandomlyAfterDelay(List<TeleportPoint> points) {
		scheduleAfterDelay(TELEPORT_DELAY_MILLIS,
			() -> moveTo(points.get(Rnd.get(0, points.size() - 1))));
	}

	protected final void spawnAll(List<SpawnPoint> spawnPoints) {
		for (SpawnPoint spawnPoint : spawnPoints) {
			spawn(spawnPoint.npcId(), spawnPoint.x(), spawnPoint.y(), spawnPoint.z(), spawnPoint.heading());
		}
	}

	protected final void spawnAllAfterSummonDelay(List<SpawnPoint> spawnPoints) {
		scheduleAfterDelay(SUMMON_DELAY_MILLIS, () -> spawnAll(spawnPoints));
	}

	protected final void despawnAndSpawnAfterDelay(int despawnNpcId, List<SpawnPoint> spawnPoints) {
		scheduleAfterDelay(TELEPORT_DELAY_MILLIS, () -> {
			despawnNpc(despawnNpcId);
			spawnAll(spawnPoints);
		});
	}

	protected final void scheduleAfterDelay(int delayMillis, Runnable action) {
		ThreadPoolManager.getInstance().schedule(action, delayMillis);
	}

	protected final void scheduleTeleportActionWhileAlive(Runnable action) {
		if (isAlreadyDead()) {
			return;
		}
		scheduleAfterDelay(TELEPORT_DELAY_MILLIS, () -> {
			if (!isAlreadyDead()) {
				action.run();
			}
		});
	}

	/**
	 * 返回按血量从高到低排列的一次性阶段阈值。
	 * Returns the one-shot health thresholds in descending order.
	 */
	protected abstract List<Integer> healthThresholds();

	/**
	 * 处理达到指定血量阈值时的传送或技能动作。
	 * Handles the teleport or skill action for a reached health threshold.
	 */
	protected abstract void onHealthThreshold(int hpPercent);

	/**
	 * 返回持续技能循环的第二个技能。
	 * Returns the second skill used by the periodic skill loop.
	 */
	protected abstract int secondaryPeriodicSkillId();

	protected int initialSkillDelayMillis() {
		return DEFAULT_INITIAL_SKILL_DELAY_MILLIS;
	}

	protected int periodicSkillMessageId() {
		return 0;
	}

	protected boolean playsApproachDialogue() {
		return false;
	}

	protected boolean announcesBossReset() {
		return false;
	}

	protected boolean cancelsSkillTaskOnReset() {
		return false;
	}

	protected List<Integer> deathSummonNpcIds() {
		return List.of();
	}

	protected void onFirstAggro() {
	}

	protected void onSpawnedAfterThresholds() {
	}

	protected void onReset() {
		if (cancelsSkillTaskOnReset()) {
			cancelPeriodicSkillTask();
		}
	}

	/**
	 * 副本内的传送落点。
	 * Teleport destination inside the instance.
	 */
	public record TeleportPoint(float x, float y, float z, byte heading) {
	}

	/**
	 * 延迟生成怪物的 NPC 与位置。
	 * NPC and position of a delayed spawn.
	 */
	public record SpawnPoint(int npcId, float x, float y, float z, byte heading) {
	}
}
