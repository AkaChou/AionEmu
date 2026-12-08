package com.aionemu.gameserver.instance.handlers.scripts.dredgion;

import com.aionemu.gameserver.configs.main.RateConfig;
import com.aionemu.gameserver.instance.handlers.FactionScoreInstance;
import com.aionemu.gameserver.model.DescriptionId;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.actions.PlayerActions;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.instancereward.DredgionReward;
import com.aionemu.gameserver.model.instance.playerreward.DredgionPlayerReward;
import com.aionemu.gameserver.model.team2.group.PlayerGroupService;
import com.aionemu.gameserver.network.aion.serverpackets.*;
import com.aionemu.gameserver.questEngine.QuestEngine;
import com.aionemu.gameserver.questEngine.model.QuestEnv;
import com.aionemu.gameserver.services.AutoGroupService;
import com.aionemu.gameserver.services.abyss.AbyssPointsService;
import com.aionemu.gameserver.services.player.PlayerReviveService;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Future;

/** 德雷得奇安副本共用的死亡、复活与计分同步。 / Shared death, revival and score updates for Dredgions. */
public abstract class DredgionInstance extends FactionScoreInstance {
	private static final int PREPARATION_MS = 60_000;
	private static final int BATTLE_DURATION_MS = 3_600_000;
	private static final int REWARD_EXIT_DELAY_MS = 120_000;
	private static final int CONQUEROR_MARK_BOX_ITEM_ID = 188052582;
	private static final int TEMPERING_SOLUTION_CHEST_ITEM_ID = 188053083;
	protected DredgionReward dredgionReward;
	protected int bulkhead;
	protected int secretCache;
	protected int surkanaKills;
	/** 第五个苏卡纳触发船长召唤 / the fifth surkana triggers the captain summon */
	protected static final int SURKANA_KILLS_TO_SUMMON_CAPTAIN = 5;
	private final List<Future<?>> dredgionTasks = new ArrayList<>();
	private Map<Integer, StaticDoor> doors;
	private long battleStartedAtMs;

	@Override
	public DredgionReward getInstanceReward() {
		return dredgionReward;
	}

	@Override
	protected Future<?> trackScheduledTask(final Future<?> task) {
		dredgionTasks.add(task);
		return task;
	}

	protected final void cancelDredgionTasks() {
		cancelScheduledTasks(dredgionTasks);
	}

	protected abstract void startInstanceTask();

	protected abstract void openFirstDoors();

	protected void captureRoom(Race race, int roomId) {
		dredgionReward.getDredgionRoomById(roomId).captureRoom(race);
	}

	/**
	 * 为一名玩家登记龙之征服者印记箱与淬炼溶液箱。
	 * Registers the Conqueror Mark Box and Tempering Solution Chest for one player.
	 *
	 * @param dropItems 掉落集合 / drop set
	 * @param npcId 掉落 NPC 模板 / dropper NPC template
	 * @param playerObjId 玩家对象 ID / player object id
	 * @param index 下一个可用索引 / next available index
	 * @return 下一个可用索引 / the next available index
	 */
	protected final int addCommonRewardDrops(Set<DropItem> dropItems, int npcId, int playerObjId, int index) {
		int nextIndex = addPlayerDrop(dropItems, npcId, index, playerObjId, CONQUEROR_MARK_BOX_ITEM_ID, 1);
		return addPlayerDrop(dropItems, npcId, nextIndex, playerObjId, TEMPERING_SOLUTION_CHEST_ITEM_ID, 1);
	}

	/**
	 * 处理苏卡纳（能量房）死亡：占领房间、广播归属，并在第五个苏卡纳后执行船长召唤。
	 * Handles a surkana death: capture its room, announce ownership and run the captain summon on the fifth kill.
	 *
	 * @param npc 死亡的苏卡纳 / dying surkana
	 * @param killer 最后一击玩家 / last-hitting player
	 * @param points 击杀积分 / kill points
	 * @param roomIdBase 房间 ID 换算基数 / room-id base
	 * @param captainSummon 第五个苏卡纳后执行的船长召唤 / captain summon to run on the fifth kill
	 */
	protected final void handleSurkanaDeath(Npc npc, Player killer, int points, int roomIdBase,
		Runnable captainSummon) {
		Race race = killer.getRace();
		captureRoom(race, npc.getNpcId() + 14 - roomIdBase);
		for (Player player : instance.getPlayersInside()) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400199,
				new DescriptionId(race.equals(Race.ASMODIANS) ? 1800483 : 1800481),
				new DescriptionId(npc.getObjectTemplate().getNameId() * 2 + 1)));
		}
		if (++surkanaKills == SURKANA_KILLS_TO_SUMMON_CAPTAIN) {
			captainSummon.run();
		}
		getPlayerReward(killer).captureZone();
		updateScore(killer, npc, points, false);
		npc.getController().onDelete();
	}

	@Override
	public void onEnterInstance(final Player player) {
		if (!dredgionReward.containPlayer(player.getObjectId())) {
			addPlayerToReward(player);
		}
		broadcastScore();
	}

	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		dredgionReward = new DredgionReward(mapId, instanceId);
		dredgionReward.setInstanceScoreType(InstanceScoreType.PREPARING);
		doors = instance.getDoors();
		startInstanceTask();
	}

	protected void stopInstance(Race race) {
		cancelDredgionTasks();
		dredgionReward.setWinningRace(race);
		dredgionReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
		doReward();
		broadcastScore();
	}

	/** 结算玩家积分、任务奖励并在两分钟后送玩家离场。 / Awards points and quest rewards, then exits players after two minutes. */
	public void doReward() {
		for (Player player : instance.getPlayersInside()) {
			DredgionPlayerReward playerReward = getPlayerReward(player);
			float abyssPoint = playerReward.getPoints() * RateConfig.DREDGION_REWARD_RATE;
			if (player.getRace().equals(dredgionReward.getWinningRace())) {
				abyssPoint += dredgionReward.getWinnerPoints();
			} else {
				abyssPoint += dredgionReward.getLooserPoints();
			}
			AbyssPointsService.addAp(player, (int) abyssPoint);
			QuestEnv env = new QuestEnv(null, player, 0, 0);
			QuestEngine.getInstance().onDredgionReward(env);
		}
		for (Npc npc : instance.getNpcs()) {
			npc.getController().onDelete();
		}
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed) {
				for (Player player : instance.getPlayersInside()) {
					if (PlayerActions.isAlreadyDead(player)) {
						PlayerReviveService.duelRevive(player);
					}
					onExitInstance(player);
				}
				AutoGroupService.getInstance().unRegisterInstance(instanceId);
			}
		}, REWARD_EXIT_DELAY_MS);
	}

	@Override
	public void onInstanceDestroy() {
		isInstanceDestroyed = true;
		dredgionReward.clear();
		cancelDredgionTasks();
		doors.clear();
	}

	protected void openDoor(int doorId) {
		StaticDoor door = doors.get(doorId);
		if (door != null) {
			door.setOpen(true);
		}
	}

	@Override
	public void onExitInstance(Player player) {
		TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
	}

	@Override
	public void onLeaveInstance(Player player) {
		cancelDredgionTasks();
		// “玩家名”已离开战斗。 / "Player Name" has left the battle.
		PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400255, player.getName()));
		if (player.isInGroup2()) {
			PlayerGroupService.removePlayer(player);
		}
	}

	protected final void startScoreClock() {
		battleStartedAtMs = System.currentTimeMillis();
	}

	protected final void broadcastScore() {
		instance.doOnAllPlayers(member -> PacketSendUtility.sendPacket(member,
			new SM_INSTANCE_SCORE(remainingScoreTimeMs(), dredgionReward, instance.getPlayersInside())));
	}

	protected final int remainingScoreTimeMs() {
		return remainingScoreTimeMs(System.currentTimeMillis() - battleStartedAtMs, PREPARATION_MS, BATTLE_DURATION_MS);
	}

	protected void addPlayerToReward(Player player) {
		dredgionReward.addPlayerReward(new DredgionPlayerReward(player.getObjectId()));
	}

	protected DredgionPlayerReward getPlayerReward(Player player) {
		Integer objectId = player.getObjectId();
		if (dredgionReward.getPlayerReward(objectId) == null) {
			addPlayerToReward(player);
		}
		return (DredgionPlayerReward) dredgionReward.getPlayerReward(objectId);
	}

	@Override
	protected DredgionPlayerReward scoreRecipient(Player player) {
		return getPlayerReward(player);
	}

	@Override
	public boolean onReviveEvent(Player player) {
		player.getGameStats().updateStatsAndSpeedVisually();
		PlayerReviveService.revive(player, 100, 100, false, 0);
		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
		PacketSendUtility.sendPacket(player,
			new SM_QUESTION_WINDOW(SM_QUESTION_WINDOW.STR_INSTANT_DUNGEON_RESURRECT, 0, 0));
		dredgionReward.portToPosition(player);
		return true;
	}

	@Override
	public boolean onDie(Player player, Creature lastAttacker) {
		int attackerId = player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId();
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0, attackerId), true);
		PacketSendUtility.sendPacket(player, new SM_DIE(player.haveSelfRezEffect(), false, 0, 8));
		scorePlayerDeath(player, lastAttacker, STANDARD_PLAYER_KILL_POINTS);
		return true;
	}

	@Override
	protected void finishScoreUpdate(Player player, Creature target, boolean creditedPvpKill) {
		if (creditedPvpKill) {
			getPlayerReward(player).addPvPKillToPlayer();
		} else if (target instanceof Npc && target.getRace().equals(Race.DRAKAN)) {
			getPlayerReward(player).addMonsterKillToPlayer();
		}
		broadcastScore();
	}
}
