package com.aionemu.gameserver.ai.worlds.inggison;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * Inggison 区域 NPC AI：Tricorn Food（@AIName "tricornfood"），继承 NpcAI2。
 * Inggison zone NPC AI: Tricorn Food (@AIName "tricornfood"), extends NpcAI2.
 * @author Encom
 */
@AIName("tricornfood")
public class Tricorn_FoodAI2 extends NpcAI2
{

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	protected void handleUseItemFinish(Player player) {
		spawn(216621, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); // 甜香草原 / Sweetsteppe.
		AI2Actions.deleteOwner(this);
		AI2Actions.scheduleRespawn(this);
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
