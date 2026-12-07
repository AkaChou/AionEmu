package com.aionemu.gameserver.instance.handlers.scripts.dredgionDefense;

import java.util.List;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.item.ItemService;

/**
 * 伏魔殿与圣所防御战的共享战利品结算。
 * Shared loot settlement for the Pandaemonium and Sanctum defenses.
 */
final class DredgionDefenseRewards {
	static final int DREDGION_MAIN_MODULE_NPC_ID = 220866;

	private static final List<RewardTier> REWARD_TIERS = List.of(
		new RewardTier(188055689, List.of(new BonusItem(188055699, 3), new BonusItem(188055700, 2))),
		new RewardTier(188055690, List.of(new BonusItem(188055701, 1))),
		new RewardTier(188055691, List.of(new BonusItem(188055702, 1))),
		new RewardTier(188055692, List.of(new BonusItem(188055703, 1))),
		new RewardTier(188055693, List.of(new BonusItem(188055703, 1)))
	);

	private DredgionDefenseRewards() {
	}

	/**
	 * 发放一档补给箱，并在主模块被摧毁时追加对应战利品。
	 * Grants one supply-box tier and its extra loot when the main module was destroyed.
	 *
	 * @param player 获得奖励的玩家 / player receiving rewards
	 * @param mainModule 战舰主模块 / dredgion main module
	 */
	static void grant(Player player, Npc mainModule) {
		RewardTier tier = REWARD_TIERS.get(Rnd.get(1, REWARD_TIERS.size()) - 1);
		ItemService.addItem(player, tier.supplyBoxItemId(), 1);
		if (isDead(mainModule)) {
			for (BonusItem bonus : tier.moduleBonuses()) {
				ItemService.addItem(player, bonus.itemId(), bonus.count());
			}
		}
	}

	private static boolean isDead(Npc npc) {
		return npc == null || npc.getLifeStats().isAlreadyDead();
	}

	private record RewardTier(int supplyBoxItemId, List<BonusItem> moduleBonuses) {
	}

	private record BonusItem(int itemId, int count) {
	}
}
