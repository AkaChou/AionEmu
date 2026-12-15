package com.aionemu.gameserver.ai.instance.linkgateFoundry;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * Linkgate Foundry 副本 NPC AI：Linkgate Foundry Door（@AIName "linkgate_foundry_door"），继承 NpcAI2。
 * Linkgate Foundry instance NPC AI: Linkgate Foundry Door (@AIName "linkgate_foundry_door"), extends NpcAI2.
 * @author Encom
 */
@AIName("linkgate_foundry_door")
public class Linkgate_Foundry_DoorAI2 extends NpcAI2
{

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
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
