package com.aionemu.gameserver.ai.rvr;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.services.RvrService;
import com.aionemu.gameserver.utils.MathUtil;

/**
 * 战舰入侵指挥官共用的接近喊话、死亡停止入侵与次元漩涡刷新流程。
 * Shared proximity shout, invasion stop on death and dimensional vortex spawn flow for warship commanders.
 */
public abstract class AbstractWarshipCommanderAI2 extends AggressiveNpcAI2 {

	private static final int TRIGGER_RANGE = 15;
	private static final int VORTEX_NPC_ID = 833766;
	private static final byte VORTEX_HEADING = 0;

	private final AtomicBoolean startedEvent = new AtomicBoolean();

	@Override
	protected void handleCreatureMoved(Creature creature) {
		if (creature instanceof Player player && MathUtil.getDistance(getOwner(), player) <= TRIGGER_RANGE
			&& startedEvent.compareAndSet(false, true)) {
			for (BattleShout shout : battleShouts()) {
				sendMsg(shout.messageId(), getObjectId(), shout.delayMillis());
			}
		}
	}

	@Override
	protected void handleDied() {
		RvrService.getInstance().stopRvr(rvrIndex());
		spawn(VORTEX_NPC_ID, getOwner().getX(), getOwner().getY(), getOwner().getZ(), VORTEX_HEADING);
		super.handleDied();
	}

	private void sendMsg(int messageId, int objectId, int delayMillis) {
		NpcShoutsService.getInstance().sendMsg(
			getPosition().getWorldMapInstance(), messageId, objectId, false, 0, delayMillis);
	}

	/**
	 * 返回指挥官死亡时需要停止的 RvR 编号。
	 * Returns the RvR index to stop when the commander dies.
	 */
	protected abstract int rvrIndex();

	/**
	 * 返回玩家靠近时按顺序播放的定时喊话。
	 * Returns the timed shouts played in order when a player approaches.
	 */
	protected abstract List<BattleShout> battleShouts();

	/**
	 * 创建一条定时喊话。
	 * Creates a timed battle shout.
	 */
	protected static BattleShout battleShout(int messageId, int delayMillis) {
		return new BattleShout(messageId, delayMillis);
	}

	/**
	 * 一条定时喊话。
	 * A timed battle shout.
	 */
	protected record BattleShout(int messageId, int delayMillis) {
	}
}
