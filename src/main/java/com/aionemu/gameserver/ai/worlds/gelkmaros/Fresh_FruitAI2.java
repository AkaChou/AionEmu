package com.aionemu.gameserver.ai.worlds.gelkmaros;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * Gelkmaros 区域 NPC AI：Fresh Fruit（@AIName "freshfruit"），继承 NpcAI2。
 * Gelkmaros zone NPC AI: Fresh Fruit (@AIName "freshfruit"), extends NpcAI2.
 * @author Encom
 */
@AIName("freshfruit")
public class Fresh_FruitAI2 extends NpcAI2
{

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	protected void handleUseItemFinish(Player player) {
		spawn(216640, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //Rokbak.
		AI2Actions.deleteOwner(this);
		AI2Actions.scheduleRespawn(this);
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
