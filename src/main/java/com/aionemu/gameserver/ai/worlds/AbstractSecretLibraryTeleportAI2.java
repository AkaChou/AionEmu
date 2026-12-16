package com.aionemu.gameserver.ai.worlds;

import com.aionemu.gameserver.ai.GeneralNpcAI2;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.questEngine.QuestEngine;
import com.aionemu.gameserver.questEngine.model.QuestEnv;
import com.aionemu.gameserver.questEngine.model.QuestState;
import com.aionemu.gameserver.questEngine.model.QuestStatus;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 完成秘密图书馆任务后，将指定阵营玩家传送至对应图书馆的 NPC 共用流程。
 * Shared flow for NPCs that teleport players of a configured race to their library after a quest check.
 */
public abstract class AbstractSecretLibraryTeleportAI2 extends GeneralNpcAI2 {

	private static final int DEFAULT_DIALOG_ID = 1011;
	private static final int QUEST_TRIGGER_RANGE = 2;

	@Override
	protected void handleDialogStart(Player player) {
		if (getNpcId() == dialogNpcId()) {
			super.handleDialogStart(player);
			return;
		}
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), DEFAULT_DIALOG_ID));
	}

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		QuestEnv env = new QuestEnv(getOwner(), player, questId, dialogId);
		env.setExtendedRewardIndex(extendedRewardIndex);
		if (QuestEngine.getInstance().onDialog(env) && dialogId != DEFAULT_DIALOG_ID) {
			return true;
		}
		if (dialogId == DEFAULT_DIALOG_ID && questId != 0) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), dialogId, questId));
		}
		return true;
	}

	@Override
	protected void handleCreatureSee(Creature creature) {
		checkDistance(creature);
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		checkDistance(creature);
	}

	private void checkDistance(Creature creature) {
		if (!(creature instanceof Player player) || player.getLifeStats().isAlreadyDead()
			|| !MathUtil.isIn3dRange(getOwner(), creature, QUEST_TRIGGER_RANGE) || player.getRace() != requiredRace()) {
			return;
		}
		int questId = requiredQuestId();
		QuestState state = player.getQuestStateList().getQuestState(questId);
		if (state == null || state.getStatus() != QuestStatus.COMPLETE) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_HOUSING_CANT_OWN_NOT_COMPLETE_QUEST(questId));
			return;
		}
		TeleportPoint destination = destination();
		TeleportService2.teleportTo(player, destination.worldId(), destination.x(), destination.y(), destination.z(),
			destination.heading());
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

	/**
	 * 返回使用默认对话窗口的 NPC ID。
	 * Returns the NPC ID that opens the default dialog window.
	 */
	protected abstract int dialogNpcId();

	/**
	 * 返回允许被传送的玩家阵营。
	 * Returns the race of players eligible for teleportation.
	 */
	protected abstract Race requiredRace();

	/**
	 * 返回进入图书馆前必须完成的任务 ID。
	 * Returns the quest ID that must be completed before entering the library.
	 */
	protected abstract int requiredQuestId();

	/**
	 * 返回玩家的传送目的地。
	 * Returns the player's teleport destination.
	 */
	protected abstract TeleportPoint destination();

	/**
	 * 创建传送目的地。
	 * Creates a teleport destination.
	 */
	protected static TeleportPoint teleportPoint(int worldId, float x, float y, float z, byte heading) {
		return new TeleportPoint(worldId, x, y, z, heading);
	}

	/**
	 * 传送目的地坐标与朝向。
	 * Destination coordinates and heading.
	 */
	protected record TeleportPoint(int worldId, float x, float y, float z, byte heading) {
	}
}
