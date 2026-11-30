package com.aionemu.gameserver.services;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

import com.aionemu.boot.i18n.I18n;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.gameobjects.player.RequestResponseHandler;
import com.aionemu.gameserver.model.team.legion.Legion;
import com.aionemu.gameserver.model.team.legion.LegionEmblem;
import com.aionemu.gameserver.model.team.legion.LegionHistoryType;
import com.aionemu.gameserver.model.team.legion.LegionMember;
import com.aionemu.gameserver.model.team.legion.LegionMemberEx;
import com.aionemu.gameserver.model.team.legion.LegionRank;
import com.aionemu.gameserver.model.team.legion.LegionWarehouse;
import com.aionemu.gameserver.network.aion.serverpackets.SM_ICON_INFO;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_ADD_MEMBER;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_EDIT;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_INFO;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_LEAVE_MEMBER;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_MEMBERLIST;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_UPDATE_EMBLEM;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_UPDATE_MEMBER;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_UPDATE_TITLE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUESTION_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.collections.ListSplitter;
import com.aionemu.gameserver.world.container.LegionMemberContainer;

/**
 * 军团成员域：成员缓存与持久化、加入/踢出/离开、登录与下线同步。
 * Legion member domain: member cache and persistence, join/kick/leave plus login/logout sync.
 * <p>本类从 {@link LegionService} 拆出；军团级数据（军团缓存、历史、公告）仍通过宿主服务访问，
 * 对外调用仍统一经 {@link LegionService} 门面，公开方法签名保持不变。
 * Split out of {@link LegionService}; legion-level data (caches, history, announcements) is still
 * reached through the hosting service, and external callers keep using the {@link LegionService}
 * facade whose public signatures are unchanged.</p>
 */
@Slf4j
final class LegionMembers {

	/**
	 * 宿主服务，用于军团缓存、历史与公告。 / hosting service for caches, history and announcements.
	 */
	private final LegionService service;

	/**
	 * 绑定宿主军团服务。
	 * Binds the hosting legion service.
	 *
	 * @param service 军团服务 / legion service
	 */
	LegionMembers(LegionService service) {
		this.service = service;
	}

	/**
	 * 军团成员缓存（宿主提供）。 / legion member cache, provided by the hosting service.
	 */
	private LegionMemberContainer allCachedLegionMembers() {
		return service.allCachedLegionMembers();
	}


	/**
	 * 将军团成员数据存入数据库，或保存新成员。
	 * Stores legion member data into db or saves a new one
	 * legion member
	 *
	 * @param newMember 是否新成员 / new member
	 */
	void storeLegionMember(LegionMember legionMember, boolean newMember) {
		if (newMember) {
			addCachedLegionMember(legionMember);
			service.legionMemberDAO().saveNewLegionMember(legionMember);
		} else {
			service.legionMemberDAO().storeLegionMember(legionMember.getObjectId(), legionMember);
		}
	}

	/**
	 * 存储军团成员。
	 * Stores a legion member
	 *
	 * @param legionMember legion member
	 */
	void storeLegionMember(LegionMember legionMember) {
		storeLegionMember(legionMember, false);
	}

	/**
	 * 将军团成员数据存入数据库。
	 * Stores legion member data into database
	 *
	 * @param player 玩家 / player
	 */
	void storeLegionMemberExInCache(Player player) {
		if (this.allCachedLegionMembers().containsEx(player.getObjectId())) {
			LegionMemberEx legionMemberEx = allCachedLegionMembers().getMemberEx(player.getObjectId());
			legionMemberEx.setNickname(player.getLegionMember().getNickname());
			legionMemberEx.setSelfIntro(player.getLegionMember().getSelfIntro());
			legionMemberEx.setPlayerClass(player.getPlayerClass());
			legionMemberEx.setExp(player.getCommonData().getExp());
			legionMemberEx.setLastOnline(player.getCommonData().getLastOnline());
			legionMemberEx.setWorldId(player.getPosition().getMapId());
			legionMemberEx.setOnline(false);
		} else {
			LegionMemberEx legionMemberEx = new LegionMemberEx(player, player.getLegionMember(), false);
			addCachedLegionMemberEx(legionMemberEx);
		}
	}

	/**
	 * 将新军团成员加入缓存。
	 * This method will add a new legion member to the cache
	 *
	 * @param legionMember legion member
	 */
	void addCachedLegionMember(LegionMember legionMember) {
		this.allCachedLegionMembers().addMember(legionMember);
	}

	/**
	 * 将新军团成员加入缓存。
	 * This method will add a new legion member to the cache
	 *
	 * @param legionMemberEx 扩展军团成员 / legion member ex
	 */
	void addCachedLegionMemberEx(LegionMemberEx legionMemberEx) {
		this.allCachedLegionMembers().addMemberEx(legionMemberEx);
	}

	/**
	 * 从缓存与数据库移除军团成员。
	 * This method will remove the legion member from cache and the database
	 *
	 * @param legionMember legion member
	 */
	void deleteLegionMemberFromDB(LegionMemberEx legionMember) {
		this.allCachedLegionMembers().remove(legionMember);
		service.legionMemberDAO().deleteLegionMember(legionMember.getObjectId());
		Legion legion = legionMember.getLegion();
		legion.deleteLegionMember(legionMember.getObjectId());
		service.addHistory(legion, legionMember.getName(), LegionHistoryType.KICK);
	}

	/**
	 * 返回离线军团成员给定 playerId (若该成员存在)。 / Returns the offline legion member with given playerId (if such member exists)
	 *
	 * @return LegionMemberEx
	 */
	LegionMemberEx getLegionMemberEx(int playerObjId) {
		if (this.allCachedLegionMembers().containsEx(playerObjId)) {
			return this.allCachedLegionMembers().getMemberEx(playerObjId);
		} else {
			LegionMemberEx legionMember = service.legionMemberDAO().loadLegionMemberEx(playerObjId);
			addCachedLegionMemberEx(legionMember);
			return legionMember;
		}
	}

	/**
	 * 返回离线军团成员给定 playerId (若该成员存在)。 / Returns the offline legion member with given playerId (if such member exists)
	 *
	 * @return LegionMemberEx
	 */
	LegionMemberEx getLegionMemberEx(String playerName) {
		if (this.allCachedLegionMembers().containsEx(playerName)) {
			return this.allCachedLegionMembers().getMemberEx(playerName);
		} else {
			LegionMemberEx legionMember = service.legionMemberDAO().loadLegionMemberEx(playerName);
			addCachedLegionMemberEx(legionMember);
			return legionMember;
		}
	}

	/**
	 * 加载军团成员扩展列表（在线优先构造，离线从缓存/DB），可排除指定 objectId。
	 * Loads extended legion member list (online first, offline from cache/DB); optional objectId exclusion.
	 * Target legion
	 *
	 * @param objExcluded 需排除的玩家 objectId，可为 null / Object id to exclude, or null
	 * @return 成员扩展列表 / Extended member list
	 */
	public ArrayList<LegionMemberEx> loadLegionMemberExList(Legion legion, Integer objExcluded) {
		ArrayList<LegionMemberEx> legionMembers = new ArrayList<>();
		for (Integer memberObjId : legion.getLegionMembers()) {
			LegionMemberEx legionMemberEx;
			if (objExcluded != null && objExcluded.equals(memberObjId)) {
				continue;
			}
			Player memberPlayer = service.world().findPlayer(memberObjId);
			if (memberPlayer != null) {
				legionMemberEx = new LegionMemberEx(memberPlayer, memberPlayer.getLegionMember(), true);
			} else {
				legionMemberEx = getLegionMemberEx(memberObjId);
			}
			legionMembers.add(legionMemberEx);
		}
		return legionMembers;
	}

	/**
	 * 以志愿兵军阶将新成员加入军团。
	 * This method will add a new legion member to a legion with VOLUNTEER rank
	 *
	 * @param legion legion
	 * @param player 玩家 / player
	 */
	void addLegionMember(Legion legion, Player player) {
		addLegionMember(legion, player, LegionRank.VOLUNTEER);
	}

	/**
	 * 以指定军阶将新成员加入军团。
	 * This method will add a new legion member to a legion with input rank
	 *
	 * @param legion legion
	 * @param player 玩家 / player
	 * @param rank   rank
	 */
	void addLegionMember(Legion legion, Player player, LegionRank rank) {
		player.setLegionMember(new LegionMember(player.getObjectId(), legion, rank));
		storeLegionMember(player.getLegionMember(), true);
		PacketSendUtility.sendPacket(player, new SM_LEGION_INFO(legion));
		ArrayList<LegionMemberEx> totalMembers = loadLegionMemberExList(legion, player.getObjectId());
		ListSplitter<LegionMemberEx> splits = new ListSplitter<>(totalMembers, 128);
		boolean isFirst = true;
		while (!splits.isLast()) {
			boolean result = false;
			List<LegionMemberEx> curentMembers = splits.getNext();
			if (isFirst && curentMembers.size() < totalMembers.size()) {
				result = true;
			}
			PacketSendUtility.sendPacket(player, new SM_LEGION_MEMBERLIST(curentMembers, result, isFirst));
			isFirst = false;
		}
		PacketSendUtility.broadcastPacketToLegion(legion,
			new SM_LEGION_ADD_MEMBER(player, false, 1300260, player.getName()), player.getObjectId());
		PacketSendUtility.sendPacket(player, new SM_LEGION_ADD_MEMBER(player, false, 0, ""));
		LegionEmblem legionEmblem = legion.getLegionEmblem();
		PacketSendUtility.broadcastPacket(player,
			new SM_LEGION_UPDATE_EMBLEM(legion.getLegionId(), legionEmblem.getEmblemId(), legionEmblem.getColor_r(),
				legionEmblem.getColor_g(), legionEmblem.getColor_b(), legionEmblem.getEmblemType()),
			true);
		PacketSendUtility.broadcastPacketToLegion(legion, new SM_LEGION_EDIT(0x08));
		PacketSendUtility.broadcastPacket(player, new SM_LEGION_UPDATE_TITLE(player.getObjectId(), legion.getLegionId(),
			legion.getLegionName(), player.getLegionMember().getRank().getRankId()), true);
		legion.addBonus();
	}

	/**
	 * 移除军团成员。
	 * This method will remove a legion member
	 *
	 * @param charName   角色名称 / Character name
	 * @param kick       是否由其他成员踢出 / Whether another member is kicking the character
	 * @param playerName 操作者名称 / Acting player name
	 * @return 移除成功时为 {@code true} / {@code true} if removed successfully
	 */
	boolean removeLegionMember(String charName, boolean kick, String playerName) {
		LegionMemberEx legionMember = service.getLegionMemberEx(charName);
		if (legionMember == null) {
			log.error(I18n.get("log.10437023e015", charName));
			return false;
		}

		deleteLegionMemberFromDB(legionMember);

		Player player = service.world().findPlayer(charName);
		if (player != null) {
			PacketSendUtility.broadcastPacket(player, new SM_LEGION_UPDATE_TITLE(player.getObjectId(), 0, "", 2), true);
		}
		Legion legion = legionMember.getLegion();
		if (kick) {
			PacketSendUtility.broadcastPacketToLegion(legion, new SM_LEGION_LEAVE_MEMBER(1300247,
				legionMember.getObjectId(), playerName, legionMember.getName()));
		} else {
			PacketSendUtility.broadcastPacketToLegion(legion,
				new SM_LEGION_LEAVE_MEMBER(900699, legionMember.getObjectId(), charName));
		}
		legion.removeBonus();
		return true;
	}

	/**
	 * 将玩家自身移出军团（不经 kick 流程），并清理加成图标。
	 * Removes the player from their legion as a voluntary leave and clears bonus icons.
	 *
	 * @param player 目标玩家 / Target player
	 * @return 移除成功时为 {@code true} / {@code true} if removed
	 */
	public boolean removePlayerFromLegionAsItself(Player player) {
		if (removeLegionMember(player.getName(), false, "")) {
			Legion legion = player.getLegion();
			PacketSendUtility.sendPacket(player, new SM_LEGION_LEAVE_MEMBER(1300241, 0, legion.getLegionName()));
			player.resetLegionMember();
			if (legion.hasBonus()) {
				PacketSendUtility.sendPacket(player, new SM_ICON_INFO(1, false));
			}
			return true;
		} else {
			return false;
		}
	}

	/**
	 * 处理新任命的军团长：向目标玩家发送确认询问，接受后降级原旅长并晋升目标成员。
	 * Handles a newly appointed legion leader: asks the target for confirmation, then demotes the
	 * current brigade general and promotes the target member.
	 *
	 * @param activePlayer 发起任命的玩家 / player initiating the appointment
	 * @param targetPlayer 目标玩家 / target player
	 */
	void appointBrigadeGeneral(final Player activePlayer, final Player targetPlayer) {
		if (service.restrictions().canAppointBrigadeGeneral(activePlayer, targetPlayer)) {
			final Legion legion = activePlayer.getLegion();
			RequestResponseHandler responseHandler = new RequestResponseHandler(activePlayer) {
				@Override
				public void acceptRequest(Creature requester, Player responder) {
					if (!targetPlayer.getCommonData().isOnline()) {
						PacketSendUtility.sendPacket(activePlayer,
							SM_SYSTEM_MESSAGE.STR_GUILD_CHANGE_MASTER_NO_SUCH_USER);
					} else {
						LegionMember legionMember = targetPlayer.getLegionMember();
						if (legionMember.getRank().getRankId() > LegionRank.BRIGADE_GENERAL.getRankId()) {
							// 将旅团将军降为百夫长 / Demote Brigade General to Centurion
							activePlayer.getLegionMember().setRank(LegionRank.CENTURION);
							PacketSendUtility.broadcastPacketToLegion(legion,
								new SM_LEGION_UPDATE_MEMBER(activePlayer, 0, ""));

							// 将成员晋升为旅团将军 / Promote member to Brigade General
							legionMember.setRank(LegionRank.BRIGADE_GENERAL);
							PacketSendUtility.broadcastPacketToLegion(legion,
								new SM_LEGION_UPDATE_MEMBER(targetPlayer, 1300273, targetPlayer.getName()));
							PacketSendUtility.broadcastPacketToLegion(legion, new SM_LEGION_EDIT(0x08));
							service.addHistory(legion, targetPlayer.getName(), LegionHistoryType.APPOINTED);
						}
					}
				}

				@Override
				public void denyRequest(Creature requester, Player responder) {
					PacketSendUtility.sendPacket(activePlayer,
						SM_SYSTEM_MESSAGE.STR_GUILD_CHANGE_MASTER_HE_DECLINE_YOUR_OFFER(targetPlayer.getName()));
				}
			};

			boolean requested = targetPlayer.getResponseRequester()
				.putRequest(SM_QUESTION_WINDOW.STR_GUILD_CHANGE_MASTER_DO_YOU_ACCEPT_OFFER, responseHandler);
			// 若玩家忙碌无法询问 / If the player is busy and could not be asked
			if (!requested) {
				PacketSendUtility.sendPacket(activePlayer,
					SM_SYSTEM_MESSAGE.STR_GUILD_CHANGE_MASTER_SENT_CANT_OFFER_WHEN_HE_IS_QUESTION_ASKED);
			} else {
				PacketSendUtility.sendPacket(activePlayer,
					SM_SYSTEM_MESSAGE.STR_GUILD_CHANGE_MASTER_SENT_OFFER_MSG_TO_HIM(targetPlayer.getName()));

				// 向好友发送询问包 / Send question packet to buddy
				PacketSendUtility.sendPacket(targetPlayer,
					new SM_QUESTION_WINDOW(SM_QUESTION_WINDOW.STR_GUILD_CHANGE_MASTER_DO_YOU_ACCEPT_OFFER,
						activePlayer.getObjectId(), 0, activePlayer.getName()));
			}
		}
	}

	/**
	 * 处理成员离线时的升降职。
	 * Handles promotion or demotion of an offline member.
	 *
	 * @param activePlayer 操作玩家 / acting player
	 * @param charName 目标角色名 / target character name
	 * @param rankId 目标军阶 id / target legion rank id
	 */
	void appointRank(Player activePlayer, String charName, int rankId) {
		LegionMemberEx memberEx = getLegionMemberEx(charName);
		if (memberEx == null) {
			log.error(I18n.get("log.10437023e015", charName));
			return;
		}
		if (service.restrictions().canAppointRank(activePlayer, memberEx.getObjectId())) {
			Legion legion = activePlayer.getLegion();
			LegionRank rank = LegionRank.values()[rankId];
			int msgId = getRankChangeMessageId(rank);
			LegionMember legionMember = service.getLegionMember(memberEx.getObjectId());
			legionMember.setRank(rank);
			service.legionMemberDAO().storeLegionMember(legionMember.getObjectId(), legionMember);
			memberEx.setRank(rank);
			PacketSendUtility.broadcastPacketToLegion(legion,
				new SM_LEGION_UPDATE_MEMBER(memberEx, msgId, memberEx.getName()));
		}
	}

	/**
	 * 处理在线成员的升降职。
	 * Handles promotion or demotion of an online member.
	 *
	 * @param activePlayer 操作玩家 / acting player
	 * @param targetPlayer 目标玩家 / target player
	 * @param rankId 目标军阶 id / target legion rank id
	 */
	void appointRank(Player activePlayer, Player targetPlayer, int rankId) {
		if (service.restrictions().canAppointRank(activePlayer, targetPlayer.getObjectId())) {
			Legion legion = activePlayer.getLegion();
			LegionRank rank = LegionRank.values()[rankId];
			int msgId = getRankChangeMessageId(rank);
			LegionMember legionMember = targetPlayer.getLegionMember();
			legionMember.setRank(rank);
			PacketSendUtility.broadcastPacketToLegion(legion,
				new SM_LEGION_UPDATE_MEMBER(targetPlayer, msgId, targetPlayer.getName()));
		}
	}

	private static int getRankChangeMessageId(LegionRank rank) {
		return switch (rank) {
			case DEPUTY -> 1400902;
			case LEGIONARY -> 1300268;
			case CENTURION -> 1300267;
			case VOLUNTEER -> 1400903;
			default -> 0;
		};
	}

	/**
	 * 处理军团邀请：向目标玩家发送入团确认，接受后加入成员并记录历史。
	 * Handles a legion invitation: asks the target for confirmation, then adds the member and
	 * records the join history.
	 *
	 * @param activePlayer 邀请者 / inviting player
	 * @param targetPlayer 目标玩家 / target player
	 */
	void invitePlayerToLegion(final Player activePlayer, final Player targetPlayer) {
		if (service.restrictions().canInvitePlayer(activePlayer, targetPlayer)) {
			final Legion legion = activePlayer.getLegion();
			RequestResponseHandler responseHandler = new RequestResponseHandler(activePlayer) {
				@Override
				public void acceptRequest(Creature requester, Player responder) {
					if (!targetPlayer.getCommonData().isOnline()) {
						PacketSendUtility.sendPacket(activePlayer,
							SM_SYSTEM_MESSAGE.STR_NO_SUCH_USER(targetPlayer.getName()));
					} else {
						int playerObjId = targetPlayer.getObjectId();
						if (legion.addLegionMember(playerObjId)) {
							addLegionMember(legion, targetPlayer);
							service.displayLegionMessage(targetPlayer, legion.getCurrentAnnouncement());
							service.addHistory(legion, targetPlayer.getName(), LegionHistoryType.JOIN);
						} else {
							PacketSendUtility.sendPacket(activePlayer,
								SM_SYSTEM_MESSAGE.STR_GUILD_INVITE_CAN_NOT_ADD_MEMBER_ANY_MORE);
							targetPlayer.resetLegionMember();
						}
					}
				}

				@Override
				public void denyRequest(Creature requester, Player responder) {
					PacketSendUtility.sendPacket(activePlayer,
						SM_SYSTEM_MESSAGE.STR_GUILD_INVITE_HE_REJECTED_INVITATION(targetPlayer.getName()));
				}
			};
			boolean requested = targetPlayer.getResponseRequester()
				.putRequest(SM_QUESTION_WINDOW.STR_GUILD_INVITE_I_JOINED_MSGBOX, responseHandler);
			if (!requested) {
				PacketSendUtility.sendPacket(activePlayer, SM_SYSTEM_MESSAGE.STR_GUILD_INVITE_OTHER_IS_BUSY);
			} else {
				PacketSendUtility.sendPacket(activePlayer,
					SM_SYSTEM_MESSAGE.STR_GUILD_INVITE_SENT_INVITE_MSG_TO_HIM(targetPlayer.getName()));
				PacketSendUtility.sendPacket(targetPlayer,
					new SM_QUESTION_WINDOW(SM_QUESTION_WINDOW.STR_GUILD_INVITE_I_JOINED_MSGBOX, 0, 0,
						legion.getLegionName(), legion.getLegionLevel() + "", activePlayer.getName()));
			}
		}
	}

	/**
	 * 玩家登录时同步军团信息：成员列表、公告、解散状态与加成。
	 * On login, syncs legion info: member list, announcement, disband state and bonuses.
	 *
	 * @param activePlayer Logging-in player
	 */
	public void onLogin(Player activePlayer) {
		Legion legion = activePlayer.getLegion();
		PacketSendUtility.broadcastPacketToLegion(legion, new SM_LEGION_UPDATE_MEMBER(activePlayer, 0, ""),
			activePlayer.getObjectId());
		PacketSendUtility.broadcastPacketToLegion(legion,
			SM_SYSTEM_MESSAGE.STR_MSG_NOTIFY_LOGIN_GUILD(activePlayer.getName()), activePlayer.getObjectId());
		PacketSendUtility.broadcastPacketToLegion(legion, new SM_LEGION_ADD_MEMBER(activePlayer, true, 0, ""));
		PacketSendUtility.sendPacket(activePlayer, new SM_LEGION_INFO(legion));
		ArrayList<LegionMemberEx> totalMembers = loadLegionMemberExList(legion, null);
		ListSplitter<LegionMemberEx> splits = new ListSplitter<>(totalMembers, 128);
		boolean isFirst = true;
		while (!splits.isLast()) {
			boolean result = false;
			List<LegionMemberEx> curentMembers = splits.getNext();
			if (isFirst && curentMembers.size() < totalMembers.size()) {
				result = true;
			}
			PacketSendUtility.sendPacket(activePlayer, new SM_LEGION_MEMBERLIST(curentMembers, result, isFirst));
			isFirst = false;
		}
		service.displayLegionMessage(activePlayer, legion.getCurrentAnnouncement());
		if (legion.isDisbanding())
			PacketSendUtility.sendPacket(activePlayer, new SM_LEGION_EDIT(0x06, legion.getDisbandTime()));
		if (legion.hasBonus()) {
			PacketSendUtility.sendPacket(activePlayer, new SM_ICON_INFO(1, true));
		} else {
			legion.addBonus();
		}
	}

	/**
	 * 玩家下线时释放仓库占用、广播离线并持久化军团/成员数据。
	 * On logout, releases warehouse lock, broadcasts offline status and persists legion/member data.
	 *
	 * @param player Logging-out player
	 */
	public void onLogout(Player player) {
		Legion legion = player.getLegion();
		LegionWarehouse lwh = player.getLegion().getLegionWarehouse();
		if (lwh.getWhUser() == player.getObjectId()) {
			lwh.setWhUser(0);
		}
		PacketSendUtility.broadcastPacketToLegion(legion, new SM_LEGION_UPDATE_MEMBER(player));
		service.storeLegion(legion);
		storeLegionMember(player.getLegionMember());
		storeLegionMemberExInCache(player);
		service.storeLegionAnnouncements(legion);
		legion.removeBonus();
	}
}
