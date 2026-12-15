package com.aionemu.gameserver.ai.instance.danuarReliquary;

import java.util.List;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.manager.EmoteManager;

/**
 * 丹努亚尔圣物匣副本的诅咒女王莫多尔 AI，保留入场对白和原版分裂首领落点。
 * Cursed Queen Modor AI for Danuar Reliquary, preserving the approach dialogue and original split-boss positions.
 */
@AIName("danuar_reliquary_cursed_queen_modor")
public class CursedQueenModorAI2 extends AbstractCursedModorAI2 {

	private static final int FIRST_AGGRO_MESSAGE_ID = 1500739;
	private static final int RISE_MESSAGE_ID = 1500749;
	private static final int WHICH_ONE_MESSAGE_ID = 1500743;
	private static final int HANDLE_THIS_MESSAGE_ID = 1500744;
	private static final int ORIGINAL_BOSS_NPC_ID = 231304;
	private static final List<SpawnPoint> SPLIT_BOSS_SPAWNS = List.of(
		new SpawnPoint(284383, 255.53348f, 293.31943f, 253.80542f, (byte) 89),
		new SpawnPoint(284383, 232.61987f, 263.7199f, 248.63794f, (byte) 114),
		new SpawnPoint(284383, 240.3703f, 235.24257f, 251.1346f, (byte) 18),
		new SpawnPoint(284383, 271.17352f, 230.53893f, 250.95367f, (byte) 42),
		new SpawnPoint(284383, 284.42993f, 262.8276f, 248.76474f, (byte) 63));

	@Override
	protected boolean playsApproachDialogue() {
		return true;
	}

	@Override
	protected boolean announcesBossReset() {
		return true;
	}

	@Override
	protected void onFirstAggro() {
		sendInstanceMessage(FIRST_AGGRO_MESSAGE_ID, 0);
	}

	@Override
	protected void prepareBodyguardTeleport() {
		sendInstanceMessage(RISE_MESSAGE_ID, TELEPORT_DELAY_MILLIS);
		castTeleportSkill();
	}

	@Override
	protected void prepareSplitTeleport() {
		sendInstanceMessage(WHICH_ONE_MESSAGE_ID, 0);
		sendInstanceMessage(HANDLE_THIS_MESSAGE_ID, TELEPORT_DELAY_MILLIS);
		castTeleportSkill();
		EmoteManager.emoteStopAttacking(getOwner());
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
