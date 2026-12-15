package com.aionemu.gameserver.ai.worlds.gelkmaros;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * Gelkmaros 区域 NPC AI：Worn Spell Scroll（@AIName "wornspellscroll"），继承 NpcAI2。
 * Gelkmaros zone NPC AI: Worn Spell Scroll (@AIName "wornspellscroll"), extends NpcAI2.
 * @author Encom
 */
@AIName("wornspellscroll")
public class Worn_Spell_ScrollAI2 extends NpcAI2
{

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	protected void handleUseItemFinish(Player player) {
		spawn(216629, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //Sorceress Imilyana.
		AI2Actions.deleteOwner(this);
		AI2Actions.scheduleRespawn(this);
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
