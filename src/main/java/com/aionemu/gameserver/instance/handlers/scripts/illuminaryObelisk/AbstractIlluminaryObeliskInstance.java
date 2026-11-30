package com.aionemu.gameserver.instance.handlers.scripts.illuminaryObelisk;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai2.AIState;
import com.aionemu.gameserver.ai2.AbstractAI;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.items.storage.Storage;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_PLAY_MOVIE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Future;

/**
 * 辉耀方尖碑副本的共享事件处理器。
 * Shared event handler for the Illuminary Obelisk instances.
 * <p>
 * 普通模式与地狱模式只在怪物模板、Boss 模板和两条播报消息上不同；区域、坐标、阶段与刷怪节奏完全一致。
 * The normal and infernal modes differ only in the mob template base, the boss template and two announcement messages;
 * their areas, coordinates, stages and spawn cadence are identical.
 *
 * @author Encom
 */
public abstract class AbstractIlluminaryObeliskInstance extends GeneralInstanceHandler
{
	/** 单个刷怪点 / A single spawn point */
	protected record SpawnPoint(float x, float y, float z, byte heading)
	{
	}

	/** 模式差异数据 / Per-mode values */
	protected record ObeliskVariant(int mobWaveBase, int bossNpcId, int shieldCollapsedMessageId,
		int teleporterDestroyedMessageId)
	{
	}

	/** 单个护盾区域数据 / Data for one shield area */
	protected record ShieldArea(int generatorNpcId, int gateNpcId, int gateEntityId, List<Integer> chargeNpcIds,
		int gateMessageId, int generatorDestroyedMessageId, SpawnPoint gateSpawn, SpawnPoint chargeSpawn,
		SpawnPoint generatorRespawn, List<SpawnPoint> waveSpawns)
	{
	}

	/** 区域任务的单个阶段 / One stage of an area task */
	private record Stage(long delayMillis, int shieldPhase, int chargeIndex, boolean announce, boolean seal)
	{
	}

	private static final List<ShieldArea> SHIELD_AREAS = List.of(
		// 东部 / East.
		new ShieldArea(702010, 702014, 60, List.of(702218, 702219, 702220), 1402224, 1402139,
			new SpawnPoint(255.7926f, 338.22058f, 325.56473f, (byte) 0),
			new SpawnPoint(255.56438f, 297.59488f, 321.39154f, (byte) 29),
			new SpawnPoint(255.47392f, 293.56177f, 321.18497f, (byte) 89),
			List.of(new SpawnPoint(252.24573f, 333.1747f, 325.59268f, (byte) 90),
				new SpawnPoint(254.23112f, 333.21808f, 325.49332f, (byte) 90),
				new SpawnPoint(258.46628f, 333.40833f, 325.51834f, (byte) 90),
				new SpawnPoint(256.2306f, 333.3805f, 325.49332f, (byte) 90),
				new SpawnPoint(259.83197f, 333.34024f, 325.64847f, (byte) 90))),
		// 西部 / West.
		new ShieldArea(702011, 702015, 18, List.of(702221, 702222, 702223), 1402225, 1402140,
			new SpawnPoint(255.7034f, 171.83853f, 325.81653f, (byte) 0),
			new SpawnPoint(255.38777f, 212.00926f, 321.37292f, (byte) 90),
			new SpawnPoint(255.55742f, 216.03549f, 321.21344f, (byte) 30),
			List.of(new SpawnPoint(258.78595f, 176.05591f, 325.59268f, (byte) 30),
				new SpawnPoint(257.29633f, 176.01747f, 325.55893f, (byte) 30),
				new SpawnPoint(253.48524f, 175.99721f, 325.49332f, (byte) 30),
				new SpawnPoint(255.67467f, 176.00883f, 325.49332f, (byte) 30),
				new SpawnPoint(251.44252f, 175.98637f, 325.64847f, (byte) 30))),
		// 南部 / South.
		new ShieldArea(702012, 702016, 34, List.of(702224, 702225, 702226), 1402226, 1402141,
			new SpawnPoint(343.12021f, 254.10585f, 291.62302f, (byte) 0),
			new SpawnPoint(298.13452f, 254.48087f, 295.93027f, (byte) 119),
			new SpawnPoint(294.20718f, 254.60352f, 295.7729f, (byte) 60),
			List.of(new SpawnPoint(336.21823f, 258.05798f, 292.4295f, (byte) 60),
				new SpawnPoint(336.28296f, 256.22827f, 292.3325f, (byte) 60),
				new SpawnPoint(336.35062f, 252.48618f, 292.33862f, (byte) 60),
				new SpawnPoint(336.3128f, 254.57924f, 292.33252f, (byte) 60),
				new SpawnPoint(336.38608f, 250.51807f, 292.46326f, (byte) 60))),
		// 北部 / North.
		new ShieldArea(702013, 702017, 17, List.of(702227, 702228, 702229), 1402227, 1402142,
			new SpawnPoint(169.55626f, 254.52907f, 293.04276f, (byte) 0),
			new SpawnPoint(212.96484f, 254.4526f, 295.90784f, (byte) 60),
			new SpawnPoint(216.97739f, 254.4616f, 295.77353f, (byte) 0),
			List.of(new SpawnPoint(176.56479f, 251.09068f, 292.42026f, (byte) 119),
				new SpawnPoint(176.4995f, 252.93555f, 292.3325f, (byte) 0),
				new SpawnPoint(176.41188f, 257.24088f, 292.3325f, (byte) 0),
				new SpawnPoint(176.4588f, 254.93521f, 292.33252f, (byte) 0),
				new SpawnPoint(176.37492f, 259.05646f, 292.55435f, (byte) 0))));

	private static final List<Stage> STAGES = List.of(
		new Stage(120000L, 2, 0, true, false),
		new Stage(240000L, 3, 1, true, false),
		new Stage(360000L, 4, -1, true, false),
		new Stage(480000L, 0, 2, false, true));

	/** 开始时间 / start time */
	private long startTime;
	/** 视频种族 / video race */
	private Race videoRace;
	/** illuminary wave / illuminary wave */
	private int illuminaryWave;
	/** 副本计时器 / instance timer */
	private Future<?> instanceTimer;
	/** 每个区域最近一次护盾波次任务 / Latest shield-wave task of each area and phase */
	private final Future<?>[][] waveTasks = new Future<?>[SHIELD_AREAS.size()][4];
	/** 每个区域的阶段任务 / Stage tasks of each area */
	private final List<List<Future<?>>> regionTasks = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
		new ArrayList<>());
	/** 门映射 / door map */
	private Map<Integer, StaticDoor> doors;
	/** 已播放动画集合 / played-movie set */
	private final List<Integer> movies = new ArrayList<>();

	/**
	 * 返回当前模式的差异数据。
	 * Return the values that differ between the two modes.
	 * @return 模式差异数据 / per-mode values
	 */
	protected abstract ObeliskVariant variant();

	/**
	 * 返回护盾区域数据。
	 * Return the shield-area data.
	 * @return 按东、西、南、北排列的区域 / areas ordered east, west, south and north
	 */
	protected List<ShieldArea> shieldAreas() {
		return SHIELD_AREAS;
	}

	/**
	 * 奖励：成功捕获 Boss 后有几率获得神话翅膀，箱子为所有成员掉落。
	 * Reward: after the boss is captured, boxes drop for all members and the wings only for one group member.
	 */
	@Override
	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		int index = dropItems.size() + 1;
		switch (npcId) {
			case 702018: // Supply Box.
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId,
							188053789, 1)); // 大型烙印之石支援包 / Major Stigma Support Bundle.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId,
							188053083, 1)); // 淬炼溶液箱 / Tempering Solution Chest.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId,
							188053100, 1)); // Pure Dynatoum's Equipment Crux Box.
					}
					switch (Rnd.get(1, 2)) {
						case 1:
							dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId,
								188052830, 1)); // Dynatoum's Brazen Weapon Box.
							break;
						case 2:
							dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId,
								188052831, 1)); // Dynatoum's Brazen Armor Box.
							break;
					}
				}
				break;
			case 702658: // Abbey Box.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 188053579, 1));
				break;
			case 702659: // Noble Abbey Box.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 188053580, 1));
				break;
			case 730884: // Flourishing Idium.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 164000289, 3));
				break;
			case 730885: // Danuar Cannonballs.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 164000290, 3));
				break;
			default:
				break;
		}
	}

	/**
	 * 副本创建时初始化逻辑。
	 * Initialize logic when the instance is created.
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		doors = instance.getDoors();
	}

	private void startIlluminaryTimer() {
		sendMessage(1402129, 60 * 1000);
		sendMessage(1402130, 5 * 60 * 1000);
		sendMessage(1402131, 10 * 60 * 1000);
		sendMessage(1402132, 15 * 60 * 1000);
		sendMessage(1402133, 20 * 60 * 1000);
		sendMessage(1402134, 25 * 60 * 1000);
		sendMessage(1402235, 29 * 60 * 1000);
		sendMessage(variant().shieldCollapsedMessageId(), 30 * 60 * 1000);
		sendMessage(variant().teleporterDestroyedMessageId(), 31 * 60 * 1000);
	}

	/**
	 * 玩家进入副本时处理。
	 * Handle a player entering the instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(Player player) {
		// 原实现刻意在进入时再次调用 onInstanceCreate，保留该顺序。 / The original implementation deliberately re-runs this.
		super.onInstanceCreate(instance);
		if (instanceTimer == null) {
			startTime = System.currentTimeMillis();
			instanceTimer = ThreadPoolManager.getInstance().schedule(() -> {
				startIlluminaryTimer();
				doors.get(129).setOpen(true);
			}, 30000);
		}
		int illuminaryVideo = videoRace == Race.ASMODIANS ? 895 : 894;
		PacketSendUtility.sendPacket(player, new SM_PLAY_MOVIE(0, illuminaryVideo));
	}

	/**
	 * 护盾单元：充能后刷新一波怪物，保护发生器直到第三阶段。
	 * Shield units: charging spawns a wave of monsters; protect the generator up to phase three.
	 */
	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		int npcId = npc.getNpcId();
		if (npcId >= 702010 && npcId <= 702013) {
			int areaIndex = npcId - 702010;
			ShieldArea area = shieldAreas().get(areaIndex);
			if (player.getInventory().decreaseByItemId(164000289, 3)) {
				startRegionTask(areaIndex);
				startShieldWave(areaIndex, 1);
				sendMsgByRace(area.gateMessageId(), Race.PC_ALL, 1000);
				spawn(area.gateNpcId(), area.gateSpawn().x(), area.gateSpawn().y(), area.gateSpawn().z(),
					area.gateSpawn().heading(), area.gateEntityId());
			} else {
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402211));
			}
			return;
		}
		switch (npcId) {
			case 730886: // Shield Control Room Teleporter.
				instance.doOnAllPlayers(playerInside -> {
					if (playerInside.isOnline()) {
						illuminaryToDynatoum(playerInside);
					}
				});
				break;
			case 702009: // Danuar Cannon.
			case 702021: // Danuar Cannon.
			case 702022: // Danuar Cannon.
			case 702023: // Danuar Cannon.
				despawnNpc(npc);
				SkillEngine.getInstance().getSkill(npc, 21511, 60, player).useNoAnimationSkill();
				break;
			default:
				break;
		}
	}

	/**
	 * 若护盾发生器被摧毁，须从第一阶段重新开始。
	 * If a shield generator is destroyed, its area must restart from phase one.
	 */
	@Override
	public void onDie(Npc npc) {
		int templateId = npc.getObjectTemplate().getTemplateId();
		for (int areaIndex = 0; areaIndex < shieldAreas().size(); areaIndex++) {
			ShieldArea area = shieldAreas().get(areaIndex);
			if (templateId == area.generatorNpcId()) {
				despawnNpc(npc);
				stopInstanceTask(areaIndex);
				deleteNpc(area.gateNpcId());
				for (int chargeNpcId : area.chargeNpcIds()) {
					deleteNpc(chargeNpcId);
				}
				for (int mobId = variant().mobWaveBase(); mobId < variant().mobWaveBase() + 15; mobId++) {
					killNpc(getNpcs(mobId));
				}
				sendMsgByRace(area.generatorDestroyedMessageId(), Race.PC_ALL, 0);
				SpawnPoint respawn = area.generatorRespawn();
				ThreadPoolManager.getInstance().schedule(() -> spawn(area.generatorNpcId(), respawn.x(), respawn.y(),
					respawn.z(), respawn.heading()), 10000);
				return;
			}
		}
		int mobWaveBase = variant().mobWaveBase();
		if (templateId >= mobWaveBase && templateId < mobWaveBase + 15) {
			despawnNpc(npc);
			return;
		}
		if (templateId == variant().bossNpcId()) {
			despawnNpc(npc);
			spawn(702018, 258.84213f, 251.32626f, 455.12192f, (byte) 105); // Supply Box.
			spawn(730905, 255.36038f, 254.56577f, 455.12015f, (byte) 105); // Illuminary Obelisk Exit.
		}
	}

	private void startRegionTask(int areaIndex) {
		ShieldArea area = shieldAreas().get(areaIndex);
		List<Future<?>> tasks = regionTasks.get(areaIndex);
		for (int stageIndex = 0; stageIndex < STAGES.size(); stageIndex++) {
			Stage stage = STAGES.get(stageIndex);
			int waveIndex = stageIndex;
			tasks.add(ThreadPoolManager.getInstance().schedule(() -> {
				if (stage.shieldPhase() > 0) {
					startShieldWave(areaIndex, stage.shieldPhase());
					cancelWave(areaIndex, waveIndex);
				}
				if (stage.announce()) {
					sendMsgByRace(1402832, Race.PC_ALL, 0);
					sendMsgByRace(1402833, Race.PC_ALL, 30000);
				}
				if (stage.chargeIndex() >= 0) {
					SpawnPoint charge = area.chargeSpawn();
					spawn(area.chargeNpcIds().get(stage.chargeIndex()), charge.x(), charge.y(), charge.z(), charge.heading());
				}
				if (stage.seal()) {
					instance.doOnAllPlayers(player -> {
						illuminaryWave++;
						stopInstance(areaIndex);
						cancelWave(areaIndex, 3);
					});
				}
			}, stage.delayMillis()));
		}
	}

	/**
	 * 按阶段刷新两批怪物：1 秒后第一批，30 秒后第二批。
	 * Spawn two mob batches per phase: the first after one second and the second after thirty seconds.
	 * @param areaIndex 区域索引 / area index
	 * @param phase 护盾阶段（1-4） / shield phase (1-4)
	 */
	private void startShieldWave(int areaIndex, int phase) {
		int firstOffset = switch (phase) {
			case 1, 4 -> 0;
			case 2 -> 10;
			case 3 -> 5;
			default -> throw new IllegalArgumentException("Unsupported shield phase: " + phase);
		};
		int secondOffset = switch (phase) {
			case 1, 4 -> 5;
			case 2 -> 0;
			case 3 -> 10;
			default -> throw new IllegalArgumentException("Unsupported shield phase: " + phase);
		};
		waveTasks[areaIndex][phase - 1] = ThreadPoolManager.getInstance()
			.schedule(() -> spawnWave(areaIndex, variant().mobWaveBase() + firstOffset), 1000);
		// 第二批覆盖第一批引用，首批因此不可取消；保持原实现的行为。 / The second batch overwrites the first reference.
		waveTasks[areaIndex][phase - 1] = ThreadPoolManager.getInstance()
			.schedule(() -> spawnWave(areaIndex, variant().mobWaveBase() + secondOffset), 30000);
	}

	private void spawnWave(int areaIndex, int firstMobId) {
		ShieldArea area = shieldAreas().get(areaIndex);
		for (int i = 0; i < area.waveSpawns().size(); i++) {
			SpawnPoint point = area.waveSpawns().get(i);
			rushIlluminary((Npc) spawn(firstMobId + i, point.x(), point.y(), point.z(), point.heading()));
		}
	}

	private void cancelWave(int areaIndex, int phaseIndex) {
		Future<?> task = waveTasks[areaIndex][phaseIndex];
		if (task != null) {
			task.cancel(true);
		}
	}

	private void rushIlluminary(Npc npc) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed) {
				for (Player player : instance.getPlayersInside()) {
					npc.setTarget(player);
					((AbstractAI) npc.getAi2()).setStateIfNot(AIState.WALKING);
					npc.setState(1);
					npc.getMoveController().moveToTargetObject();
					PacketSendUtility.broadcastPacket(npc,
						new SM_EMOTION(npc, EmotionType.START_EMOTE2, 0, npc.getObjectId()));
				}
			}
		}, 1000);
	}

	/**
	 * 四个区域全部充能后开启最终通路。
	 * Open the final passage once all four areas are fully charged.
	 */
	private void shieldControl() {
		if (illuminaryWave != 4) {
			return;
		}
		for (ShieldArea area : shieldAreas()) {
			deleteNpc(area.generatorNpcId());
		}
		for (ShieldArea area : shieldAreas()) {
			deleteNpc(area.gateNpcId());
		}
		sendMsgByRace(1402202, Race.PC_ALL, 0);
		sendMsgByRace(1403146, Race.PC_ALL, 10000);
		spawn(702217, 255.31036f, 254.66649f, 455.12018f, (byte) 91);
		spawn(702287, 255.1359f, 254.21944f, 337.96027f, (byte) 109);
		for (ShieldArea area : shieldAreas()) {
			SpawnPoint respawn = area.generatorRespawn();
			spawn(730886, respawn.x(), respawn.y(), respawn.z(), respawn.heading());
		}
	}

	private void illuminaryToDynatoum(Player player) {
		teleport(player, 266.04742f, 244.20813f, 455.17575f, (byte) 45);
	}

	private void teleport(Player player, float x, float y, float z, byte heading) {
		TeleportService2.teleportTo(player, mapId, instanceId, x, y, z, heading);
	}

	private void stopInstance(int areaIndex) {
		shieldControl();
		stopInstanceTask(areaIndex);
	}

	/**
	 * 玩家离开副本时处理。
	 * Handle a player leaving the instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onLeaveInstance(Player player) {
		removeItems(player);
	}

	/**
	 * 玩家从该副本登出时处理。
	 * Handle a player logging out from this instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogOut(Player player) {
		removeItems(player);
	}

	private void removeItems(Player player) {
		Storage storage = player.getInventory();
		storage.decreaseByItemId(164000289, storage.getItemCountByItemId(164000289));
		storage.decreaseByItemId(164000290, storage.getItemCountByItemId(164000290));
	}

	/**
	 * 副本销毁时清理资源。
	 * Clean up resources when the instance is destroyed.
	 */
	@Override
	public void onInstanceDestroy() {
		for (int areaIndex = 0; areaIndex < shieldAreas().size(); areaIndex++) {
			stopInstanceTask(areaIndex);
		}
		isInstanceDestroyed = true;
		doors.clear();
		movies.clear();
	}

	private void stopInstanceTask(int areaIndex) {
		for (Future<?> task : regionTasks.get(areaIndex)) {
			if (task != null) {
				task.cancel(true);
			}
		}
	}

	private void deleteNpc(int npcId) {
		if (getNpc(npcId) != null) {
			getNpc(npcId).getController().onDelete();
		}
	}

	private void killNpc(List<Npc> npcs) {
		for (Npc npc : npcs) {
			npc.getController().die();
		}
	}

	/**
	 * 玩家请求退出副本时处理。
	 * Handle a player exit request.
	 * @param player 玩家 / player
	 */
	@Override
	public void onExitInstance(Player player) {
		TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
	}
}
