package com.aionemu.gameserver.instance.handlers.scripts;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Future;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.items.storage.Storage;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_ACTION;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;
import com.aionemu.gameserver.world.zone.ZoneInstance;
import com.aionemu.gameserver.world.zone.ZoneName;

/**
 * 基西斯、克罗坦与米伦密室储藏室的共享事件处理器。
 * Shared event handler for the Kysis, Krotan and Miren chamber storerooms.
 * <p>
 * 三张地图共用十二段宝箱计时、神器祝福、守卫掉落、逃脱开门与离场钥匙清理；
 * 各子类只提供地图专属的 NPC、钥匙、门与区域数据。
 * All three maps share the twelve-stage chest timer, artifact blessing, guard drops,
 * escape-door opening and key cleanup; each subclass supplies only its map-specific
 * NPCs, keys, doors and zone data.
 *
 * @author Encom
 */
public abstract class AbstractStoreroomInstance extends GeneralInstanceHandler {
	private static final int CHEST_NPC_ID = 254574;
	private static final int STAGE_COUNT = 12;
	private static final int STAGE_OFFSET = 1;
	private static final int STAGE_INTERVAL_MS = 300_000;
	private static final int QUEST_ACTION_SECONDS = 300;
	private static final int STAGE_MESSAGE_ID = 1400245;
	private static final int FINAL_MESSAGE_ID = 1400244;
	private static final int GATE_ALERT_MESSAGE_ID = 1401839;
	private static final int GATE_RELEASE_DELAY_MS = 5_000;
	private static final int ARTIFACT_SKILL_ID = 276;
	private static final int ARTIFACT_SKILL_LEVEL = 10;
	private static final byte TREASURER_HEADING = (byte) 90;
	private static final byte BOSS_HEADING = (byte) 90;
	private static final float TREASURER_X = 527.769f;
	private static final float TREASURER_Y = 212.12146f;
	private static final float TREASURER_Z = 178.46744f;
	private static final float BOSS_X = 526.6656f;
	private static final float BOSS_Y = 845.7792f;
	private static final float BOSS_Z = 199.44875f;
	private static final String ARTIFACT_EFFECT_MESSAGE = "You win effect <Shield Of Compassion>";
	private static final List<ChestSpawn> CHEST_SPAWNS = List.of(
		new ChestSpawn(478.56662f, 815.6565f, 199.76048f, (byte) 70),
		new ChestSpawn(471.32745f, 834.5498f, 199.76048f, (byte) 63),
		new ChestSpawn(470.52844f, 854.9471f, 199.76048f, (byte) 56),
		new ChestSpawn(477.76843f, 873.94354f, 199.76036f, (byte) 50),
		new ChestSpawn(490.90323f, 889.6053f, 199.76036f, (byte) 43),
		new ChestSpawn(508.64328f, 899.91547f, 199.76036f, (byte) 36),
		new ChestSpawn(528.42053f, 903.5909f, 199.76036f, (byte) 29),
		new ChestSpawn(548.2363f, 900.31604f, 199.76036f, (byte) 23),
		new ChestSpawn(565.53644f, 890.173f, 199.76036f, (byte) 16),
		new ChestSpawn(578.9111f, 874.7958f, 199.76036f, (byte) 9),
		new ChestSpawn(585.83545f, 855.7736f, 199.76036f, (byte) 3),
		new ChestSpawn(586.7527f, 835.4556f, 199.76036f, (byte) 116));

	private Map<Integer, StaticDoor> doors;
	private final List<Npc> chests = new ArrayList<>();
	private Future<?> stageTask;
	private int stage;

	/**
	 * 返回该地图的储藏室布局数据。
	 * Return this map's storeroom layout data.
	 *
	 * @return 储藏室布局 / storeroom layout
	 */
	protected abstract StoreroomProfile profile();

	/**
	 * 宝箱刷新位置。
	 * Chest spawn position.
	 *
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param heading 朝向 / heading
	 */
	protected record ChestSpawn(float x, float y, float z, byte heading) {
	}

	/**
	 * 守卫死亡后延迟删除的 NPC。
	 * NPC removed after a guard dies.
	 *
	 * @param npcId 死亡 NPC 模板 ID / defeated NPC template id
	 * @param releasedNpcId 延迟删除的 NPC 模板 ID / NPC template id removed after the delay
	 */
	protected record GateNpc(int npcId, int releasedNpcId) {
	}

	/**
	 * 首领出现信息。
	 * Boss appearance data.
	 *
	 * @param npcId 首领 NPC 模板 ID / boss NPC template id
	 * @param announcement 出现公告 / appearance announcement
	 */
	protected record BossAppearance(int npcId, String announcement) {
	}

	/**
	 * 宝箱钥匙掉落物品。
	 * Treasure-box key drops.
	 *
	 * @param armoryKeyId 军械库钥匙 ID / armory key id
	 * @param supplyKeyId 补给基地钥匙 ID / supply-base key id
	 * @param operationsKeyId 作战室钥匙 ID / operations-room key id
	 * @param goldKeyId 黄金房间钥匙 ID / gold-room key id
	 */
	protected record KeyRewards(int armoryKeyId, int supplyKeyId, int operationsKeyId, int goldKeyId) {
	}

	/**
	 * 单张储藏室地图的专属数据。
	 * Map-specific data for one storeroom.
	 *
	 * @param treasurerNpcIds 随机司库 NPC ID 列表 / random treasurer NPC ids
	 * @param weakenedBoss 弱化首领 / weakened boss
	 * @param awakenedBoss 觉醒首领 / awakened boss
	 * @param keyRewards 钥匙掉落 / key drops
	 * @param artifactNpcId 神器 NPC 模板 ID / artifact NPC template id
	 * @param artifactZoneName 神器控制室区域名 / artifact-control-room zone name
	 * @param artifactInstruction 神器使用提示 / artifact usage instruction
	 * @param escapeDoorIds 击败首领后开启的门 ID 列表 / door ids opened after the boss dies
	 * @param gateNpcs 守卫与延迟删除 NPC / guards and their delayed removals
	 * @param removedItemIds 离场时清理的物品 ID 列表 / item ids removed on exit
	 */
	protected record StoreroomProfile(List<Integer> treasurerNpcIds, BossAppearance weakenedBoss,
		BossAppearance awakenedBoss, KeyRewards keyRewards, int artifactNpcId, String artifactZoneName,
		String artifactInstruction, List<Integer> escapeDoorIds, List<GateNpc> gateNpcs,
		List<Integer> removedItemIds) {
	}

	/**
	 * 副本创建时初始化门映射、随机司库与随机首领。
	 * Initialize the door map, random treasurer and random boss on instance creation.
	 *
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		doors = instance.getDoors();
		spawnRandomizedNpcs();
	}

	/**
	 * 玩家对神器使用物品完成时施加共享祝福。
	 * Apply the shared blessing when a player finishes using an item on the artifact.
	 *
	 * @param player 玩家 / player
	 * @param npc NPC / npc
	 */
	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		if (npc.getNpcId() != profile().artifactNpcId()) {
			return;
		}
		sendMsg(ARTIFACT_EFFECT_MESSAGE);
		SkillEngine.getInstance().getSkill(npc, ARTIFACT_SKILL_ID, ARTIFACT_SKILL_LEVEL, player)
			.useNoAnimationSkill();
	}

	/**
	 * NPC 掉落表注册时处理司库钥匙与首领黄金钥匙。
	 * Register treasurer keys and the boss gold key when an NPC drop table is registered.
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
		StoreroomProfile profile = profile();
		KeyRewards keyRewards = profile.keyRewards();
		if (profile.treasurerNpcIds().contains(npcId)) {
			int keyItemId = switch (Rnd.get(1, 3)) {
				case 1 -> keyRewards.armoryKeyId();
				case 2 -> keyRewards.supplyKeyId();
				default -> keyRewards.operationsKeyId();
			};
			dropItems.add(DropRegistrationService.getInstance().regDropItem(index, 0, npcId, keyItemId, 1));
			return;
		}
		if (isBoss(profile, npcId)) {
			dropItems.add(DropRegistrationService.getInstance().regDropItem(index, 0, npcId,
				keyRewards.goldKeyId(), 1));
		}
	}

	/**
	 * 处理守卫与首领死亡：释放隐藏门 NPC、开启逃脱门并结束宝箱计时。
	 * Handle guard and boss deaths by releasing hidden-door NPCs, opening escape doors and ending the chest timer.
	 *
	 * @param npc NPC / npc
	 */
	@Override
	public void onDie(Npc npc) {
		int npcId = npc.getObjectTemplate().getTemplateId();
		StoreroomProfile profile = profile();
		for (GateNpc gateNpc : profile.gateNpcs()) {
			if (gateNpc.npcId() == npcId) {
				sendMsgByRace(GATE_ALERT_MESSAGE_ID, Race.PC_ALL, GATE_RELEASE_DELAY_MS);
				ThreadPoolManager.getInstance().schedule(() -> deleteNpc(gateNpc.releasedNpcId()),
					GATE_RELEASE_DELAY_MS);
				return;
			}
		}
		if (!isBoss(profile, npcId)) {
			return;
		}
		for (int doorId : profile.escapeDoorIds()) {
			doors.get(doorId).setOpen(true);
		}
		if (stageTask != null) {
			stageTask.cancel(true);
		}
		instance.doOnAllPlayers(member -> {
			if (member.isOnline()) {
				PacketSendUtility.sendPacket(member, new SM_QUEST_ACTION(0, 0));
			}
		});
	}

	/**
	 * 玩家首次进入时刷出十二个宝箱并启动阶段计时。
	 * Spawn the twelve chests and start the stage timer when the first player enters.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(final Player player) {
		// 保留历史入场时刷新实例引用的行为。
		// Preserve the historical refresh of the instance reference on entry.
		super.onInstanceCreate(instance);
		if (stage != 0) {
			return;
		}
		stage = 1;
		sendQuestTimer();
		for (ChestSpawn chestSpawn : CHEST_SPAWNS) {
			chests.add((Npc) spawn(CHEST_NPC_ID, chestSpawn.x(), chestSpawn.y(), chestSpawn.z(),
				chestSpawn.heading()));
		}
		scheduleNextStage();
	}

	/**
	 * 玩家离开副本时清理地图钥匙。
	 * Remove the map keys when a player leaves the instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onLeaveInstance(Player player) {
		removeItems(player);
	}

	/**
	 * 玩家从该副本登出时清理地图钥匙。
	 * Remove the map keys when a player logs out from the instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogOut(Player player) {
		removeItems(player);
	}

	/**
	 * 玩家进入神器控制室时提示使用神器。
	 * Prompt the player to use the artifact upon entering its control room.
	 *
	 * @param player 玩家 / player
	 * @param zone 区域 / zone
	 */
	@Override
	public void onEnterZone(Player player, ZoneInstance zone) {
		StoreroomProfile profile = profile();
		if (zone.getAreaTemplate().getZoneName() == ZoneName.get(profile.artifactZoneName())) {
			sendMsg(profile.artifactInstruction());
		}
	}

	private void spawnRandomizedNpcs() {
		StoreroomProfile profile = profile();
		int treasurerNpcId = profile.treasurerNpcIds()
			.get(Rnd.get(1, profile.treasurerNpcIds().size()) - 1);
		spawn(treasurerNpcId, TREASURER_X, TREASURER_Y, TREASURER_Z, TREASURER_HEADING);
		BossAppearance boss = Rnd.get(1, 2) == 1 ? profile.weakenedBoss() : profile.awakenedBoss();
		sendMsg(boss.announcement());
		spawn(boss.npcId(), BOSS_X, BOSS_Y, BOSS_Z, BOSS_HEADING);
	}

	private static boolean isBoss(StoreroomProfile profile, int npcId) {
		return profile.weakenedBoss().npcId() == npcId || profile.awakenedBoss().npcId() == npcId;
	}

	private void scheduleNextStage() {
		stageTask = ThreadPoolManager.getInstance().schedule(this::startNextStage, STAGE_INTERVAL_MS);
	}

	private void startNextStage() {
		int finishedStage = stage++;
		if (finishedStage <= STAGE_COUNT - 1) {
			sendQuestTimer();
			scheduleNextStage();
		}
		if (finishedStage == STAGE_COUNT) {
			sendMsg(FINAL_MESSAGE_ID);
		}
		sendMsg(STAGE_MESSAGE_ID);
		despawnNpc(chests.get(finishedStage - STAGE_OFFSET));
	}

	private void sendQuestTimer() {
		instance.doOnAllPlayers(member -> {
			if (member.isOnline()) {
				PacketSendUtility.sendPacket(member,
					new SM_QUEST_ACTION(0, QUEST_ACTION_SECONDS));
			}
		});
	}

	private void removeItems(Player player) {
		Storage storage = player.getInventory();
		for (int itemId : profile().removedItemIds()) {
			storage.decreaseByItemId(itemId, storage.getItemCountByItemId(itemId));
		}
	}
}
