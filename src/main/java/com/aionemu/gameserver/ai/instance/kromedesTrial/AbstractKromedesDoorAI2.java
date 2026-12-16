package com.aionemu.gameserver.ai.instance.kromedesTrial;

import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 克洛梅德斯试炼中确认后删除并关闭窗口的门 NPC。
 * Kromedes Trial door NPC that deletes itself on confirmation and closes the dialog window.
 */
public abstract class AbstractKromedesDoorAI2 extends NpcAI2 {

	private static final int OPEN_DIALOG_ID = 1011;
	private static final int CONFIRM_DIALOG_ID = 1012;
	private static final int CLOSE_DIALOG_ID = 0;

	@Override
	protected void handleDialogStart(Player player) {
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), OPEN_DIALOG_ID));
	}

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		if (dialogId == CONFIRM_DIALOG_ID) {
			AI2Actions.deleteOwner(this);
		}
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), CLOSE_DIALOG_ID));
		return true;
	}
}
