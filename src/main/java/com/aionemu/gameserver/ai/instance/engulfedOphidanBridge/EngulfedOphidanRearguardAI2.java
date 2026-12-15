package com.aionemu.gameserver.ai.instance.engulfedOphidanBridge;

import java.util.List;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 吞噬的奥菲丹桥后援 NPC 共用的进阶路线卷轴检查和传送流程。
 * Shared advance route scroll check and teleport flow for four Engulfed Ophidan Bridge rearguards.
 */
@AIName("archon_of_dusk_rearguard, daeva_of_zephyr_rearguard, rearguard_freidr, rearguard_telekesis")
public class EngulfedOphidanRearguardAI2 extends NpcAI2 {

	private static final int ADVANCE_ROUTE_SCROLL_ITEM_ID = 164000279;
	private static final int SCROLL_ITEM_COUNT = 1;
	private static final int SCROLL_AVAILABLE_DIALOG_ID = 1011;
	private static final int SCROLL_MISSING_DIALOG_ID = 27;
	private static final int SCROLL_MISSING_MESSAGE_ID = 1402004;
	private static final int LEAVE_DIALOG_ID = 1352;
	private static final int ROUTE_WORLD_ID = 301210000;
	private static final List<RouteTeleport> ROUTE_TELEPORTS = List.of(
		new RouteTeleport(10000, 692.0453f, 485.75558f, 599.91113f, (byte) 71),
		new RouteTeleport(10001, 535.967f, 458.2419f, 619.88727f, (byte) 85),
		new RouteTeleport(10002, 597.6529f, 571.45654f, 590.91034f, (byte) 100),
		new RouteTeleport(10003, 475.34265f, 522.1061f, 597.375f, (byte) 15));

	@Override
	protected void handleDialogStart(Player player) {
		if (player.getInventory().getFirstItemByItemId(ADVANCE_ROUTE_SCROLL_ITEM_ID) != null) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), SCROLL_AVAILABLE_DIALOG_ID));
		} else {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(SCROLL_MISSING_MESSAGE_ID));
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), SCROLL_MISSING_DIALOG_ID));
		}
	}

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		int instanceId = getPosition().getInstanceId();
		for (RouteTeleport route : ROUTE_TELEPORTS) {
			if (dialogId == route.dialogId()) {
				if (player.getInventory().decreaseByItemId(ADVANCE_ROUTE_SCROLL_ITEM_ID, SCROLL_ITEM_COUNT)) {
					TeleportService2.teleportTo(player, ROUTE_WORLD_ID, instanceId,
						route.x(), route.y(), route.z(), route.heading());
				}
				return true;
			}
		}
		if (dialogId == LEAVE_DIALOG_ID) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), LEAVE_DIALOG_ID));
		}
		return true;
	}

	/**
	 * 一个对话选项对应的副本内传送位置。
	 * An in-instance teleport destination associated with a dialog option.
	 */
	private record RouteTeleport(int dialogId, float x, float y, float z, byte heading) {
	}
}
