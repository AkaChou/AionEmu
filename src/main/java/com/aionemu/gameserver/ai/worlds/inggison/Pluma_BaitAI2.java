package com.aionemu.gameserver.ai.worlds.inggison;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * Inggison 区域 NPC AI：Pluma Bait（@AIName "plumabait"），继承 NpcAI2。
 * Inggison zone NPC AI: Pluma Bait (@AIName "plumabait"), extends NpcAI2.
 * @author Encom
 */
@AIName("plumabait")
public class Pluma_BaitAI2 extends NpcAI2
{

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	protected void handleUseItemFinish(Player player) {
		spawn(216608, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); // 闪电喙 Pabu / Lightningbeak Pabu.
		AI2Actions.deleteOwner(this);
		AI2Actions.scheduleRespawn(this);
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
