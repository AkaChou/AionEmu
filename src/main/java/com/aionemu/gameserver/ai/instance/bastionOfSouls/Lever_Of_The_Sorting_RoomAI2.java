package com.aionemu.gameserver.ai.instance.bastionOfSouls;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.world.WorldMapInstance;
import com.aionemu.gameserver.world.WorldPosition;

import java.util.List;

/**
 * Bastion Of Souls 副本 NPC AI：Lever Of The Sorting Room（@AIName "Torture_Lever"），继承 NpcAI2。
 * Bastion Of Souls instance NPC AI: Lever Of The Sorting Room (@AIName "Torture_Lever"), extends NpcAI2.
 * @author Encom
 */
@AIName("Torture_Lever")
public class Lever_Of_The_Sorting_RoomAI2 extends NpcAI2
{

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	protected void handleUseItemFinish(Player player) {
		WorldPosition worldPosition = player.getPosition();
		if (worldPosition.isInstanceMap()) {
			if (worldPosition.getMapId() == 302340000) { // 灵魂堡垒 5.5。 / Bastion Of Souls 5.5.
				WorldMapInstance worldMapInstance = worldPosition.getWorldMapInstance();
				killNpc(worldMapInstance.getNpcs(246925)); // 拷问门。 / Torture Door.
			}
		}
	}

	private void killNpc(List<Npc> npcs) {
		for (Npc npc: npcs) {
			AI2Actions.killSilently(this, npc);
		}
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

}
