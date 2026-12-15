package com.aionemu.gameserver.ai.instance.luckyDanuarReliquary;

import java.util.List;

import com.aionemu.gameserver.ai.instance.danuarReliquary.AbstractEnragedModorAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 幸运丹努亚尔圣物匣副本的狂怒女王莫多尔 AI，保留个人提示、交替召唤组和首击喊话。
 * Enraged Queen Modor AI for Lucky Danuar Reliquary, preserving private notices, alternating summons
 * and first-aggro dialogue.
 */
@AIName("enraged_queen_modor")
public class EnragedQueenModorAI2 extends AbstractEnragedModorAI2 {

	private static final int FIRST_AGGRO_MESSAGE_ID = 1500747;
	private static final int PERIODIC_MESSAGE_ID = 1500745;
	private static final int TELEPORT_WARNING_MESSAGE_ID = 1500741;
	private static final int RISE_TELEPORT_MESSAGE_ID = 1500750;
	private static final List<Integer> DEATH_SUMMON_NPC_IDS = List.of(284659, 284660, 284662, 284663, 284664);
	private static final List<SpawnPoint> FIRST_SUMMON_GROUP = summonGroup(284659, 284660, 284664, 284660);
	private static final List<SpawnPoint> SECOND_SUMMON_GROUP = summonGroup(284663, 284662, 284664, 284663);

	@Override
	protected int periodicSkillMessageId() {
		return PERIODIC_MESSAGE_ID;
	}

	@Override
	protected void onFirstAggro() {
		sendOwnerMessage(FIRST_AGGRO_MESSAGE_ID);
	}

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
	protected void prepareRiseTeleport(boolean centerTeleport) {
		castTeleportSkill();
		sendOwnerMessage(centerTeleport ? TELEPORT_WARNING_MESSAGE_ID : RISE_TELEPORT_MESSAGE_ID);
	}

	@Override
	protected void notifyRandomTeleport(int hpPercent) {
		sendOwnerMessage(hpPercent == 75 ? TELEPORT_WARNING_MESSAGE_ID : RISE_TELEPORT_MESSAGE_ID);
	}

	@Override
	protected void notifyCenterTeleport() {
		sendOwnerMessage(TELEPORT_WARNING_MESSAGE_ID);
	}
}
