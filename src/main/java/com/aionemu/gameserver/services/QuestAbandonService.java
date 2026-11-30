package com.aionemu.gameserver.services;

import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_ACTION;
import com.aionemu.gameserver.questEngine.QuestEngine;
import com.aionemu.gameserver.questEngine.definition.QuestMetadata;
import com.aionemu.gameserver.questEngine.model.QuestState;
import com.aionemu.gameserver.questEngine.model.QuestStatus;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 任务放弃流程，负责放弃资格判定、原生/生产车道分流与状态清理。
 * Quest abandon flow owning eligibility checks, native/production lane dispatch, and state cleanup.
 */
final class QuestAbandonService {

	private QuestAbandonService() {
	}

	/**
	 * 放弃任务并清理相关状态。
	 * Abandons a quest and cleans related state.
	 *
	 * @param player  玩家 / player
	 * @param questId 任务 ID / quest id
	 * @return 是否成功 / whether successful
	 */
	static boolean abandonQuest(Player player, int questId) {
		QuestEngine questEngine = QuestEngine.getInstance();
		QuestMetadata metadata = questEngine.questCatalog().findMetadata(questId).orElse(null);
		if (metadata == null && questEngine.isNativeOwner(questId)) {
			// 已切原生车道的行不在 typed 目录里：放弃的元数据轴（cannot_giveup / quest_work_item*）
			// 取自原版 quest.xml 行——与 native 完成口同一条装载链，缺行/不干净即 fail-closed。
			// Rows on the native lane are absent from the typed catalog: their abandon metadata
			// (cannot_giveup / quest_work_item*) comes from the same retail quest.xml chain the native
			// completion port uses; missing or unclean rows fail closed.
			metadata = questEngine.nativeMetadata(questId).orElse(null);
		}
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (!canAbandon(metadata, qs)) {
			return false;
		}
		if (questEngine.hasNativeAbandonRoute(questId)) {
			// 原生车道：族级动作（CombineTask 忘配方）+ 共用清理段（状态复位 + 工作物品回收）。
			// Native lane: family-level actions (CombineTask forgets its recipe) followed by the shared
			// cleanup (state reset plus work-item recycling).
			if (!questEngine.onNativeAbandon(player, questId)) {
				return false;
			}
		} else if (questEngine.isProductionOwner(questId) && questEngine.hasProductionAbandonRoute(questId)) {
			if (!questEngine.onAbandon(player, questId)) {
				return false;
			}
			finishAbandon(player, questId, metadata);
			return true;
		}

		qs.setStatus(QuestStatus.NONE);
		qs.setQuestVar(0);
		for (var workItem : metadata.questWorkItems()) {
			long count = player.getInventory().getItemCountByItemId(workItem.itemId());
			if (count > 0) {
				player.getInventory().decreaseByItemId(workItem.itemId(), count);
			}
		}
		finishAbandon(player, questId, metadata);
		return true;
	}

	/**
	 * 判断任务元数据与状态是否允许放弃。
	 * Checks whether the quest metadata and state permit abandonment.
	 *
	 * @param metadata 任务元数据 / quest metadata
	 * @param state    任务状态 / quest state
	 * @return 可否放弃 / whether abandonment is allowed
	 */
	static boolean canAbandon(QuestMetadata metadata, QuestState state) {
		return metadata != null && !metadata.cannotGiveup() && state != null;
	}

	/**
	 * 单任务可否放弃（原版 {@code User_CanGiveupQuest} 语义面）。
	 * Whether the quest may be abandoned (the retail User_CanGiveupQuest face).
	 *
	 * @param player  玩家 / the player
	 * @param questId 任务 ID / the quest id
	 * @return 可否放弃 / whether abandonment is allowed
	 */
	static boolean canAbandon(Player player, int questId) {
		if (player == null || player.getQuestStateList() == null || questId <= 0) {
			return false;
		}
		QuestEngine questEngine = QuestEngine.getInstance();
		QuestMetadata metadata = questEngine.questCatalog().findMetadata(questId).orElse(null);
		if (metadata == null && questEngine.isNativeOwner(questId)) {
			// 与 abandonQuest 同一条原生元数据回退链（cannot_giveup 轴）。
			// The same native metadata fallback chain abandonQuest uses.
			metadata = questEngine.nativeMetadata(questId).orElse(null);
		}
		return canAbandon(metadata, player.getQuestStateList().getQuestState(questId));
	}

	private static void finishAbandon(Player player, int questId, QuestMetadata metadata) {
		if (metadata != null && metadata.npcFactionId() != 0 && player.getNpcFactions() != null) {
			player.getNpcFactions().abortQuest(metadata.npcFactionId());
		}
		if (QuestService.hasQuestTimers(player.getObjectId(), questId)) {
			QuestService.cleanupQuestTimers(player.getObjectId(), questId);
			PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(questId, 0));
		}
		PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(questId));
		player.getController().updateZone();
		player.getController().updateNearbyQuests();
	}
}
