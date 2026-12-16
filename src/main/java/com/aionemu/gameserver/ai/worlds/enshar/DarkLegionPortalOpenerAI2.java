package com.aionemu.gameserver.ai.worlds.enshar;

import java.util.Map;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.World;

/**
 * 恩斯哈尔三座黑暗军团传送门开启者共用的钥匙校验、传送门生成和公告流程。
 * Shared key check, portal spawning and announcement flow for the three Enshar Dark Legion portal openers.
 */
@AIName("draidog, grimreoff, negarton")
public class DarkLegionPortalOpenerAI2 extends NpcAI2 {

	private static final int KEY_PRESENT_DIALOG_ID = 10;
	private static final int KEY_MISSING_DIALOG_ID = 27;
	private static final int OPEN_PORTAL_DIALOG_ID = 10000;
	private static final int CLOSE_DIALOG_ID = 0;
	private static final int PORTAL_NPC_ID = 702721;
	private static final long PORTAL_LIFETIME_MILLIS = 300_000L;

	private static final Map<Integer, PortalOpening> OPENINGS = Map.of(
		804839, new PortalOpening(185000233, 1818.7255f, 2550.4365f, 300.012f, (byte) 71),
		804840, new PortalOpening(185000234, 1474.6984f, 1796.5096f, 330.69998f, (byte) 103),
		804841, new PortalOpening(185000235, 803.0243f, 1260.2048f, 252.79918f, (byte) 63));

	@Override
	protected void handleDialogStart(Player player) {
		PortalOpening opening = OPENINGS.get(getNpcId());
		int dialogId = opening != null
			&& player.getInventory().getFirstItemByItemId(opening.keyItemId()) != null
				? KEY_PRESENT_DIALOG_ID
				: KEY_MISSING_DIALOG_ID;
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), dialogId));
	}

	/**
	 * 处理对话选择：消耗钥匙并打开通往黑暗军团传送门的路。
	 * Handles dialog selection: consumes the key and opens the Dark Legion portal path.
	 */
	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		PortalOpening opening = OPENINGS.get(getNpcId());
		if (dialogId == OPEN_PORTAL_DIALOG_ID && opening != null
			&& player.getInventory().decreaseByItemId(opening.keyItemId(), 1)) {
			announceDarkLegionPortal();
			spawn(PORTAL_NPC_ID, opening.x(), opening.y(), opening.z(), opening.heading());
			ThreadPoolManager.getInstance().schedule(() -> despawnNpc(PORTAL_NPC_ID), PORTAL_LIFETIME_MILLIS);
		}
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), CLOSE_DIALOG_ID));
		return true;
	}

	private void announceDarkLegionPortal() {
		World.getInstance().doOnAllPlayers(player -> PacketSendUtility.sendPacket(player,
			SM_SYSTEM_MESSAGE.STR_MSG_DARK_SIDE_LEGION_DIRECT_PORTAL_OPEN));
	}

	/**
	 * 单座开启者的钥匙物品、传送门坐标和朝向配置。
	 * Key item, portal coordinates and heading configuration for one portal opener.
	 */
	private record PortalOpening(int keyItemId, float x, float y, float z, byte heading) {
	}
}
