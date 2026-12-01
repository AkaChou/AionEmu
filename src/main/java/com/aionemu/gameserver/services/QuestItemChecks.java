package com.aionemu.gameserver.services;

import com.aionemu.gameserver.dataholders.DataManager;
import com.aionemu.gameserver.model.DescriptionId;
import com.aionemu.gameserver.model.gameobjects.Item;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.items.ItemId;
import com.aionemu.gameserver.model.templates.QuestTemplate;
import com.aionemu.gameserver.model.templates.quest.CollectItem;
import com.aionemu.gameserver.model.templates.quest.CollectItems;
import com.aionemu.gameserver.model.templates.quest.InventoryItem;
import com.aionemu.gameserver.model.templates.quest.InventoryItems;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.questEngine.model.QuestEnv;
import com.aionemu.gameserver.questEngine.model.QuestState;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 任务道具检查，负责收集物/背包物品的判定与可选扣除。
 * Quest item checks owning collect-item and inventory-item verdicts plus optional removal.
 */
final class QuestItemChecks {

	private QuestItemChecks() {
	}

	/**
	 * 检查（并可选移除）任务收集道具是否齐全。
	 * Checks (and optionally removes) whether quest collect items are complete.
	 *
	 * @param env        任务环境 / quest environment
	 * @param removeItem 是否扣除道具 / whether to remove items
	 * @return 道具是否齐全 / whether items are sufficient
	 */
	static boolean collectItemCheck(QuestEnv env, boolean removeItem) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(env.getQuestId());
		if (qs == null && removeItem) {
			return false;
		}
		QuestTemplate template = QuestService.questsData.getQuestById(env.getQuestId());
		CollectItems collectItems = template.getCollectItems();
		if (collectItems == null) {
			InventoryItems inventoryItems = template.getInventoryItems();
			if (inventoryItems == null) {
				return true;
			}
			for (InventoryItem inventoryItem : inventoryItems.getInventoryItem()) {
				int itemId = inventoryItem.getItemId();
				if (player.getInventory().getItemCountByItemId(itemId) < 1) {
					return false;
				}
			}
			if (removeItem) {
				for (InventoryItem inventoryItem : inventoryItems.getInventoryItem()) {
					player.getInventory().decreaseByItemId(inventoryItem.getItemId(), 1);
				}
			}
			return true;
		}
		for (CollectItem collectItem : collectItems.getCollectItem()) {
			int itemId = collectItem.getItemId();
			long count = itemId == ItemId.KINAH.value() ? player.getInventory().getKinah() : player.getInventory().getItemCountByItemId(itemId);
			if (collectItem.getCount() > count) {
				return false;
			}
		}
		if (removeItem) {
			for (CollectItem collectItem : collectItems.getCollectItem()) {
				if (collectItem.getItemId() == 182400001) {
					player.getInventory().decreaseKinah(collectItem.getCount());
				} else {
					player.getInventory().decreaseByItemId(collectItem.getItemId(), collectItem.getCount());
				}
			}
		}
		return true;
	}

	/**
	 * 检查背包是否持有任务要求的道具（**提示面**，不是接取资格判定）。
	 * Checks whether the inventory holds the quest's declared items (a hint surface, not an
	 * acquisition-eligibility verdict).
	 * <p>
	 * 2026-10-19 起接取面不再调用本方法：{@code inventory_item_name} 不参与接取资格，与 native 表车道
	 * （{@code NativeQuestStartPort#evaluateNpcAcquire} 从不读该轴）和 typed 资格端口保持同一口径。
	 * 保留该入口仅供中段交付提示与运维诊断使用；任何新增的接取路径都不得把它重新接成硬门。
	 * </p>
	 * <p>
	 * Since 2026-10-19 the accept face no longer calls this: {@code inventory_item_name} is not an
	 * acquisition axis, matching the native table lane and the typed eligibility port. The entry point
	 * remains for mid-quest delivery hints and operator diagnostics only; no accept path may wire it
	 * back in as a hard gate.
	 * </p>
	 *
	 * @param env         任务环境 / quest environment
	 * @param showWarning 是否提示玩家 / whether to show a warning
	 * @return 道具是否齐全 / whether items are present
	 */
	static boolean inventoryItemCheck(QuestEnv env, boolean showWarning) {
		Player player = env.getPlayer();
		QuestTemplate template = QuestService.questsData.getQuestById(env.getQuestId());
		InventoryItems inventoryItems = template.getInventoryItems();
		if (inventoryItems == null) {
			return true;
		}
		int requiredItemNameId = 0;
		for (InventoryItem inventoryItem : inventoryItems.getInventoryItem()) {
			Item item = player.getInventory().getFirstItemByItemId(inventoryItem.getItemId());
			if (item == null) {
				requiredItemNameId = DataManager.ITEM_DATA.getItemTemplate(inventoryItem.getItemId()).getNameId();
				break;
			}
		}
		if (requiredItemNameId != 0 && showWarning) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_QUEST_ACQUIRE_ERROR_INVENTORY_ITEM(new DescriptionId(requiredItemNameId)));
		}
		return requiredItemNameId == 0;
	}
}
