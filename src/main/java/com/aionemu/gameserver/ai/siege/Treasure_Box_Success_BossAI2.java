package com.aionemu.gameserver.ai.siege;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.aionemu.boot.i18n.I18n;
import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.worlds.AbstractTreasureChestBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.services.drop.DropRegistrationService;

import lombok.extern.slf4j.Slf4j;

/**
 * 攻城战相关 NPC AI：Treasure Box Success Boss（@AIName "treasure_box_success_boss"），
 * 继承 AbstractTreasureChestBossAI2。
 * Siege-related NPC AI: Treasure Box Success Boss (@AIName "treasure_box_success_boss"),
 * extends AbstractTreasureChestBossAI2.
 */
@AIName("treasure_box_success_boss")
@Slf4j
public class Treasure_Box_Success_BossAI2 extends AbstractTreasureChestBossAI2 {

	private static final Set<Integer> TREASURE_CHEST_DROP_NPC_IDS = Set.of(
		263001, 263006, 263011, 263301, 263306, 263311, 264501, 264506, 264511);
	private static final int SINGLE_ITEM_COUNT = 1;
	private static final int STANDARD_DROP_CHANCE = 15;
	private static final int GOBLET_DROP_CHANCE = 25;
	private static final int DEFAULT_DROP_INDEX = 1;
	private static final int UNOWNED_OWNER_ID = 0;

	@Override
	protected void handleDied() {
		if (TREASURE_CHEST_DROP_NPC_IDS.contains(getNpcId())) {
			announceTreasureChestAppearance();
			scheduleTreasureChestSpawns();
		}
		super.handleDied();
	}

	@Override
	protected void spawnTreasureChest() {
		float distance = Rnd.get(MIN_SPAWN_DISTANCE, MAX_SPAWN_DISTANCE);
		try {
			Npc chest = spawnAtRandomDirection(TREASURE_CHEST_NPC_ID, distance);
			onDropRegistered(chest);
		} catch (Exception exception) {
			log.error(I18n.get("log.a2aee0eb2e44"), exception);
		}
	}

	public void onDropRegistered(Npc npc) {
		DropRegistrationService dropService = DropRegistrationService.getInstance();
		dropService.getCurrentDropMap().remove(npc.getObjectId());
		Set<DropItem> dropItems = new HashSet<>();
		dropService.getCurrentDropMap().put(npc.getObjectId(), dropItems);

		List<DropChance> dropChances = List.of(
			new DropChance(186000053, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Ancient Crown
			new DropChance(186000057, SINGLE_ITEM_COUNT, GOBLET_DROP_CHANCE), // Ancient Goblet
			new DropChance(186000065, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Ancient Icon
			new DropChance(186000061, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Ancient Seal
			new DropChance(152014016, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Firm Balaur Horn
			new DropChance(152014017, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Firm Balaur Scale
			new DropChance(152014018, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Firm Balaur Skin
			new DropChance(186000052, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Greater Ancient Crown
			new DropChance(186000056, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Greater Ancient Goblet
			new DropChance(186000064, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Greater Ancient Icon
			new DropChance(186000060, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Greater Ancient Seal
			new DropChance(186000199, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Legion Coin
			new DropChance(186000054, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Lesser Ancient Crown
			new DropChance(186000058, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Lesser Ancient Goblet
			new DropChance(186000066, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Lesser Ancient Icon
			new DropChance(186000062, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Lesser Ancient Seal
			new DropChance(186000051, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Major Ancient Crown
			new DropChance(186000055, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Major Ancient Goblet
			new DropChance(186000063, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Major Ancient Icon
			new DropChance(186000059, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Major Ancient Seal
			new DropChance(186000469, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Petra Medal
			new DropChance(152013034, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Urge of Pleasure
			new DropChance(152013031, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE), // Urge of Terror
			new DropChance(152013028, SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE)); // Urge of Wrath

		for (DropChance drop : dropChances) {
			if (Rnd.chance(drop.chance())) {
				dropItems.add(dropService.regDropItem(
					DEFAULT_DROP_INDEX, UNOWNED_OWNER_ID, npc.getObjectId(), drop.itemId(), drop.count()));
			}
		}
		dropService.normalizeDropIndices(dropItems);
	}

	/**
	 * 宝箱的一件候选掉落物及概率。
	 * One candidate treasure chest drop and its probability.
	 */
	private record DropChance(int itemId, int count, int chance) {
	}
}
