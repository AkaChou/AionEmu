package com.aionemu.gameserver.ai.portals;

import java.util.Map;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.TeleportAnimation;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.questEngine.model.QuestState;
import com.aionemu.gameserver.questEngine.model.QuestStatus;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 凯希内尔学院与玛尔库坦修道院通往主城的传送门共用的等级校验、房产任务检查和传送流程。
 * Shared level gate, housing quest check and teleport flow for the Kaisinel Academy and Marchutan Priory
 * portals to the capitals.
 */
@AIName("kats, mptp")
public class AcademyToCapitalPortalAI2 extends NpcAI2 {

	private static final int REQUIRED_LEVEL = 10;
	private static final int OPEN_DIALOG_ID = 1011;
	private static final int CAPITAL_DIALOG_ID = 10000;
	private static final int HOUSING_DIALOG_ID = 10001;
	private static final TeleportAnimation TELEPORT_ANIMATION = TeleportAnimation.BEAM_ANIMATION;

	private static final Map<Integer, PortalDestination> DESTINATIONS = Map.of(
		730424, new PortalDestination(
			new TeleportTarget(110010000, 1366.7853f, 1539.8356f, 569.0382f, (byte) 91),
			10521,
			new TeleportTarget(210100000, 1451.8922f, 1297.8304f, 335.6076f, (byte) 65)),
		730427, new PortalDestination(
			new TeleportTarget(120010000, 1605.1316f, 1389.4412f, 193.12852f, (byte) 4),
			20521,
			new TeleportTarget(220110000, 1760.1392f, 2007.7195f, 196.34007f, (byte) 110)));

	@Override
	protected void handleDialogStart(Player player) {
		if (player.getLevel() >= REQUIRED_LEVEL) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), OPEN_DIALOG_ID));
		}
	}

	/**
	 * 处理对话选择：按选项传送到主城或检查房产任务后传送到房产区。
	 * Handles dialog selection: teleports to the capital or checks the housing quest before teleporting to housing.
	 */
	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		PortalDestination destination = DESTINATIONS.get(getNpcId());
		if (destination == null) {
			return true;
		}
		if (dialogId == CAPITAL_DIALOG_ID) {
			teleport(player, destination.capitalTarget());
		} else if (dialogId == HOUSING_DIALOG_ID) {
			QuestState state = player.getQuestStateList().getQuestState(destination.housingQuestId());
			if (state == null || state.getStatus() != QuestStatus.COMPLETE) {
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE
					.STR_MSG_HOUSING_CANT_OWN_NOT_COMPLETE_QUEST(destination.housingQuestId()));
				return true;
			}
			teleport(player, destination.housingTarget());
		}
		return true;
	}

	private void teleport(Player player, TeleportTarget target) {
		TeleportService2.teleportTo(player, target.worldId(), target.x(), target.y(), target.z(), target.heading(),
			TELEPORT_ANIMATION);
	}

	/**
	 * 单座传送门的主城目标、房产任务和房产区目标配置。
	 * Capital target, housing quest and housing target configuration for one portal.
	 */
	private record PortalDestination(TeleportTarget capitalTarget, int housingQuestId,
		TeleportTarget housingTarget) {
	}

	/**
	 * 单个传送目的地的世界、坐标和朝向。
	 * World, coordinates and heading of one teleport destination.
	 */
	private record TeleportTarget(int worldId, float x, float y, float z, byte heading) {
	}
}
