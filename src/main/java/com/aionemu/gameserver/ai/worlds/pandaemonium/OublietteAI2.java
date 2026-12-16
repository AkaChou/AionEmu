package com.aionemu.gameserver.ai.worlds.pandaemonium;

import com.aionemu.gameserver.ai.worlds.AbstractSecretLibraryTeleportAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.Race;

/**
 * 伏魔殿中完成秘密图书馆前置任务的魔族玩家传送 NPC。
 * Pandaemonium NPC that teleports Asmodian players after the Secret Library prerequisite quest.
 */
@AIName("Oubliette")
public class OublietteAI2 extends AbstractSecretLibraryTeleportAI2 {

	private static final int DIALOG_NPC_ID = 204267;
	private static final int SECRET_LIBRARY_QUEST_ID = 2938;
	private static final TeleportPoint TEMPLE_OF_KNOWLEDGE = teleportPoint(120010000, 1403.8525f, 1063.2379f,
		206.02371f, (byte) 89);

	@Override
	protected int dialogNpcId() {
		return DIALOG_NPC_ID;
	}

	@Override
	protected Race requiredRace() {
		return Race.ASMODIANS;
	}

	@Override
	protected int requiredQuestId() {
		return SECRET_LIBRARY_QUEST_ID;
	}

	@Override
	protected TeleportPoint destination() {
		return TEMPLE_OF_KNOWLEDGE;
	}
}
