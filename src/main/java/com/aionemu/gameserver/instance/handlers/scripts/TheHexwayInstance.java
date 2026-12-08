package com.aionemu.gameserver.instance.handlers.scripts;

import java.util.Set;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.services.drop.DropRegistrationService;

/**
 * 六角通道副本事件处理器。
 * Instance event handler for The Hexway.
 *
 * @author Encom
 */
@InstanceID(300700000)
public class TheHexwayInstance extends AbstractTreasureBoxChamberInstance {
	private static final int CAPTAIN_JARKA_NPC_ID = 219609;
	private static final int TREASURE_BOX_NPC_ID = 701664;
	private static final int FIRST_WAREHOUSE_KEY_ITEM_ID = 185000130;
	private static final int WAREHOUSE_KEY_COUNT = 6;

	@Override
	protected int treasureBoxNpcId() {
		return TREASURE_BOX_NPC_ID;
	}

	@Override
	protected int countdownTriggerNpcId() {
		return CAPTAIN_JARKA_NPC_ID;
	}

	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 *
	 * @param npc NPC / npc
	 */
	@Override
	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		if (dropItems == null || npc.getNpcId() != CAPTAIN_JARKA_NPC_ID) {
			return;
		}
		int npcId = npc.getNpcId();
		int index = dropItems.size() + 1;
		int keyItemId = FIRST_WAREHOUSE_KEY_ITEM_ID + Rnd.get(1, WAREHOUSE_KEY_COUNT) - 1;
		dropItems.add(DropRegistrationService.getInstance().regDropItem(index, 0, npcId, keyItemId, 1));
	}
}
