package com.aionemu.gameserver.services.events.bg;

import java.util.List;

import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.abyss.AbyssPointsService;
import com.aionemu.gameserver.services.item.ItemService;

/**
 * 背景战场各等级段胜负奖励的统一物品与点数发放表。
 * Shared item and point grant table for background battleground win, draw and loss rewards by level band.
 */
final class BattlegroundReward {

	private static final int GOLD_MEDAL = 186000030;
	private static final int SILVER_MEDAL = 186000031;
	private static final int PLATINUM_MEDAL = 186000096;
	private static final int MITHRIL_MEDAL = 186000147;
	private static final int HONORABLE_MITHRIL_MEDAL = 186000223;
	private static final int TEMPERING_SOLUTION = 166030005;
	private static final int OMEGA_ENCHANTMENT_STONE = 166020000;
	private static final int ENCHANTMENT_STONE_DUST = 188100335;
	private static final int NO_LIMITS_PACK = 188710113;
	private static final int BLOOD_MARK = 186000236;
	private static final int BLOOD_MEDAL = 186000414;
	private static final int MAX_ITEM_LEVEL = 50;
	private static final int MAX_MID_LEVEL = 65;

	private static final Band LOW_DRAW = new Band(10, MAX_ITEM_LEVEL, List.of(
		new Item(GOLD_MEDAL, 2), new Item(SILVER_MEDAL, 2), new Item(TEMPERING_SOLUTION, 1),
		new Item(OMEGA_ENCHANTMENT_STONE, 1), new Item(ENCHANTMENT_STONE_DUST, 50)), 500, 3);
	private static final Band MID_DRAW = new Band(51, MAX_MID_LEVEL, List.of(
		new Item(PLATINUM_MEDAL, 2), new Item(MITHRIL_MEDAL, 2), new Item(HONORABLE_MITHRIL_MEDAL, 2),
		new Item(TEMPERING_SOLUTION, 1), new Item(OMEGA_ENCHANTMENT_STONE, 1),
		new Item(ENCHANTMENT_STONE_DUST, 100)), 1500, 5);
	private static final Band HIGH_DRAW = new Band(MAX_MID_LEVEL + 1, 83, List.of(
		new Item(TEMPERING_SOLUTION, 1), new Item(OMEGA_ENCHANTMENT_STONE, 1)), 2500, 15);
	private static final Band LOW_LOSER = new Band(10, MAX_ITEM_LEVEL, List.of(
		new Item(GOLD_MEDAL, 2), new Item(SILVER_MEDAL, 2), new Item(TEMPERING_SOLUTION, 1),
		new Item(OMEGA_ENCHANTMENT_STONE, 1), new Item(ENCHANTMENT_STONE_DUST, 50)), 500, 3);
	private static final List<Band> WINNER_BANDS = List.of(
		new Band(10, MAX_ITEM_LEVEL, List.of(
			new Item(GOLD_MEDAL, 5), new Item(SILVER_MEDAL, 5), new Item(TEMPERING_SOLUTION, 2),
			new Item(OMEGA_ENCHANTMENT_STONE, 2), new Item(ENCHANTMENT_STONE_DUST, 100),
			new Item(NO_LIMITS_PACK, 1)), 1000, 5),
		new Band(51, MAX_MID_LEVEL, List.of(
			new Item(PLATINUM_MEDAL, 5), new Item(MITHRIL_MEDAL, 5), new Item(HONORABLE_MITHRIL_MEDAL, 5),
			new Item(TEMPERING_SOLUTION, 2), new Item(OMEGA_ENCHANTMENT_STONE, 2),
			new Item(ENCHANTMENT_STONE_DUST, 200), new Item(NO_LIMITS_PACK, 1)), 3000, 10),
		new Band(MAX_MID_LEVEL + 1, 83, List.of(
			new Item(TEMPERING_SOLUTION, 1), new Item(OMEGA_ENCHANTMENT_STONE, 1)), 5000, 25));
	private static final List<Band> DRAW_BANDS = List.of(LOW_DRAW, MID_DRAW, HIGH_DRAW);
	private static final List<Band> SMALL_DRAW_BANDS = List.of(
		new Band(10, MAX_ITEM_LEVEL, List.of(
			new Item(GOLD_MEDAL, 2), new Item(SILVER_MEDAL, 2), new Item(TEMPERING_SOLUTION, 1),
			new Item(OMEGA_ENCHANTMENT_STONE, 1), new Item(ENCHANTMENT_STONE_DUST, 50)), 500, 2),
		MID_DRAW,
		HIGH_DRAW);
	private static final List<Band> SOLO_LOSER_BANDS = List.of(
		LOW_LOSER,
		new Band(51, MAX_MID_LEVEL, List.of(
			new Item(PLATINUM_MEDAL, 2), new Item(MITHRIL_MEDAL, 2), new Item(HONORABLE_MITHRIL_MEDAL, 2),
			new Item(TEMPERING_SOLUTION, 1), new Item(OMEGA_ENCHANTMENT_STONE, 1),
			new Item(ENCHANTMENT_STONE_DUST, 50)), 1500, 5),
		new Band(MAX_MID_LEVEL + 1, 83, List.of(
			new Item(TEMPERING_SOLUTION, 1), new Item(OMEGA_ENCHANTMENT_STONE, 1)), 2500, 15));
	private static final List<Band> TEAM_LOSER_BANDS = List.of(
		LOW_LOSER,
		new Band(51, MAX_MID_LEVEL, List.of(
			new Item(PLATINUM_MEDAL, 2), new Item(MITHRIL_MEDAL, 2), new Item(HONORABLE_MITHRIL_MEDAL, 2),
			new Item(TEMPERING_SOLUTION, 1), new Item(OMEGA_ENCHANTMENT_STONE, 1),
			new Item(ENCHANTMENT_STONE_DUST, 50)), 1500, 7),
		new Band(MAX_MID_LEVEL + 1, 83, List.of(
			new Item(BLOOD_MARK, 2), new Item(BLOOD_MEDAL, 2), new Item(TEMPERING_SOLUTION, 1),
			new Item(OMEGA_ENCHANTMENT_STONE, 1), new Item(ENCHANTMENT_STONE_DUST, 50)), 2500, 15));

	private BattlegroundReward() {
	}

	/**
	 * 向玩家发放胜利档奖励。
	 * Grants winner rewards to the player.
	 */
	static void grantWinner(Player player) {
		grant(player, WINNER_BANDS);
	}

	/**
	 * 向玩家发放平局档奖励。
	 * Grants draw rewards to the player.
	 */
	static void grantDraw(Player player, boolean smallMatch) {
		grant(player, smallMatch ? SMALL_DRAW_BANDS : DRAW_BANDS);
	}

	/**
	 * 向玩家发放失败档奖励。
	 * Grants loser rewards to the player.
	 */
	static void grantLoser(Player player, boolean teamMatch) {
		grant(player, teamMatch ? TEAM_LOSER_BANDS : SOLO_LOSER_BANDS);
	}

	private static void grant(Player player, List<Band> bands) {
		int level = player.getLevel();
		for (Band band : bands) {
			if (level >= band.minLevel() && level <= band.maxLevel()) {
				for (Item item : band.items()) {
					ItemService.addItem(player, item.itemId(), item.count());
				}
				AbyssPointsService.addAp(player, band.abyssPoints());
				AbyssPointsService.addGp(player, band.gp());
				return;
			}
		}
	}

	private record Band(int minLevel, int maxLevel, List<Item> items, int abyssPoints, int gp) {
	}

	private record Item(int itemId, long count) {
	}
}
