package com.aionemu.gameserver.ai.worlds.gelkmaros;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * Gelkmaros 区域 NPC AI：Sandy Carcass（@AIName "sandycarcass"），继承 NpcAI2。
 * Gelkmaros zone NPC AI: Sandy Carcass (@AIName "sandycarcass"), extends NpcAI2.
 * @author Encom
 */
@AIName("sandycarcass")
public class Sandy_CarcassAI2 extends NpcAI2
{

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	protected void handleUseItemFinish(Player player) {
		spawn(216642, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //Zantra.
		AI2Actions.deleteOwner(this);
		AI2Actions.scheduleRespawn(this);
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
