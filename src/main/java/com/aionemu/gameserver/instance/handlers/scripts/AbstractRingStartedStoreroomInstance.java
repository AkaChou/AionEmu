package com.aionemu.gameserver.instance.handlers.scripts;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.flyring.FlyRing;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.items.storage.Storage;
import com.aionemu.gameserver.model.templates.flyring.FlyRingTemplate;
import com.aionemu.gameserver.model.utils3d.Point3D;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_ACTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 由飞行环启动的储藏室共享流程。
 * Shared flow for storerooms started by a flying ring.
 * <p>卡普斯岛与哈马特岛储藏室共用飞行环启动、三只宝箱的十五分钟清理、结界提示、三类钥匙掉落和离场清理。
 * 两张地图只在飞行环、守卫 NPC、宝箱位置和钥匙 ID 上不同。
 * The Carpus Isle and Hamate Isle storerooms share the flying-ring start, the fifteen-minute cleanup of three chests,
 * the ward notice, three key drops and the exit cleanup. The maps differ only in ring, guards, chest positions and keys.</p>
 */
public abstract class AbstractRingStartedStoreroomInstance extends GeneralInstanceHandler {
	private static final int QUEST_TIMER_SECONDS = 900;
	private static final int CLEANUP_DELAY_MS = 900_000;
	private static final int ALL_CHESTS_GONE_MESSAGE_ID = 1400244;

	/** 宝箱刷新数据。 / A treasure-chest spawn. */
	protected record ChestSpawn(int npcId, float x, float y, float z, byte heading) {
	}

	/** 守卫掉落表。 / A guard's key drop. */
	protected record GuardKeyDrop(Set<Integer> guardNpcIds, int keyItemId) {
	}

	private final List<Npc> treasureChests = new ArrayList<>();
	private boolean ringStarted;

	/** 飞行环标识 / flying-ring identifier */
	protected abstract String flyingRingName();

	/** 飞行环起点、终点、下一环参考点与半径 / ring start, end, next reference and radius */
	protected abstract RingDefinition flyingRing();

	/**
	 * 飞行环几何。
	 * Flying-ring geometry.
	 *
	 * @param name 飞行环标识 / flying-ring identifier
	 * @param start 起点 / start point
	 * @param end 终点 / end point
	 * @param next 下一环参考点 / next-ring reference point
	 * @param radius 半径 / radius
	 */
	protected record RingDefinition(String name, Point3D start, Point3D end, Point3D next, int radius) {
	}

	/** 宝箱刷新表 / treasure-chest spawn table */
	protected abstract List<ChestSpawn> treasureChests();

	/** 守卫钥匙掉落表 / guard key-drop table */
	protected abstract List<GuardKeyDrop> guardKeyDrops();

	/** 离场时清理的钥匙 / keys removed on exit */
	protected abstract List<Integer> removedKeyItemIds();

	/**
	 * 副本创建时刷出飞行环和地图守卫。
	 * Spawns the flying ring and map guards when the instance is created.
	 *
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		RingDefinition ring = flyingRing();
		FlyRingTemplate template = new FlyRingTemplate(ring.name(), mapId, ring.start(), ring.end(), ring.next(),
			ring.radius());
		new FlyRing(template, instanceId).spawn();
		spawnGuards();
	}

	/** 刷出地图守卫；默认没有守卫。 / Spawns map guards; none by default. */
	protected void spawnGuards() {
	}

	/**
	 * 玩家通过飞行环时启动一次性十五分钟计时。
	 * Starts the one-shot fifteen-minute timer when a player passes the flying ring.
	 *
	 * @param player 玩家 / player
	 * @param flyingRing 飞行环标识 / flying-ring identifier
	 * @return 始终为 {@code false}，与原实现一致 / always {@code false}, matching the original
	 */
	@Override
	public boolean onPassFlyingRing(Player player, String flyingRing) {
		if (!flyingRingName().equals(flyingRing) || ringStarted) {
			return false;
		}
		ringStarted = true;
		instance.doOnAllPlayers(member -> {
			if (member.isOnline()) {
				PacketSendUtility.sendPacket(member, new SM_QUEST_ACTION(0, QUEST_TIMER_SECONDS));
				PacketSendUtility.sendPacket(member, SM_SYSTEM_MESSAGE.STR_MSG_INSTANCE_START_IDABRE);
			}
		});
		scheduleChestCleanup();
		return false;
	}

	private void scheduleChestCleanup() {
		ThreadPoolManager.getInstance().schedule(() -> {
			sendMsg(ALL_CHESTS_GONE_MESSAGE_ID);
			deleteNpcs(treasureChests);
		}, CLEANUP_DELAY_MS);
	}

	/**
	 * 玩家进入副本时刷出三只宝箱。
	 * Spawns the three treasure chests when a player enters the instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(Player player) {
		super.onInstanceCreate(instance);
		for (ChestSpawn chest : treasureChests()) {
			treasureChests.add((Npc) spawn(chest.npcId(), chest.x(), chest.y(), chest.z(), chest.heading()));
		}
	}

	/**
	 * 按守卫表向每名在线玩家登记钥匙。
	 * Registers keys for every online player according to the guard table.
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
		int index = dropItems.size() + 1;
		for (GuardKeyDrop guardKeyDrop : guardKeyDrops()) {
			if (!guardKeyDrop.guardNpcIds().contains(npcId)) {
				continue;
			}
			for (Player player : instance.getPlayersInside()) {
				if (player.isOnline()) {
					dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(),
						npcId, guardKeyDrop.keyItemId(), 1));
				}
			}
			return;
		}
	}

	/**
	 * 玩家离开副本时清理钥匙。
	 * Removes keys when a player leaves the instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onLeaveInstance(Player player) {
		removeKeys(player);
	}

	/**
	 * 玩家登出时清理钥匙。
	 * Removes keys when a player logs out.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogOut(Player player) {
		removeKeys(player);
	}

	private void removeKeys(Player player) {
		Storage storage = player.getInventory();
		for (int itemId : removedKeyItemIds()) {
			storage.decreaseByItemId(itemId, storage.getItemCountByItemId(itemId));
		}
	}
}
