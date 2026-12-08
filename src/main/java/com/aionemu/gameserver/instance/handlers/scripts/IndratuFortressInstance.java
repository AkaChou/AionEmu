package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import java.util.Set;

/**
 * 因德拉图要塞副本事件处理器。
 * Instance event handler for Indratu Fortress.
 * @author Encom
 */

@InstanceID(310090000)
public class IndratuFortressInstance extends GeneralInstanceHandler
{
	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 * @param npc NPC / npc
	 */
	@Override
    public void onDropRegistered(Npc npc) {
        Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		if (npcId != 214159) { //Brigadier Indratu.
			return;
		}
		int index = dropItems.size() + 1;
		for (Player player : instance.getPlayersInside()) {
			if (player.isOnline()) {
				addPlayerDrop(dropItems, npcId, index++, player.getObjectId(), 188053787, 1);
			}
		}
    }
}
