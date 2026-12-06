package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.FactionBattlefieldInstance;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.instancereward.EvergaleCanyonReward;
import com.aionemu.gameserver.model.instance.playerreward.EvergaleCanyonPlayerReward;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.item.ItemService;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

/**
 * 永风峡谷副本事件处理器。
 * Instance event handler for Evergale Canyon.
 *
 * @author Encom
 */

@InstanceID(302350000)
public class EvergaleCanyonInstance extends FactionBattlefieldInstance {
	private static final int WAR_POINTS_ITEM_ID = 186000470;
	private static final int WAR_POINTS_PER_DEATH = 10;
	private static final int CAPTURE_SCORE = 200;
	private static final int CAPTURE_MESSAGE_DELAY_MS = 2000;
	private static final int CAPTURE_SPAWN_DELAY_MS = 2000;
	private static final int FAIRY_HELP_MESSAGE = 1404246;
	private static final int FAIRY_HELP_DELAY_MS = 11000;
	private static final int ELYOS_FLAG_NPC_ID = 835455;
	private static final int ASMODIAN_FLAG_NPC_ID = 835456;
	private static final Map<Integer, CapturePoint> CAPTURE_POINTS = createCapturePoints();

	/**
	 * 单一阵营的占领外观数据。
	 * Presentation values for one faction's capture.
	 */
	private record FactionCapture(int captureNpcId, int flagNpcId, int markerNpcId, int messageId,
		int fairyNpcId) {
	}

	/**
	 * 洞穴精灵的刷新位置与延迟。
	 * Spawn position and delay for a canyon fairy.
	 */
	private record FairySpawn(float x, float y, float z, int delayMs) {
	}

	/**
	 * 一个碎片占领点及其三个可交互对象。
	 * One artifact capture point and its three interactable objects.
	 */
	private record CapturePoint(int neutralNpcId, FactionCapture elyos, FactionCapture asmodian,
		float x, float y, float z, int entityId, List<FairySpawn> fairySpawns) {
	}

	private static Map<Integer, CapturePoint> createCapturePoints() {
		Map<Integer, CapturePoint> points = new HashMap<>();
		List<FairySpawn> northernFairies = List.of(
			new FairySpawn(206.65828f, 450.01440f, 295.48935f, 3000),
			new FairySpawn(193.34024f, 436.78748f, 302.56314f, 5000),
			new FairySpawn(219.44083f, 452.26108f, 295.20300f, 7000),
			new FairySpawn(190.00842f, 448.16849f, 302.56314f, 9000),
			new FairySpawn(223.94318f, 439.94461f, 302.56314f, 11000));
		List<FairySpawn> southernFairies = List.of(
			new FairySpawn(1246.7339f, 405.43893f, 312.49734f, 3000),
			new FairySpawn(1235.1982f, 381.30444f, 312.49734f, 5000),
			new FairySpawn(1240.6429f, 393.54608f, 312.49734f, 7000),
			new FairySpawn(1260.6436f, 399.44736f, 312.49734f, 9000),
			new FairySpawn(1258.8136f, 387.54639f, 312.49734f, 11000),
			new FairySpawn(1246.9137f, 385.63171f, 312.49734f, 13000));
		registerCapturePoint(points, 835210, 835304, 835309, 1404179, 1404180, 835238, 835239,
			744.87201f, 756.45233f, 338.42093f, 6, List.of(), 0);
		registerCapturePoint(points, 835211, 835305, 835310, 1404181, 1404182, 835240, 835241,
			212.27483f, 443.66403f, 294.31482f, 11, northernFairies, 246750);
		registerCapturePoint(points, 835212, 835306, 835311, 1404175, 1404176, 835242, 835243,
			592.07892f, 640.55408f, 324.73904f, 12, List.of(), 0);
		registerCapturePoint(points, 835213, 835307, 835312, 1404177, 1404178, 835244, 835245,
			900.56952f, 637.95612f, 325.18738f, 41, List.of(), 0);
		registerCapturePoint(points, 835214, 835308, 835313, 1404183, 1404184, 835246, 835247,
			1250.4025f, 396.76108f, 309.01529f, 42, southernFairies, 246752);
		return Map.copyOf(points);
	}

	private static void registerCapturePoint(Map<Integer, CapturePoint> points, int neutralNpcId,
		int elyosCaptureNpcId, int asmodianCaptureNpcId, int elyosMessageId, int asmodianMessageId,
		int elyosMarkerNpcId, int asmodianMarkerNpcId, float x, float y, float z, int entityId,
		List<FairySpawn> fairySpawns, int elyosFairyNpcId) {
		FactionCapture elyos = new FactionCapture(elyosCaptureNpcId, ELYOS_FLAG_NPC_ID, elyosMarkerNpcId,
			elyosMessageId, elyosFairyNpcId);
		FactionCapture asmodian = new FactionCapture(asmodianCaptureNpcId, ASMODIAN_FLAG_NPC_ID,
			asmodianMarkerNpcId, asmodianMessageId, elyosFairyNpcId + 1);
		CapturePoint point = new CapturePoint(neutralNpcId, elyos, asmodian, x, y, z, entityId, fairySpawns);
		points.put(neutralNpcId, point);
		points.put(elyosCaptureNpcId, point);
		points.put(asmodianCaptureNpcId, point);
	}

	/**
	 * 门映射 / door map
	 */
	private Map<Integer, StaticDoor> doors;
	/**
	 * 种族 killedcommander / race killed commander
	 */
	private Race commanderKillerFaction = null;
	/**
	 * evergale canyon reward / evergale canyon reward
	 */
	protected EvergaleCanyonReward evergaleCanyonReward;
	/**
	 * evergalecanyon 任务 / evergale canyon task
	 */
	private final List<Future<?>> evergaleCanyonTask = new ArrayList<>();

	public EvergaleCanyonInstance() {
		super(Duration.ofMinutes(30), 10, false);
	}

	/**
	 * 登记延迟任务，供实例销毁时统一取消。
	 * Registers delayed tasks so instance teardown can cancel them.
	 * @param task 调度任务 / scheduled task
	 * @return 同一任务 / the same task
	 */
	@Override
	protected Future<?> trackScheduledTask(final Future<?> task) {
		evergaleCanyonTask.add(task);
		return task;
	}

	protected EvergaleCanyonPlayerReward getPlayerReward(Player player) {
		evergaleCanyonReward.regPlayerReward(player);
		return evergaleCanyonReward.getPlayerReward(player.getObjectId());
	}

	private boolean containPlayer(Integer object) {
		return evergaleCanyonReward.containPlayer(object);
	}

	protected void startInstanceTask() {
		scheduleBattleStart(() -> {
			openBattlefield();
			beginBattle();
			// 传送雕像。 / Teleport Statue.
			sp(835273, 446.27618f, 752.14069f, 334.35410f, (byte) 0, 198, 0, 0, null);
			// 传送雕像。 / Teleport Statue.
			sp(835286, 1050.0051f, 752.30511f, 334.31192f, (byte) 0, 236, 0, 0, null);
			// 传送雕像。 / Teleport Statue.
			sp(835411, 719.26935f, 396.20844f, 305.75839f, (byte) 0, 253, 0, 0, null);
			// 传送雕像。 / Teleport Statue.
			sp(835412, 746.86560f, 850.73126f, 347.88959f, (byte) 0, 65, 10000, 0, null);
			// 传送雕像。 / Teleport Statue.
			sp(835413, 451.62146f, 1079.1924f, 347.28760f, (byte) 0, 55, 15000, 0, null);
			// 传送雕像。 / Teleport Statue.
			sp(835414, 1035.4257f, 1065.4717f, 350.22650f, (byte) 0, 117, 20000, 0, null);
		});
		evergaleCanyonTask.add(ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				// 添加了第 2 阶段的元素。 / An element of the 2nd stage was added.
				sendMsgByRace(1404174, Race.PC_ALL, 0);
				// 马霍特已出现在永恒铁砧。 / Mahot has appeared at the Eon Anvil.
				sendMsgByRace(1404254, Race.PC_ALL, 5000);
				// 达格隆已出现在永恒铁砧。 / Daglon has appeared at the Eternal Anvil.
				sendMsgByRace(1404255, Race.PC_ALL, 10000);
				// 隐秘的凯桑已出现在剩余祭坛。 / Furtive Kaisan has appeared at the remaining altar.
				sendMsgByRace(1404275, Race.PC_ALL, 15000);
				// 腐化的巴加图尔已出现在尤顿花园。 / Corrupt Bagatur has appeared at the Jotun Garden.
				sendMsgByRace(1404276, Race.PC_ALL, 20000);
				sp(246701, 330.9594f, 957.66223f, 353.8341f, (byte) 82, 5000);
				sp(246702, 1185.338f, 957.84283f, 368.1132f, (byte) 111, 10000);
				sp(246703, 743.7306f, 487.89166f, 305.3329f, (byte) 23, 15000);
			}
		}, 120000));
		evergaleCanyonTask.add(ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				// 腐化的巴加图尔已出现在尤顿花园。 / Corrupt Bagatur has appeared at the Jotun Garden.
				sendMsgByRace(1404173, Race.PC_ALL, 0);
				sp(246704, 747.3699f, 1029.9686f, 334.3001f, (byte) 90, 0);
			}
		}, 480000));
		evergaleCanyonTask.add(ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				if (!evergaleCanyonReward.isRewarded()) {
					Race winnerRace = evergaleCanyonReward.getWinnerRaceByScore();
					stopInstance(winnerRace);
				}
			}
		}, 1800000));
	}

	@Override
	protected void stopInstance(Race race) {
		cancelScheduledTasks(evergaleCanyonTask);
		evergaleCanyonReward.setWinnerRace(race);
		evergaleCanyonReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
		reward();
		evergaleCanyonReward.sendPacket(5, null);
	}

	/**
	 * 玩家进入副本时处理。
	 * Handle a player entering the instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(final Player player) {
		if (!containPlayer(player.getObjectId())) {
			evergaleCanyonReward.regPlayerReward(player);
		}
		sendBattlefieldEntry(player);
	}

	/**
	 * 副本创建时初始化逻辑。
	 * Initialize logic when the instance is created.
	 *
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		doors = instance.getDoors();
		evergaleCanyonReward = new EvergaleCanyonReward(mapId, instanceId, instance);
		evergaleCanyonReward.setInstanceScoreType(InstanceScoreType.PREPARING);
		startInstanceTask();
		switch (Rnd.get(1, 2)) {
			case 1:
				spawn(835355, 725.68774f, 575.82648f, 321.44675f, (byte) 0, 105); //Firmly Closed Door.
				spawn(835356, 772.28290f, 614.70581f, 321.89883f, (byte) 0, 389); //Firmly Closed Door.
				break;
			case 2:
				spawn(835356, 725.68774f, 575.82648f, 321.44675f, (byte) 0, 105); //Firmly Closed Door.
				spawn(835355, 772.28290f, 614.70581f, 321.89883f, (byte) 0, 389); //Firmly Closed Door.
				break;
		}
	}

	protected void reward() {
		settleRewards(this::awardEvergaleCanyon);
	}

	private void awardEvergaleCanyon(Player player) {
		EvergaleCanyonPlayerReward playerReward = evergaleCanyonReward.getPlayerReward(player.getObjectId());
		boolean won = player.getRace().equals(evergaleCanyonReward.getWinnerRace());
		var payout = evergaleCanyonReward.recordPointRewards(
			playerReward, won, player.getRace() == commanderKillerFaction);
		playerReward.setCoinIdEternityWar01(186000472);
		playerReward.setBrokenSpinel(188100391);
		if (commanderKillerFaction == player.getRace()) {
			playerReward.setCashMinionContract01(190080008);
			playerReward.setCoinIdEternityWar01(186000472);
			playerReward.setBrokenSpinel(188100391);
			ItemService.addItem(player, 190080008, 1); //cash_minion_contract01.
			ItemService.addItem(player, 186000472, 20); //coin_ideternity_war_01.
			ItemService.addItem(player, 188100391, 1000); //Fragmented Spinel 5.5
		}
		ItemService.addItem(player, 186000472, 10); //coin_ideternity_war_01.
		ItemService.addItem(player, 188100391, 500); //Fragmented Spinel 5.5
		payout.grantTo(player);
	}

	@Override
	protected void beforeEnemyKillScore(Player victim) {
		ItemService.addItem(victim, WAR_POINTS_ITEM_ID, WAR_POINTS_PER_DEATH);
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 *
	 * @param npc NPC / npc
	 */
	@Override
	public void onDie(Npc npc) {
		int point = 0;
		Player mostPlayerDamage = npc.getAggroList().getMostPlayerDamage();
		if (mostPlayerDamage == null) {
			return;
		}
		Race race = mostPlayerDamage.getRace();
		switch (npc.getNpcId()) {
			case 246701: //Mahot.
				if (race.equals(Race.ELYOS)) {
					// 魔族消灭了马霍特。 / The Asmodians eliminated Mahot.
					sendMsgByRace(1404186, Race.ELYOS, 0);
					ItemService.addItem(mostPlayerDamage, WAR_POINTS_ITEM_ID, 200); //战争点数。 / War Points.
				} else if (race.equals(Race.ASMODIANS)) {
					// 天族消灭了马霍特。 / The Elyos eliminated Mahot.
					sendMsgByRace(1404185, Race.ASMODIANS, 0);
					ItemService.addItem(mostPlayerDamage, WAR_POINTS_ITEM_ID, 200); //战争点数。 / War Points.
				}
				// “马霍特”被击杀后每 3 分钟再出现。 / "Mahot" appears every 3min after being killed.
				ThreadPoolManager.getInstance().schedule(new Runnable() {
					/**
					 * 处理 run。
					 * Handle run.
					 */
					@Override
					public void run() {
						// “马霍特”已出现在剩余祭坛。 / "Mahot" has appeared at the remaining altar.
						sendMsgByRace(1404413, Race.PC_ALL, 0);
						spawn(246701, 330.9594f, 957.66223f, 353.8341f, (byte) 82); //Mahot.
					}
				}, 180000);
				break;
			case 246702: //Daglon.
				if (race.equals(Race.ELYOS)) {
					// 魔族消灭了达格隆。 / The Asmodians eliminated Daglon.
					sendMsgByRace(1404188, Race.ELYOS, 0);
					ItemService.addItem(mostPlayerDamage, WAR_POINTS_ITEM_ID, 200); //战争点数。 / War Points.
				} else if (race.equals(Race.ASMODIANS)) {
					// 天族消灭了达格隆。 / The Elyos eliminated Daglon.
					sendMsgByRace(1404187, Race.ASMODIANS, 0);
					ItemService.addItem(mostPlayerDamage, WAR_POINTS_ITEM_ID, 200); //战争点数。 / War Points.
				}
				// “达格隆”被击杀后每 3 分钟再出现。 / "Daglon" appears every 3min after being killed.
				ThreadPoolManager.getInstance().schedule(new Runnable() {
					/**
					 * 处理 run。
					 * Handle run.
					 */
					@Override
					public void run() {
						// “达格隆”已出现在剩余祭坛。 / "Daglon" has appeared at the remaining altar.
						sendMsgByRace(1404414, Race.PC_ALL, 0);
						spawn(246702, 1185.338f, 957.84283f, 368.1132f, (byte) 111); //Daglon.
					}
				}, 180000);
				break;
			case 246703: //Furtive Kaisan.
				if (race.equals(Race.ELYOS)) {
					// 魔族消灭了隐秘的凯桑。 / The Asmodians eliminated Furtive Kaisan.
					sendMsgByRace(1404190, Race.ELYOS, 0);
					ItemService.addItem(mostPlayerDamage, WAR_POINTS_ITEM_ID, 200); //战争点数。 / War Points.
				} else if (race.equals(Race.ASMODIANS)) {
					// 天族消灭了隐秘的凯桑。 / The Elyos eliminated Furtive Kaisan.
					sendMsgByRace(1404189, Race.ASMODIANS, 0);
					ItemService.addItem(mostPlayerDamage, WAR_POINTS_ITEM_ID, 200); //战争点数。 / War Points.
				}
				// “隐秘的凯桑”被击杀后每 3 分钟再出现。 / "Furtive Kaisan" appears every 3min after being killed.
				ThreadPoolManager.getInstance().schedule(new Runnable() {
					/**
					 * 处理 run。
					 * Handle run.
					 */
					@Override
					public void run() {
						// “隐秘的凯桑”已出现在剩余祭坛。 / "Furtive Kaisan" has appeared at the remaining altar.
						sendMsgByRace(1404172, Race.PC_ALL, 0);
						spawn(246703, 743.7306f, 487.89166f, 305.3329f, (byte) 23); //Furtive Kaisan.
					}
				}, 180000);
				break;
			case 246704: //Corrupt Bagatur.
				if (race.equals(Race.ELYOS)) {
					// 魔族消灭了腐化的凯桑。 / The Asmodians eliminated Corrupt Kaisan.
					sendMsgByRace(1404192, Race.ELYOS, 0);
					ItemService.addItem(mostPlayerDamage, WAR_POINTS_ITEM_ID, 200); //战争点数。 / War Points.
				} else if (race.equals(Race.ASMODIANS)) {
					// 天族消灭了腐化的凯桑。 / The Elyos eliminated Corrupt Kaisan.
					sendMsgByRace(1404191, Race.ASMODIANS, 0);
					ItemService.addItem(mostPlayerDamage, WAR_POINTS_ITEM_ID, 200); //战争点数。 / War Points.
				}
				// “腐化的巴加图尔”被击杀后每 8 分钟再出现。 / "Corrupt Bagatur" appears every 8min after being killed.
				ThreadPoolManager.getInstance().schedule(new Runnable() {
					/**
					 * 处理 run。
					 * Handle run.
					 */
					@Override
					public void run() {
						// “腐化的巴加图尔”已出现在尤顿花园。 / "Corrupt Bagatur" has appeared at the Jotun Garden.
						sendMsgByRace(1404173, Race.PC_ALL, 0);
						spawn(246704, 747.3699f, 1029.9686f, 334.3001f, (byte) 90); //Corrupt Bagatur.
					}
				}, 480000);
				break;
			case 246709: //Archon Detachment Captain.
				point = 2000;
				// 天族消灭了执政官分遣队队长。 / The Elyos have eliminated the Archon Detachment Captain.
				sendMsgByRace(1404209, Race.ASMODIANS, 0);
				// 天族消灭了执政官分遣队队长。 / The Elyos have eliminated the Archon Detachment Captain.
				sendMsgByRace(1404365, Race.ASMODIANS, 10000);
				commanderKillerFaction = mostPlayerDamage.getRace();
				ItemService.addItem(mostPlayerDamage, WAR_POINTS_ITEM_ID, 500); //战争点数。 / War Points.
				break;
			case 246714: //Guardian Detachment Captain.
				point = 2000;
				// 魔族消灭了守护者分遣队队长。 / The Asmodians have eliminated the Guardian Detachment Captain.
				sendMsgByRace(1404210, Race.ELYOS, 0);
				// 魔族消灭了守护者分遣队队长。 / The Asmodians have eliminated the Guardian Detachment Captain.
				sendMsgByRace(1404366, Race.ELYOS, 10000);
				commanderKillerFaction = mostPlayerDamage.getRace();
				ItemService.addItem(mostPlayerDamage, WAR_POINTS_ITEM_ID, 500); //战争点数。 / War Points.
				break;
		}
		updateScore(mostPlayerDamage, npc, point, false);
	}

	/**
	 * 玩家对 NPC 使用物品完成时处理。
	 * Handle item-use finish on an NPC.
	 *
	 * @param player 玩家 / player
	 * @param npc    NPC / npc
	 */
	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		CapturePoint capturePoint = CAPTURE_POINTS.get(npc.getNpcId());
		if (capturePoint == null) {
			return;
		}
		despawnNpc(npc);
		if (player.getRace() != Race.ELYOS && player.getRace() != Race.ASMODIANS) {
			return;
		}
		boolean elyos = player.getRace() == Race.ELYOS;
		FactionCapture capture = elyos ? capturePoint.elyos() : capturePoint.asmodian();
		if (npc.getNpcId() != capturePoint.neutralNpcId()) {
			deleteNpc(elyos ? ASMODIAN_FLAG_NPC_ID : ELYOS_FLAG_NPC_ID);
		}
		sendMsgByRace(capture.messageId(), Race.PC_ALL, CAPTURE_MESSAGE_DELAY_MS);
		if (!capturePoint.fairySpawns().isEmpty()) {
			spawnFairyHelp(capture.fairyNpcId(), capturePoint.fairySpawns());
		}
		spawnCaptureObjects(capture, capturePoint);
		updateScore(player, npc, CAPTURE_SCORE, false);
	}

	/**
	 * 在洞穴内刷新阵营精灵并播报求助。
	 * Spawns the faction's cave fairies and announces their request for help.
	 */
	private void spawnFairyHelp(int fairyNpcId, List<FairySpawn> fairySpawns) {
		// 精灵艾尔布在洞穴内请求帮助。 / The fairy Elb is requesting help from inside the cave.
		sendMsgByRace(FAIRY_HELP_MESSAGE, Race.PC_ALL, FAIRY_HELP_DELAY_MS);
		for (FairySpawn fairy : fairySpawns) {
			sp(fairyNpcId, fairy.x(), fairy.y(), fairy.z(), (byte) 0, fairy.delayMs());
		}
	}

	/**
	 * 刷新占领对象的本体、阵营旗帜和地图标记。
	 * Spawns the capture object together with its faction flag and map marker.
	 */
	private void spawnCaptureObjects(FactionCapture capture, CapturePoint capturePoint) {
		sp(capture.captureNpcId(), capturePoint.x(), capturePoint.y(), capturePoint.z(), (byte) 0,
			capturePoint.entityId(), CAPTURE_SPAWN_DELAY_MS, 0, null);
		sp(capture.flagNpcId(), capturePoint.x(), capturePoint.y(), capturePoint.z(), (byte) 0,
			0, CAPTURE_SPAWN_DELAY_MS, 0, null);
		sp(capture.markerNpcId(), capturePoint.x(), capturePoint.y(), capturePoint.z(), (byte) 0,
			0, CAPTURE_SPAWN_DELAY_MS, 0, null);
	}

	private void deleteNpc(int npcId) {
		if (getNpc(npcId) != null) {
			getNpc(npcId).getController().onDelete();
		}
	}

	/**
	 * 副本销毁时清理资源。
	 * Clean up resources when the instance is destroyed.
	 */
	@Override
	public void onInstanceDestroy() {
		isInstanceDestroyed = true;
		evergaleCanyonReward.clear();
		cancelScheduledTasks(evergaleCanyonTask);
		doors.clear();
	}

	protected void openFirstDoors() {
		openDoor(352);
		openDoor(507);
	}

	protected void openDoor(int doorId) {
		StaticDoor door = doors.get(doorId);
		if (door != null) {
			door.setOpen(true);
		}
	}

	/**
	 * 返回本副本奖励对象。
	 * Return this instance's reward object.
	 *
	 * @return 结果 / result
	 */
	@Override
	public EvergaleCanyonReward getInstanceReward() {
		return evergaleCanyonReward;
	}

	/**
	 * 玩家请求退出副本时处理。
	 * Handle a player exit request.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onExitInstance(Player player) {
		TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
	}

	/**
	 * 玩家离开副本时处理。
	 * Handle a player leaving the instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onLeaveInstance(Player player) {
		//“玩家名”已离开战斗。 / "Player Name" has left the battle.
		PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400255, player.getName()));
		EvergaleCanyonPlayerReward playerReward = evergaleCanyonReward.getPlayerReward(player.getObjectId());
		playerReward.endBoostMoraleEffect(player);
	}

	/**
	 * 玩家登录到该副本时处理。
	 * Handle a player logging into this instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogin(Player player) {
		evergaleCanyonReward.sendPacket(10, player.getObjectId());
	}
}
