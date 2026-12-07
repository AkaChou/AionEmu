package com.aionemu.gameserver.instance.handlers.scripts.event;

import com.aionemu.gameserver.controllers.effect.PlayerEffectController;
import com.aionemu.gameserver.instance.handlers.TimedScoreInstance;
import com.aionemu.gameserver.model.DescriptionId;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.gameobjects.player.RewardType;
import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.instancereward.IDEventDefReward;
import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;
import com.aionemu.gameserver.model.instance.playerreward.IDEventDefPlayerReward;
import com.aionemu.gameserver.model.items.storage.Storage;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.abyss.AbyssPointsService;
import com.aionemu.gameserver.services.item.ItemService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;
import java.util.function.Consumer;

/**
 * 两张活动防御地图共用的刷怪、计分与奖励流程。
 * Shared spawns, scoring and rewards for both event defense maps.
 *
 * @author Encom
 */

abstract class EventDefenseInstance extends TimedScoreInstance<IDEventDefReward> {
	private static final String DEFENSE_WALKER = "IDEVENT_Def_1";
	private static final int PREPARATION_DELAY_MS = 60_000;
	private static final int BATTLE_DURATION_MS = 1_200_000;
	private static final int WAR_POINTS_ITEM_ID = 186000470;
	private static final int PRISON_KEY_ITEM_ID = 186000495;
	private static final int ENTRANCE_DOOR_ID = 57;
	private static final int VAMPIRE_KILLS_TO_END_WAVE = 4;
	private static final int WAVE_INTERVAL_MS = 30_000;

	/**
	 * 开始时间 / start time
	 */
	private long battleStartedAtMs;
	/**
	 * 技能种族 / skill race
	 */
	private Race skillRace;
	private Future<?> firstWaveTask;
	private Future<?> secondWaveTask;
	private Future<?> thirdWaveTask;
	private Future<?> bossSpawnTask;
	private int firstWaveVampireKills;
	private int secondWaveVampireKills;
	private int thirdWaveVampireKills;
	/**
	 * 门映射 / door map
	 */
	private Map<Integer, StaticDoor> doors;
	private final List<Future<?>> scheduledTasks = new ArrayList<>();
	/**
	 * 登记延迟任务，供实例销毁时统一取消。
	 * Registers delayed tasks so instance teardown can cancel them.
	 * @param task 调度任务 / scheduled task
	 * @return 同一任务 / the same task
	 */
	@Override
	protected Future<?> trackScheduledTask(final Future<?> task) {
		scheduledTasks.add(task);
		return task;
	}

	/**
	 * 返回玩家奖励记录。
	 * Return the player's reward record.
	 *
	 * @param object 玩家对象 ID / player object id
	 * @return 玩家奖励记录 / player reward record
	 */

	protected IDEventDefPlayerReward getPlayerReward(Integer object) {
		return (IDEventDefPlayerReward) instanceReward.getPlayerReward(object);
	}

	/**
	 * 处理 addPlayerReward。
	 * Handle addPlayerReward.
	 *
	 * @param player 玩家 / player
	 */
	protected void addPlayerReward(Player player) {
		instanceReward.addPlayerReward(new IDEventDefPlayerReward(player.getObjectId()));
	}

	/**
	 * 返回本副本奖励对象。
	 * Return this instance's reward object.
	 *
	 * @return 副本奖励对象 / instance reward object
	 */
	@Override
	public InstanceReward<?> getInstanceReward() {
		return instanceReward;
	}

	private void removeItems(Player player) {
		Storage storage = player.getInventory();
		storage.decreaseByItemId(WAR_POINTS_ITEM_ID, storage.getItemCountByItemId(WAR_POINTS_ITEM_ID)); //战争点数。 / War Points.
		storage.decreaseByItemId(PRISON_KEY_ITEM_ID, storage.getItemCountByItemId(PRISON_KEY_ITEM_ID)); //Key.
	}

	/**
	 * 玩家对 NPC 使用物品完成时处理。
	 * Handle item-use finish on an NPC.
	 *
	 * @param player 玩家 / player
	 * @param npc    目标 NPC / target NPC
	 */
	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		switch (npc.getNpcId()) {
			case 703473: //IDEVENT_SWSwitch_01a.
				despawnNpc(npc);
				spawnPrototype();
				scheduleFirstDefenseWave();
				sendMsg("[START]: Wave <1/4>");
				// 第 1 波。 / Wave 1.
				sendMsgByRace(1404504, Race.PC_ALL, 0);
				break;
			case 703474: //IDEVENT_SWSwitch_02a.
				despawnNpc(npc);
				scheduleSecondDefenseWave();
				firstWaveTask.cancel(true);
				sendMsg("[START]: Wave <2/4>");
				// 2     ?.
				sendMsgByRace(1404505, Race.PC_ALL, 0);
				break;
			case 703475: //IDEVENT_SWSwitch_03a.
				despawnNpc(npc);
				scheduleThirdDefenseWave();
				secondWaveTask.cancel(true);
				sendMsg("[START]: Wave <3/4>");
				// 3     ?.
				sendMsgByRace(1404506, Race.PC_ALL, 0);
				break;
			// 5. 击杀最终 Boss：共有多级控制单元。 / 5. Kill The Final Boss Monster: multiple control-unit stages appear.
			case 703476: //IDEVENT_SWSwitch_04a.
				despawnNpc(npc);
				scheduleDefenseBoss();
				thirdWaveTask.cancel(true);
				sendMsg("[START]: Wave <4/4>");
				// ？？？ III / ??? III
				sendMsgByRace(1404507, Race.PC_ALL, 0);
				break;
			case 836149: //IDEvent_Def_In_Door.
				if (player.getInventory().decreaseByItemId(PRISON_KEY_ITEM_ID, 1)) {
					killNpc(getNpcs(836149));
				} else {
					// 需要钥匙才能开门。 / A key is required to open the door.
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1404524));
				}
				break;
		}
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 *
	 * @param npc 死亡的 NPC / dead NPC
	 */
	@Override
	public void onDie(Npc npc) {
		int points = 0;
		Player player = npc.getAggroList().getMostPlayerDamage();
		switch (npc.getObjectTemplate().getTemplateId()) {
			case 248502: //IDEvent_Def_ZombieVampireD_65_1st.
				points = 600;
				firstWaveVampireKills++;
				if (firstWaveVampireKills == VAMPIRE_KILLS_TO_END_WAVE) {
					deleteNpc(703473);
					firstWaveTask.cancel(true);
					sendMsg("[START]: Wave 1 End");
					// 第 2 波。 / Wave 2.
					sendMsgByRace(1404508, Race.PC_ALL, 0);
					spawn(703474, 230.04181f, 206.23842f, 160.28148f, (byte) 30);
				}
				break;
			case 248512: //IDEvent_Def_ZombieVampireD_65_2nd.
				points = 600;
				secondWaveVampireKills++;
				if (secondWaveVampireKills == VAMPIRE_KILLS_TO_END_WAVE) {
					deleteNpc(703474);
					secondWaveTask.cancel(true);
					sendMsg("[START]: Wave 2 End");
					// 第 3 波。 / Wave 3.
					sendMsgByRace(1404509, Race.PC_ALL, 0);
					spawn(703475, 230.04181f, 206.23842f, 160.28148f, (byte) 30);
				}
				break;
			case 248522: //IDEvent_Def_ZombieVampireD_65_3rd.
				points = 600;
				thirdWaveVampireKills++;
				if (thirdWaveVampireKills == VAMPIRE_KILLS_TO_END_WAVE) {
					deleteNpc(703475);
					thirdWaveTask.cancel(true);
					sendMsg("[START]: Wave 3 End");
					// 第 4 波。 / Wave 4.
					sendMsgByRace(1404510, Race.PC_ALL, 0);
					spawn(703476, 230.04181f, 206.23842f, 160.28148f, (byte) 30);
				}
				break;
			case 248495:
			case 248496:
			case 248497:
			case 248498:
			case 248499:
			case 248500:
			case 248501:
			case 248503:
			case 248504:
			case 248505:
			case 248506:
			case 248507:
			case 248508:
			case 248509:
			case 248510:
			case 248511:
			case 248513:
			case 248514:
			case 248515:
			case 248516:
			case 248517:
			case 248518:
			case 248519:
			case 248520:
			case 248521:
			case 248523:
			case 248524:
				points = 600;
				break;
			case 248923: //IDEvent_Def_MutantBeast_65.
				// 无玩家归属时跳过玩家奖励，不影响波次推进与实例计分。
				// Without a player attribution the reward is skipped; wave progression and instance scoring are unaffected.
				if (player != null) {
					ItemService.addItem(player, WAR_POINTS_ITEM_ID, 50); //战争点数。 / War Points.
				}
				break;
			case 248525:
				points = 500000;
				ThreadPoolManager.getInstance().schedule(new Runnable() {
					/**
					 * 处理 run。
					 * Handle run.
					 */
					@Override
					public void run() {
						instance.doOnAllPlayers(member -> {
							stopInstance(member);
							bossSpawnTask.cancel(true);
						});
					}
				}, 5000);
				break;
			case 246352:
				if (player != null) {
					player.getCommonData().addExp(50000, RewardType.QUEST);
				}
				break;
		}
		if (instanceReward.getInstanceScoreType().isStartProgress()) {
			instanceReward.addNpcKill();
			instanceReward.addPoints(points);
			sendPacket(npc.getObjectTemplate().getNameId(), points);
		}
	}

	private void scheduleFirstDefenseWave() {
		scheduleWaves(task -> firstWaveTask = task,
			formation((byte) 89, 248495, 248496, 248497, 248498, 248499, 248500),
			formation((byte) 90, 248501, 248502, 248503, 248504, 248495, 248496),
			formation((byte) 90, 248497, 248498, 248499, 248500, 248501, 248502));
	}

	private void scheduleSecondDefenseWave() {
		scheduleWaves(task -> secondWaveTask = task,
			formation((byte) 90, 248505, 248506, 248507, 248508, 248509, 248510),
			formation((byte) 90, 248511, 248512, 248513, 248514, 248505, 248506),
			formation((byte) 90, 248507, 248508, 248509, 248510, 248511, 248512));
	}

	private void scheduleThirdDefenseWave() {
		scheduleWaves(task -> thirdWaveTask = task,
			formation((byte) 90, 248515, 248516, 248517, 248518, 248519, 248520),
			formation((byte) 90, 248521, 248522, 248523, 248524, 248515, 248516),
			formation((byte) 90, 248517, 248518, 248519, 248520, 248521, 248522));
	}

	private void scheduleWaves(Consumer<Future<?>> track, Runnable opening, Runnable reinforcements, Runnable lastWave) {
		track.accept(ThreadPoolManager.getInstance().schedule(opening, 1_000));
		track.accept(ThreadPoolManager.getInstance().schedule(reinforcements, WAVE_INTERVAL_MS));
		track.accept(ThreadPoolManager.getInstance().schedule(reinforcements, 2 * WAVE_INTERVAL_MS));
		track.accept(ThreadPoolManager.getInstance().schedule(lastWave, 3 * WAVE_INTERVAL_MS));
		track.accept(ThreadPoolManager.getInstance().schedule(lastWave, 4 * WAVE_INTERVAL_MS));
	}

	private Runnable formation(byte firstHeading, int first, int second, int third, int fourth, int fifth, int sixth) {
		return () -> {
			sp(first, 222.78767f, 276.12140f, 160.4131f, firstHeading, 1000, DEFENSE_WALKER);
			sp(second, 225.05133f, 275.86157f, 160.3114f, (byte) 89, 1500, DEFENSE_WALKER);
			sp(third, 227.54712f, 275.85287f, 160.3114f, (byte) 89, 2000, DEFENSE_WALKER);
			sp(fourth, 229.59123f, 275.84586f, 160.3114f, (byte) 89, 2500, DEFENSE_WALKER);
			sp(fifth, 232.00526f, 275.83752f, 160.3114f, (byte) 89, 3000, DEFENSE_WALKER);
			sp(sixth, 234.10661f, 275.83023f, 160.3114f, (byte) 89, 3500, DEFENSE_WALKER);
		};
	}

	private void scheduleDefenseBoss() {
		bossSpawnTask = ThreadPoolManager.getInstance().schedule(
			() -> sp(248525, 229.59123f, 275.84586f, 160.3114f, (byte) 89, 1000, DEFENSE_WALKER), 1000);
	}

	private int remainingBattleTimeMs() {
		int elapsedMs = (int) (System.currentTimeMillis() - battleStartedAtMs);
		return BATTLE_DURATION_MS - elapsedMs;
	}

	private void sendPacket(final int nameId, final int point) {
		instance.doOnAllPlayers(member -> {
			if (nameId != 0) {
				PacketSendUtility.sendPacket(member, new SM_SYSTEM_MESSAGE(1400237, new DescriptionId(nameId * 2 + 1), point));
			}
			PacketSendUtility.sendPacket(member, new SM_INSTANCE_SCORE(remainingBattleTimeMs(), instanceReward, null));
		});
	}

	private int checkRank(int totalPoints) {
		int rank;
		if (totalPoints >= IDEventDefReward.RANK_S_POINTS) { //Rank S.
			rank = 1;
		} else if (totalPoints >= IDEventDefReward.RANK_A_POINTS) { //Rank A.
			rank = 2;
		} else if (totalPoints >= 10000) { //Rank B.
			rank = 3;
		} else {
			rank = 6;
		}
		return rank;
	}

	/**
	 * 3. 安装炮塔：可在指定位置安装各类炮塔。
	 * 3. Installing The Turret: install various turret types on empty turrets, or upgrade them with the "Aura Of Patience".
	 */
	private void spawnPrototype() {
		sp(836050, 235.97508f, 215.58057f, 160.34032f, (byte) 30, 2000, 0, null);
		sp(836050, 231.52914f, 215.41585f, 160.28148f, (byte) 30, 2500, 0, null);
		sp(836050, 227.33563f, 215.30028f, 160.28148f, (byte) 30, 3000, 0, null);
		sp(836050, 223.48090f, 215.20303f, 160.28148f, (byte) 30, 3500, 0, null);
		sp(836050, 223.44165f, 226.83798f, 160.28148f, (byte) 31, 4000, 0, null);
		sp(836050, 227.34960f, 226.85701f, 160.28148f, (byte) 30, 4500, 0, null);
		sp(836050, 231.63043f, 226.90276f, 160.28148f, (byte) 30, 5000, 0, null);
		sp(836050, 236.04927f, 226.95053f, 160.28148f, (byte) 30, 5500, 0, null);
		sp(836050, 232.67305f, 236.96098f, 160.28148f, (byte) 30, 6000, 0, null);
		sp(836050, 226.52002f, 236.88406f, 160.28148f, (byte) 30, 6500, 0, null);
		sp(836050, 223.52928f, 247.17563f, 159.90181f, (byte) 30, 7000, 0, null);
		sp(836050, 227.39925f, 247.25684f, 159.90181f, (byte) 30, 7500, 0, null);
		sp(836050, 231.61705f, 247.26353f, 159.90181f, (byte) 22, 8000, 0, null);
		sp(836050, 236.08197f, 247.40280f, 159.90181f, (byte) 30, 8500, 0, null);
	}

	/**
	 * 启动副本计时/任务。
	 * Start instance timer/tasks.
	 */

	protected void startInstanceTask() {
		trackScheduledTask(ThreadPoolManager.getInstance().schedule(() -> instance.doOnAllPlayers(member -> {
			deleteNpc(248525);
			stopInstance(member);
		}), BATTLE_DURATION_MS));
	}

	/**
	 * 玩家打开门时处理。
	 * Handle a player opening a door.
	 *
	 * @param player 玩家 / player
	 * @param doorId 门 ID / door id
	 */
	@Override
	public void onOpenDoor(Player player, int doorId) {
		if (doorId == ENTRANCE_DOOR_ID) {
			startInstanceTask();
			doors.get(doorId).setOpen(true);
			// 片刻后第一通道将强制开放。请准备。 / After a while, the first passage is forcibly released. Please prepare.
			sendMsgByRace(1404511, Race.PC_ALL, 0);
			// 使用空炮塔召唤炮塔。 / Summon the turret using an empty turret.
			sendMsgByRace(1404528, Race.PC_ALL, 5000);
			// 使用强力生命的守护者石像可获得强大力量。 / You can get strong strength by using Deva stone statue of powerful life.
			sendMsgByRace(1404530, Race.PC_ALL, 10000);
			// 玩家有 1 分钟准备！！！【红色计时】 / The player has 1 min to prepare !!! [Timer Red]
			if (canStartBattleFromDoor()) {
				// 开始副本计时！！！【白色计时】 / Start the instance time !!! [Timer White]
				startMainInstanceTimer();
			}
		}
	}

	/**
	 * 玩家进入副本时处理。
	 * Handle a player entering the instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(final Player player) {
		if (!instanceReward.containPlayer(player.getObjectId())) {
			addPlayerReward(player);
		}
		IDEventDefPlayerReward playerReward = getPlayerReward(player.getObjectId());
		if (playerReward.isRewarded()) {
			doReward(player);
		}
		startPreparationTimer(PREPARATION_DELAY_MS, this::startMainInstanceTimer);
		// 2. 开始战斗：点击入口后战斗开始。 / 2. Start Combat: clicking the entrance begins the battle.
		ItemService.addItem(player, PRISON_KEY_ITEM_ID, 1); // 监狱钥匙（开门用） / Prison Key (Open Door Prison)
		// 1. 变身：进入污染地下通道时自动变为传送形态。 / 1. Transformation: entering the passage auto-transforms you.
		final int transformationSkillId = skillRace == Race.ASMODIANS ? 4940 : 4935;
		SkillEngine.getInstance().applyEffectDirectly(transformationSkillId, player, player, BATTLE_DURATION_MS);
	}


	private void startMainInstanceTimer() {
		cancelRunningPreparation();
		battleStartedAtMs = System.currentTimeMillis();
		instanceReward.setInstanceScoreType(InstanceScoreType.START_PROGRESS);
		sendPacket(0, 0);
	}

	/**
	 * 停止副本并结算。
	 * Stop the instance and settle.
	 *
	 * @param player 玩家 / player
	 */

	protected void stopInstance(Player player) {
		cancelScheduledTasks(scheduledTasks);
		instanceReward.setRank(6);
		instanceReward.setRank(checkRank(instanceReward.getPoints()));
		instanceReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
		doReward(player);
		// sendMsg("[成功]：你活下来了！！！"); / sendMsg("[SUCCES]: You survived !!! :) ");
		sendPacket(0, 0);
	}

	/**
	 * 主要补偿/奖励信息：开启 S 级与 A 级宝箱等。
	 * Major compensation: open the "S Rank" and "A Rank" treasure boxes for rewards.
	 */
	@Override
	public void doReward(Player player) {
		IDEventDefPlayerReward playerReward = getPlayerReward(player.getObjectId());
		if (playerReward.isRewarded()) {
			return;
		}
		playerReward.setRewarded();
		switch (instanceReward.getRank()) {
			case 1 -> grantRankReward(player, playerReward, 25_000, 188058265,
				() -> playerReward.setWrapCashIDEventDefLiveSRank(1));
			case 2 -> grantRankReward(player, playerReward, 15_000, 188058266,
				() -> playerReward.setWrapCashIDEventDefLiveARank(1));
			case 3 -> grantRankReward(player, playerReward, 10_000, 188058267,
				() -> playerReward.setWrapCashIDEventDefLiveBRank(1));
			default -> {
			}
		}
		AbyssPointsService.addAp(player, playerReward.getScoreAP());
	}

	private void grantRankReward(Player player, IDEventDefPlayerReward playerReward,
		int abyssPoints, int chestItemId, Runnable rankMarker) {
		playerReward.setScoreAP(abyssPoints);
		rankMarker.run();
		ItemService.addItem(player, chestItemId, 1);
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
		instanceReward = new IDEventDefReward(mapId, instanceId);
		instanceReward.setInstanceScoreType(InstanceScoreType.PREPARING);
		doors = instance.getDoors();
	}

	/**
	 * 副本销毁时清理资源。
	 * Clean up resources when the instance is destroyed.
	 */
	@Override
	public void onInstanceDestroy() {
		cancelPreparationOnDestroy();
		cancelScheduledTasks(scheduledTasks);
		isInstanceDestroyed = true;
		instanceReward.clear();
		doors.clear();
	}


	private void deleteNpc(int npcId) {
		if (getNpc(npcId) != null) {
			getNpc(npcId).getController().onDelete();
		}
	}

	/**
	 * 处理 killNpc。
	 * Handle killNpc.
	 *
	 * @param npcs NPC 列表 / NPC list
	 */

	protected void killNpc(List<Npc> npcs) {
		for (Npc npc : npcs) {
			npc.getController().die();
		}
	}

	/**
	 * 返回指定 ID 的 NPC 列表。
	 * Return the NPC list for the given id.
	 *
	 * @param npcId NPC ID / NPC id
	 * @return NPC 列表 / NPC list
	 */

	protected List<Npc> getNpcs(int npcId) {
		if (!isInstanceDestroyed) {
			return instance.getNpcs(npcId);
		}
		return null;
	}

	/**
	 * 玩家从该副本登出时处理。
	 * Handle a player logging out from this instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogOut(Player player) {
		clearDefenseItemsAndEffects(player);
	}

	/**
	 * 玩家离开副本时处理。
	 * Handle a player leaving the instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onLeaveInstance(Player player) {
		clearDefenseItemsAndEffects(player);
	}

	private void clearDefenseItemsAndEffects(Player player) {
		removeItems(player);
		PlayerEffectController effectController = player.getEffectController();
		effectController.removeEffect(4935);
		effectController.removeEffect(4936);
		effectController.removeEffect(4937);
		effectController.removeEffect(4938);
		effectController.removeEffect(4939);
		effectController.removeEffect(4940);
		effectController.removeEffect(4941);
		effectController.removeEffect(4942);
		effectController.removeEffect(4943);
		effectController.removeEffect(4944);
	}

}
