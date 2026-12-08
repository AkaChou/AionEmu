package com.aionemu.gameserver.instance.handlers.scripts;

import java.util.Set;

import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.drop.DropRegistrationService;

/**
 * 伦图斯基地副本事件处理器。
 * Instance event handler for Rentus Base.
 * @author Encom
 */
@InstanceID(300280000)
public class RentusBaseInstance extends AbstractRentusBaseInstance {
	private static final int VASHARTI_NPC_ID = 217313;
	private static final int SUPPLIES_BOX_NPC_ID = 833047;

	@Override
	protected int vashartiNpcId() {
		return VASHARTI_NPC_ID;
	}

	@Override
	protected LieutenantPair lieutenants() {
		return new LieutenantPair(217315, 217316);
	}

	@Override
	protected int upadiNpcId() {
		return 217317;
	}

	@Override
	protected int suppliesBoxNpcId() {
		return SUPPLIES_BOX_NPC_ID;
	}

	@Override
	protected void registerVashartiDrops(Set<DropItem> dropItems, int npcId, int index) {
		dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000228, 1));
		for (Player player : instance.getPlayersInside()) {
			if (player.isOnline()) {
				index = addPlayerDrop(dropItems, npcId, index, player.getObjectId(), 188053789, 1);
				index = addPlayerDrop(dropItems, npcId, index, player.getObjectId(), 170170033, 1);
				index = addPlayerDrop(dropItems, npcId, index, player.getObjectId(), 170030052, 1);
				index = addPlayerDrop(dropItems, npcId, index, player.getObjectId(), 188053083, 1);
			}
		}
	}
}
