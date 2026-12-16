package com.aionemu.gameserver.ai.worlds.enshar;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 恩斯哈尔两处石化巨人共用的接近触发、替换生成与定时清理流程。
 * Shared proximity trigger, replacement spawn and timed cleanup flow for the two Enshar petrified Jotun NPCs.
 */
@AIName("nepilim_1, nepilim_2")
public class PetrifiedJotunAI2 extends AggressiveNpcAI2 {

	private static final int TRIGGER_DISTANCE = 10;
	private static final long REPLACEMENT_LIFETIME_MILLIS = 300_000L;
	private static final Map<Integer, Integer> REPLACEMENT_NPC_IDS = Map.of(
		219774, 219776,
		219775, 219777);

	private final AtomicBoolean startedEvent = new AtomicBoolean(false);

	@Override
	public void think() {
	}

	/**
	 * 生物移动检测：玩家进入 10 米范围时生成替代 NPC 并删除自身（事件只触发一次）。
	 * Creature-move handler: when a player comes within 10 m, spawns the replacement NPC and deletes self (fires once).
	 */
	@Override
	protected void handleCreatureMoved(Creature creature) {
		if (!(creature instanceof Player player) || MathUtil.getDistance(getOwner(), player) > TRIGGER_DISTANCE) {
			return;
		}
		Integer replacementNpcId = REPLACEMENT_NPC_IDS.get(getNpcId());
		if (replacementNpcId == null || !startedEvent.compareAndSet(false, true)) {
			return;
		}
		spawn(replacementNpcId, getOwner().getX(), getOwner().getY(), getOwner().getZ(), getOwner().getHeading());
		AI2Actions.deleteOwner(this);
		AI2Actions.scheduleRespawn(this);
		ThreadPoolManager.getInstance().schedule(() -> despawnNpc(replacementNpcId), REPLACEMENT_LIFETIME_MILLIS);
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
