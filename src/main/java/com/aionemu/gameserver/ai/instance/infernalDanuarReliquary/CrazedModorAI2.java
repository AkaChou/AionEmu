package com.aionemu.gameserver.ai.instance.infernalDanuarReliquary;

import java.util.List;

import com.aionemu.gameserver.ai.instance.danuarReliquary.AbstractEnragedModorAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 炼狱丹努亚尔圣物匣副本的疯狂莫多尔 AI，保留交替的召唤组和全阶段维度公告。
 * Crazed Modor AI for Infernal Danuar Reliquary, preserving the alternating summon groups and
 * phase-wide dimension announcements.
 */
@AIName("crazed_modor")
public class CrazedModorAI2 extends AbstractEnragedModorAI2 {

	private static final int RISE_MESSAGE_ID = 1500749;
	private static final List<Integer> DEATH_SUMMON_NPC_IDS = List.of(284659, 284660, 284662, 284663, 284664);
	private static final List<SpawnPoint> FIRST_SUMMON_GROUP = summonGroup(284659, 284660, 284664, 284660);
	private static final List<SpawnPoint> SECOND_SUMMON_GROUP = summonGroup(284663, 284662, 284664, 284663);

	@Override
	protected List<SpawnPoint> firstSummonGroup() {
		return FIRST_SUMMON_GROUP;
	}

	@Override
	protected List<SpawnPoint> secondSummonGroup() {
		return SECOND_SUMMON_GROUP;
	}

	@Override
	protected List<Integer> deathSummonNpcIds() {
		return DEATH_SUMMON_NPC_IDS;
	}

	@Override
	protected void afterHealthThreshold(boolean teleportStep) {
		announceAnotherDimension();
	}

	@Override
	protected void prepareRiseTeleport(boolean centerTeleport) {
		sendInstanceMessage(RISE_MESSAGE_ID, TELEPORT_DELAY_MILLIS);
		castTeleportSkill();
	}
}
