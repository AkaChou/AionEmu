package com.aionemu.gameserver.ai.instance.ophidanBridge;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.GeneralNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.manager.WalkManager;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 奥菲丹桥三名逃亡者共用的追逐触发、分岔路线、脱逃喊话和销毁流程。
 * Shared pursuit triggers, branching routes, escape shouts and teardown for the three Ophidan Bridge fugitives.
 */
public abstract class AbstractOphidanBridgeFugitiveAI2 extends GeneralNpcAI2 {

	private static final int CHASE_TRIGGER_RANGE = 15;
	private static final int WALKING_STATE = 1;
	private static final int POST_TRIGGER_DESPAWN_DELAY_MILLIS = 6_000;
	private static final int ESCAPE_DELAY_MILLIS = 480_000;
	private static final int EIGHT_MINUTE_WARNING_DELAY_MILLIS = 0;
	private static final int FOUR_MINUTE_WARNING_DELAY_MILLIS = 240_000;
	private static final int ONE_MINUTE_WARNING_DELAY_MILLIS = 420_000;
	private static final int EIGHT_MINUTE_WARNING_MESSAGE_ID = 1402860;
	private static final int FOUR_MINUTE_WARNING_MESSAGE_ID = 1402861;
	private static final int ONE_MINUTE_WARNING_MESSAGE_ID = 1402862;
	private static final SM_SYSTEM_MESSAGE SHARED_RENDEZVOUS_MESSAGE =
		SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Point_02;
	private static final SpawnPoint FIRST_POST_SPAWN =
		new SpawnPoint(673.1745f, 465.6297f, 599.5734f, (byte) 1);
	private static final SpawnPoint FIRST_BRANCH_SPAWN =
		new SpawnPoint(524.93365f, 437.3637f, 620.2102f, (byte) 114);
	private static final SpawnPoint SECOND_BRANCH_SPAWN =
		new SpawnPoint(606.0667f, 556.59625f, 590.5f, (byte) 105);
	private static final SpawnPoint RENDEZVOUS_SPAWN =
		new SpawnPoint(479.04312f, 528.6785f, 597.375f, (byte) 9);
	private static final SpawnPoint LEADER_SPAWN =
		new SpawnPoint(329.5612f, 489.43942f, 607.64343f, (byte) 1);
	private static final MoveTarget TO_FIRST_POST = new MoveTarget(754.0731f, 487.0167f, 584.6798f);
	private static final MoveTarget TO_FIRST_BRANCH = new MoveTarget(653.04736f, 437.94086f, 603.3876f);
	private static final MoveTarget TO_SECOND_BRANCH = new MoveTarget(673.487f, 510.5843f, 596.98785f);
	private static final MoveTarget TO_RENDEZVOUS_FROM_FIRST =
		new MoveTarget(537.80994f, 477.11905f, 615.0119f);
	private static final MoveTarget TO_RENDEZVOUS_FROM_SECOND =
		new MoveTarget(574.60815f, 565.70074f, 595.37823f);
	private static final MoveTarget TO_LEADER = new MoveTarget(462.4221f, 499.83743f, 597.72363f);

	private final FugitiveProfile profile;
	private final Map<Integer, List<ChaseStep>> chaseSteps;
	private final AtomicBoolean attackStarted = new AtomicBoolean(false);
	private final AtomicBoolean chaseStarted = new AtomicBoolean(false);
	private Future<?> escapeTask;
	private boolean canThink = true;

	protected AbstractOphidanBridgeFugitiveAI2(FugitiveProfile profile) {
		this.profile = profile;
		this.chaseSteps = Map.of(
			profile.initialNpcId(), List.of(
				new ChaseStep(profile.firstPostNpcId(), FIRST_POST_SPAWN, TO_FIRST_POST,
					profile.startMessage())),
			profile.firstPostNpcId(), List.of(
				new ChaseStep(profile.firstBranchNpcId(), FIRST_BRANCH_SPAWN, TO_FIRST_BRANCH,
					profile.pointOneMessage()),
				new ChaseStep(profile.secondBranchNpcId(), SECOND_BRANCH_SPAWN, TO_SECOND_BRANCH,
					profile.pointOneMessage())),
			profile.firstBranchNpcId(), List.of(
				new ChaseStep(profile.rendezvousNpcId(), RENDEZVOUS_SPAWN, TO_RENDEZVOUS_FROM_FIRST,
					profile.pointTwoMessage())),
			profile.secondBranchNpcId(), List.of(
				new ChaseStep(profile.rendezvousNpcId(), RENDEZVOUS_SPAWN, TO_RENDEZVOUS_FROM_SECOND,
					SHARED_RENDEZVOUS_MESSAGE)),
			profile.rendezvousNpcId(), List.of(
				new ChaseStep(profile.leaderNpcId(), LEADER_SPAWN, TO_LEADER, profile.pointThreeMessage())));
	}

	@Override
	public boolean canThink() {
		return canThink;
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (attackStarted.compareAndSet(false, true) && getNpcId() == profile.leaderNpcId()) {
			NpcShoutsService.getInstance().sendMsg(getOwner(), EIGHT_MINUTE_WARNING_MESSAGE_ID,
				EIGHT_MINUTE_WARNING_DELAY_MILLIS);
			NpcShoutsService.getInstance().sendMsg(getOwner(), FOUR_MINUTE_WARNING_MESSAGE_ID,
				FOUR_MINUTE_WARNING_DELAY_MILLIS);
			NpcShoutsService.getInstance().sendMsg(getOwner(), ONE_MINUTE_WARNING_MESSAGE_ID,
				ONE_MINUTE_WARNING_DELAY_MILLIS);
			escapeTask = ThreadPoolManager.getInstance().schedule(
				() -> AI2Actions.deleteOwner(this), ESCAPE_DELAY_MILLIS);
		}
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		super.handleCreatureMoved(creature);
		List<ChaseStep> choices = chaseSteps.get(getNpcId());
		if (choices == null || !isInRange(creature, CHASE_TRIGGER_RANGE) || !(creature instanceof Player)) {
			return;
		}
		if (!chaseStarted.compareAndSet(false, true)) {
			return;
		}
		ChaseStep step = choices.size() == 1
			? choices.getFirst()
			: choices.get(Rnd.get(1, choices.size()) - 1);
		startChase(step);
	}

	private void startChase(ChaseStep step) {
		canThink = false;
		SpawnPoint spawnPoint = step.spawn();
		spawn(step.nextNpcId(), spawnPoint.x(), spawnPoint.y(), spawnPoint.z(), spawnPoint.heading());
		PacketSendUtility.npcSendPacketTime(getOwner(), step.message(), 0);
		MoveTarget moveTarget = step.move();
		getOwner().getMoveController().moveToPoint(moveTarget.x(), moveTarget.y(), moveTarget.z());
		WalkManager.startWalking(this);
		getOwner().setState(WALKING_STATE);
		PacketSendUtility.broadcastPacket(getOwner(),
			new SM_EMOTION(getOwner(), EmotionType.START_EMOTE2, 0, getObjectId()));
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isAlreadyDead()) {
				AI2Actions.deleteOwner(this);
			}
		}, POST_TRIGGER_DESPAWN_DELAY_MILLIS);
	}

	@Override
	protected void handleDied() {
		if (escapeTask != null && !escapeTask.isDone()) {
			escapeTask.cancel(true);
		}
		super.handleDied();
	}

	/**
	 * 一名逃亡者的 NPC 链和阶段消息。
	 * One fugitive's NPC chain and stage messages.
	 */
	protected record FugitiveProfile(int initialNpcId, int firstPostNpcId, int firstBranchNpcId,
		int secondBranchNpcId, int rendezvousNpcId, int leaderNpcId, SM_SYSTEM_MESSAGE startMessage,
		SM_SYSTEM_MESSAGE pointOneMessage, SM_SYSTEM_MESSAGE pointTwoMessage,
		SM_SYSTEM_MESSAGE pointThreeMessage) {
	}

	private record SpawnPoint(float x, float y, float z, byte heading) {
	}

	private record MoveTarget(float x, float y, float z) {
	}

	private record ChaseStep(int nextNpcId, SpawnPoint spawn, MoveTarget move, SM_SYSTEM_MESSAGE message) {
	}
}
