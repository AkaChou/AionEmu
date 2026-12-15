package com.aionemu.gameserver.ai.instance.dragonLordRefuge;

import java.util.concurrent.Future;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 龙主避难所 Calindi 召唤物共用的周期技能与自动离场。
 * Shared periodic skill and automatic despawn for Calindi summons in Dragon Lord Refuge.
 */
public abstract class AbstractCalindiSummonsAI2 extends AggressiveNpcAI2 {

	private static final int FIRE_HELPER_NPC_ID = 283132;
	private static final int FIRE_HELPER_SKILL_ID = 20914;
	private static final int DEFAULT_SUMMON_SKILL_ID = 20916;
	private static final int FIRE_HELPER_INTERVAL_MILLIS = 500;
	private static final int DEFAULT_SUMMON_INTERVAL_MILLIS = 2000;
	private static final int DESPAWN_DELAY_MILLIS = 15000;

	private Future<?> skillTask;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		boolean fireHelper = getOwner().getNpcId() == FIRE_HELPER_NPC_ID;
		int skillId = fireHelper ? FIRE_HELPER_SKILL_ID : DEFAULT_SUMMON_SKILL_ID;
		int intervalMillis = fireHelper ? FIRE_HELPER_INTERVAL_MILLIS : DEFAULT_SUMMON_INTERVAL_MILLIS;
		skillTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(
			() -> AI2Actions.useSkill(this, skillId), intervalMillis, intervalMillis);
		ThreadPoolManager.getInstance().schedule(() -> getOwner().getController().onDelete(), DESPAWN_DELAY_MILLIS);
	}

	@Override
	public void handleDespawned() {
		skillTask.cancel(true);
		super.handleDespawned();
	}
}
