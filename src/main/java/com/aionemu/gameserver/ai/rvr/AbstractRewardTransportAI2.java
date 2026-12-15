package com.aionemu.gameserver.ai.rvr;

import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.gameserver.ai.GeneralNpcAI2;
import com.aionemu.gameserver.ai2.manager.WalkManager;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.World;

/**
 * RvR 奖励运输载具共用的接近启动、路线行走、攻击与摧毁公告流程。
 * Shared proximity start, route walking, attack and destruction announcement flow for RvR reward transports.
 */
public abstract class AbstractRewardTransportAI2 extends GeneralNpcAI2 {

	private static final int REWARD_TRANSPORT_SKILL_ID = 17774;
	private static final int REWARD_TRANSPORT_SKILL_LEVEL = 1;
	private static final int ACTIVATION_DISTANCE = 100;
	private static final int MOVING_STATE = 1;

	private final AtomicBoolean attacked = new AtomicBoolean();
	private final AtomicBoolean startedEvent = new AtomicBoolean();

	@Override
	public boolean canThink() {
		return !startedEvent.get();
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		if (creature instanceof Player player && MathUtil.getDistance(getOwner(), player) <= ACTIVATION_DISTANCE
			&& startedEvent.compareAndSet(false, true)) {
			getSpawnTemplate().setWalkerId(walkerId());
			WalkManager.startWalking(this);
			getOwner().setState(MOVING_STATE);
			PacketSendUtility.broadcastPacket(getOwner(),
				new SM_EMOTION(getOwner(), EmotionType.START_EMOTE2, 0, getObjectId()));
		}
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (attacked.compareAndSet(false, true) && getNpcId() == transportNpcId()) {
			broadcast(attackMessage());
		}
	}

	@Override
	protected void handleSpawned() {
		applyRewardTransportEffect();
		super.handleSpawned();
	}

	@Override
	protected void handleBackHome() {
		applyRewardTransportEffect();
		super.handleBackHome();
	}

	@Override
	protected void handleDied() {
		getOwner().getEffectController().removeEffect(REWARD_TRANSPORT_SKILL_ID);
		broadcast(destroyedMessage());
		super.handleDied();
	}

	private void applyRewardTransportEffect() {
		SkillEngine.getInstance()
			.getSkill(getOwner(), REWARD_TRANSPORT_SKILL_ID, REWARD_TRANSPORT_SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
	}

	private void broadcast(SM_SYSTEM_MESSAGE message) {
		World.getInstance().doOnAllPlayers(player -> {
			if (player.isOnline()) {
				PacketSendUtility.sendPacket(player, message);
			}
		});
	}

	/**
	 * 返回载具启动时使用的行走路线 ID。
	 * Returns the walker ID used when the transport starts moving.
	 */
	protected abstract String walkerId();

	/**
	 * 返回该运输载具对应的 NPC 模板 ID。
	 * Returns the NPC template ID of this transport.
	 */
	protected abstract int transportNpcId();

	/**
	 * 返回载具首次受到攻击时广播的消息。
	 * Returns the message broadcast when the transport is attacked for the first time.
	 */
	protected abstract SM_SYSTEM_MESSAGE attackMessage();

	/**
	 * 返回载具被摧毁时广播的消息。
	 * Returns the message broadcast when the transport is destroyed.
	 */
	protected abstract SM_SYSTEM_MESSAGE destroyedMessage();
}
