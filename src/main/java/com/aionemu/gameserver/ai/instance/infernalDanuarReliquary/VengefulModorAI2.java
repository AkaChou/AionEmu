package com.aionemu.gameserver.ai.instance.infernalDanuarReliquary;

import java.util.List;

import com.aionemu.gameserver.ai.instance.danuarReliquary.AbstractCursedModorAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.manager.EmoteManager;

/**
 * 炼狱丹努亚尔圣物匣副本的复仇莫多尔 AI，保留入场对白和炼狱分裂首领落点。
 * Vengeful Modor AI for Infernal Danuar Reliquary, preserving the approach dialogue and infernal split-boss positions.
 */
@AIName("vengeful_modor")
public class VengefulModorAI2 extends AbstractCursedModorAI2 {

	private static final int FIRST_AGGRO_MESSAGE_ID = 1500739;
	private static final int RISE_MESSAGE_ID = 1500749;
	private static final int WHICH_ONE_MESSAGE_ID = 1500743;
	private static final int HANDLE_THIS_MESSAGE_ID = 1500744;
	private static final int ORIGINAL_BOSS_NPC_ID = 234690;
	private static final List<SpawnPoint> SPLIT_BOSS_SPAWNS = List.of(
		new SpawnPoint(855244, 255.12497f, 293.17401f, 257.625f, (byte) 22),
		new SpawnPoint(855244, 284.12497f, 262.17401f, 249.625f, (byte) 0),
		new SpawnPoint(855244, 271.12497f, 230.17401f, 251.625f, (byte) 0),
		new SpawnPoint(855244, 240.12497f, 235.17401f, 252.625f, (byte) 0),
		new SpawnPoint(855244, 232.12497f, 263.17401f, 249.625f, (byte) 0));

	@Override
	protected boolean playsApproachDialogue() {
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
