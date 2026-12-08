package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.items.storage.Storage;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_ACTION;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Future;

/**
 * 下乌达斯神殿副本事件处理器。
 * Instance event handler for Lower Udas Temple.
 * @author Encom
 */
@InstanceID(300160000)
public class LowerUdasTempleInstance extends AbstractStagedNpcRemovalInstance {
	private static final int CHEST_REMOVAL_START_DELAY_MS = 300_000;
	private static final int LOWER_UDAS_CHEST_TRIGGER = 215795;
	private static final int JOTUN_VAULT_KEY = 185000087;
	private static final int SHADOWY_PRISON_KEY = 185000086;
	private static final int CHESTS_PER_NPC = 6;
	private static final int[] CHEST_NPC_IDS = {216149, 216150};
	private static final List<ChestSpawn> CHEST_SPAWNS = List.of(
		new ChestSpawn(445.99957f, 1178.3578f, 193.02937f, (byte) 21),
		new ChestSpawn(448.85532f, 1205.2148f, 191.59023f, (byte) 15),
		new ChestSpawn(452.71637f, 1180.77f, 190.47333f, (byte) 85),
		new ChestSpawn(440.6775f, 1198.4562f, 191.70049f, (byte) 50),
		new ChestSpawn(449.19788f, 1197.8282f, 190.50172f, (byte) 24),
		new ChestSpawn(436.17404f, 1185.6791f, 190.22073f, (byte) 13),
		new ChestSpawn(442.38748f, 1186.572f, 190.88919f, (byte) 14),
		new ChestSpawn(433.22824f, 1198.147f, 192.34004f, (byte) 0),
		new ChestSpawn(462.2652f, 1180.8121f, 191.70518f, (byte) 85),
		new ChestSpawn(455.50082f, 1176.3575f, 192.6768f, (byte) 34),
		new ChestSpawn(436.63177f, 1192.1348f, 190.88254f, (byte) 119),
		new ChestSpawn(438.38586f, 1202.9849f, 192.8323f, (byte) 105));

	private boolean chestCountdownStarted;
	private Future<?> chestUdasTempleTask;
	private final List<Npc> udasTempleChest = new ArrayList<>();

	/**
	 * 宝箱刷新点。
	 * Chest spawn point.
	 *
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param heading 朝向 / heading
	 */
	private record ChestSpawn(float x, float y, float z, byte heading) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	protected List<Npc> stagedNpcs() {
		return udasTempleChest;
	}

	/**
	 * 记录当前计时任务，供击杀 Debilkarim 时取消。
	 * Record the current countdown task so killing Debilkarim can cancel it.
	 *
	 * @param task 当前计时任务 / current countdown task
	 */
	@Override
	protected void onStageTaskScheduled(Future<?> task) {
		chestUdasTempleTask = task;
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
		if (npcId == 702658) {
			addDrop(dropItems, npcId, 188053579);
		} else if (npcId == 702659) {
			addDrop(dropItems, npcId, 188053580);
		} else if (npcId == 215796) {
			addDrop(dropItems, npcId, JOTUN_VAULT_KEY);
		} else if (npcId == 215786) {
			addDrop(dropItems, npcId, SHADOWY_PRISON_KEY);
		} else if (npcId == 215797 || isChestNpc(npcId)) {
			addDrop(dropItems, npcId, 188052306);
		} else if (npcId == 215783 || npcId == LOWER_UDAS_CHEST_TRIGGER) {
			for (Player player : instance.getPlayersInside()) {
				if (player.isOnline()) {
					dropItems.add(DropRegistrationService.getInstance().regDropItem(
						index++, player.getObjectId(), npcId, 188053788, 1));
				}
			}
		}
	}

	private static boolean isChestNpc(int npcId) {
		for (int chestNpcId : CHEST_NPC_IDS) {
			if (chestNpcId == npcId) {
				return true;
			}
		}
		return false;
	}

	private static void addDrop(Set<DropItem> dropItems, int npcId, int itemId) {
		dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, itemId, 1));
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 *
	 * @param npc NPC / npc
	 */
	@Override
	public void onDie(Npc npc) {
		if (npc.getObjectTemplate().getTemplateId() != LOWER_UDAS_CHEST_TRIGGER) {
			return;
		}
		if (chestUdasTempleTask != null) {
			chestUdasTempleTask.cancel(true);
		}
		instance.doOnAllPlayers(member -> {
			if (member.isOnline()) {
				PacketSendUtility.sendPacket(member, new SM_QUEST_ACTION(0, 0));
			}
		});
	}

	/**
	 * 玩家进入副本时刷出十二个宝箱并启动逐段删除。
	 * Spawn the twelve chests and start staged removal when a player first enters.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(Player player) {
		if (chestCountdownStarted) {
			return;
		}
		chestCountdownStarted = true;
		for (int i = 0; i < CHEST_SPAWNS.size(); i++) {
			int npcId = CHEST_NPC_IDS[i / CHESTS_PER_NPC];
			ChestSpawn spawn = CHEST_SPAWNS.get(i);
			udasTempleChest.add((Npc) spawn(npcId, spawn.x(), spawn.y(), spawn.z(), spawn.heading()));
		}
		chestUdasTempleTask = ThreadPoolManager.getInstance().schedule(this::startStagedRemoval,
			CHEST_REMOVAL_START_DELAY_MS);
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
	}

	private void removeItems(Player player) {
		Storage storage = player.getInventory();
		storage.decreaseByItemId(JOTUN_VAULT_KEY, storage.getItemCountByItemId(JOTUN_VAULT_KEY));
		storage.decreaseByItemId(SHADOWY_PRISON_KEY, storage.getItemCountByItemId(SHADOWY_PRISON_KEY));
	}
}
