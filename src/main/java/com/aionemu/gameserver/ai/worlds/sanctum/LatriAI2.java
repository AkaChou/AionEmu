package com.aionemu.gameserver.ai.worlds.sanctum;

import com.aionemu.gameserver.ai.worlds.AbstractSecretLibraryTeleportAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.Race;

/**
 * 极乐世界中完成秘密图书馆前置任务的天族玩家传送 NPC。
 * Sanctum NPC that teleports Elyos players after the Secret Library prerequisite quest.
 */
@AIName("Latri")
public class LatriAI2 extends AbstractSecretLibraryTeleportAI2 {

	private static final int DIALOG_NPC_ID = 203894;
	private static final int SECRET_LIBRARY_QUEST_ID = 1926;
	private static final TeleportPoint LIBRARY_OF_THE_SAGE = teleportPoint(110010000, 2034.6422f, 1473.8812f,
		592.22534f, (byte) 1);

	@Override
	protected int dialogNpcId() {
		return DIALOG_NPC_ID;
	}

	@Override
	protected Race requiredRace() {
		return Race.ELYOS;
	}

	@Override
	protected int requiredQuestId() {
		return SECRET_LIBRARY_QUEST_ID;
	}

	@Override
	protected TeleportPoint destination() {
		return LIBRARY_OF_THE_SAGE;
	}
}
