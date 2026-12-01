package com.aionemu.gameserver.services;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.configs.main.GroupConfig;
import com.aionemu.gameserver.model.drop.Drop;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.DropNpc;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.team2.alliance.PlayerAlliance;
import com.aionemu.gameserver.model.team2.common.legacy.LootRuleType;
import com.aionemu.gameserver.model.team2.group.PlayerGroup;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LOOT_STATUS;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LOOT_STATUS.Status;
import com.aionemu.gameserver.questEngine.QuestEngine;
import com.aionemu.gameserver.questEngine.definition.QuestCatalogDrop;
import com.aionemu.gameserver.questEngine.definition.QuestItemRequirement;
import com.aionemu.gameserver.questEngine.definition.QuestMetadata;
import com.aionemu.gameserver.questEngine.model.QuestState;
import com.aionemu.gameserver.questEngine.model.QuestStatus;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 任务掉落装配，负责掉落资格、队伍/联盟分配与拾取人登记。
 * Quest drop assembly owning drop eligibility, group/alliance distribution, and looter registration.
 */
final class QuestDrops {

	private QuestDrops() {
	}

	/**
	 * 计算 NPC 对玩家/队伍的任务掉落并写入 dropItems。
	 * Computes quest drops from an NPC for player/group and appends them to dropItems.
	 *
	 * @param dropItems 掉落集合 / drop item set
	 * @param index     起始索引 / start index
	 * @param npc       被击杀 NPC / killed NPC
	 * @param players   参与玩家集合 / participating players
	 * @param player    主要拾取者 / primary looter
	 * @return 下一个索引 / next index
	 */
	static int getQuestDrop(Set<DropItem> dropItems, int index, Npc npc, Collection<Player> players, Player player) {
		Collection<QuestCatalogDrop> drops = getQuestDrop(npc.getNpcId());
		if (drops.isEmpty()) {
			return index;
		}
		DropNpc dropNpc = DropRegistrationService.getInstance().getDropRegistrationMap().get(npc.getObjectId());
		for (QuestCatalogDrop drop : drops) {
			if (Rnd.get() * 100 > drop.chance()) {
				continue;
			}
			if (players != null && player.isInGroup2()) {
				index = processTeamQuestDrop(dropItems, index, npc, dropNpc, drop, players,
					drop.dropEachGroupMember(),
					player.getPlayerGroup2().getLootGroupRules().getLootRule());
			} else if (players != null && player.isInAlliance2()) {
				index = processTeamQuestDrop(dropItems, index, npc, dropNpc, drop, players,
					drop.dropEachAllianceMember(),
					player.getPlayerAlliance2().getLootGroupRules().getLootRule());
			} else {
				if (isQuestDrop(player, drop)) {
					dropItems.add(regQuestDropItem(drop, index++, player.getObjectId()));
				}
			}
		}
		return index;
	}

	private static int processTeamQuestDrop(Set<DropItem> dropItems, int index, Npc npc, DropNpc dropNpc,
											QuestCatalogDrop drop, Collection<Player> players, boolean dropEachMember, LootRuleType lootRule) {
		List<Player> eligibleMembers = new ArrayList<>();
		if (dropEachMember) {
			for (Player member : players) {
				if (isQuestDrop(member, drop)) {
					eligibleMembers.add(member);
					dropItems.add(regQuestDropItem(drop, index++, member.getObjectId()));
				}
			}
		} else {
			for (Player member : players) {
				if (isQuestDrop(member, drop)) {
					eligibleMembers.add(member);
					break;
				}
			}
		}
		if (!eligibleMembers.isEmpty()) {
			if (!dropEachMember) {
				dropItems.add(regQuestDropItem(drop, index++, 0));
			}
			for (Player p : eligibleMembers) {
				dropNpc.setAllowedLooter(p);
				if (lootRule != LootRuleType.FREEFORALL) {
					PacketSendUtility.sendPacket(p, new SM_LOOT_STATUS(npc.getObjectId(), Status.LOOT_ENABLE));
				}
			}
		}
		return index;
	}

	private static DropItem regQuestDropItem(QuestCatalogDrop drop, int index, Integer winner) {
		DropItem item = new DropItem(new Drop(drop.itemId(), 1, 1, drop.chance(), false, false));
		item.setPlayerObjId(winner);
		item.setIndex(index);
		item.setCount(1);
		return item;
	}

	/**
	 * 检查任务物品是否应该掉落。
	 * Checks whether a quest item should drop.
	 *
	 * @param player 玩家 / player
	 * @param drop   掉落物品信息 / drop item information
	 * @return 是否允许掉落 / whether dropping is allowed
	 */
	static boolean isQuestDrop(Player player, QuestCatalogDrop drop) {
		int questId = drop.questId();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() != QuestStatus.START) {
			return false;
		}

		if (drop.collectingStep() != 0) {
			if (drop.collectingStep() != qs.getQuestVarById(0)) {
				return false;
			}
		}

		QuestMetadata metadata = drop.metadata().orElse(null);
		if (metadata == null) {
			return false;
		}

		if (player.isInAlliance2() && !"UNION".equals(metadata.targetType())) {
			return false;
		}

		if ("MENTE".equals(metadata.mentorType())) {
			if (!player.isInGroup2()) {
				return false;
			}
			PlayerGroup group = player.getPlayerGroup2();
			boolean found = false;
			for (Player member : group.getMembers()) {
				if (member.isMentor() && MathUtil.getDistance(player, member) < GroupConfig.GROUP_MAX_DISTANCE) {
					found = true;
					break;
				}
			}
			if (!found) {
				return false;
			}
		}

		if (drop.neededAmount() > 0) {
			return drop.neededAmount() > player.getInventory().getItemCountByItemId(drop.itemId());
		}

		int dropItemId = drop.itemId();

		if (metadata.questWorkItems().stream().anyMatch(workItem -> workItem.itemId() == dropItemId)) {
			long count = player.getInventory().getItemCountByItemId(dropItemId);
			if (count > 0) {
				return false;
			}
		}

		if (metadata.itemRequirements().isEmpty()) {
			return true;
		}

		for (QuestItemRequirement collectItem : metadata.itemRequirements()) {
			if (collectItem.itemId() == dropItemId) {
				long count = player.getInventory().getItemCountByItemId(dropItemId);
				return collectItem.count() > count;
			}
		}

		return true;
	}

	/**
	 * 获取 NPC 关联的任务掉落配置。
	 * Returns quest drop entries associated with an NPC.
	 *
	 * @param npcId NPC 模板 ID / NPC template id
	 * @return 掉落集合 / drop collection
	 */
	static Collection<QuestCatalogDrop> getQuestDrop(int npcId) {
		return QuestEngine.getInstance().questDrops(npcId);
	}

	/**
	 * 返回小队中各自需要该任务掉落的成员列表。
	 * Returns group members who each need the quest drop.
	 *
	 * @param group   小队 / player group
	 * @param npcId   NPC 模板 ID / NPC template id
	 * @param questId 任务 ID / quest id
	 * @return 成员列表 / member list
	 */
	static List<Player> getEachDropMembersGroup(PlayerGroup group, int npcId, int questId) {
		List<Player> players = new ArrayList<>();
		for (QuestCatalogDrop qd : getQuestDrop(npcId)) {
			if (qd.questId() == questId && qd.dropEachGroupMember()) {
				for (Player player : group.getMembers()) {
					QuestState qstel = player.getQuestStateList().getQuestState(questId);
					if (qstel != null && qstel.getStatus() == QuestStatus.START) {
						players.add(player);
					}
				}
				break;
			}
		}
		return players;
	}

	/**
	 * 返回联盟中各自需要该任务掉落的成员列表。
	 * Returns alliance members who each need the quest drop.
	 *
	 * @param alliance 联盟 / player alliance
	 * @param npcId    NPC 模板 ID / NPC template id
	 * @param questId  任务 ID / quest id
	 * @return 成员列表 / member list
	 */
	static List<Player> getEachDropMembersAlliance(PlayerAlliance alliance, int npcId, int questId) {
		List<Player> players = new ArrayList<>();
		for (QuestCatalogDrop qd : getQuestDrop(npcId)) {
			if (qd.questId() == questId && qd.dropEachAllianceMember()) {
				for (Player player : alliance.getMembers()) {
					QuestState qstel = player.getQuestStateList().getQuestState(questId);
					if (qstel != null && qstel.getStatus() == QuestStatus.START) {
						players.add(player);
					}
				}
				break;
			}
		}
		return players;
	}
}
