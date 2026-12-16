package com.aionemu.gameserver.ai;

import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 出生后按配置延迟自动删除的 NPC 共用生命周期。
 * Shared lifecycle for NPCs that remove themselves automatically after a configured delay.
 */
public abstract class AbstractDelayedDespawnAI2 extends AggressiveNpcAI2 {

	private static final int NO_INITIAL_DELAY_MILLIS = 0;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		int initialDelayMillis = initialDelayMillis();
		if (initialDelayMillis == NO_INITIAL_DELAY_MILLIS) {
			scheduleDespawn();
		} else {
			ThreadPoolManager.getInstance().schedule(this::scheduleDespawn, initialDelayMillis);
		}
	}

	private void scheduleDespawn() {
		ThreadPoolManager.getInstance().schedule(() -> AI2Actions.deleteOwner(this), lifetimeMillis(getNpcId()));
	}

	@Override
	public boolean isMoveSupported() {
		return !immobile() && super.isMoveSupported();
	}

	@Override
	protected void handleDied() {
		super.handleDied();
		if (deleteOwnerOnDeath()) {
			AI2Actions.deleteOwner(this);
		}
	}

	/**
	 * 返回开始计算存活时间前的初始延迟毫秒数。
	 * Returns the initial delay in milliseconds before lifetime timing starts.
	 */
	protected int initialDelayMillis() {
		return NO_INITIAL_DELAY_MILLIS;
	}

	/**
	 * 返回指定 NPC 的存活毫秒数。
	 * Returns the lifetime in milliseconds for the given NPC.
	 */
	protected abstract int lifetimeMillis(int npcId);

	/**
	 * 返回该 NPC 是否禁止移动。
	 * Returns whether the NPC is immobile.
	 */
	protected boolean immobile() {
		return false;
	}

	/**
	 * 返回死亡时是否立即删除所有者。
	 * Returns whether the owner is deleted immediately on death.
	 */
	protected boolean deleteOwnerOnDeath() {
		return false;
	}
}
