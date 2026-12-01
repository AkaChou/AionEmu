package com.aionemu.gameserver.services;

import java.util.List;

import com.aionemu.boot.i18n.I18n;
import com.aionemu.gameserver.model.gameobjects.Item;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.items.storage.StorageType;
import com.aionemu.gameserver.model.team.legion.Legion;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_LEGION_EDIT;
import com.aionemu.gameserver.network.aion.serverpackets.SM_WAREHOUSE_INFO;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.collections.ListSplitter;
import lombok.extern.slf4j.Slf4j;

/**
 * 军团仓库域：打开仓库的信封序列与物品/魔石持久化。
 * Legion warehouse domain: the open-warehouse packet sequence and item/item-stone persistence.
 * <p>本类从 {@link LegionService} 拆出，只服务宿主服务；权限、军团缓存与 DAO 仍经宿主访问，
 * 对外调用保持原方法签名。</p>
 * <p>Split out of {@link LegionService} and used only by the hosting service; permissions, legion
 * caches and DAOs are still reached through the host, so external call signatures stay unchanged.</p>
 */
@Slf4j
final class LegionWarehouseOperations {

	/**
	 * 宿主军团服务，用于权限与 DAO。 / hosting service for permissions and DAOs.
	 */
	private final LegionService service;

	/**
	 * 绑定宿主军团服务。
	 * Binds the hosting legion service.
	 *
	 * @param service 军团服务 / legion service
	 */
	LegionWarehouseOperations(LegionService service) {
		this.service = service;
	}

	/**
	 * 打开军团仓库：校验权限、同步仓库数据并发送物品/对话框包。
	 * Opens the legion warehouse: validates access, syncs data, and sends item/dialog packets.
	 *
	 * @param player 操作玩家 / acting player
	 * @param npc    仓库 NPC / warehouse NPC
	 */
	void open(Player player, Npc npc) {
		if (service.restrictions().canOpenWarehouse(player)) {
			update(player);
			Legion legion = player.getLegion();
			PacketSendUtility.sendPacket(player, new SM_LEGION_EDIT(0x04, legion)); // 基纳 / kinah
			int whLvl = legion.getWarehouseLevel();
			List<Item> items = legion.getLegionWarehouse().getItems();
			int storageId = StorageType.LEGION_WAREHOUSE.getId();
			boolean isEmpty = items.isEmpty();
			if (!isEmpty) {
				ListSplitter<Item> splitter = new ListSplitter<>(items, 10);
				while (!splitter.isLast()) {
					PacketSendUtility.sendPacket(player,
						new SM_WAREHOUSE_INFO(splitter.getNext(), storageId, whLvl, splitter.isFirst(), player));
				}
			}
			PacketSendUtility.sendPacket(player, new SM_WAREHOUSE_INFO(null, storageId, whLvl, isEmpty, player));
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(npc.getObjectId(), 25));
		}
	}

	/**
	 * 将玩家所属军团仓库的物品与魔石持久化到数据库。
	 * Persists the player legion warehouse items and item stones to the database.
	 *
	 * @param player 触发同步的玩家 / Player triggering the warehouse sync
	 */
	void update(Player player) {
		Legion legion = player.getLegion();

		if (legion == null) {
			return;
		}
		List<Item> allItems = legion.getLegionWarehouse().getItemsWithKinah();
		allItems.addAll(legion.getLegionWarehouse().getDeletedItems());
		try {
			service.inventoryDAO().store(allItems, player.getObjectId(),
				player.getPlayerAccount().getId(), legion.getLegionId());

			service.itemStoneListDAO().save(allItems);
		} catch (Exception ex) {
			log.error(I18n.get("log.ea0f9e89569d"), ex);
		}
	}
}
