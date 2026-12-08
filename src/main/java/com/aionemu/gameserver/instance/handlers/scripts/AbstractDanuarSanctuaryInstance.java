package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_PLAY_MOVIE;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.services.item.ItemService;
import com.aionemu.gameserver.spawnengine.SpawnEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 达努亚尔圣所普通版与被夺取版共用的入场、守卫、宝箱与钥匙石流程。
 * Shared entry, guard, chest and keystone flow for both Danuar Sanctuary maps.
 * <p>两版地图的掉落 NPC、Boss 刷新方式与结束条件不同，由子类通过 {@link #profile()} 和
 * {@link #handleBossDeath(int)} 提供。
 * The maps differ in drop NPC ids, boss spawning and completion conditions; subclasses supply them through
 * {@link #profile()} and {@link #handleBossDeath(int)}.</p>
 */
public abstract class AbstractDanuarSanctuaryInstance extends GeneralInstanceHandler {
	/** 后续剧情提示的起始延迟 / start delay for the remaining story notices */
	private static final int NOTICE_STEP_MS = 300_000;
	/** 奖励箱物品 / reward-crate item */
	private static final int SANCTUARY_TREASURE_CRATE = 188052613;
	/** 倒地宝箱的随机生成物 / random remains spawned from a coffin */
	private static final int ANCIENT_DANUAR_REMAINS = 233085;
	/** 坚固巨石被击毁后生成的巨石 / boulder spawned after a sturdy boulder dies */
	private static final int STURDY_BOULDER = 233187;
	private static final int STURDY_BOULDER_ENTITY_ID = 1699;
	private static final float STURDY_BOULDER_X = 906.1991f;
	private static final float STURDY_BOULDER_Y = 859.88177f;
	private static final float STURDY_BOULDER_Z = 278.64731f;
	private static final byte STURDY_BOULDER_HEADING = 37;
	/** 出口 NPC / exit NPC */
	private static final int SANCTUARY_EXIT = 701876;
	private static final float SANCTUARY_EXIT_X = 1057.1633f;
	private static final float SANCTUARY_EXIT_Y = 557.6902f;
	private static final float SANCTUARY_EXIT_Z = 284.73123f;
	private static final byte SANCTUARY_EXIT_HEADING = 30;
	/** 圣所钥匙 / sanctuary keys */
	private static final int CATACOMBS_KEY = 185000181;
	private static final int CRYPTS_KEY = 185000182;
	private static final int CHARNELS_KEY = 185000183;
	/** 两版共用的石罐与石箱候选 / shared jar and stone-box candidates */
	protected static final List<Integer> STONE_CONTAINERS = List.of(233185, 233190, 233191, 233192);
	/** 石罐随机元素精华 / random elemental essences from stone containers */
	private static final List<DropChoice> ELEMENTAL_ESSENCES = List.of(
		dropChoice(169405254, 2),
		dropChoice(152012592, 2),
		dropChoice(152012613, 2),
		dropChoice(169405267, 2),
		dropChoice(169405268, 2));
	/** 石罐随机元素材料 / random elemental materials from stone containers */
	private static final List<DropChoice> ELEMENTAL_MATERIALS = List.of(
		dropChoice(152012580, 2),
		dropChoice(152012581, 2),
		dropChoice(152012582, 2),
		dropChoice(152012583, 2),
		dropChoice(152012584, 2),
		dropChoice(152012585, 2),
		dropChoice(152012586, 2),
		dropChoice(152012587, 2),
		dropChoice(152012589, 2),
		dropChoice(152012588, 2),
		dropChoice(152012590, 2),
		dropChoice(152012591, 2));
	/** 种族守卫的共享候选 ID / shared race-guard candidate ids */
	private static final List<GuardSpawn> RACE_GUARDS = List.of(
		new GuardSpawn(1, 911.333f, 904.6127f, 284.5891f, (byte) 110),
		new GuardSpawn(1, 917.35785f, 901.0081f, 284.5891f, (byte) 50),
		new GuardSpawn(1, 1025.9675f, 474.7492f, 290.26837f, (byte) 0),
		new GuardSpawn(1, 1033.9897f, 474.7517f, 290.26837f, (byte) 61),
		new GuardSpawn(2, 1029.233f, 484.0199f, 290.52118f, (byte) 31),
		new GuardSpawn(2, 978.1413f, 1337.8359f, 335.875f, (byte) 34),
		new GuardSpawn(2, 1019.45715f, 1367.1343f, 337.25f, (byte) 52),
		new GuardSpawn(2, 881.45166f, 892.719f, 284.55508f, (byte) 109),
		new GuardSpawn(2, 885.13104f, 898.88446f, 284.50986f, (byte) 109),
		new GuardSpawn(3, 1103.6545f, 439.36285f, 284.61642f, (byte) 66),
		new GuardSpawn(3, 833.283f, 961.50146f, 304.86777f, (byte) 79),
		new GuardSpawn(3, 824.21826f, 967.07446f, 304.86777f, (byte) 79),
		new GuardSpawn(3, 932.1827f, 876.7008f, 305.45746f, (byte) 92),
		new GuardSpawn(3, 949.92975f, 903.508f, 299.75253f, (byte) 93));

	private Race spawnRace;
	private Map<Integer, StaticDoor> doors;
	private final List<Integer> movies = new ArrayList<>();

	/**
	 * 单个地图的掉落与完成条件。
	 * Drop and completion data for one map.
	 *
	 * @param cannonChiefNpcId 炮击队长 NPC / cannon-chief NPC
	 * @param bodyguardNpcId 保镖 NPC / bodyguard NPC
	 * @param bossNpcIds Boss 候选 NPC / boss candidates
	 * @param bossRewardIds 每个 Boss 的额外奖励物品 / extra reward items for each boss
	 */
	protected record SanctuaryProfile(int cannonChiefNpcId, int bodyguardNpcId, List<Integer> bossNpcIds,
		List<Integer> bossRewardIds) {
	}

	/**
	 * 种族守卫位置。
	 * Race-guard position.
	 *
	 * @param guardGroup 守卫分组，1 到 3 / guard group from one to three
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param heading 朝向 / heading
	 */
	private record GuardSpawn(int guardGroup, float x, float y, float z, byte heading) {
	}

	/**
	 * 返回该地图的专属掉落与完成数据。
	 * Return the map-specific drop and completion data.
	 *
	 * @return 地图数据 / map data
	 */
	protected abstract SanctuaryProfile profile();

	/**
	 * 副本创建后按地图需要刷出初始 Boss。
	 * Spawn the initial boss when the map requires one after creation.
	 *
	 * @param instance 世界地图实例 / world-map instance
	 */
	protected void spawnInitialBoss(WorldMapInstance instance) {
	}

	/**
	 * 处理该地图命中 Boss 候选后的死亡结算。
	 * Handle the map's settlement when a boss candidate dies.
	 *
	 * @param bossNpcId 死亡 Boss 的模板 ID / dead boss template id
	 */
	protected abstract void handleBossDeath(int bossNpcId);

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		doors = instance.getDoors();
		spawnInitialBoss(instance);
	}

	/**
	 * 玩家进入时发送剧情提示、播放种族电影并首次刷出种族守卫。
	 * Send story notices, play the racial movie and spawn the race guards on first entry.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(Player player) {
		sendMsgByRace(1401855, Race.PC_ALL, NOTICE_STEP_MS);
		sendMsgByRace(1401856, Race.PC_ALL, NOTICE_STEP_MS * 2);
		sendMsgByRace(1401857, Race.PC_ALL, NOTICE_STEP_MS * 3);
		sendMsgByRace(1401858, Race.PC_ALL, NOTICE_STEP_MS * 4);
		sendMsgByRace(1401859, Race.PC_ALL, NOTICE_STEP_MS * 5);
		sendMsgByRace(1401860, Race.PC_ALL, NOTICE_STEP_MS * 6);
		sendMsgByRace(1401861, Race.PC_ALL, NOTICE_STEP_MS * 7);
		switch (player.getRace()) {
			case ELYOS:
				sendMovie(player, 910);
				break;
			case ASMODIANS:
				sendMovie(player, 911);
				break;
			default:
				break;
		}
		if (spawnRace == null) {
			spawnRace = player.getRace();
			spawnRaceGuards();
		}
	}

	private void spawnRaceGuards() {
		boolean asmodian = spawnRace == Race.ASMODIANS;
		int guardOne = asmodian ? 233126 : 233129;
		int guardTwo = asmodian ? 233127 : 233130;
		int guardThree = asmodian ? 233128 : 233131;
		for (GuardSpawn guard : RACE_GUARDS) {
			int npcId = switch (guard.guardGroup()) {
				case 1 -> guardOne;
				case 2 -> guardTwo;
				default -> guardThree;
			};
			spawn(npcId, guard.x(), guard.y(), guard.z(), guard.heading());
		}
	}

	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 *
	 * @param npc NPC / npc
	 */
	@Override
	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		int index = dropItems.size() + 1;
		SanctuaryProfile profile = profile();
		if (npcId == 702658) {
			addDrop(dropItems, npcId, 188053579);
			return;
		}
		if (npcId == 702659) {
			addDrop(dropItems, npcId, 188053580);
			return;
		}
		if (npcId == profile.cannonChiefNpcId()) {
			addDrop(dropItems, npcId, 186000254);
			return;
		}
		if (npcId == profile.bodyguardNpcId()) {
			addDrop(dropItems, npcId, 185000174);
			return;
		}
		if (profile.bossNpcIds().contains(npcId)) {
			registerBossDrops(dropItems, npcId, profile.bossRewardIds(), index);
			return;
		}
		if (npcId == 233391) {
			sendMsgByRace(1401946, Race.PC_ALL, 0);
			for (Player player : instance.getPlayersInside()) {
				if (player.isOnline()) {
					index = addOwnedDrop(dropItems, index, player, npcId, CATACOMBS_KEY);
					index = addOwnedDrop(dropItems, index, player, npcId, CRYPTS_KEY);
					index = addOwnedDrop(dropItems, index, player, npcId, CHARNELS_KEY);
				}
			}
			return;
		}
		if (STONE_CONTAINERS.contains(npcId)) {
			addRandomDrop(dropItems, npcId, ELEMENTAL_ESSENCES);
			addRandomDrop(dropItems, npcId, ELEMENTAL_MATERIALS);
		}
	}

	private static void addDrop(Set<DropItem> dropItems, int npcId, int itemId) {
		dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, itemId, 1));
	}

	private static int addOwnedDrop(Set<DropItem> dropItems, int index, Player player, int npcId, int itemId) {
		dropItems.add(DropRegistrationService.getInstance().regDropItem(
			index, player.getObjectId(), npcId, itemId, 1));
		return index + 1;
	}

	private void registerBossDrops(Set<DropItem> dropItems, int npcId, List<Integer> rewardIds, int index) {
		for (Player player : instance.getPlayersInside()) {
			if (!player.isOnline()) {
				continue;
			}
			index = addOwnedDrop(dropItems, index, player, npcId, 188053789);
			for (int rewardId : rewardIds) {
				index = addOwnedDrop(dropItems, index, player, npcId, rewardId);
			}
		}
	}

	/**
	 * 玩家对钥匙石使用物品完成时处理。
	 * Handle item-use completion on a keystone.
	 *
	 * @param player 玩家 / player
	 * @param npc NPC / npc
	 */
	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		switch (npc.getNpcId()) {
			case 701859:
			case 701860:
				if (player.getInventory().isFull()) {
					sendMsgByRace(1390149, Race.PC_ALL, 0);
				}
				despawnNpc(npc);
				ItemService.addItem(player, SANCTUARY_TREASURE_CRATE, 1);
				break;
			case 701863:
				sendMsgByRace(1401838, Race.PC_ALL, 0);
				break;
			case 701864:
				sendMsgByRace(1401839, Race.PC_ALL, 0);
				break;
			default:
				break;
		}
	}

	/**
	 * 处理与两版完全相同的棺材和巨石死亡。
	 * Handle coffin and boulder deaths shared by both maps.
	 *
	 * @param npc 死亡 NPC / dead NPC
	 * @return 已处理时为 true / true when handled here
	 */
	protected final boolean handleSharedDeath(Npc npc) {
		switch (npc.getObjectTemplate().getTemplateId()) {
			case 233084:
				despawnNpc(npc);
				if (Rnd.get(1, 2) == 1) {
					spawn(ANCIENT_DANUAR_REMAINS, npc.getX(), npc.getY(), npc.getZ(), npc.getHeading());
				}
				return true;
			case 233188:
				despawnNpc(npc);
				spawnSturdyBoulder();
				return true;
			default:
				return false;
		}
	}

	/**
	 * 处理死亡事件：先处理两版共有的棺材与巨石，再交给地图的 Boss 结算。
	 * Handle a death: shared coffin and boulder first, then the map's boss settlement.
	 *
	 * @param npc 死亡 NPC / dead NPC
	 */
	@Override
	public final void onDie(Npc npc) {
		if (handleSharedDeath(npc)) {
			return;
		}
		int npcId = npc.getObjectTemplate().getTemplateId();
		if (profile().bossNpcIds().contains(npcId)) {
			handleBossDeath(npcId);
		}
	}

	private void spawnSturdyBoulder() {
		var sturdyBoulder = SpawnEngine.addNewSingleTimeSpawn(
			mapId, STURDY_BOULDER, STURDY_BOULDER_X, STURDY_BOULDER_Y, STURDY_BOULDER_Z, STURDY_BOULDER_HEADING);
		sturdyBoulder.setEntityId(STURDY_BOULDER_ENTITY_ID);
		SpawnEngine.spawnObject(sturdyBoulder, instanceId);
	}

	/**
	 * 在固定位置刷出圣所出口。
	 * Spawn the sanctuary exit at its fixed position.
	 */
	protected final void spawnExit() {
		spawn(SANCTUARY_EXIT, SANCTUARY_EXIT_X, SANCTUARY_EXIT_Y, SANCTUARY_EXIT_Z, SANCTUARY_EXIT_HEADING);
	}

	private void sendMovie(Player player, int movie) {
		if (player == null || movies.contains(movie)) {
			return;
		}
		movies.add(movie);
		PacketSendUtility.sendPacket(player, new SM_PLAY_MOVIE(0, movie));
	}

	/**
	 * 移除玩家的圣所钥匙。
	 * Remove the player's sanctuary keys.
	 *
	 * @param player 玩家 / player
	 */
	public final void removeItems(Player player) {
		var storage = player.getInventory();
		for (int itemId : new int[]{CATACOMBS_KEY, CRYPTS_KEY, CHARNELS_KEY}) {
			storage.decreaseByItemId(itemId, storage.getItemCountByItemId(itemId));
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onLeaveInstance(Player player) {
		removeItems(player);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onPlayerLogOut(Player player) {
		removeItems(player);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onInstanceDestroy() {
		doors.clear();
		movies.clear();
	}
}
