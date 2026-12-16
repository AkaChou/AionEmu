package com.aionemu.gameserver.ai.instance.danuarReliquary;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai.PeriodicOwnerSkillSchedule;
import com.aionemu.gameserver.ai2.AIName;

/**
 * Danuar Reliquary 副本 NPC AI：Venge Full Orb（@AIName "danuar_reliquary_venge_full_orb"），
 * 继承 AggressiveNpcAI2。
 * Danuar Reliquary instance NPC AI: Venge Full Orb (@AIName "danuar_reliquary_venge_full_orb"), extends
 * AggressiveNpcAI2.
 */
@AIName("danuar_reliquary_venge_full_orb")
public class Venge_Full_OrbAI2 extends AggressiveNpcAI2 {

	private static final int MODOR_NPC_ID = 284443;
	private static final int ORB_SKILL_ID = 21178;

	private PeriodicOwnerSkillSchedule skillSchedule;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		if (getNpcId() == MODOR_NPC_ID) {
			skillSchedule = new PeriodicOwnerSkillSchedule(this, ORB_SKILL_ID);
			skillSchedule.start();
		}
	}

	@Override
	public void handleDespawned() {
		if (skillSchedule != null) {
			skillSchedule.cancel();
		}
		super.handleDespawned();
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
