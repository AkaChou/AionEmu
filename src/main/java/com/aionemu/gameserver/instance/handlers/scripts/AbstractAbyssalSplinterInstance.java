package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.controllers.effect.PlayerEffectController;
import com.aionemu.gameserver.dataholders.DataManager;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.items.storage.Storage;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.skillengine.model.Effect;
import com.aionemu.gameserver.skillengine.model.SkillTemplate;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.Map;
import java.util.Set;

/**
 * 欧比斯碎片与不稳定欧比斯碎片共用的入场、怪物死亡和清理流程。
 * Shared entry, monster-death and cleanup flow for Abyssal Splinter and Unstable Abyssal Splinter.
 * <p>两版副本仅在 NPC、宝箱 ID 和帕祖祖奖励箱规则上不同，由子类通过 {@link #profile()} 提供。</p>
 * <p>The two maps differ only in NPC ids, treasure-box ids and Pazuzu chest order, supplied by subclasses
 * through {@link #profile()}.</p>
 */
public abstract class AbstractAbyssalSplinterInstance extends GeneralInstanceHandler {
	private static final int ABYSSAL_BLESSING_SKILL_ID = 19283;
	private static final int ABYSSAL_BLESSING_RANK = 1;
	private static final int ABYSSAL_BLESSING_DURATION_INDEX = 9;
	private static final int ABYSSAL_FRAGMENT_ITEM_ID = 185000104;
	private static final int REPLENISHMENT_EFFECT_ID = 19291;
	private static final int HUGE_AETHER_FRAGMENT_NPC_ID = 700955;
	private static final int SPLINTER_EXIT_NPC_ID = 730317;
	private static final int SPLINTER_EXIT_ENTITY_ID = 123;
	private static final int TREASURE_APPEARED_MESSAGE_ID = 1400636;
	private static final int TREASURE_APPEARED_MESSAGE_DELAY_MS = 3_000;
	private static final int HUGE_FRAGMENT_SPAWN_DELAY_MS = 3_000;
	private static final int BONUS_PAZUZU_CHEST_NPC_ID = 700861;
	private static final int BONUS_PAZUZU_CHEST_ENTITY_ID = 67;
	private static final int BONUS_PAZUZU_CHEST_PERCENT = 12;
	private static final int WATERWORMS_TO_REMOVE_REPLENISHMENT = 5;
	private static final int[] WATCHER_DOOR_IDS = {15, 16, 18, 69};
	private static final int[] HUGE_FRAGMENT_DESTRUCTION_MESSAGE_IDS = {1400689, 1400690, 1400691};

	private static final TreasureBoxPoint[] RUKRIL_TREASURE_BOXES = {
		new TreasureBoxPoint(408.10938f, 650.9015f, 439.28332f, (byte) 66),
		new TreasureBoxPoint(402.40375f, 655.55237f, 439.26288f, (byte) 33),
		new TreasureBoxPoint(406.74445f, 655.5914f, 439.2548f, (byte) 100)
	};
	private static final TreasureBoxPoint RUKRIL_ABYSS_TREASURE_BOX =
		new TreasureBoxPoint(404.891f, 650.2943f, 439.2548f, (byte) 130);
	private static final TreasureBoxPoint[] KALUVA_TREASURE_BOXES = {
		new TreasureBoxPoint(601.2931f, 584.66705f, 422.9955f, (byte) 6),
		new TreasureBoxPoint(597.2156f, 583.95416f, 423.3474f, (byte) 66),
		new TreasureBoxPoint(602.9586f, 589.2678f, 422.8296f, (byte) 100)
	};
	private static final TreasureBoxPoint KALUVA_ABYSS_TREASURE_BOX =
		new TreasureBoxPoint(598.82776f, 588.25946f, 422.7739f, (byte) 113);
	private static final TreasureBoxPoint[] PAZUZU_TREASURE_BOXES = {
		new TreasureBoxPoint(651.53204f, 357.085f, 466.1315f, (byte) 66),
		new TreasureBoxPoint(647.00446f, 357.2484f, 465.8960f, (byte) 0),
		new TreasureBoxPoint(653.8384f, 360.39508f, 466.4391f, (byte) 100)
	};
	private static final TreasureBoxPoint PAZUZU_ABYSS_TREASURE_BOX =
		new TreasureBoxPoint(649.24286f, 361.33755f, 466.0427f, (byte) 33);
	private static final TreasureBoxPoint PAZUZU_BONUS_TREASURE_BOX =
		new TreasureBoxPoint(661.061f, 357.587f, 465.991f, (byte) 100);
	private static final TreasureBoxPoint[] FINAL_TREASURE_BOXES = {
		new TreasureBoxPoint(326.978f, 729.8414f, 197.7078f, (byte) 16),
		new TreasureBoxPoint(326.5296f, 735.13324f, 197.6681f, (byte) 66),
		new TreasureBoxPoint(329.8462f, 738.41095f, 197.7329f, (byte) 3)
	};
	private static final TreasureBoxPoint FINAL_ABYSS_TREASURE_BOX =
		new TreasureBoxPoint(330.891f, 733.2943f, 197.6404f, (byte) 113);
	private static final TreasureBoxPoint SPLINTER_EXIT_POINT =
		new TreasureBoxPoint(308.19241f, 756.48370f, 196.75534f, (byte) 0);

	private int hugeAetherFragmentsDestroyed;
	private int luminousWaterwormsKilled;
	private Map<Integer, StaticDoor> doors;

	/**
	 * 当前地图的 NPC 与奖励箱配置。
	 * NPC and treasure-box configuration for the current map.
	 *
	 * @param encounterNpcIds 遭遇怪物 ID / encounter NPC ids
	 * @param treasureBoxIds 奖励箱 ID / treasure-box ids
	 * @param pazuzuTreasureOrder 帕祖祖宝箱生成顺序 / Pazuzu treasure-box spawn order
	 * @param spawnsBonusPazuzuTreasureBox 是否随机生成额外宝箱 / whether to roll the bonus treasure box
	 */
	protected record SplinterProfile(EncounterNpcIds encounterNpcIds, TreasureBoxIds treasureBoxIds,
		PazuzuTreasureOrder pazuzuTreasureOrder, boolean spawnsBonusPazuzuTreasureBox) {
	}

	/**
	 * 怪物模板 ID 表。
	 * Monster template ids.
	 *
	 * @param watcher 恩奥斯看守者 / Enos Watcher
	 * @param rukril 鲁克里尔 / Rukril
	 * @param ebonsoul 乌木之魂 / Ebonsoul
	 * @param kaluva 卡鲁瓦第四碎片 / Kaluva the Fourth
	 * @param pazuzu 帕祖祖 / Pazuzu
	 * @param blindsight 亚梅内斯盲目 / Yamennes Blindsight
	 * @param painflare 亚梅内斯痛焰 / Yamennes Painflare
	 * @param waterworm 发光水虫 / Luminous Waterworm
	 */
	protected record EncounterNpcIds(int watcher, int rukril, int ebonsoul, int kaluva, int pazuzu,
		int blindsight, int painflare, int waterworm) {
	}

	/**
	 * 奖励箱模板 ID 表。
	 * Treasure-box template ids.
	 *
	 * @param genesis 创世宝箱 / Genesis Treasure Box
	 * @param rukril 鲁克里尔与乌木之魂奖励箱 / Rukril and Ebonsoul reward box
	 * @param kaluva 卡鲁瓦奖励箱 / Kaluva reward box
	 * @param pazuzu 帕祖祖奖励箱 / Pazuzu reward box
	 * @param blindsight 亚梅内斯盲目奖励箱 / Blindsight reward box
	 * @param painflare 亚梅内斯痛焰奖励箱 / Painflare reward box
	 */
	protected record TreasureBoxIds(int genesis, int rukril, int kaluva, int pazuzu, int blindsight, int painflare) {
	}

	/**
	 * 帕祖祖专属宝箱相对于创世宝箱的生成顺序。
	 * Spawn order of Pazuzu's special box relative to the Genesis boxes.
	 */
	protected enum PazuzuTreasureOrder {
		/** 三个创世宝箱之后生成专属宝箱。/ Spawn the special box after the three Genesis boxes. */
		GENESIS_FIRST,
		/** 先于三个创世宝箱生成专属宝箱。/ Spawn the special box before the three Genesis boxes. */
		SPECIAL_FIRST
	}

	/**
	 * 返回当前地图的 NPC 与奖励箱配置。
	 * Return the NPC and treasure-box configuration for this map.
	 *
	 * @return 地图配置 / map configuration
	 */
	protected abstract SplinterProfile profile();

	/**
	 * 副本创建时保存门映射。
	 * Store the door map when the instance is created.
	 *
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		doors = instance.getDoors();
	}

	/**
	 * 玩家进入时为副本内全部玩家施加欧比斯祝福。
	 * Apply Abyssal Blessing to every player in the instance when a player enters.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(Player player) {
		super.onEnterInstance(player);
		abyssalBlessing();
	}

	/**
	 * 恩奥斯看守者死亡时向掉落表添加发光碎片。
	 * Add the glowing fragment to the drop table when the Enos Watcher dies.
	 *
	 * @param npc NPC / npc
	 */
	@Override
	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		if (dropItems == null) {
			return;
		}
		int npcId = npc.getNpcId();
		if (npcId == profile().encounterNpcIds().watcher()) {
			dropItems.add(DropRegistrationService.getInstance().regDropItem(dropItems.size() + 1, 0, npcId,
				ABYSSAL_FRAGMENT_ITEM_ID, 1));
		}
	}

	/**
	 * 按怪物模板分发死亡事件。
	 * Dispatch death events by monster template.
	 *
	 * @param npc NPC / npc
	 */
	@Override
	public void onDie(Npc npc) {
		int templateId = npc.getObjectTemplate().getTemplateId();
		SplinterProfile profile = profile();
		EncounterNpcIds encounter = profile.encounterNpcIds();
		if (templateId == encounter.watcher()) {
			openWatcherDoors();
		} else if (templateId == encounter.rukril() || templateId == encounter.ebonsoul()) {
			handleRukrilAndEbonsoulDeath(npc, profile);
		} else if (templateId == encounter.kaluva()) {
			handleKaluvaDeath(npc, profile);
		} else if (templateId == encounter.pazuzu()) {
			handlePazuzuDeath(npc, profile);
		} else if (templateId == encounter.blindsight()) {
			handleFinalBossDeath(npc, profile.treasureBoxIds().blindsight());
		} else if (templateId == encounter.painflare()) {
			handleFinalBossDeath(npc, profile.treasureBoxIds().painflare());
		} else if (templateId == HUGE_AETHER_FRAGMENT_NPC_ID) {
			handleHugeAetherFragmentDeath(npc);
		} else if (templateId == encounter.waterworm()) {
			handleWaterwormDeath(npc, encounter.pazuzu());
		}
	}

	private void openWatcherDoors() {
		for (int doorId : WATCHER_DOOR_IDS) {
			doors.get(doorId).setOpen(true);
		}
	}

	private void handleRukrilAndEbonsoulDeath(Npc npc, SplinterProfile profile) {
		Npc rukril = instance.getNpc(profile.encounterNpcIds().rukril());
		Npc ebonsoul = instance.getNpc(profile.encounterNpcIds().ebonsoul());
		if (isDead(rukril) && isDead(ebonsoul)) {
			sendMsgByRace(TREASURE_APPEARED_MESSAGE_ID, Race.PC_ALL, TREASURE_APPEARED_MESSAGE_DELAY_MS);
			spawnTreasureBoxes(profile.treasureBoxIds().genesis(), profile.treasureBoxIds().rukril(),
				RUKRIL_TREASURE_BOXES, RUKRIL_ABYSS_TREASURE_BOX);
			scheduleHugeAetherFragment(npc);
		}
		despawnNpc(npc);
	}

	private void handleKaluvaDeath(Npc npc, SplinterProfile profile) {
		despawnNpc(npc);
		sendMsgByRace(TREASURE_APPEARED_MESSAGE_ID, Race.PC_ALL, TREASURE_APPEARED_MESSAGE_DELAY_MS);
		spawnTreasureBoxes(profile.treasureBoxIds().genesis(), profile.treasureBoxIds().kaluva(),
			KALUVA_TREASURE_BOXES, KALUVA_ABYSS_TREASURE_BOX);
		scheduleHugeAetherFragment(npc);
	}

	private void handlePazuzuDeath(Npc npc, SplinterProfile profile) {
		despawnNpc(npc);
		sendMsgByRace(TREASURE_APPEARED_MESSAGE_ID, Race.PC_ALL, TREASURE_APPEARED_MESSAGE_DELAY_MS);
		if (profile.pazuzuTreasureOrder() == PazuzuTreasureOrder.SPECIAL_FIRST) {
			spawnTreasureBox(profile.treasureBoxIds().pazuzu(), PAZUZU_ABYSS_TREASURE_BOX);
			spawnTreasureBoxes(profile.treasureBoxIds().genesis(), PAZUZU_TREASURE_BOXES);
		} else {
			spawnTreasureBoxes(profile.treasureBoxIds().genesis(), PAZUZU_TREASURE_BOXES);
			spawnTreasureBox(profile.treasureBoxIds().pazuzu(), PAZUZU_ABYSS_TREASURE_BOX);
		}
		if (profile.spawnsBonusPazuzuTreasureBox() && Rnd.chance(BONUS_PAZUZU_CHEST_PERCENT)) {
			spawn(BONUS_PAZUZU_CHEST_NPC_ID, PAZUZU_BONUS_TREASURE_BOX.x(), PAZUZU_BONUS_TREASURE_BOX.y(),
				PAZUZU_BONUS_TREASURE_BOX.z(), PAZUZU_BONUS_TREASURE_BOX.heading(),
				BONUS_PAZUZU_CHEST_ENTITY_ID);
		}
		scheduleHugeAetherFragment(npc);
	}

	private void handleFinalBossDeath(Npc npc, int specialTreasureBoxId) {
		despawnNpc(npc);
		spawnTreasureBoxes(profile().treasureBoxIds().genesis(), specialTreasureBoxId,
			FINAL_TREASURE_BOXES, FINAL_ABYSS_TREASURE_BOX);
		spawn(SPLINTER_EXIT_NPC_ID, SPLINTER_EXIT_POINT.x(), SPLINTER_EXIT_POINT.y(), SPLINTER_EXIT_POINT.z(),
			SPLINTER_EXIT_POINT.heading(), SPLINTER_EXIT_ENTITY_ID);
	}

	private void scheduleHugeAetherFragment(Npc npc) {
		sp(HUGE_AETHER_FRAGMENT_NPC_ID, npc.getX(), npc.getY(), npc.getZ(), (byte) 0,
			HUGE_FRAGMENT_SPAWN_DELAY_MS, 0, null);
	}

	private void handleHugeAetherFragmentDeath(Npc npc) {
		hugeAetherFragmentsDestroyed++;
		if (hugeAetherFragmentsDestroyed <= HUGE_FRAGMENT_DESTRUCTION_MESSAGE_IDS.length) {
			sendMsgByRace(HUGE_FRAGMENT_DESTRUCTION_MESSAGE_IDS[hugeAetherFragmentsDestroyed - 1], Race.PC_ALL, 0);
		}
		despawnNpc(npc);
	}

	private void handleWaterwormDeath(Npc npc, int pazuzuNpcId) {
		Npc pazuzu = instance.getNpc(pazuzuNpcId);
		luminousWaterwormsKilled++;
		if (pazuzu != null && luminousWaterwormsKilled == WATERWORMS_TO_REMOVE_REPLENISHMENT) {
			pazuzu.getEffectController().removeEffect(REPLENISHMENT_EFFECT_ID);
		}
		despawnNpc(npc);
	}

	private void spawnTreasureBoxes(int genesisNpcId, int specialNpcId, TreasureBoxPoint[] genesisPoints,
		TreasureBoxPoint specialPoint) {
		spawnTreasureBoxes(genesisNpcId, genesisPoints);
		spawnTreasureBox(specialNpcId, specialPoint);
	}

	private void spawnTreasureBoxes(int npcId, TreasureBoxPoint[] points) {
		for (TreasureBoxPoint point : points) {
			spawnTreasureBox(npcId, point);
		}
	}

	private void spawnTreasureBox(int npcId, TreasureBoxPoint point) {
		spawn(npcId, point.x(), point.y(), point.z(), point.heading());
	}

	private void abyssalBlessing() {
		for (Player player : instance.getPlayersInside()) {
			SkillTemplate skill = DataManager.SKILL_DATA.getSkillTemplate(ABYSSAL_BLESSING_SKILL_ID);
			Effect effect = new Effect(player, player, skill, ABYSSAL_BLESSING_RANK,
				skill.getEffectsDuration(ABYSSAL_BLESSING_DURATION_INDEX));
			effect.initialize();
			effect.applyEffect();
		}
	}

	private void removeItems(Player player) {
		Storage storage = player.getInventory();
		storage.decreaseByItemId(ABYSSAL_FRAGMENT_ITEM_ID, storage.getItemCountByItemId(ABYSSAL_FRAGMENT_ITEM_ID));
	}

	private void removeEffects(Player player) {
		PlayerEffectController effectController = player.getEffectController();
		effectController.removeEffect(ABYSSAL_BLESSING_SKILL_ID);
	}

	/**
	 * 玩家从该副本登出时处理。
	 * Handle a player logging out from this instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogOut(Player player) {
		removeItems(player);
		removeEffects(player);
	}

	/**
	 * 玩家离开副本时处理。
	 * Handle a player leaving the instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onLeaveInstance(Player player) {
		removeItems(player);
		removeEffects(player);
	}

	/**
	 * 副本销毁时清理资源。
	 * Clean up resources when the instance is destroyed.
	 */
	@Override
	public void onInstanceDestroy() {
		isInstanceDestroyed = true;
		doors.clear();
	}

	private boolean isDead(Npc npc) {
		return npc == null || npc.getLifeStats().isAlreadyDead();
	}

	private record TreasureBoxPoint(float x, float y, float z, byte heading) {
	}
}
