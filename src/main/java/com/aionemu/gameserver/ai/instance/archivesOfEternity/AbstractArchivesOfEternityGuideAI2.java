package com.aionemu.gameserver.ai.instance.archivesOfEternity;

import java.util.List;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.GeneralNpcAI2;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.questEngine.QuestEngine;
import com.aionemu.gameserver.questEngine.model.QuestEnv;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldPosition;

/**
 * 永恒档案副本向导共用的对话响应与随机开门流程。
 * Shared dialog handling and random road door flow for Archives of Eternity guides.
 */
public abstract class AbstractArchivesOfEternityGuideAI2 extends GeneralNpcAI2 {

	private static final int FALLBACK_DIALOG_ID = 1011;
	private static final int ROAD_DIALOG_ID = 10000;
	private static final int NO_QUEST_ID = 0;
	private static final int IMMEDIATE_DELAY_MILLIS = 0;
	private static final List<Integer> ROAD_DOOR_IDS = List.of(349, 352, 359);

	@Override
	protected void handleDialogStart(Player player) {
		if (getNpcId() == guideNpcId()) {
			super.handleDialogStart(player);
		} else {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), FALLBACK_DIALOG_ID));
		}
	}

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		QuestEnv env = new QuestEnv(getOwner(), player, questId, dialogId);
		env.setExtendedRewardIndex(extendedRewardIndex);
		if (QuestEngine.getInstance().onDialog(env) && dialogId != FALLBACK_DIALOG_ID) {
			return true;
		}
		if (dialogId == ROAD_DIALOG_ID) {
			if (getNpcId() == guideNpcId()) {
				openRandomRoadDoor();
			}
		} else if (dialogId == FALLBACK_DIALOG_ID && questId != NO_QUEST_ID) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), dialogId, questId));
		}
		return true;
	}

	private void openRandomRoadDoor() {
		WorldPosition position = getPosition();
		if (position == null || position.getWorldMapInstance() == null
			|| position.getWorldMapInstance().getDoors() == null) {
			return;
		}
		int doorId = Rnd.get(ROAD_DOOR_IDS);
		StaticDoor door = position.getWorldMapInstance().getDoors().get(doorId);
		if (door == null) {
			return;
		}
		door.setOpen(true);
		PacketSendUtility.npcSendPacketTime(
			getOwner(), SM_SYSTEM_MESSAGE.STR_IDEternity_01_Road_Set, IMMEDIATE_DELAY_MILLIS);
	}

	/**
	 * 返回使用常规对话并由道路选项开启大门的向导 NPC 模板 ID。
	 * Returns the guide NPC template ID that uses normal dialog and opens the road door.
	 */
	protected abstract int guideNpcId();
}
