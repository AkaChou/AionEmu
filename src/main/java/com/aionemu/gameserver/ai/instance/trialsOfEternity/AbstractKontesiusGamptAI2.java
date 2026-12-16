package com.aionemu.gameserver.ai.instance.trialsOfEternity;

import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.manager.WalkManager;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 永恒试炼三位 Kontesius 守卫共用的接近触发、巡逻表演和延迟离场流程。
 * Shared proximity trigger, patrol performance and delayed despawn flow for the three Trials of Eternity guards.
 */
public abstract class AbstractKontesiusGamptAI2 extends AggressiveNpcAI2 {

	private static final int TRIGGER_RANGE = 10;
	private static final int WALKING_STATE = 1;

	private final AtomicBoolean startedEvent = new AtomicBoolean(false);
	private boolean canThink = true;

	@Override
	public boolean canThink() {
		return canThink;
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		if (creature instanceof Player player
			&& MathUtil.getDistance(getOwner(), player) <= TRIGGER_RANGE
			&& startedEvent.compareAndSet(false, true)) {
			canThink = false;
			getSpawnTemplate().setWalkerId(walkerId());
			WalkManager.startWalking(this);
			getOwner().setState(WALKING_STATE);
			PacketSendUtility.broadcastPacket(getOwner(),
				new SM_EMOTION(getOwner(), EmotionType.START_EMOTE2, 0, getObjectId()));
			ThreadPoolManager.getInstance().schedule(() -> {
				if (!isAlreadyDead()) {
					AI2Actions.deleteOwner(this);
				}
			}, despawnDelayMillis());
		}
	}

	/**
	 * 返回守卫巡逻使用的行走路径 ID。
	 * Returns the walking path ID used by the guard's patrol.
	 */
	protected abstract String walkerId();

	/**
	 * 返回巡逻触发后删除守卫的延迟毫秒数。
	 * Returns the delay in milliseconds before deleting the guard after the patrol trigger.
	 */
	protected abstract int despawnDelayMillis();
}
