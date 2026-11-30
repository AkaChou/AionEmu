package com.aionemu.gameserver.services;

import java.sql.Timestamp;
import java.util.Map.Entry;

import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.team.legion.Legion;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_EDIT;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 军团公告域：当前公告展示、公告变更、写入与保留最近 7 条。
 * Legion announcement domain: current announcement display, change, persistence and the
 * seven-entry retention window.
 * <p>本类从 {@link LegionService} 拆出，只服务宿主服务；权限校验、DAO 与历史广播仍经
 * {@link LegionService} 访问，外部调用保持原方法签名。</p>
 * <p>Split out of {@link LegionService} and used only by the hosting service; permission checks,
 * DAO access and history broadcasts still go through {@link LegionService}, so external call
 * signatures stay unchanged.</p>
 */
final class LegionAnnouncements {

	/** 公告保留上限。 / maximum retained announcements. */
	private static final int MAX_ANNOUNCEMENTS = 7;

	private final LegionService service;

	LegionAnnouncements(LegionService service) {
		this.service = service;
	}

	/**
	 * 显示当前军团公告。
	 * Displays the current legion announcement.
	 *
	 * @param targetPlayer 目标玩家 / target player
	 * @param currentAnnouncement 当前公告 / current announcement
	 */
	void displayLegionMessage(Player targetPlayer, Entry<Timestamp, String> currentAnnouncement) {
		if (currentAnnouncement != null) {
			PacketSendUtility.sendPacket(targetPlayer, SM_SYSTEM_MESSAGE.STR_GUILD_NOTICE(
				currentAnnouncement.getValue(), (int) (currentAnnouncement.getKey().getTime() / 1000)));
		}
	}

	/**
	 * 向数据库添加新公告并更新当前公告。
	 * Adds a new announcement to the database and updates the current announcement.
	 *
	 * @param activePlayer 操作玩家 / acting player
	 * @param announcement 公告内容 / announcement text
	 */
	void changeAnnouncement(Player activePlayer, String announcement) {
		if (service.restrictions().canChangeAnnouncement(activePlayer.getLegionMember(), announcement)) {
			Legion legion = activePlayer.getLegion();
			Timestamp currentTime = new Timestamp(System.currentTimeMillis());
			storeNewAnnouncement(legion.getLegionId(), currentTime, announcement);
			legion.addAnnouncementToList(currentTime, announcement);
			PacketSendUtility.sendPacket(activePlayer, SM_SYSTEM_MESSAGE.STR_GUILD_WRITE_NOTICE_DONE);
			PacketSendUtility.broadcastPacketToLegion(legion,
				new SM_LEGION_EDIT(0x05, (int) (currentTime.getTime() / 1000), announcement));
		}
	}

	/**
	 * 存储全部军团公告，保留最近 7 条。
	 * Stores all legion announcements, retaining the seven most recent.
	 *
	 * @param legion 军团 / legion
	 */
	void storeLegionAnnouncements(Legion legion) {
		while (legion.getAnnouncementList().size() > MAX_ANNOUNCEMENTS) {
			removeAnnouncement(legion.getLegionId(), legion.getAnnouncementList().firstEntry().getKey());
			legion.removeFirstEntry();
		}
	}

	/**
	 * 存储新创建的公告。
	 * Stores a newly created announcement.
	 *
	 * @param legionId 军团 ID / legion id
	 * @param currentTime 当前时间 / current time
	 * @param message 公告消息 / message
	 */
	void storeNewAnnouncement(int legionId, Timestamp currentTime, String message) {
		service.legionDAO().saveNewAnnouncement(legionId, currentTime, message);
	}

	/**
	 * 移除指定军团的特定时间戳公告。
	 * Removes the announcement with the given timestamp from the legion.
	 *
	 * @param legionId 军团 ID / legion id
	 * @param key 时间戳键 / timestamp key
	 */
	private void removeAnnouncement(int legionId, Timestamp key) {
		service.legionDAO().removeAnnouncement(legionId, key);
	}
}
