package com.aionemu.gameserver.ai.instance.bastionOfSouls;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * Bastion Of Souls 副本 NPC AI：Room Of Meditation Door（@AIName "Prison_Door"），继承 NpcAI2。
 * Bastion Of Souls instance NPC AI: Room Of Meditation Door (@AIName "Prison_Door"), extends NpcAI2.
 * @author Encom
 */
@AIName("Prison_Door")
public class Room_Of_Meditation_DoorAI2 extends NpcAI2
{

	@Override
    protected void handleDialogStart(Player player) {
        PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 1011));
    }

	@Override
    public boolean onDialogSelect(final Player player, int dialogId, int questId, int extendedRewardIndex) {
        if (dialogId == 10000 && player.getInventory().decreaseByItemId(185000308, 1)) {
            if (getNpcId() == 806669 || getNpcId() == 806670) {
            	handleUseItemStart(player);
            }
        }
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 0));
        return true;
    }

	protected void handleUseItemFinish(Player player) {
		if (getOwner().isInInstance()) {
			AI2Actions.dieSilently(this, player);
		}
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

}
