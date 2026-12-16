package com.aionemu.gameserver.ai.instance.idgelDome;

import com.aionemu.gameserver.ai.AbstractPeriodicSelfSkillAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * Idgel Dome 副本 NPC AI：Idgel Dome Fire（@AIName "fire"），继承 AggressiveNpcAI2。
 * Idgel Dome instance NPC AI: Idgel Dome Fire (@AIName "fire"), extends AggressiveNpcAI2.
 * @author Encom
 */
@AIName("fire")
public class IdgelDomeFireAI2 extends AbstractPeriodicSelfSkillAI2 {

	private static final int SKILL_ID = 20070;
	private static final int SKILL_LEVEL = 1;
	private static final int LIFETIME_MILLIS = 30_000;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		ThreadPoolManager.getInstance().schedule(() -> AI2Actions.deleteOwner(this), LIFETIME_MILLIS);
	}

	@Override
	protected int skillId() {
		return SKILL_ID;
	}

	@Override
	protected int skillLevel() {
		return SKILL_LEVEL;
	}
}
