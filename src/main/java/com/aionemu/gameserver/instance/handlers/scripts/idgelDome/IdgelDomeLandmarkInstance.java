package com.aionemu.gameserver.instance.handlers.scripts.idgelDome;

import com.aionemu.gameserver.instance.handlers.FactionBattlefieldInstance;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.instancereward.LandMarkReward;
import com.aionemu.gameserver.model.instance.playerreward.LandMarkPlayerReward;
import com.aionemu.gameserver.model.items.storage.Storage;
import com.aionemu.gameserver.network.aion.serverpackets.*;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.services.item.ItemService;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.ArrayList;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 伊吉尔穹顶地标副本事件处理器。
 * Instance event handler for Idgel Dome Landmark.
 *
 * @author Encom
 */

@InstanceID(301680000)
public class IdgelDomeLandmarkInstance extends FactionBattlefieldInstance {
	/**
	 * 门映射 / door map
	 */
	private Map<Integer, StaticDoor> doors;
	/**
	 * 地标奖励 / landmark reward
	 */
	protected LandMarkReward landMarkReward;
	/**
	 * 副本是否已开始 / whether the instance started
	 */
	protected AtomicBoolean isInstanceStarted = new AtomicBoolean(false);
	/**
	 * 地标任务 / landmark task
	 */
	private final List<Future<?>> landMarkTask = new ArrayList<>();

	public IdgelDomeLandmarkInstance() {
		super(Duration.ofMinutes(20), STANDARD_PLAYER_KILL_POINTS, false);
	}

	/**
	 * 登记延迟任务，供实例销毁时统一取消。
	 * Registers delayed tasks so instance teardown can cancel them.
	 * @param task 调度任务 / scheduled task
	 * @return 同一任务 / the same task
	 */
	@Override
	protected Future<?> trackScheduledTask(final Future<?> task) {
		landMarkTask.add(task);
		return task;
	}

	/**
	 * 返回玩家奖励记录。
	 * Return the player's reward record.
	 *
	 * @param player 玩家 / player
	 * @return 结果 / result
	 */

	protected LandMarkPlayerReward getPlayerReward(Player player) {
		landMarkReward.regPlayerReward(player);
		return landMarkReward.getPlayerReward(player.getObjectId());
	}

	private boolean containPlayer(Integer object) {
		return landMarkReward.containPlayer(object);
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
		if (dropItems == null) {
			return;
		}
		int npcId = npc.getNpcId();
		int index = dropItems.size() + 1;
		if (npcId == 834168) {
			//Bomb Support Box.
			dropItems.add(DropRegistrationService.getInstance().regDropItem(index, 0, npcId, 164000413, 1));
		} else if (npcId == 834169) {
			//Bomb Restraint Support Box.
			dropItems.add(DropRegistrationService.getInstance().regDropItem(index, 0, npcId, 164000414, 1));
		}
	}

	private void removeItems(Player player) {
		Storage storage = player.getInventory();
		storage.decreaseByItemId(164000413, storage.getItemCountByItemId(164000413)); //Support Bomb.
		storage.decreaseByItemId(164000414, storage.getItemCountByItemId(164000414)); //Support Restraining Bomb.
	}

	/**
	 * 启动副本计时/任务。
	 * Start instance timer/tasks.
	 */

	protected void startInstanceTask() {
		scheduleBattleStart(() -> {
			openBattlefield();
			spawn(833898, 264.65891f, 259.27396f, 88.502739f, (byte) 0, 60); //Sealed Reian Relic.
			spawn(806303, 249.47313f, 172.33987f, 79.688995f, (byte) 0, 198); //Central Square Teleport.
			spawn(806304, 279.98080f, 346.39691f, 79.695137f, (byte) 0, 197); //Central Square Teleport.
			// 你需要激活奥德供应装置。 / You need to activate the Aether Supply Device.
			sendMsgByRace(1403564, Race.PC_ALL, 10000);
			beginBattle();
		});
		landMarkTask.add(ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
					refreshScores();
				// 血战室出现了轰炸支援箱。 / A bomb support chest has appeared at the Blood War Room.
				sendMsgByRace(1403625, Race.ELYOS, 0);
				// 血战室出现了轰炸支援箱。 / A bomb support chest has appeared at the Blood War Room.
				sendMsgByRace(1403626, Race.ASMODIANS, 0);
				sp(834168, 252.9754f, 246.21234f, 92.94253f, (byte) 15, 0); //Bomb Support Box.
				sp(834169, 276.4865f, 271.9778f, 92.94253f, (byte) 75, 0); //Bomb Restraint Support Box.
			}
		}, 300000));
		landMarkTask.add(ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				if (!landMarkReward.isRewarded()) {
					Race winnerRace = landMarkReward.getWinnerRaceByScore();
					stopInstance(winnerRace);
				}
			}
		}, 1200000));
	}

	/**
	 * 停止副本并结算。
	 * Stop the instance and settle.
	 *
	 * @param race 阵营 / race
	 */

	@Override
	protected void stopInstance(Race race) {
		cancelScheduledTasks(landMarkTask);
		landMarkReward.setWinnerRace(race);
		landMarkReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
		reward();
		landMarkReward.sendPacket(5, null);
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
			landMarkReward.regPlayerReward(player);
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
		landMarkReward = new LandMarkReward(mapId, instanceId, instance);
		landMarkReward.setInstanceScoreType(InstanceScoreType.PREPARING);
		doors = instance.getDoors();
		startInstanceTask();
	}

	/**
	 * 处理 reward。
	 * Handle reward.
	 */

	protected void reward() {
		settleRewards(this::awardLandMark);
	}

	private void awardLandMark(Player player) {
		LandMarkPlayerReward playerReward = landMarkReward.getPlayerReward(player.getObjectId());
		boolean won = player.getRace().equals(landMarkReward.getWinnerRace());
		var payout = landMarkReward.recordPointRewards(playerReward, won, won);
		playerReward.setBrokenSpinel(188100391);
		playerReward.setBonusReward(186000243);
		if (won) {
			playerReward.setLandMarkBox(188053030);
			playerReward.setAdditionalReward(188055396); //? ? ? ??.
		}
		ItemService.addItem(player, 188055396, 1); //? ? ? ??.
		ItemService.addItem(player, 188053030, 1);
		ItemService.addItem(player, 188100391, 750); //5.5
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
			case 243965: //Rotten Clodworm.
			case 243966: //Rotten Mudthorn.
				point = 50;
				despawnNpc(npc);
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
		int point = 0;
		switch (npc.getNpcId()) {
			case 833898: //Sealed Reian Relic.
				point = 1000;
				despawnNpc(npc);
				break;
			case 806343: //解封装置。 / Unsealing Device.
				point = 200;
				despawnNpc(npc);
				// 天族激活了装置第 1 阶段。 / The Elyos activated stage 1 of the device.
				sendMsgByRace(1403428, Race.PC_ALL, 0);
				break;
			case 806344: //解封装置。 / Unsealing Device.
				point = 1000;
				despawnNpc(npc);
				// 天族激活了装置第 2 阶段。 / The Elyos activated stage 2 of the device.
				sendMsgByRace(1403429, Race.PC_ALL, 0);
				break;
			case 806345: //解封装置。 / Unsealing Device.
				point = 500;
				despawnNpc(npc);
				// 天族激活了装置第 3 阶段。 / The Elyos activated stage 3 of the device.
				sendMsgByRace(1403430, Race.PC_ALL, 0);
				break;
			case 806346: //解封装置。 / Unsealing Device.
				point = 50000;
				despawnNpc(npc);
				// 天族正在激活装置的最后阶段。 / The Elyos are activating the last stage of the device.
				sendMsgByRace(1403431, Race.PC_ALL, 0);
				// 天族成功占领了此区域。 / The Elyos successfully occupied this area.
				sendMsgByRace(1403434, Race.PC_ALL, 10000);
				break;
			case 806375: //解封装置。 / Unsealing Device.
				point = 200;
				despawnNpc(npc);
				// 魔族激活了装置第 1 阶段。 / The Asmodians activated stage 1 of the device.
				sendMsgByRace(1403435, Race.PC_ALL, 0);
				break;
			case 806376: //解封装置。 / Unsealing Device.
				point = 1000;
				despawnNpc(npc);
				// 魔族激活了装置第 2 阶段。 / The Asmodians activated stage 2 of the device.
				sendMsgByRace(1403436, Race.PC_ALL, 0);
				break;
			case 806377: //解封装置。 / Unsealing Device.
				point = 500;
				despawnNpc(npc);
				// 魔族激活了装置第 3 阶段。 / The Asmodians activated stage 3 of the device.
				sendMsgByRace(1403437, Race.PC_ALL, 0);
				break;
			case 806378: //解封装置。 / Unsealing Device.
				point = 50000;
				despawnNpc(npc);
				// 魔族正在激活装置的最后阶段。 / The Asmodians are activating the last stage of the device.
				sendMsgByRace(1403438, Race.PC_ALL, 0);
				// 魔族成功占领了此区域。 / The Asmodians successfully occupied this area.
				sendMsgByRace(1403441, Race.PC_ALL, 10000);
				break;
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
		updateScore(player, npc, point, false);
	}

	/**
	 * 副本销毁时清理资源。
	 * Clean up resources when the instance is destroyed.
	 */
	@Override
	public void onInstanceDestroy() {
		isInstanceDestroyed = true;
		landMarkReward.clear();
		cancelScheduledTasks(landMarkTask);
		doors.clear();
	}

	/**
	 * 处理 openFirstDoors。
	 * Handle openFirstDoors.
	 */

	protected void openFirstDoors() {
		openDoor(180);
		openDoor(181);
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
	public LandMarkReward getInstanceReward() {
		return landMarkReward;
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
		LandMarkPlayerReward playerReward = landMarkReward.getPlayerReward(player.getObjectId());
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

	/**
	 * 玩家登录到该副本时处理。
	 * Handle a player logging into this instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogin(Player player) {
		landMarkReward.sendPacket(10, player.getObjectId());
	}
}
