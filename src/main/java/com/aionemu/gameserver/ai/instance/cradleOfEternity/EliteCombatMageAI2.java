package com.aionemu.gameserver.ai.instance.cradleOfEternity;

import java.util.Map;

import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.World;

/**
 * 永恒神域两阵营精英战斗法师共用的对话、防线突破公告和离场流程。
 * Shared dialog, defense-line breach announcements and removal flow for both Cradle of Eternity elite combat mages.
 */
@AIName("Asmodian_Elite_Combat_Mage, Elyos_Elite_Combat_Mage")
public class EliteCombatMageAI2 extends NpcAI2 {

	private static final int BATTLE_DIALOG_ID = 10_000;
	private static final int AVAILABLE_DIALOG_ID = 1011;
	private static final int UNAVAILABLE_DIALOG_ID = 27;
	private static final int CLOSE_DIALOG_ID = 0;
	private static final int BREACH_ANNOUNCEMENT_DELAY_MILLIS = 0;
	private static final int PURSUIT_ANNOUNCEMENT_DELAY_MILLIS = 5_000;
	private static final Map<Integer, SM_SYSTEM_MESSAGE> DEFENSE_MESSAGES = Map.of(
		220574, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_01,
		220575, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_01,
		220576, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_02,
		220577, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_02,
		220578, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_03,
		220579, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_03,
		220580, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_04,
		220581, SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_04);

	@Override
	protected void handleDialogStart(Player player) {
		int dialogId = player.isArchDaeva() ? AVAILABLE_DIALOG_ID : UNAVAILABLE_DIALOG_ID;
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), dialogId));
	}

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		if (dialogId == BATTLE_DIALOG_ID) {
			announceDefenseBreach(DEFENSE_MESSAGES.get(getNpcId()));
		}
		AI2Actions.deleteOwner(this);
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), CLOSE_DIALOG_ID));
		return true;
	}

	private void announceDefenseBreach(SM_SYSTEM_MESSAGE defenseMessage) {
		if (defenseMessage == null) {
			return;
		}
		World.getInstance().doOnAllPlayers(_ -> {
			PacketSendUtility.npcSendPacketTime(getOwner(), defenseMessage, BREACH_ANNOUNCEMENT_DELAY_MILLIS);
			PacketSendUtility.npcSendPacketTime(getOwner(),
				SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_34, PURSUIT_ANNOUNCEMENT_DELAY_MILLIS);
		});
	}
}
