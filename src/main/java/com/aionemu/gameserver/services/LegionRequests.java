package com.aionemu.gameserver.services;

import com.aionemu.gameserver.model.gameobjects.player.DeniedStatus;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.team.legion.Legion;
import com.aionemu.gameserver.network.aion.serverpackets.SM_ICON_INFO;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_LEAVE_MEMBER;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.Util;

/**
 * 军团请求分发域：按客户端扩展操作码路由到成员、设置与公告操作。
 * Legion request dispatch domain: routes client extended opcodes to member, settings and announcement operations.
 * <p>本类从 {@link LegionService} 拆出，只负责操作码到域方法的翻译，所有业务仍由宿主伴生域执行。</p>
 * <p>Split out of {@link LegionService}; this class only translates opcodes into domain calls, while
 * the business work stays with the host companion domains.</p>
 */
final class LegionRequests {

	/**
	 * 宿主军团服务。 / hosting legion service.
	 */
	private final LegionService service;

	/**
	 * 绑定宿主军团服务。
	 * Binds the hosting legion service.
	 *
	 * @param service 军团服务 / legion service
	 */
	LegionRequests(LegionService service) {
		this.service = service;
	}

	/**
	 * 处理携带角色名的军团请求（邀请、踢出、任命旅长/职级、改昵称）。
	 * Handles character-name legion requests (invite, kick, appoint master/rank, nickname).
	 *
	 * @param exOpcode    扩展操作码 / extended opcode
	 * @param activePlayer 操作玩家 / acting player
	 * @param charName    目标角色名 / target character name
	 * @param newNickname 新昵称 / new nickname
	 * @param rank        新职级 / new rank
	 */
	void handleCharNameRequest(int exOpcode, Player activePlayer, String charName, String newNickname, int rank) {
		Legion legion = activePlayer.getLegion();

		charName = Util.convertName(charName);
		Player targetPlayer = service.getWorld().findPlayer(charName);

		switch (exOpcode) {
			case 0x01 -> {
				if (targetPlayer != null) {
					if (targetPlayer.getPlayerSettings().isInDeniedStatus(DeniedStatus.GUILD)) {
						PacketSendUtility.sendPacket(activePlayer,
							SM_SYSTEM_MESSAGE.STR_MSG_REJECTED_INVITE_GUILD(charName));
						return;
					}
					service.legionMembers().invitePlayerToLegion(activePlayer, targetPlayer);
				} else {
					PacketSendUtility.sendPacket(activePlayer, SM_SYSTEM_MESSAGE.STR_GUILD_INVITE_NO_USER_TO_INVITE);
				}
			}
			case LegionService.LEGION_ACTION_KICK -> {
				if (service.restrictions().canKickPlayer(activePlayer, charName)
					&& service.legionMembers().removeLegionMember(charName, true, activePlayer.getName())) {
					if (targetPlayer != null) {
						PacketSendUtility.sendPacket(targetPlayer,
							new SM_LEGION_LEAVE_MEMBER(1300246, 0, legion.getLegionName()));
						targetPlayer.resetLegionMember();
					}
				}
				if (legion.hasBonus()) {
					PacketSendUtility.sendPacket(activePlayer, new SM_ICON_INFO(1, false));
				}
			}
			case 0x05 -> {
				if (targetPlayer != null) {
					service.legionMembers().appointBrigadeGeneral(activePlayer, targetPlayer);
				} else {
					PacketSendUtility.sendPacket(activePlayer, SM_SYSTEM_MESSAGE.STR_GUILD_CHANGE_MASTER_NO_SUCH_USER);
				}
			}
			case 0x06 -> {
				if (targetPlayer != null) {
					service.legionMembers().appointRank(activePlayer, targetPlayer, rank);
				} else {
					service.legionMembers().appointRank(activePlayer, charName, rank);
				}
			}
			case 0x0F -> service.settings().changeNickname(activePlayer, charName, newNickname);
			default -> {
			}
		}
	}

	/**
	 * 处理带文本的军团请求（公告、自我介绍）。
	 * Handles text-bearing legion requests (announcement, self intro).
	 *
	 * @param exOpcode    扩展操作码 / extended opcode
	 * @param activePlayer 操作玩家 / acting player
	 * @param text        文本内容 / text payload
	 */
	void handleLegionRequest(int exOpcode, Player activePlayer, String text) {
		switch (exOpcode) {
			case 0x09 -> service.announcements().changeAnnouncement(activePlayer, text);
			case 0x0A -> service.settings().changeSelfIntro(activePlayer, text);
			default -> {
			}
		}
	}

	/**
	 * 处理无文本的军团请求（退团、升级）。
	 * Handles textless legion requests (leave, level up).
	 *
	 * @param exOpcode    扩展操作码 / extended opcode
	 * @param activePlayer 操作玩家 / acting player
	 */
	void handleLegionRequest(int exOpcode, Player activePlayer) {
		switch (exOpcode) {
			case 0x02 -> {
				if (service.restrictions().canLeave(activePlayer)
					&& service.legionMembers().removeLegionMember(activePlayer.getName(), false, "")) {
					Legion legion = activePlayer.getLegion();
					PacketSendUtility.sendPacket(activePlayer,
						new SM_LEGION_LEAVE_MEMBER(1300241, 0, legion.getLegionName()));
					activePlayer.resetLegionMember();
					if (legion.hasBonus()) {
						PacketSendUtility.sendPacket(activePlayer, new SM_ICON_INFO(1, false));
					}
				}
			}
			case 0x0E -> service.settings().requestChangeLevel(activePlayer);
			default -> {
			}
		}
	}
}
