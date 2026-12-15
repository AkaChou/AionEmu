package com.aionemu.gameserver.ai.instance.luckyDanuarReliquary;

import java.util.List;

import com.aionemu.gameserver.ai.instance.danuarReliquary.AbstractCursedModorAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.manager.EmoteManager;

/**
 * 幸运丹努亚尔圣物匣副本的诅咒女王莫多尔 AI，保留个人提示、循环重启和分裂落点。
 * Cursed Queen Modor AI for Lucky Danuar Reliquary, preserving private notices, skill-loop restarts
 * and lucky split positions.
 */
@AIName("cursed_queen_modor")
public class CursedQueenModorAI2 extends AbstractCursedModorAI2 {

	private static final int FIRST_AGGRO_MESSAGE_ID = 1500740;
	private static final int PERIODIC_MESSAGE_ID = 1500745;
	private static final int TELEPORT_WARNING_MESSAGE_ID = 1500741;
	private static final int RISE_TELEPORT_MESSAGE_ID = 1500750;
	private static final int SPLIT_MESSAGE_ID = 1500744;
	private static final int ORIGINAL_BOSS_NPC_ID = 231304;
	private static final List<SpawnPoint> SPLIT_BOSS_SPAWNS = List.of(
		new SpawnPoint(284383, 255.12497f, 293.17401f, 257.625f, (byte) 22),
		new SpawnPoint(284383, 284.12497f, 262.17401f, 249.625f, (byte) 0),
		new SpawnPoint(284383, 271.12497f, 230.17401f, 251.625f, (byte) 0),
		new SpawnPoint(284383, 240.12497f, 235.17401f, 252.625f, (byte) 0),
		new SpawnPoint(284383, 232.12497f, 263.17401f, 249.625f, (byte) 0));

	@Override
	protected int periodicSkillMessageId() {
		return PERIODIC_MESSAGE_ID;
	}

	@Override
	protected boolean announcesAnotherDimensionOnThreshold() {
		return false;
	}

	@Override
	protected void onFirstAggro() {
		sendOwnerMessage(FIRST_AGGRO_MESSAGE_ID);
	}

	@Override
	protected void onBodyguardThreshold() {
		cancelPeriodicSkillTask();
	}

	@Override
	protected void prepareBodyguardTeleport() {
		castTeleportSkill();
		sendOwnerMessage(RISE_TELEPORT_MESSAGE_ID);
	}

	@Override
	protected boolean restartsPeriodicSkillTaskBeforeRingTeleport() {
		return true;
	}

	@Override
	protected void notifyRandomTeleport() {
		sendOwnerMessage(TELEPORT_WARNING_MESSAGE_ID);
	}

	@Override
	protected void notifyRingTeleport() {
		sendOwnerMessage(TELEPORT_WARNING_MESSAGE_ID);
	}

	@Override
	protected void prepareFixedTeleport() {
		castTeleportSkill();
		sendOwnerMessage(TELEPORT_WARNING_MESSAGE_ID);
	}

	@Override
	protected void prepareSplitTeleport() {
		castTeleportSkill();
		EmoteManager.emoteStopAttacking(getOwner());
		sendOwnerMessage(SPLIT_MESSAGE_ID);
	}

	@Override
	protected int splitBossNpcId() {
		return ORIGINAL_BOSS_NPC_ID;
	}

	@Override
	protected List<SpawnPoint> splitBossSpawns() {
		return SPLIT_BOSS_SPAWNS;
	}
}
