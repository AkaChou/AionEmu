package com.aionemu.gameserver.ai.worlds.inggison;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * Inggison 区域 NPC AI：Spiritcaller Incense Burner（@AIName "spiritcallerincenseburner"），继承 NpcAI2。
 * Inggison zone NPC AI: Spiritcaller Incense Burner (@AIName "spiritcallerincenseburner"), extends NpcAI2.
 * @author Encom
 */
@AIName("spiritcallerincenseburner")
public class Spiritcaller_Incense_BurnerAI2 extends NpcAI2
{

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	protected void handleUseItemFinish(Player player) {
		spawn(216609, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //Celodus Twistrings / Celodus Twistrings.
		AI2Actions.deleteOwner(this);
		AI2Actions.scheduleRespawn(this);
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
