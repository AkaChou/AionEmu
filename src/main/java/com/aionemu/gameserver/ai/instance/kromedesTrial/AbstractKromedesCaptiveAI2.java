package com.aionemu.gameserver.ai.instance.kromedesTrial;

import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 克洛梅德斯试炼中被折磨囚徒共用的对话释放和确认流程。
 * Shared dialog release and confirmation flow for tortured captives in Kromedes Trial.
 */
public abstract class AbstractKromedesCaptiveAI2 extends NpcAI2 {

	private static final int OPEN_DIALOG_ID = 1011;
	private static final int RELEASE_DIALOG_ID = 10000;
	private static final int CONFIRM_DIALOG_ID = 1012;

	@Override
	protected void handleDialogStart(Player player) {
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), OPEN_DIALOG_ID));
	}

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		if (dialogId == RELEASE_DIALOG_ID) {
			AI2Actions.deleteOwner(this);
		} else if (dialogId == CONFIRM_DIALOG_ID) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), CONFIRM_DIALOG_ID));
		}
		return true;
	}
}
