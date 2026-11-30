package com.aionemu.gameserver.services;

import java.sql.Timestamp;

import com.aionemu.gameserver.configs.main.LegionConfig;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.gameobjects.player.RequestResponseHandler;
import com.aionemu.gameserver.model.team.legion.Legion;
import com.aionemu.gameserver.model.team.legion.LegionHistoryType;
import com.aionemu.gameserver.model.team.legion.LegionRank;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_EDIT;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_LEAVE_MEMBER;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_UPDATE_MEMBER;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_UPDATE_TITLE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUESTION_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.idfactory.IDFactory;

/**
 * 军团生命周期域：创建、解散申请、解散通知与恢复。
 * Legion lifecycle domain: creation, disband requests, disband notifications and restoration.
 * <p>本类从 {@link LegionService} 拆出，只服务宿主服务；权限校验、成员/公告/历史仍经
 * {@link LegionService} 及其伴生域访问，外部调用保持原方法签名。</p>
 * <p>Split out of {@link LegionService} and used only by the hosting service; permission checks,
 * members, announcements and history still go through {@link LegionService} and its companion
 * domains, so external call signatures stay unchanged.</p>
 */
final class LegionLifecycle {

	private final LegionService service;

	LegionLifecycle(LegionService service) {
		this.service = service;
	}

	/**
	 * 创建军团：扣费、写入数据库，并将创建者设为旅长。
	 * Creates a legion: charges kinah, persists data and sets the creator as brigade general.
	 *
	 * @param activePlayer 创建者 / creator
	 * @param legionName 军团名 / legion name
	 * @param creatorNpc 创建 NPC / legion creator NPC
	 */
	void createLegion(Player activePlayer, String legionName, Npc creatorNpc) {
		if (service.restrictions().canCreateLegion(activePlayer, legionName, creatorNpc)) {
			Legion legion = new Legion(IDFactory.getInstance().nextId(), legionName);
			legion.addLegionMember(activePlayer.getObjectId());

			activePlayer.getInventory().decreaseKinah(LegionConfig.LEGION_CREATE_REQUIRED_KINAH);

			service.storeLegion(legion, true);
			Timestamp currentTime = new Timestamp(System.currentTimeMillis());
			service.announcements().storeNewAnnouncement(legion.getLegionId(), currentTime, "");
			legion.addAnnouncementToList(currentTime, "");
			service.legionMembers().addLegionMember(legion, activePlayer, LegionRank.BRIGADE_GENERAL);
			PacketSendUtility.broadcastPacketToLegion(legion,
				new SM_LEGION_EDIT(0x05, (int) (currentTime.getTime() / 1000), ""));
			service.addHistory(legion, "", LegionHistoryType.CREATE);
			service.addHistory(legion, activePlayer.getName(), LegionHistoryType.JOIN);

			PacketSendUtility.sendPacket(activePlayer, SM_SYSTEM_MESSAGE.STR_GUILD_CREATED(legion.getLegionName()));
		}
	}

	/**
	 * 处理军团解散申请：校验权限后弹出确认框，接受则设置解散倒计时。
	 * Handles a disband request: validates rights, shows a confirmation and schedules the disband.
	 *
	 * @param npc 触发 NPC / triggering NPC
	 * @param activePlayer 申请玩家 / requesting player
	 */
	void requestDisbandLegion(Creature npc, final Player activePlayer) {
		final Legion legion = activePlayer.getLegion();
		if (service.restrictions().canDisbandLegion(activePlayer, legion)) {
			RequestResponseHandler disbandResponseHandler = new RequestResponseHandler(npc) {
				@Override
				public void acceptRequest(Creature requester, Player responder) {
					int unixTime = (int) ((System.currentTimeMillis() / 1000) + LegionConfig.LEGION_DISBAND_TIME);
					legion.setDisbandTime(unixTime);
					updateMembersOfDisbandLegion(legion, unixTime);
				}

				@Override
				public void denyRequest(Creature requester, Player responder) {
					// 无消息 / no message
				}
			};

			boolean disbandResult = activePlayer.getResponseRequester()
				.putRequest(SM_QUESTION_WINDOW.STR_GUILD_DISPERSE_STAYMODE, disbandResponseHandler);
			if (disbandResult) {
				PacketSendUtility.sendPacket(activePlayer,
					new SM_QUESTION_WINDOW(SM_QUESTION_WINDOW.STR_GUILD_DISPERSE_STAYMODE, 0, 0));
			}
		}
	}

	/**
	 * 取消进行中的解散并恢复军团（需旅长确认）。
	 * Cancels an in-progress disband and restores the legion (brigade-general confirmation).
	 *
	 * @param npc 触发 NPC / triggering NPC
	 * @param activePlayer 操作玩家 / acting player
	 */
	void recreateLegion(Npc npc, final Player activePlayer) {
		final Legion legion = activePlayer.getLegion();
		if (service.restrictions().canRecreateLegion(activePlayer, legion)) {
			RequestResponseHandler disbandResponseHandler = new RequestResponseHandler(npc) {
				@Override
				public void acceptRequest(Creature requester, Player responder) {
					legion.setDisbandTime(0);
					PacketSendUtility.broadcastPacketToLegion(legion, new SM_LEGION_EDIT(0x07));
					updateMembersOfRecreateLegion(legion);
				}

				@Override
				public void denyRequest(Creature requester, Player responder) {
					// 无消息 / no message
				}
			};

			boolean disbandResult = activePlayer.getResponseRequester()
				.putRequest(SM_QUESTION_WINDOW.STR_GUILD_DISPERSE_STAYMODE_CANCEL, disbandResponseHandler);
			if (disbandResult) {
				PacketSendUtility.sendPacket(activePlayer,
					new SM_QUESTION_WINDOW(SM_QUESTION_WINDOW.STR_GUILD_DISPERSE_STAYMODE_CANCEL, 0, 0));
			}
		}
	}

	/**
	 * 军团解散后从所有在线成员移除军团信息。
	 * Removes legion information from every online member after a disband.
	 *
	 * @param legion 已解散军团 / disbanded legion
	 */
	void updateAfterDisbandLegion(Legion legion) {
		for (Player onlineLegionMember : legion.getOnlineLegionMembers()) {
			PacketSendUtility.broadcastPacket(onlineLegionMember,
				new SM_LEGION_UPDATE_TITLE(onlineLegionMember.getObjectId(), 0, "", 0), true);
			PacketSendUtility.sendPacket(onlineLegionMember,
				new SM_LEGION_LEAVE_MEMBER(1300302, 0, legion.getLegionName()));
			onlineLegionMember.resetLegionMember();
		}
	}

	/**
	 * 向每位军团成员发送数据包并更新解散倒计时。
	 * Sends the disband countdown update to every online legion member.
	 *
	 * @param legion 军团 / legion
	 * @param unixTime 解散时间戳 / disband timestamp
	 */
	private void updateMembersOfDisbandLegion(Legion legion, int unixTime) {
		for (Player onlineLegionMember : legion.getOnlineLegionMembers()) {
			PacketSendUtility.sendPacket(onlineLegionMember,
				new SM_LEGION_UPDATE_MEMBER(onlineLegionMember, 1300303, String.valueOf(unixTime)));
		}
		PacketSendUtility.broadcastPacketToLegion(legion, new SM_LEGION_EDIT(0x06, unixTime));
	}

	/**
	 * 向每位军团成员发送数据包并更新恢复信息。
	 * Sends the restoration update to every online legion member.
	 *
	 * @param legion 军团 / legion
	 */
	private void updateMembersOfRecreateLegion(Legion legion) {
		for (Player onlineLegionMember : legion.getOnlineLegionMembers()) {
			PacketSendUtility.sendPacket(onlineLegionMember,
				new SM_LEGION_UPDATE_MEMBER(onlineLegionMember, 1300307, ""));
		}
		PacketSendUtility.broadcastPacketToLegion(legion, new SM_LEGION_EDIT(0x07));
	}
}
