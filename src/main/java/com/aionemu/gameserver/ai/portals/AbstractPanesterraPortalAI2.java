package com.aionemu.gameserver.ai.portals;

import java.util.Set;

import com.aionemu.gameserver.ai.GeneralNpcAI2;
import com.aionemu.gameserver.model.autogroup.AutoGroupType;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_FIND_GROUP;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * Panesterra 晋升走廊传送门共用的等级门槛、对话框路由和自动组队搜索流程。
 * Shared level gate, dialog routing and auto-group search flow for Panesterra advancement corridor portals.
 */
public abstract class AbstractPanesterraPortalAI2 extends GeneralNpcAI2 {

	private static final int REQUIRED_LEVEL = 65;
	private static final int DEFAULT_DIALOG_ID = 10;
	private static final int GROUP_DIALOG_ID = 105;
	private static final int LEVEL_RESTRICTED_DIALOG_ID = 27;
	private static final int FIND_GROUP_ACTION = 0x1A;

	@Override
	protected void handleDialogStart(Player player) {
		if (dialogNpcIds().contains(getNpcId())) {
			super.handleDialogStart(player);
			return;
		}
		if (player.getLevel() >= REQUIRED_LEVEL) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getOwner().getObjectId(), DEFAULT_DIALOG_ID));
			return;
		}
		SM_SYSTEM_MESSAGE deniedMessage = levelDeniedMessage();
		if (deniedMessage != null) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), LEVEL_RESTRICTED_DIALOG_ID));
			PacketSendUtility.sendPacket(player, deniedMessage);
		}
	}

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		if (dialogId == GROUP_DIALOG_ID) {
			if (dialogNpcIds().contains(getNpcId())) {
				AutoGroupType autoGroup = AutoGroupType.getAutoGroup(player.getLevel(), getNpcId());
				if (autoGroup != null) {
					PacketSendUtility.sendPacket(player, new SM_FIND_GROUP(FIND_GROUP_ACTION, autoGroup.getInstanceMapId()));
				}
			}
		} else if (dialogId == DEFAULT_DIALOG_ID) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), DEFAULT_DIALOG_ID));
		}
		return true;
	}

	/**
	 * 返回可打开默认对话并使用自动组队搜索的 NPC ID。
	 * Returns the NPC IDs that open the default dialog and use the auto-group search.
	 */
	protected abstract Set<Integer> dialogNpcIds();

	/**
	 * 返回等级不足时发送的系统消息，返回 null 表示静默拒绝。
	 * Returns the message sent below the level gate, or null for a silent refusal.
	 */
	protected abstract SM_SYSTEM_MESSAGE levelDeniedMessage();

	/**
	 * 返回进入走廊所需的最低等级。
	 * Returns the minimum level required to enter the corridor.
	 */
	protected int requiredLevel() {
		return REQUIRED_LEVEL;
	}
}
