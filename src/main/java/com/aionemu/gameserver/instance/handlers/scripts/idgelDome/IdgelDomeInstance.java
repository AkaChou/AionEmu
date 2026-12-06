package com.aionemu.gameserver.instance.handlers.scripts.idgelDome;

import com.aionemu.gameserver.instance.handlers.FactionBattlefieldInstance;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.instancereward.IdgelDomeReward;
import com.aionemu.gameserver.model.instance.playerreward.IdgelDomePlayerReward;
import com.aionemu.gameserver.model.items.storage.Storage;
import com.aionemu.gameserver.network.aion.serverpackets.SM_PLAY_MOVIE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.services.item.ItemService;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 伊吉尔穹顶副本事件处理器。
 * Instance event handler for Idgel Dome.
 *
 * @author Encom
 */

@InstanceID(301310000)
public class IdgelDomeInstance extends FactionBattlefieldInstance {
	/**
	 * 种族 killedkunax / race killed kunax
	 */
	private Race kunaxKillerFaction = null;
	/**
	 * 门映射 / door map
	 */
	private Map<Integer, StaticDoor> doors;
	/**
	 * idgel dome reward / idgel dome reward
	 */
	protected IdgelDomeReward idgelDomeReward;
	/**
	 * 已播放动画集合 / played-movie set
	 */
	private final List<Integer> movies = new ArrayList<>();
	/**
	 * 副本是否已开始 / whether the instance started
	 */
	protected AtomicBoolean isInstanceStarted = new AtomicBoolean(false);
	/**
	 * idgel 任务 / idgel task
	 */
	private final List<Future<?>> idgelTask = new ArrayList<>();

	public IdgelDomeInstance() {
		super(Duration.ofMinutes(20));
	}

	/**
	 * 登记延迟任务，供实例销毁时统一取消。
	 * Registers delayed tasks so instance teardown can cancel them.
	 * @param task 调度任务 / scheduled task
	 * @return 同一任务 / the same task
	 */
	@Override
	protected Future<?> trackScheduledTask(final Future<?> task) {
		idgelTask.add(task);
		return task;
	}

	/**
	 * 返回玩家奖励记录。
	 * Return the player's reward record.
	 *
	 * @param player 玩家 / player
	 * @return 结果 / result
	 */

	protected IdgelDomePlayerReward getPlayerReward(Player player) {
		idgelDomeReward.regPlayerReward(player);
		return idgelDomeReward.getPlayerReward(player.getObjectId());
	}

	private boolean containPlayer(Integer object) {
		return idgelDomeReward.containPlayer(object);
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
		switch (npcId) {
			case 702581: //Intelligence Supply Box.
			case 702582: //Intelligence Supply Box.
			case 702583: //Intelligence Supply Box.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 164000314, 1)); //Devastation Bomb.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 164000315, 1)); //Freeze Bomb.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 164000316, 1)); //PvP Defense Scroll.
				break;
			case 234190: //Destroyer Kunax.
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053033, 1)); //Kunax's Equipment Box.
					}
				}
				break;
		}
	}

	private void removeItems(Player player) {
		Storage storage = player.getInventory();
		storage.decreaseByItemId(164000314, storage.getItemCountByItemId(164000314)); //Devastation Bomb.
		storage.decreaseByItemId(164000315, storage.getItemCountByItemId(164000315)); //Freeze Bomb.
		storage.decreaseByItemId(164000316, storage.getItemCountByItemId(164000316)); //PvP Defense Scroll.
	}

	/**
	 * 启动副本计时/任务。
	 * Start instance timer/tasks.
	 */

	protected void startInstanceTask() {
		scheduleBattleStart(this::completePreparation);
		idgelTask.add(ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
					refreshScores();
				// 补给已投放在机密区域。 / Supplies have been dropped in a confidential area.
				sendMsgByRace(1402086, Race.PC_ALL, 0);
				sp(702581, 312.9132f, 311.31152f, 79.86219f, (byte) 104, 0); //Intelligence Supply Box.
				sp(702582, 216.0075f, 209.24077f, 79.86219f, (byte) 44, 0); //Intelligence Supply Box.
				sp(702583, 252.9754f, 246.21234f, 92.94253f, (byte) 15, 0); //Intelligence Supply Box.
				sp(702583, 276.4865f, 271.9778f, 92.94253f, (byte) 75, 0); //Intelligence Supply Box.
			}
		}, 300000));
		idgelTask.add(ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
					refreshScores();
				// 毁灭者库纳克斯已生成。 / Destroyer Kunax has spawned.
				sendMsgByRace(1402598, Race.PC_ALL, 0);
				// 毁灭者库纳克斯已出现在杀戮竞技场。 / Destroyer Kunax has appeared in the Slaying Arena.
				sendMsgByRace(1402367, Race.PC_ALL, 10000);
				sp(234190, 266.579f, 257.436f, 85.81963f, (byte) 46, 0); //Destroyer Kunax.
				sp(234751, 250.67055f, 257.33798f, 85.81963f, (byte) 62, 0); //Sheban Elite Stalwart.
				sp(234752, 265.60724f, 272.637f, 85.81963f, (byte) 36, 0); //Sheban Elite Sniper.
				sp(234753, 263.66858f, 245.04124f, 85.81963f, (byte) 101, 0); //Sheban Elite Marauder.
				sp(234754, 278.0694f, 262.5485f, 85.81963f, (byte) 2, 0); //Sheban Elite Medic.
			}
		}, 600000));
	}

	/**
	 * 停止副本并结算。
	 * Stop the instance and settle.
	 *
	 * @param race 阵营 / race
	 */

	@Override
	protected void stopInstance(Race race) {
		cancelScheduledTasks(idgelTask);
		idgelDomeReward.setWinnerRace(race);
		idgelDomeReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
		reward();
		idgelDomeReward.sendPacket(5, null);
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
			idgelDomeReward.regPlayerReward(player);
		}
		switch (player.getRace()) {
			case ELYOS:
				sendMovie(player, 901);
				break;
			case ASMODIANS:
				sendMovie(player, 902);
				break;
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
		idgelDomeReward = new IdgelDomeReward(mapId, instanceId, instance);
		idgelDomeReward.setInstanceScoreType(InstanceScoreType.PREPARING);
		doors = instance.getDoors();
		startInstanceTask();
	}

	/**
	 * 处理 reward。
	 * Handle reward.
	 */

	protected void reward() {
		settleRewards(this::awardIdgelDome);
	}

	private void awardIdgelDome(Player player) {
		IdgelDomePlayerReward playerReward = idgelDomeReward.getPlayerReward(player.getObjectId());
		boolean won = player.getRace().equals(idgelDomeReward.getWinnerRace());
		var payout = idgelDomeReward.recordPointRewards(
			playerReward, won, player.getRace() == kunaxKillerFaction);
		playerReward.setBloodMark(186000236);
		playerReward.setBonusReward(186000243);
		if (won) {
			playerReward.setIdgelDomeBox(188053030);
		}
		if (kunaxKillerFaction == player.getRace()) {
			playerReward.setAdditionalReward(188053032);
			ItemService.addItem(player, 188053032, 1);
		}
		ItemService.addItem(player, 188053030, 1);
		ItemService.addItem(player, 186000236, 1);
		ItemService.addItem(player, 186000243, 1);
		payout.grantTo(player);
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
		switch (npc.getNpcId()) {
			case 234186: //Sheban Intelligence Unit Ridgeblade.
			case 234187: //Sheban Intelligence Unit Hunter.
			case 234188: //Sheban Intelligence Unit Mongrel.
			case 234189: //Sheban Intelligence Unit Stitch.
				point = 120;
				despawnNpc(npc);
				break;
			case 234751: //Sheban Elite Stalwart.
			case 234752: //Sheban Elite Sniper.
			case 234753: //Sheban Elite Marauder.
			case 234754: //Sheban Elite Medic.
				point = 200;
				despawnNpc(npc);
				break;
			case 234190: //Destroyer Kunax.
				point = 6000;
				kunaxKillerFaction = mostPlayerDamage.getRace();
				ThreadPoolManager.getInstance().schedule(new Runnable() {
					/**
					 * 处理 run。
					 * Handle run.
					 */
					@Override
					public void run() {
						if (!idgelDomeReward.isRewarded()) {
							Race winnerRace = idgelDomeReward.getWinnerRaceByScore();
							stopInstance(winnerRace);
						}
					}
				}, 30000);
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
		switch (npc.getNpcId()) {
			case 802192: //Flame Vent [Elyos].
				// 魔族火焰喷口已激活。\n 魔族被困住了！ / The Asmodian Flame Vent has been activated.\nThe Asmodians are trapped!
				sendMsgByRace(1402368, Race.PC_ALL, 0);
				sp(702404, 234.43842f, 194.1041f, 79.23065f, (byte) 105, 0);
				sp(702405, 234.13383f, 194.39594f, 79.23065f, (byte) 105, 0);
				sp(702405, 234.62419f, 193.95747f, 79.23065f, (byte) 45, 0);
				sp(702405, 234.42247f, 194.1363f, 79.23065f, (byte) 16, 0);
				sp(702405, 234.53394f, 194.27177f, 79.23065f, (byte) 75, 0);
				break;
			case 802193: //Flame Vent [Asmodians]
				// 天族火焰喷口已激活。\n 天族被困住了！ / The Elyos Flame Vent has been activated.\nThe Elyos are trapped!
				sendMsgByRace(1402369, Race.PC_ALL, 0);
				sp(702404, 294.57443f, 324.22205f, 79.23065f, (byte) 45, 0);
				sp(702405, 294.53418f, 324.0909f, 79.23065f, (byte) 105, 0);
				sp(702405, 294.66284f, 324.29172f, 79.23065f, (byte) 75, 0);
				sp(702405, 294.4634f, 323.84235f, 79.23065f, (byte) 15, 0);
				sp(702405, 294.70172f, 324.23065f, 79.23065f, (byte) 45, 0);
				break;
		}
	}

	/**
	 * 副本销毁时清理资源。
	 * Clean up resources when the instance is destroyed.
	 */
	@Override
	public void onInstanceDestroy() {
		isInstanceDestroyed = true;
		idgelDomeReward.clear();
		cancelScheduledTasks(idgelTask);
		doors.clear();
	}

	/**
	 * 处理 openFirstDoors。
	 * Handle openFirstDoors.
	 */

	protected void openFirstDoors() {
		openDoor(1);
		openDoor(99);
	}

	/**
	 * 打开指定门。
	 * Open the given door.
	 *
	 * @param doorId 门 ID / doorId
	 */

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
	public IdgelDomeReward getInstanceReward() {
		return idgelDomeReward;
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
		IdgelDomePlayerReward playerReward = idgelDomeReward.getPlayerReward(player.getObjectId());
		playerReward.endBoostMoraleEffect(player);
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

	private void sendMovie(Player player, int movie) {
		if (player == null) {
			return;
		}
		if (!movies.contains(movie)) {
			movies.add(movie);
			PacketSendUtility.sendPacket(player, new SM_PLAY_MOVIE(0, movie));
		}
	}

	/**
	 * 玩家登录到该副本时处理。
	 * Handle a player logging into this instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogin(Player player) {
		idgelDomeReward.sendPacket(10, player.getObjectId());
	}
}
