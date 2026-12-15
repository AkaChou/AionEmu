package com.aionemu.gameserver.ai.instance.danuarReliquary;

import java.util.List;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 丹努亚尔圣物匣副本的狂怒女王莫多尔 AI，使用标准召唤组并在战斗重置时广播。
 * Enraged Queen Modor AI for Danuar Reliquary, using the standard summon groups and announcing battle resets.
 */
@AIName("danuar_reliquary_enraged_queen_modor")
public class EnragedQueenModorAI2 extends AbstractEnragedModorAI2 {

	private static final int RISE_MESSAGE_ID = 1500749;
	private static final List<Integer> DEATH_SUMMON_NPC_IDS =
		List.of(284659, 284660, 284661, 284662, 284663, 284664);
	private static final List<SpawnPoint> FIRST_SUMMON_GROUP = summonGroup(284659, 284660, 284661, 284662);
	private static final List<SpawnPoint> SECOND_SUMMON_GROUP = summonGroup(284661, 284662, 284663, 284664);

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
	protected boolean announcesBossReset() {
		return true;
	}

	@Override
	protected void afterHealthThreshold(boolean teleportStep) {
		if (teleportStep) {
			announceAnotherDimension();
		}
	}

	@Override
	protected void prepareRiseTeleport(boolean centerTeleport) {
		sendInstanceMessage(RISE_MESSAGE_ID, TELEPORT_DELAY_MILLIS);
		castTeleportSkill();
	}
}
