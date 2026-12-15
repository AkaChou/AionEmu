package com.aionemu.gameserver.ai.worlds.panesterra;


import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.World;

/**
 * Panesterra 区域 NPC AI：Mirage Dance（@AIName "mirage_dance"），继承 NpcAI2。
 * Panesterra zone NPC AI: Mirage Dance (@AIName "mirage_dance"), extends NpcAI2.
 * @author Encom
 */
@AIName("mirage_dance")
public class Mirage_DanceAI2 extends NpcAI2
{

	@Override
    protected void handleDialogStart(Player player) {
        PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 1011));
    }

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		if (dialogId == 10000) {
			handleUseItemStart(player);
		}
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 0));
		return true;
	}

	protected void handleUseItemFinish(Player player) {
		artifactCasting();
		SkillEngine.getInstance().getSkill(getOwner(), 21746, 1, getOwner()).useNoAnimationSkill(); //Mirage Dance.
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

	private void artifactCasting() {
		World.getInstance().doOnAllPlayers(player -> PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_Gab1_ARTIFACT_CASTING));
	}
}
