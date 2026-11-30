package com.aionemu.gameserver.services;

import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.team.legion.Legion;
import com.aionemu.gameserver.model.team.legion.LegionHistoryType;
import com.aionemu.gameserver.model.team.legion.LegionMember;
import com.aionemu.gameserver.model.team.legion.LegionMemberEx;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_EDIT;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_UPDATE_NICKNAME;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_UPDATE_SELF_INTRO;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 军团设置域：自我介绍、昵称与军团等级变更。
 * Legion settings domain: self intro, nickname and legion level changes.
 * <p>本类从 {@link LegionService} 拆出，只服务宿主服务；权限校验、成员缓存、DAO 与历史广播
 * 仍经 {@link LegionService} 访问，外部调用保持原方法签名。</p>
 * <p>Split out of {@link LegionService} and used only by the hosting service; permission checks,
 * member caches, DAO access and history broadcasts still go through {@link LegionService}, so
 * external call signatures stay unchanged.</p>
 */
final class LegionSettings {

	private final LegionService service;

	LegionSettings(LegionService service) {
		this.service = service;
	}

	/**
	 * 处理自我介绍变更。
	 * Handles a self-introduction change.
	 *
	 * @param activePlayer 操作玩家 / acting player
	 * @param newSelfIntro 新自我介绍 / new self intro
	 */
	void changeSelfIntro(Player activePlayer, String newSelfIntro) {
		if (service.restrictions().canChangeSelfIntro(activePlayer, newSelfIntro)) {
			LegionMember legionMember = activePlayer.getLegionMember();
			legionMember.setSelfIntro(newSelfIntro);
			PacketSendUtility.broadcastPacketToLegion(legionMember.getLegion(),
				new SM_LEGION_UPDATE_SELF_INTRO(activePlayer.getObjectId(), newSelfIntro));
		}
	}

	/**
	 * 处理昵称变更；离线成员会同步写入数据库。
	 * Handles a nickname change, persisting it when the target member is offline.
	 *
	 * @param activePlayer 操作玩家 / acting player
	 * @param charName 目标角色名 / target character name
	 * @param newNickname 新昵称 / new nickname
	 */
	void changeNickname(Player activePlayer, String charName, String newNickname) {
		Legion legion = activePlayer.getLegion();
		LegionMember legionMember;
		Player targetPlayer = service.getWorld().findPlayer(charName);
		if (targetPlayer != null) {
			legionMember = targetPlayer.getLegionMember();
			if (targetPlayer.getLegion() != legion) {
				return;
			}
		} else {
			LegionMemberEx memberEx = service.legionMembers().getLegionMemberEx(charName);
			if (memberEx == null || memberEx.getLegion() != legion) {
				return;
			}
			legionMember = service.getLegionMember(memberEx.getObjectId());
		}
		if (service.restrictions().canChangeNickname(legion, legionMember.getObjectId(), newNickname)) {
			legionMember.setNickname(newNickname);
			PacketSendUtility.broadcastPacketToLegion(legion,
				new SM_LEGION_UPDATE_NICKNAME(legionMember.getObjectId(), newNickname));
			if (targetPlayer == null) {
				service.legionMemberDAO().storeLegionMember(legionMember.getObjectId(), legionMember);
			}
		}
	}

	/**
	 * 处理军团升级：扣费、提升一级并写入历史。
	 * Handles a legion level-up: charges kinah, raises the level and records history.
	 *
	 * @param activePlayer 操作玩家 / acting player
	 */
	void requestChangeLevel(Player activePlayer) {
		if (service.restrictions().canChangeLevel(activePlayer)) {
			Legion legion = activePlayer.getLegion();
			activePlayer.getInventory().decreaseKinah(legion.getKinahPrice());
			changeLevel(legion, legion.getLegionLevel() + 1, false);
			service.addHistory(legion, legion.getLegionLevel() + "", LegionHistoryType.LEVEL_UP);
		}
	}

	/**
	 * 变更军团等级并通知在线成员；可选立即落库。
	 * Changes the legion level, notifies online members and optionally persists.
	 *
	 * @param legion 军团 / legion
	 * @param newLevel 新等级 / new level
	 * @param save 是否立即保存 / whether to persist immediately
	 */
	void changeLevel(Legion legion, int newLevel, boolean save) {
		legion.setLegionLevel(newLevel);
		PacketSendUtility.broadcastPacketToLegion(legion, new SM_LEGION_EDIT(0x00, legion));
		PacketSendUtility.broadcastPacketToLegion(legion, SM_SYSTEM_MESSAGE.STR_GUILD_EVENT_LEVELUP(newLevel));
		if (save) {
			service.storeLegion(legion);
		}
	}
}
