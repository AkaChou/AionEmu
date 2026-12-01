package com.aionemu.gameserver.services;

import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.team.legion.Legion;
import com.aionemu.gameserver.model.team.legion.LegionMemberEx;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_EDIT;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_INFO;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_UPDATE_MEMBER;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_UPDATE_TITLE;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 军团资料域：旅长查询、名称/贡献点变更与成员信息广播。
 * Legion profile domain: brigade-general lookup, name/contribution changes and member-info broadcasts.
 * <p>本类从 {@link LegionService} 拆出，只承载资料级写入与广播，成员/权限规则仍由宿主伴生域决定。</p>
 * <p>Split out of {@link LegionService}; this class only owns profile-level writes and broadcasts,
 * while member and permission rules remain with the host companion domains.</p>
 */
final class LegionProfile {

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
	LegionProfile(LegionService service) {
		this.service = service;
	}

	/**
	 * 返回军团旅长名称；找不到时返回错误占位串。
	 * Returns the brigade general name, or an error placeholder if missing.
	 *
	 * @param legion 军团 / legion
	 * @return 旅长名称 / brigade general name
	 */
	String brigadeGeneralName(Legion legion) {
		for (LegionMemberEx member : service.legionMembers().loadLegionMemberExList(legion, null)) {
			if (member.isBrigadeGeneral()) {
				return member.getName();
			}
		}
		return "ERROR Name !!!";
	}

	/**
	 * 返回在线的军团旅长玩家对象；离线则为 null。
	 * Returns the online brigade general player, or null if offline/missing.
	 *
	 * @param legion 军团 / legion
	 * @return 在线旅长，或 null / online brigade general, or null
	 */
	Player brigadeGeneral(Legion legion) {
		for (LegionMemberEx member : service.legionMembers().loadLegionMemberExList(legion, null)) {
			if (member.isBrigadeGeneral()) {
				return service.getWorld().findPlayer(member.getObjectId());
			}
		}
		return null;
	}

	/**
	 * 向军团广播成员信息更新（等级/职业等变化）。
	 * Broadcasts a member info update (level/class changes, etc.) to the legion.
	 *
	 * @param player 发生变化的成员 / changed member
	 */
	void updateMemberInfo(Player player) {
		PacketSendUtility.broadcastPacketToLegion(player.getLegion(), new SM_LEGION_UPDATE_MEMBER(player, 0, ""));
	}

	/**
	 * 设置军团贡献点（常用于管理指令），并可选落库。
	 * Sets legion contribution points (often via admin command) and optionally persists.
	 *
	 * @param legion   军团 / legion
	 * @param newPoints 新贡献点 / new contribution points
	 * @param save     是否立即保存 / whether to store immediately
	 */
	void setContributionPoints(Legion legion, long newPoints, boolean save) {
		legion.setContributionPoints(newPoints);
		PacketSendUtility.broadcastPacketToLegion(legion, new SM_LEGION_EDIT(0x03, legion));
		if (save) {
			service.storeLegion(legion);
		}
	}

	/**
	 * 重命名军团并刷新在线成员称号显示；可选落库。
	 * Renames the legion and refreshes online member titles; optionally persists.
	 *
	 * @param legion      军团 / legion
	 * @param newLegionName 新名称 / new name
	 * @param save        是否立即保存 / whether to store immediately
	 */
	void rename(Legion legion, String newLegionName, boolean save) {
		legion.setLegionName(newLegionName);
		PacketSendUtility.broadcastPacketToLegion(legion, new SM_LEGION_INFO(legion));

		for (Player legionMember : legion.getOnlineLegionMembers()) {
			PacketSendUtility.broadcastPacket(legionMember,
				new SM_LEGION_UPDATE_TITLE(legionMember.getObjectId(), legion.getLegionId(), legion.getLegionName(),
					legionMember.getLegionMember().getRank().getRankId()), true);
		}
		if (save) {
			service.storeLegion(legion);
		}
	}
}
