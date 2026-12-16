package com.aionemu.gameserver.ai.instance;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 龙主避难所两版副本共用的分裂造物延迟删除流程。
 * Shared delayed-removal flow for the Divisible Creation used by both Dragon Lord Refuge versions.
 */
@AIName("divisive_creation, anguished_dragon_lord_refuge_divisive_creation")
public class DivisiveCreationAI2 extends AggressiveNpcAI2 {

	private static final int INITIAL_DELAY_MILLIS = 1_000;
	private static final int LIFETIME_MILLIS = 20_000;

	@Override
	public void think() {
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		ThreadPoolManager.getInstance().schedule(this::startLifeTask, INITIAL_DELAY_MILLIS);
	}

	private void startLifeTask() {
		ThreadPoolManager.getInstance().schedule(() -> AI2Actions.deleteOwner(this), LIFETIME_MILLIS);
	}

	@Override
	protected void handleDied() {
		super.handleDied();
		AI2Actions.deleteOwner(this);
	}
}
