package com.aionemu.gameserver.ai.instance.steelRake;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.manager.WalkManager;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_ACTION;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 钢铁耙号两次 Anikiki 遭遇共用的接近触发、巡逻和随从增益流程。
 * Shared proximity trigger, patrol and escort buff flow for both Anikiki encounters aboard the Steel Rake.
 */
public abstract class AbstractAnikikiAI2 extends AggressiveNpcAI2 {

	private static final int PATROL_NPC_ID = 700553;
	private static final int PROXIMITY_DISTANCE = 8;
	private static final int WALK_STATE = 1;
	private static final int EMOTE_STATE = 64;
	private static final int EMOTE_POINT = 8;
	private static final int EXIT_POINT = 12;
	private static final int PATROL_BUFF_SKILL_ID = 18189;
	private static final int PATROL_BUFF_SKILL_LEVEL = 20;
	private static final int PATROL_BUFF_DELAY_MILLIS = 5_000;
	private static final int SHOUT_MESSAGE_ID = 1400262;
	private static final int SHOUT_DELAY_MILLIS = 3_000;
	private static final List<PatrolSpawn> PATROL_SPAWNS = List.of(
		new PatrolSpawn(611f, 481f, 936f, (byte) 90),
		new PatrolSpawn(657f, 482f, 936f, (byte) 60),
		new PatrolSpawn(626f, 540f, 936f, (byte) 1),
		new PatrolSpawn(645f, 534f, 936f, (byte) 75));

	private final AtomicBoolean walkEventStarted = new AtomicBoolean(false);

	@Override
	public void think() {
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		if (creature instanceof Player player && MathUtil.getDistance(getOwner(), player) <= PROXIMITY_DISTANCE
			&& walkEventStarted.compareAndSet(false, true)) {
			getSpawnTemplate().setWalkerId(walkerId());
			WalkManager.startWalking(this);
			getOwner().setState(WALK_STATE);
			PacketSendUtility.broadcastPacket(getOwner(),
				new SM_EMOTION(getOwner(), EmotionType.START_EMOTE2, 0, getObjectId()));
			for (PatrolSpawn spawn : PATROL_SPAWNS) {
				spawn(PATROL_NPC_ID, spawn.x(), spawn.y(), spawn.z(), spawn.heading());
			}
			PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, questDurationSeconds()));
			NpcShoutsService.getInstance().sendMsg(getOwner(), SHOUT_MESSAGE_ID, SHOUT_DELAY_MILLIS);
		}
	}

	@Override
	protected void handleMoveArrived() {
		int point = getOwner().getMoveController().getCurrentPoint();
		super.handleMoveArrived();
		if (getNpcId() != primaryNpcId()) {
			return;
		}
		if (point == EMOTE_POINT) {
			getOwner().setState(EMOTE_STATE);
			PacketSendUtility.broadcastPacket(getOwner(),
				new SM_EMOTION(getOwner(), EmotionType.START_EMOTE2, 0, getObjectId()));
		} else if (point == EXIT_POINT) {
			getSpawnTemplate().setWalkerId(null);
			WalkManager.stopWalking(this);
			AI2Actions.deleteOwner(this);
		}
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		if (getNpcId() == primaryNpcId()) {
			return;
		}
		ThreadPoolManager.getInstance().schedule(() -> {
			SkillEngine.getInstance().getSkill(getOwner(), PATROL_BUFF_SKILL_ID, PATROL_BUFF_SKILL_LEVEL, getOwner())
				.useNoAnimationSkill();
			getLifeStats().setCurrentHp(getLifeStats().getMaxHp());
		}, PATROL_BUFF_DELAY_MILLIS);
	}

	/**
	 * 返回控制整场巡逻遭遇的主 NPC ID。
	 * Returns the primary NPC ID that controls the encounter and patrol.
	 */
	protected abstract int primaryNpcId();

	/**
	 * 返回主 NPC 使用的行走路径 ID。
	 * Returns the walker ID used by the primary NPC.
	 */
	protected abstract String walkerId();

	/**
	 * 返回接近触发后任务倒计时的秒数。
	 * Returns the quest countdown in seconds after the proximity trigger.
	 */
	protected abstract int questDurationSeconds();

	/**
	 * 巡逻随从的刷新位置与朝向。
	 * Spawn location and heading for a patrol escort.
	 */
	protected record PatrolSpawn(float x, float y, float z, byte heading) {
	}
}
