package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.controllers.effect.PlayerEffectController;
import com.aionemu.gameserver.instance.handlers.TimedScoreInstance;
import com.aionemu.gameserver.model.DescriptionId;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;
import com.aionemu.gameserver.model.instance.instancereward.ShugoEmperorVaultReward;
import com.aionemu.gameserver.model.instance.playerreward.ShugoEmperorVaultPlayerReward;
import com.aionemu.gameserver.model.items.storage.Storage;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.services.item.ItemService;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Future;

/**
 * 术古皇帝金库系列副本的公共实现。
 * Shared implementation for the Shugo Emperor Vault instances.
 */
public abstract class AbstractShugoEmperorVaultInstance extends TimedScoreInstance<ShugoEmperorVaultReward> {
	private static final int PREPARATION_DELAY_MS = 60_000;
	private static final int INSTANCE_DURATION_MS = 600_000;
	private static final int RUSTED_VAULT_KEY = 185000222;
	private static final int[] RANK_THRESHOLDS = {878_600, 463_800, 165_100, 54_000, 180};
	private static final int[] RANK_KEY_REWARDS = {6, 4, 3, 2};
	private static final int[] VAULT_EFFECT_IDS = {21829, 21830, 21831, 21832, 21833, 21834};
	/** 普通皇帝宝箱的随机掉落 / random drops from ordinary emperor treasure boxes */
	private static final List<DropChoice> VAULT_TREASURE_DROPS = List.of(
		dropChoice(188054631, 1),
		dropChoice(188054632, 1));
	/** 高级皇帝宝箱的随机掉落 / random drops from premium emperor treasure boxes */
	private static final List<DropChoice> PREMIUM_VAULT_TREASURE_DROPS = List.of(
		dropChoice(188054629, 1),
		dropChoice(188054630, 1),
		dropChoice(188054631, 1),
		dropChoice(188054632, 1));

	private Race spawnRace;
	private long startTime;
	private Map<Integer, StaticDoor> doors;
	private final List<Future<?>> vaultTask = new ArrayList<>();

	/**
	 * 返回该地图的补给箱物品及离场清理映射。
	 * Return this map's supply-box items and removal mappings.
	 * @return 物品映射 / item mappings
	 */
	protected abstract VaultItems vaultItems();

	/**
	 * 记录补给箱物品、实际清理 ID 与计数 ID。
	 * Records supply-box items, removal IDs and count IDs.
	 * @param supplyBoxItems 补给箱发放物品 / items granted by the supply box
	 * @param decrementedItemIds 离场时减少数量的物品 ID / item IDs decremented on exit
	 * @param countedItemIds 查询持有数量的物品 ID / item IDs used to query the held count
	 */
	protected record VaultItems(int[] supplyBoxItems, int[] decrementedItemIds, int[] countedItemIds) {
		protected VaultItems {
			if (decrementedItemIds.length != countedItemIds.length) {
				throw new IllegalArgumentException("Decremented and counted item arrays must have the same length");
			}
		}
	}

	/**
	 * 返回玩家奖励记录。
	 * Return the player's reward record.
	 * @param object 玩家对象 ID / player object id
	 * @return 玩家奖励 / player reward
	 */
	protected ShugoEmperorVaultPlayerReward getPlayerReward(Integer object) {
		return (ShugoEmperorVaultPlayerReward) instanceReward.getPlayerReward(object);
	}

	/**
	 * 为本场副本登记玩家奖励。
	 * Register a player reward for this instance.
	 * @param player 玩家 / player
	 */
	protected void addPlayerReward(Player player) {
		instanceReward.addPlayerReward(new ShugoEmperorVaultPlayerReward(player.getObjectId()));
	}

	/**
	 * 返回本副本奖励对象。
	 * Return this instance's reward object.
	 * @return 奖励对象 / reward object
	 */
	@Override
	public InstanceReward<?> getInstanceReward() {
		return instanceReward;
	}

	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 * @param npc NPC / npc
	 */
	@Override
	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		int index = dropItems.size() + 1;
		switch (npcId) {
			case 235643: //Indirunerk Jonakak's Supply Box.
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						for (int itemId : vaultItems().supplyBoxItems()) {
							dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, itemId, 2));
						}
					}
				}
				break;
			case 832929: //Emperor's Treasure Box.
			case 832930: //Emperor's Quality Treasure Box.
				addRandomDrop(dropItems, npcId, VAULT_TREASURE_DROPS);
				break;
			case 832931: //Emperor's Premium Treasure Box.
				addRandomDrop(dropItems, npcId, PREMIUM_VAULT_TREASURE_DROPS);
				break;
		}
	}

	private void removeItems(Player player) {
		Storage storage = player.getInventory();
		VaultItems items = vaultItems();
		storage.decreaseByItemId(RUSTED_VAULT_KEY, storage.getItemCountByItemId(RUSTED_VAULT_KEY));
		for (int i = 0; i < items.decrementedItemIds().length; i++) {
			int decrementedItemId = items.decrementedItemIds()[i];
			storage.decreaseByItemId(decrementedItemId, storage.getItemCountByItemId(items.countedItemIds()[i]));
		}
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 * @param npc NPC / npc
	 */
	@Override
	public void onDie(Npc npc) {
		int points = 0;
		switch (npc.getObjectTemplate().getTemplateId()) {
			case 235629: //Intruder Skirmisher.
			case 235630: //Intruder Scout.
				points = 180;
				despawnNpc(npc);
				break;
			case 235631: //Brainwashed Peon.
				points = 160;
				despawnNpc(npc);
				break;
			case 235633: //Intruder Marksman.
				points = 1070;
				despawnNpc(npc);
				break;
			case 235634: //Watchman Hokuruki.
				points = 2040;
				despawnNpc(npc);
				// 使用已开启入口前往下一区域。 / Use the open entrance to move to the next area.
				sendMsgByRace(1402781, Race.PC_ALL, 0);
				spawn(832924, 469.53888f, 657.56543f, 396.91852f, (byte) 0, 432);
				spawn(235643, 486.0f, 638.0f, 395.875f, (byte) 108); //Indirunerk Jonakak's Supply Box.
				break;
			case 235635: //Intruder Challenger.
			case 235650: //Intruder Assassin.
				points = 700;
				despawnNpc(npc);
				break;
			case 235637: //Intruder Guard.
				points = 820;
				despawnNpc(npc);
				break;
			case 235640: //Captain Mirez.
				points = 12000;
				despawnNpc(npc);
				// 格拉迪第二军官已出现！准备迎战长刀佐迪卡！ / Gradi's second officer has appeared! Prepare for Longknife Zodica!
				sendMsgByRace(1402679, Race.PC_ALL, 0);
				// 格拉迪的第二随从出现！ / The Second Henchman of Gradi appears!
				sendMsgByRace(1402885, Race.PC_ALL, 2000);
				spawn(235685, 360.03033f, 757.95233f, 398.42203f, (byte) 104); //Longknife Zodica.
				break;
			case 235641: //Shugo Turncoat.
				points = 660;
				despawnNpc(npc);
				break;
			case 235647: //Grand Commander Gradi.
				points = 400000;
				despawnNpc(npc);
				// 所有入侵者已逃离。你肃清了宝库！ / All the intruders have fled. You've cleared the Vault!
				sendMsgByRace(1402681, Race.PC_ALL, 2000);
				spawn(832932, 360.03033f, 757.95233f, 398.42203f, (byte) 104); //The Shugo Emperor's Butler.
				ThreadPoolManager.getInstance().schedule(() -> instance.doOnAllPlayers(this::stopInstance), 3000);
				break;
			case 235649: //Intruder Sniper.
				points = 760;
				despawnNpc(npc);
				break;
			case 235651: //Intruder Gladiator.
				points = 1400;
				despawnNpc(npc);
				break;
			case 235652: //Intruder Warrior.
			case 235653: //Intruder Sharpeye.
				points = 250;
				despawnNpc(npc);
				break;
			case 235660: //Ruthless Jabaraki.
				points = 1740;
				despawnNpc(npc);
				// 格拉迪第一军官已出现！准备迎战队长米雷兹！ / Gradi's first officer has appeared! Prepare for Captain Mirez!
				sendMsgByRace(1402678, Race.PC_ALL, 0);
				// 格拉迪的第一随从出现！ / The First Henchman of Gradi appears!
				sendMsgByRace(1402884, Race.PC_ALL, 2000);
				spawn(235640, 360.03033f, 757.95233f, 398.42203f, (byte) 104); //Captain Mirez.
				break;
			case 235680: //Intruder Brawler.
			case 235681: //Intruder Lookout.
				points = 530;
				despawnNpc(npc);
				break;
			case 235683: //Elite Captain Rupasha.
				points = 272000;
				despawnNpc(npc);
				// 贪婪的格拉迪（入侵指挥官）已出现。准备战斗！ / Greedy Gradi, the intruder commander, has appeared. Get ready for a fight!
				sendMsgByRace(1402743, Race.PC_ALL, 0);
				// 格拉迪的第五随从出现！ / The Fifth Henchman of Gradi appears!
				sendMsgByRace(1402888, Race.PC_ALL, 2000);
				spawn(235647, 360.03033f, 757.95233f, 398.42203f, (byte) 104); //Grand Commander Gradi.
				break;
			case 235684: //Sorcerer Budyn.
				points = 48000;
				despawnNpc(npc);
				// 格拉迪最终军官已出现！准备迎战精英队长鲁帕沙！ / Gradi's final officer has appeared! Prepare for Elite Captain Rupasha!
				sendMsgByRace(1402742, Race.PC_ALL, 0);
				// 格拉迪的第四随从出现！ / The Fourth Henchman of Gradi appears!
				sendMsgByRace(1402887, Race.PC_ALL, 2000);
				spawn(235683, 360.03033f, 757.95233f, 398.42203f, (byte) 104); //Elite Captain Rupasha.
				break;
			case 235685: //Longknife Zodica.
				points = 14400;
				despawnNpc(npc);
				// 格拉迪第三军官已出现！准备迎战巫师布丁！ / Gradi's third officer has appeared! Prepare for Sorcerer Budyn!
				sendMsgByRace(1402680, Race.PC_ALL, 0);
				// 格拉迪的第三随从出现！ / The Third Henchman of Gradi appears!
				sendMsgByRace(1402886, Race.PC_ALL, 2000);
				spawn(235684, 360.03033f, 757.95233f, 398.42203f, (byte) 104); //Sorcerer Budyn.
				break;
		}
		if (instanceReward.getInstanceScoreType().isStartProgress()) {
			instanceReward.addNpcKill();
			instanceReward.addPoints(points);
			sendPacket(npc.getObjectTemplate().getNameId(), points);
		}
	}

	private static void removeEffects(Player player) {
		PlayerEffectController effectController = player.getEffectController();
		for (int effectId : VAULT_EFFECT_IDS) {
			effectController.removeEffect(effectId);
		}
	}

	/**
	 * 玩家离开副本时处理。
	 * Handle a player leaving the instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onLeaveInstance(Player player) {
		removeItems(player);
		removeEffects(player);
		//“玩家名”已离开战斗。 / "Player Name" has left the battle.
		PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400255, player.getName()));
	}

	/**
	 * 玩家从该副本登出时处理。
	 * Handle a player logging out from this instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogOut(Player player) {
		removeItems(player);
		removeEffects(player);
	}

	private int getTime() {
		long result = (int) (System.currentTimeMillis() - startTime);
		return INSTANCE_DURATION_MS - (int) result;
	}

	private void sendPacket(final int nameId, final int point) {
		instance.doOnAllPlayers(member -> {
			if (nameId != 0) {
				PacketSendUtility.sendPacket(member, new SM_SYSTEM_MESSAGE(1400237, new DescriptionId(nameId * 2 + 1), point));
			}
			PacketSendUtility.sendPacket(member, new SM_INSTANCE_SCORE(getTime(), instanceReward, null));
		});
	}

	private int checkRank(int totalPoints) {
		for (int i = 0; i < RANK_THRESHOLDS.length; i++) {
			if (totalPoints >= RANK_THRESHOLDS[i]) {
				return i + 1;
			}
		}
		return RANK_THRESHOLDS.length + 1;
	}

	/**
	 * 启动副本计时/任务。
	 * Start instance timer/tasks.
	 */
	protected void startInstanceTask() {
		vaultTask.add(ThreadPoolManager.getInstance().schedule(() -> {
			instance.doOnAllPlayers(this::stopInstance);
			spawn(832950, 362.71112f, 760.5198f, 398.42203f, (byte) 104); //The Shugo Emperor's Exit.
		}, INSTANCE_DURATION_MS));
	}

	/**
	 * 玩家打开门时处理。
	 * Handle a player opening a door.
	 * @param player 玩家 / player
	 * @param doorId 门 ID / doorId
	 */
	@Override
	public void onOpenDoor(Player player, int doorId) {
		if (doorId == 430) {
			startInstanceTask();
			doors.get(430).setOpen(true);
			// 成员招募窗口已过，无法再招募成员。 / The member recruitment window has passed. You cannot recruit any more members.
			sendMsgByRace(1401181, Race.PC_ALL, 5000);
			// 宝库检测到入侵者！ / Intruders detected in the Vault!
			sendMsgByRace(1402677, Race.PC_ALL, 10000);
			if (canStartBattleFromDoor()) {
				startMainInstanceTimer();
			}
		}
	}

	/**
	 * 玩家进入副本时处理。
	 * Handle a player entering the instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(final Player player) {
		if (!instanceReward.containPlayer(player.getObjectId())) {
			addPlayerReward(player);
		}
		ShugoEmperorVaultPlayerReward playerReward = getPlayerReward(player.getObjectId());
		if (playerReward.isRewarded()) {
			doReward(player);
		}
		if (spawnRace == null) {
			spawnRace = player.getRace();
			spawnVaultRace();
		}
		startPreparationTimer(PREPARATION_DELAY_MS, this::startMainInstanceTimer);
	}

	private void spawnVaultRace() {
		final int templarerk = spawnRace == Race.ASMODIANS ? 833494 : 833491; //Brave Templarerk's Soul.
		final int gladiatorerk = spawnRace == Race.ASMODIANS ? 833495 : 833492; //Furious Gladiatorerk's Soul.
		final int sorcererk = spawnRace == Race.ASMODIANS ? 833496 : 833493; //Roiling Sorcererk's Soul.
		spawn(templarerk, 541.1751f, 302.90582f, 400.49493f, (byte) 76);
		spawn(templarerk, 465.46735f, 638.66113f, 395.375f, (byte) 100);
		spawn(templarerk, 420.09814f, 688.6983f, 398.42203f, (byte) 14);
		spawn(gladiatorerk, 543.03845f, 302.22098f, 400.48618f, (byte) 89);
		spawn(gladiatorerk, 467.3807f, 640.5601f, 395.41f, (byte) 112);
		spawn(gladiatorerk, 417.19376f, 691.69653f, 398.42203f, (byte) 14);
		spawn(sorcererk, 544.87866f, 302.53723f, 400.55246f, (byte) 98);
		spawn(sorcererk, 467.43195f, 643.59753f, 395.5f, (byte) 6);
		spawn(sorcererk, 414.0031f, 694.8936f, 398.42203f, (byte) 14);
	}

	private void startMainInstanceTimer() {
		cancelRunningPreparation();
		startTime = System.currentTimeMillis();
		instanceReward.setInstanceScoreType(InstanceScoreType.START_PROGRESS);
		sendPacket(0, 0);
	}

	/**
	 * 停止副本并结算。
	 * Stop the instance and settle.
	 * @param player 玩家 / player
	 */
	protected void stopInstance(Player player) {
		cancelScheduledTasks(vaultTask);
		int rank = checkRank(instanceReward.getPoints());
		instanceReward.setRank(rank);
		instanceReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
		doReward(player);
		sendPacket(0, 0);
	}

	/**
	 * 结算并发放奖励。
	 * Settle and grant rewards.
	 * @param player 玩家 / player
	 */
	@Override
	public void doReward(Player player) {
		ShugoEmperorVaultPlayerReward playerReward = getPlayerReward(player.getObjectId());
		if (!playerReward.isRewarded()) {
			playerReward.setRewarded();
			int rank = instanceReward.getRank();
			if (rank >= 1 && rank <= RANK_KEY_REWARDS.length) {
				int keyCount = RANK_KEY_REWARDS[rank - 1];
				playerReward.setRustedVaultKey(keyCount);
				ItemService.addItem(player, RUSTED_VAULT_KEY, keyCount);
			}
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
		instanceReward = new ShugoEmperorVaultReward(mapId, instanceId);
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
		cancelScheduledTasks(vaultTask);
		isInstanceDestroyed = true;
		instanceReward.clear();
		doors.clear();
	}
}
