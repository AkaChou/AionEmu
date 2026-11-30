package com.aionemu.gameserver.instance.handlers.scripts.crucible;


import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.ai2.manager.WalkManager;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.DescriptionId;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.StageType;
import com.aionemu.gameserver.model.instance.playerreward.CruciblePlayerReward;
import com.aionemu.gameserver.model.items.storage.Storage;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_STAGE_INFO;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.questEngine.model.QuestState;
import com.aionemu.gameserver.questEngine.model.QuestStatus;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.services.instance.InstanceService;
import com.aionemu.gameserver.services.item.ItemService;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;
import com.aionemu.gameserver.world.knownlist.Visitor;
import com.aionemu.gameserver.world.zone.ZoneName;

import java.util.Set;
import java.util.concurrent.Future;

/**
 * 熔炉挑战副本事件处理器。
 * Instance event handler for Crucible Challenge.
 * @author Encom
 */

@InstanceID(300320000)
public class CrucibleChallengeInstance extends CrucibleInstance
{
	/** die 次数 / die count */
		private int dieCount;
	/** 刷新数量 / spawn count */
		private int spawnCount;
	/** stage1count / stage1count */
		private int stage1Count;
	/** 奖励统计 / reward count */
		private int rewardCount;
	/** bonus timer / bonus timer */
		private Future<?> bonusTimer;

	/**
	 * 副本创建时初始化逻辑。
	 * Initialize logic when the instance is created.
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		scheduleSpawn(205668, 345.77954f, 1662.6697f, 95.25f, (byte) 0, 10000);
		scheduleSpawn(205682, 383.3434f, 1667.2977f, 97.79293f, (byte) 60, 10000);
	}

	private void removeItems(Player player) {
		Storage storage = player.getInventory();
        storage.decreaseByItemId(186000124, storage.getItemCountByItemId(186000124)); // 败者复活券 / Worthiness Ticket.
		storage.decreaseByItemId(186000125, storage.getItemCountByItemId(186000125)); // 败者复活券 / Worthiness Ticket.
		storage.decreaseByItemId(186000134, storage.getItemCountByItemId(186000134)); // 败者复活券 / Worthiness Ticket.
	}

	/**
	 * 玩家进入副本时处理。
	 * Handle a player entering the instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(Player player) {
		super.onEnterInstance(player);
		sendPacket(0, 0);
		sendEventPacket();
	}

	private void sendPacket(final int nameId, final int points) {
		instance.doOnAllPlayers(new Visitor<>() {
			/**
			 * 处理 visit。
			 * Handle visit.
			 * @param player 玩家 / player
			 */
			@Override
			public void visit(Player player) {
				if (player.isOnline()) {
					PacketSendUtility.sendPacket(player, new SM_INSTANCE_SCORE(instanceReward));
					if (nameId != 0) {
						PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400237, new DescriptionId(nameId * 2 + 1), points));
					}
				}
			}
		});
	}

	private void sendEventPacket() {
		instance.doOnAllPlayers(new Visitor<>() {
            /**
             * 处理 visit。
             * Handle visit.
             * @param player 玩家 / player
             */
            @Override
            public void visit(Player player) {
                if (player.isOnline()) {
                    PacketSendUtility.sendPacket(player, new SM_INSTANCE_STAGE_INFO(2, stageType.getId(), stageType.getType()));
                }
            }
        });
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 * npc
	 */
	@Override
	public void onDie(final Npc npc) {
		int points = 0;
		switch (npc.getNpcId()) {
			case 217786: //Dukaki Guard.
            case 217787: //Kaliga's Servant.
			case 217803: //Dukaki Cook.
			case 217842: //Starved Karnif.
			case 217844: //Thirsty Bladestorm Spirit.
                points += 250;
            break;
            case 217784: //Contorted Malodor.
			case 217785: //Contorted Malodor.
                points += 500;
            break;
			case 217783: //Grissil Of Verdure.
			    points += 1000;
            break;
            case 217797: //Tirratirra.
            case 217798: //Graceful Mira.
            case 217799: //Beautiful Himara.
			case 217800: //Trainee Shoruken.
            case 217801: //Trainee Attatuken.
                points += 2000;
            break;
			case 217843: //Head Greentooth.
			case 217845: //Whihazad.
			case 217847: //Fiery Gomju.
                points += 3500;
            break;
            case 217788: //Research Leader MuMu Ham.
            case 217789: //Bossman Nukiti.
            case 217790: //Drudgelord Kakiti.
			case 217794: //Hamerun Leechsoul.
                points += 5000;
            break;
			case 217791: //Justicetaker Wyr.
			case 217792: //Hamam The Torturer.
			case 217793: //Lady Angerr.
			case 217795: //Kaliga The Unjust.
			    points += 5000;
            break;
			case 218562: // 盖诺提 / Genoti.
			case 218564: // 布斯坦特 / Bustant.
            case 218565: // 昂帕灵 / Angparinerk.
			case 217806: // 佩佩隆 / Paepaerunerk.
            case 217807: // 马库斯 / Macus.
            case 217808: // 埃乌梅洛斯 / Eumelos.
            case 217809: // 贝尔丽亚 / Bellia.
            case 217810: // 希凯雅 / Hygea.
            case 217811: // 卡尔斯坦 / Kalsten.
            case 217812: // 提阿尔皮 / Thialfi.
            case 217813: //Ve.
            case 217814: // 李帕贝尔加 / Lyfjaberga.
            case 217815: // 佩鲁斯 / Berus.
            case 217816: // 弗里伊杜斯 / Polyidus.
			case 217818: // 罗斯科巴 / Roskva.
                points += 7000;
            break;
			case 218192: //Rank 5, Elyos Soldier Odos.
			case 218200: //Rank 5 Asmodian Soldier Mediatec.
            case 217819: //Vanktrist Spacetwine.
                points += 10000;
            break;
		} if (points != 0) {
			getPlayerReward(instance.getSoloPlayerObj()).addPoints(points);
			sendPacket(npc.getObjectTemplate().getNameId(), points);
		}
		int npcId = 0;
		switch (npc.getNpcId()) {
			case 217785:
			case 217784:
				npcId = npc.getNpcId();
				stage1Count++;
				if (stage1Count == 2) {
					scheduleSpawn(npcId, 342.855f, 1652.6703f, 95.63069f, (byte) 0, 1000);
					scheduleSpawn(npcId, 342.83942f, 1673.2863f, 95.66078f, (byte) 0, 2000);
				}
				despawnNpc(npc);
				if (getNpcs(npcId).isEmpty()) {
					//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
					sendMsgByRace(1400929, Race.PC_ALL, 0);
					setEvent(StageType.START_STAGE_1_ROUND_2, 2000);
					scheduleSpawn(217783, 337.82263f, 1662.9073f, 95.27217f, (byte) 0, 2000);
				}
			break;
			case 217783:
				despawnNpc(npc);
				setEvent(StageType.PASS_STAGE_1, 0);
				//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
				sendMsgByRace(1400929, Race.PC_ALL, 2000);
				//你已通过第 %0 阶段！ / You have passed Stage %0!
				sendMsgByRace(1400930, Race.PC_ALL, 4000);
				scheduleSpawn(217758, 347.24026f, 1660.2524f, 95.35922f, (byte) 0, 0); // 败者复活券 / Worthiness Ticket.
				scheduleSpawn(205674, 345.52954f, 1662.6697f, 95.25f, (byte) 0, 0);
			break;
			case 217843:
			case 217845:
				despawnNpc(npc);
				scheduleSpawn(217848, 1309.2858f, 1732.6802f, 316.0825f, (byte) 0, 1000);
				scheduleSpawn(217848, 1306.1871f, 1731.7861f, 316.25168f, (byte) 0, 1000);
				scheduleSpawn(217848, 1308.4879f, 1734.4999f, 316f, (byte) 0, 1000);
				scheduleSpawn(217848, 1308.67419f, 1736.2063f, 316f, (byte) 0, 1000);
				scheduleSpawn(217848, 1306.9414f, 1736.5365f, 316f, (byte) 0, 1000);
				scheduleSpawn(217848, 1305.2534f, 1735.1603f, 315.94586f, (byte) 0, 1000);
				//第 %0 轮开始！ / Round %0 begins!
				sendMsgByRace(1400928, Race.PC_ALL, 4000);
				setEvent(StageType.START_STAGE_3_ROUND_2, 2000);
				//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
				sendMsgByRace(1400929, Race.PC_ALL, 0);
				scheduleSpawn(217847, 1307.2786f, 1734.3274f, 316f, (byte) 0, 2000);
				// 阻止戈姆朱进行无意义的屠杀！ / Stop Gomju from perpetrating a senseless massacre!
				sendMsgByRace(1401086, Race.PC_ALL, 3000);
				ThreadPoolManager.getInstance().schedule(new Runnable() {
					/**
					 * 处理 run。
					 * Handle run.
					 */
					@Override
					public void run() {
						despawnNpcs(getNpcs(217848));
					}
				}, 20000);
			break;
			case 217847:
				despawnNpc(npc);
				setEvent(StageType.PASS_STAGE_3, 0);
				//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
				sendMsgByRace(1400929, Race.PC_ALL, 2000);
				//你已通过第 %0 阶段！ / You have passed Stage %0!
				sendMsgByRace(1400930, Race.PC_ALL, 4000);
				scheduleSpawn(205676, 1307.6722f, 1732.9865f, 316.07373f, (byte) 6, 0);
			break;
			case 217788:
			case 217789:
			case 217790:
				despawnNpc(npc);
				despawnNpcs(getNpcs(217786)); //Dukaki Guard.
				setEvent(StageType.START_STAGE_4_ROUND_2, 2000);
				//第 %0 轮开始！ / Round %0 begins!
				sendMsgByRace(1400928, Race.PC_ALL, 4000);
				//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
				sendMsgByRace(1400929, Race.PC_ALL, 0);
				scheduleSpawn(217794, 1271f, 791.5752f, 436.63998f, (byte) 0, 2000);
			break;
			case 217791:
			case 217792:
			case 217793:
				despawnNpc(npc);
				despawnNpcs(getNpcs(217787)); //Kaliga's Servant.
				setEvent(StageType.START_STAGE_4_ROUND_2, 2000);
				//第 %0 轮开始！ / Round %0 begins!
				sendMsgByRace(1400928, Race.PC_ALL, 4000);
				//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
				sendMsgByRace(1400929, Race.PC_ALL, 0);
				scheduleSpawn(217795, 1258.8425f, 237.91522f, 405.3968f, (byte) 0, 2000);
			break;
			case 217794:
				despawnNpc(npc);
				scheduleSpawn(217820, 1266.9661f, 791.5348f, 436.64014f, (byte) 0, 2000);
				//第 %0 轮开始！ / Round %0 begins!
				sendMsgByRace(1400928, Race.PC_ALL, 4000);
				//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
				sendMsgByRace(1400929, Race.PC_ALL, 0);
				setEvent(StageType.START_BONUS_STAGE_4, 2000);
			break;
			case 217795:
				despawnNpc(npc);
				scheduleSpawn(217820, 1251.1598f, 237.97736f, 405.3968f, (byte) 0, 2000);
				//第 %0 轮开始！ / Round %0 begins!
				sendMsgByRace(1400928, Race.PC_ALL, 4000);
				//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
				sendMsgByRace(1400929, Race.PC_ALL, 0);
				setEvent(StageType.START_BONUS_STAGE_4, 2000);
			break;
			case 217786:
			case 217787:
				despawnNpc(npc);
			break;
			case 217807:
			case 217808:
			case 217809:
			case 217810:
			case 217811:
			case 217812:
			case 217813:
			case 217814:
				despawnNpc(npc);
				setEvent(StageType.START_STAGE_5_ROUND_2, 2000);
				//第 %0 轮开始！ / Round %0 begins!
				sendMsgByRace(1400928, Race.PC_ALL, 4000);
				//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
				sendMsgByRace(1400929, Race.PC_ALL, 0);
				npcId = switch (Rnd.get(1, 6)) {
					case 1 -> 217806;
					case 2 -> 217815;
					case 3 -> 217818;
					case 4 -> 218562;
					case 5 -> 218564;
					case 6 -> 218565;
					default -> npcId;
				};
				scheduleSpawn(npcId, 332.3786f, 349.31204f, 96.090935f, (byte) 0, 2000);
			break;
			case 217806:
			case 217815:
			case 217818:
			case 218562:
			case 218564:
			case 218565:
				despawnNpc(npc);
				setEvent(StageType.PASS_STAGE_5, 0);
				//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
				sendMsgByRace(1400929, Race.PC_ALL, 2000);
				//你已通过第 %0 阶段！ / You have passed Stage %0!
				sendMsgByRace(1400930, Race.PC_ALL, 4000);
				scheduleSpawn(205678, 346.64798f, 349.25586f, 96.090965f, (byte) 0, 0);
			break;
			case 217819:
				ThreadPoolManager.getInstance().schedule(new Runnable() {
					/**
					 * 处理 run。
					 * Handle run.
					 */
					@Override
					public void run() {
						Player player = null;
						if (!instance.getPlayersInside().isEmpty()) {
							player = instance.getPlayersInside().getFirst();
						}
						despawnNpc(npc);
						if (player != null) {
							QuestState qs = player.getQuestStateList().getQuestState(player.getRace() == Race.ASMODIANS ? 28208 : 18208);
							if (qs != null && qs.getStatus() == QuestStatus.START) {
								if (qs.getQuestVarById(0) == 1 ||
								    qs.getQuestVarById(1) == 4) { //Kill x5 Vanktrist Spacetwine.
									scheduleSpawn(730459, 1765.7104f, 1281.2388f, 389.11743f, (byte) 0, 2000);
									return;
								}
							}
						}
						setEvent(StageType.PASS_STAGE_6, 0);
						//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
						sendMsgByRace(1400929, Race.PC_ALL, 2000);
						//你已通过第 %0 阶段！ / You have passed Stage %0!
						sendMsgByRace(1400930, Race.PC_ALL, 4000);
						scheduleSpawn(205679, 1765.522f, 1282.1051f, 389.11743f, (byte) 0, 2000);
					}
				}, 4000);
			break;
			case 217837:
			case 217838:
				Player player = npc.getAggroList().getMostPlayerDamage();
				if (player != null) {
					if (player.isInsideZone(ZoneName.get("TRAINING_ROOM_04B_300320000"))) {
						scheduleSpawn(217820, 1251.1598f, 237.97736f, 405.3968f, (byte) 0, 0);
					} else if (player.isInsideZone(ZoneName.get("TRAINING_ROOM_04A_300320000"))) {
						scheduleSpawn(217820, 1266.9661f, 791.5348f, 436.64014f, (byte) 0, 0);
					}
				}
				despawnNpc(npc);
			break;
			case 217800: //Shoruken.
			case 217801: //Attatuken.
				despawnNpc(npc);
				if (getNpcs(217800).isEmpty() &&
				    getNpcs(217801).isEmpty()) {
					//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
					sendMsgByRace(1400929, Race.PC_ALL, 0);
					startBonusStage2();
				}
			break;
			case 217802:
				despawnNpc(npc);
				despawnNpcs(getNpcs(217803));
				// 波比被杜卡基厨师抓住……整只烤了！ / Poppy was captured by the Dukaki Cooks... and roasted whole!
				sendMsgByRace(1401075, Race.PC_ALL, 0);
				scheduleSpawn(218570, 1780.5371f, 307.3513f, 469.25f, (byte) 0, 0); //Whole Roast Poppy.
				bonusTimer.cancel(false);
				passStage2();
			break;
			case 217797:
			case 217798:
			case 217799:
				despawnNpc(npc);
				if (getNpcs(217797).isEmpty() &&
				    getNpcs(217798).isEmpty() &&
					getNpcs(217799).isEmpty()) {
					//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
					sendMsgByRace(1400929, Race.PC_ALL, 0);
					startBonusStage2();
				}
			break;
			case 217803:
				despawnNpc(npc);
				dieCount++;
				if (dieCount == 5) {
					// 还剩 5 名杜卡基厨师。 / There are 5 Dukaki Cooks remaining.
					sendMsgByRace(1401068, Race.PC_ALL, 0);
					// 小心！波比生命值很低。 / Careful! Poppy's health is very low.
					sendMsgByRace(1401069, Race.PC_ALL, 2000);
					// 波比几乎到达避难处。再坚持一点！ / Poppy has almost reached the refuge. Just a little bit further!
					sendMsgByRace(1401070, Race.PC_ALL, 4000);
				} if (bonusTimer.isCancelled() && getNpcs(217803).isEmpty()) {
					passStage2();
					Npc poppy = getNpc(217802);
					if (poppy != null) {
						// 波比安全到达避难处。救援成功！ / Poppy has reached the refuge safely. A successful rescue!
						sendMsgByRace(1401071, Race.PC_ALL, 0);
						// 你已消灭全部杜卡基厨师并成功救出波比！ / You have eliminated all of the Dukaki Cooks and successfully rescued Poppy!
						sendMsgByRace(1401072, Race.PC_ALL, 3000);
						scheduleSpawn(218571, poppy.getX(), poppy.getY(), poppy.getZ(), (byte) 0, 0); //Poppy's Present.
						poppy.getController().onDelete();
					}
				}
			break;
			case 217844:
			case 217842:
				final int fnpcId = npc.getNpcId();
				despawnNpc(npc);
				if (getNpcs(fnpcId).size() == 2) {
					ThreadPoolManager.getInstance().schedule(new Runnable() {
						/**
						 * 处理 run。
						 * Handle run.
						 */
						@Override
						public void run() {
							//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
							sendMsgByRace(1400929, Race.PC_ALL, 0);
							startStage3Round1_1(fnpcId);
						}
					}, 5000);
				}
			break;
			case 218192: //Rank 5, Elyos Soldier Odos.
				despawnNpc(npc);
				//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
				sendMsgByRace(1400929, Race.PC_ALL, 0);
				scheduleSpawn(217833, 1765.1195f, 313.09018f, 469.25f, (byte) 119, 2000); //Box Bonus (Stage Bonus 6)
				scheduleSpawn(730460, 1804.46f, 309.16406f, 469.25f, (byte) 63, 2000); //Crucible Rift Exit.
            break;
			case 218200: //Rank 5, Asmodian Soldier Mediatec.
				despawnNpc(npc);
				//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
				sendMsgByRace(1400929, Race.PC_ALL, 0);
				scheduleSpawn(217833, 1765.1195f, 313.09018f, 469.25f, (byte) 119, 2000); //Box Bonus (Stage Bonus 6)
				scheduleSpawn(730460, 1804.46f, 309.16406f, 469.25f, (byte) 63, 2000); //Crucible Rift Exit.
            break;
		}
	}

	private void startStage3Round1_1(int npcId) {
		int bossId = switch (npcId) {
			case 217844 -> 217845;
			case 217842 -> 217843;
			default -> 0;
		};
		scheduleSpawn(bossId, 1287.6239f, 1724.2721f, 317.1485f, (byte) 6, 2000);
		despawnNpcs(getNpcs(npcId));
		despawnNpc(getNpc(217840));
		despawnNpc(getNpc(218560));
		despawnNpc(getNpc(218561));
		despawnNpc(getNpc(217841));
	}

	/**
	 * 结算并发放奖励。
	 * Settle and grant rewards.
	 * @param player 玩家 / player
	 */
	@Override
	public void doReward(Player player) {
		CruciblePlayerReward playerReward = getPlayerReward(player.getObjectId());
		float reward = 0.02f * playerReward.getPoints();
		if (!playerReward.isRewarded()) {
			playerReward.setRewarded();
			ItemService.addItem(player, 186000130, (int) reward); //Crucible Insignia.
			playerReward.setInsignia((int) reward);
			instanceReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
		} else {
			TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
		}
		PacketSendUtility.sendPacket(player, new SM_INSTANCE_SCORE(instanceReward));
	}

	private void startBonusStage2() {
		ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				//第 %0 轮开始！ / Round %0 begins!
				sendMsgByRace(1400928, Race.PC_ALL, 4000);
				setEvent(StageType.START_BONUS_STAGE_2, 2000);
			}
		}, 2000);
		ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				// 波比正逃离杜卡基厨师。消灭他们并帮助波比到达避难处。 / Poppy is running from the Dukaki Cooks. Eliminate them and help Poppy to reach the refuge.
				sendMsgByRace(1401067, Race.PC_ALL, 1000);
				startWalk((Npc) spawn(217802, 1780.5371f, 307.3513f, 469.25f, (byte) 0), "PoppyOnTheRun"); //Poppy.
			}
		}, 1000);
		bonusTimer = ThreadPoolManager.getInstance().scheduleAtFixedRate(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				spawnCount++;
				spawnBonus2();
				if (spawnCount == 10) {
					bonusTimer.cancel(false);
				}
			}
		}, 12000, 4000);
	}

	private void startWalk(final Npc npc, final String walkId) {
		ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				if (!isInstanceDestroyed) {
					npc.getSpawn().setWalkerId(walkId);
					WalkManager.startWalking((NpcAI2) npc.getAi2());
					npc.setState(1);
					PacketSendUtility.broadcastPacket(npc, new SM_EMOTION(npc, EmotionType.START_EMOTE2, 0, npc.getObjectId()));
				}
			}
		}, 2000);
	}

	private void spawnBonus2() {
		switch (spawnCount) {
			case 1:
				scheduleSpawn(217803, 1789.923f, 310.853f, 469.25f, (byte) 0, 0);
			break;
			case 2:
				scheduleSpawn(217803, 1780.9126f, 315.63382f, 469.25f, (byte) 0, 0);
			break;
			case 3:
				// 杜卡基厨师攻击并打伤了波比！ / The Dukaki Cooks attacked and wounded Poppy!
				sendMsgByRace(1401082, Race.PC_ALL, 0);
				scheduleSpawn(217803, 1784.4752f, 300.1912f, 469.25f, (byte) 0, 0);
			break;
			case 4:
				scheduleSpawn(217803, 1793.2847f, 312.59842f, 469.25f, (byte) 0, 0);
			break;
			case 5:
				scheduleSpawn(217803, 1777.6609f, 316.1443f, 469.25f, (byte) 0, 0);
			break;
			case 6:
				scheduleSpawn(217803, 1776.5625f, 299.30347f, 469.25f, (byte) 0, 0);
			break;
			case 7:
				scheduleSpawn(217803, 1793.6469f, 301.40973f, 469.25f, (byte) 0, 0);
			break;
			case 8:
				// 波比遭到杜卡基厨师攻击。他们打算把波比烤了当晚餐！ / Poppy was attacked by the Dukaki Cooks. They're planning to roast Poppy for dinner!
				sendMsgByRace(1401083, Race.PC_ALL, 0);
				scheduleSpawn(217803, 1797.4891f, 310.50418f, 469.25f, (byte) 0, 0);
			break;
			case 9:
				scheduleSpawn(217803, 1782.552f, 319.43973f, 469.25f, (byte) 0, 0);
			break;
			case 10:
				scheduleSpawn(217803, 1776.1577f, 305.80396f, 469.25f, (byte) 0, 0);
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
		instanceReward.clear();
		if (bonusTimer != null) {
			bonusTimer.cancel(false);
		}
	}

	private void passStage2() {
		setEvent(StageType.PASS_STAGE_2, 0);
		//你已清除第 %0 轮全部敌人。 / You have eliminated all enemies in Round %0.
		sendMsgByRace(1400929, Race.PC_ALL, 2000);
		//你已通过第 %0 阶段！ / You have passed Stage %0!
		sendMsgByRace(1400930, Race.PC_ALL, 4000);
		scheduleSpawn(205675, 1784.5883f, 306.98645f, 469.25f, (byte) 0, 0);
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 * 玩家 / player
	 * @param lastAttacker 最后攻击者 / last attacker
	 * result
	 */
	@Override
	public boolean onDie(final Player player, Creature lastAttacker) {
		super.onDie(player, lastAttacker);
		int place = 0;
		if (isInZone(ZoneName.get("TRAINING_ROOM_01_300320000"), player)) {
			place = 1;
		} else if (isInZone(ZoneName.get("TRAINING_ROOM_02_300320000"), player)) {
			place = 2;
		} else if (isInZone(ZoneName.get("TRAINING_ROOM_03_300320000"), player)) {
			place = 3;
		} else if (isInZone(ZoneName.get("TRAINING_ROOM_04B_300320000"), player)) {
			place = 4;
		} else if (isInZone(ZoneName.get("TRAINING_ROOM_04A_300320000"), player)) {
			place = 5;
		} else if (isInZone(ZoneName.get("TRAINING_ROOM_05_300320000"), player)) {
			place = 6;
		} else if (isInZone(ZoneName.get("TRAINING_ROOM_06_300320000"), player)) {
			place = 7;
		}
		getPlayerReward(player.getObjectId()).setSpawnPosition(place);
		ThreadPoolManager.getInstance().schedule(new Runnable() {
            /**
             * 处理 run。
             * Handle run.
             */
            @Override
            public void run() {
                onReviveEvent(player);
            }
        }, 13000);
		return true;
	}

	protected void teleport(Player player, float x, float y, float z, byte h) {
		TeleportService2.teleportTo(player, mapId, instanceId, x, y, z, h);
	}

	/**
	 * 处理玩家复活事件。
	 * Handle a player revive event.
	 * 玩家 / player
	 * result
	 */
	@Override
	public boolean onReviveEvent(Player player) {
		super.onReviveEvent(player);
		switch (getPlayerReward(player.getObjectId()).getSpawnPosition()) {
			case 1:
				teleport(player, 380.35417f, 1663.3583f, 97.60156f, (byte) 0);
			break;
			case 2:
				teleport(player, 1819.8119f, 304.92932f, 469.4142f, (byte) 0);
			break;
			case 3:
				teleport(player, 1354.9386f, 1748.1531f, 318.6173f, (byte) 70);
			break;
			case 4:
				teleport(player, 1294.1417f, 234.49684f, 406.0368f, (byte) 0);
			break;
			case 5:
				teleport(player, 1307.3776f, 790.7324f, 437.29678f, (byte) 0);
			break;
			case 6:
				teleport(player, 381.7477f, 346.63913f, 96.74763f, (byte) 0);
			break;
			case 7:
				teleport(player, 1750.2677f, 1253.5453f, 389.11765f, (byte) 10);
			break;
		}
		return true;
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

	/**
	 * 玩家请求退出副本时处理。
	 * Handle a player exit request.
	 * @param player 玩家 / player
	 */
	@Override
	public void onExitInstance(Player player) {
		removeItems(player);
		InstanceService.destroyInstance(player.getPosition().getWorldMapInstance());
		// “玩家名”退出训练并离开了试炼场。 / "Player Name" dropped out of training and left the Crucible.
		PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400962, player.getName()));
	}

	/**
	 * 玩家登录到该副本时处理。
	 * Handle a player logging into this instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogin(Player player) {
		sendPacket(0, 0);
		sendEventPacket();
		if (getPlayerReward(player.getObjectId()).isRewarded()) {
			doReward(player);
		}
	}

	/**
	 * 玩家停止训练时处理。
	 * Handle a player stopping training.
	 * @param player 玩家 / player
	 */
	@Override
	public void onStopTraining(Player player) {
		doReward(player);
	}

	/**
	 * 副本阶段变更时处理。
	 * Handle instance stage change.
	 * @param type 阶段类型 / stage type
	 */
	@Override
	public void onChangeStage(StageType type) {
		setEvent(type, 2000);
		int npcId = 0, barrelId = 0;
		Player player = null;
		if (!instance.getPlayersInside().isEmpty()) {
			player = instance.getPlayersInside().getFirst();
		} switch (stageType) {
			case START_STAGE_1_ROUND_1:
				//第 %0 轮开始！ / Round %0 begins!
				sendMsgByRace(1400928, Race.PC_ALL, 2000);
				npcId = switch (Rnd.get(1, 2)) {
					case 1 -> 217784;
					case 2 -> 217785;
					default -> npcId;
				};
				scheduleSpawn(npcId, 334.85098f, 1657.8495f, 95.77262f, (byte) 0, 2000);
				scheduleSpawn(npcId, 334.74506f, 1668.7478f, 95.67427f, (byte) 0, 3000);
				scheduleSpawn(npcId, 350.63846f, 1663.84f, 95.385f, (byte) 0, 4000);
			break;
			case START_STAGE_2_ROUND_1:
				//第 %0 轮开始！ / Round %0 begins!
				sendMsgByRace(1400928, Race.PC_ALL, 2000);
				switch (Rnd.get(1, 2)) {
					case 1:
						scheduleSpawn(217800, 1779.9993f, 305.76697f, 469.25f, (byte) 30, 2000);
						scheduleSpawn(217801, 1779.9845f, 308.82013f, 469.25f, (byte) 90, 2000);
					break;
					case 2:
						scheduleSpawn(217797, 1771.5549f, 307.09192f, 469.25f, (byte) 30, 2000);
						scheduleSpawn(217798, 1775.9717f, 317.69516f, 469.25f, (byte) 90, 3000);
						scheduleSpawn(217799, 1775.9646f, 296.3559f, 469.25f, (byte) 90, 4000);
					break;
				}
			break;
			case START_STAGE_3_ROUND_1:
				//第 %0 轮开始！ / Round %0 begins!
				sendMsgByRace(1400928, Race.PC_ALL, 2000);
				switch (Rnd.get(1, 2)) {
					case 1:
						// 砸碎肉桶以引诱并消灭饥饿的卡尼夫。 / Smash the Meat Barrel to lure and destroy the Starved Karnifs.
						sendMsgByRace(1401084, Race.PC_ALL, 0);
						npcId = 217842;
						barrelId = 217840;
					break;
					case 2:
						// 砸碎奥德桶以引诱并消灭干渴的精灵。 / Smash the Aether Barrel to lure and destroy the Thirsty Spirits.
						sendMsgByRace(1401085, Race.PC_ALL, 0);
						npcId = 217844;
						barrelId = 218560;
					break;
				}
				scheduleSpawn(barrelId, 1302.4689f, 1732.1583f, 316.4486f, (byte) 0, 2000);
				scheduleSpawn(npcId, 1288.6692f, 1730.5212f, 316.85333f, (byte) 0, 2000);
				scheduleSpawn(npcId, 1296.7896f, 1726.1091f, 316.82837f, (byte) 0, 2000);
				scheduleSpawn(npcId, 1294.3018f, 1730.9f, 316.875f, (byte) 0, 2000);
				scheduleSpawn(npcId, 1292.1957f, 1726.921f, 316.875f, (byte) 0, 2000);
				scheduleSpawn(npcId, 1293.0376f, 1722.3871f, 316.93515f, (byte) 0, 2000);
			break;
			case START_HARAMEL_STAGE_4_ROUND_1:
				//第 %0 轮开始！ / Round %0 begins!
				sendMsgByRace(1400928, Race.PC_ALL, 2000);
				npcId = switch (Rnd.get(1, 3)) {
					case 1 -> 217788;
					case 2 -> 217789;
					case 3 -> 217790;
					default -> npcId;
				};
				scheduleSpawn(217786, 1263.4213f, 791.8533f, 436.64014f, (byte) 60, 2000);
				scheduleSpawn(217786, 1267.2097f, 804.04456f, 436.64008f, (byte) 60, 3000);
				scheduleSpawn(217786, 1267.0653f, 781.0253f, 436.64017f, (byte) 60, 4000);
				scheduleSpawn(npcId, 1253.5984f, 791.6149f, 436.64008f, (byte) 0, 8000);
			break;
			case START_KROMEDE_STAGE_4_ROUND_1:
				//第 %0 轮开始！ / Round %0 begins!
				sendMsgByRace(1400928, Race.PC_ALL, 2000);
				npcId = switch (Rnd.get(1, 3)) {
					case 1 -> 217791;
					case 2 -> 217792;
					case 3 -> 217793;
					default -> npcId;
				};
				scheduleSpawn(217787, 1252.525f, 248.50781f, 405.38016f, (byte) 60, 2000);
				scheduleSpawn(217787, 1250.0901f, 237.69656f, 405.39676f, (byte) 60, 3000);
				scheduleSpawn(217787, 1253.0117f, 225.77977f, 405.3801f, (byte) 60, 4000);
				scheduleSpawn(npcId, 1242.3618f, 237.89081f, 405.3801f, (byte) 0, 8000);
			break;
			case START_STAGE_5_ROUND_1:
				//第 %0 轮开始！ / Round %0 begins!
				sendMsgByRace(1400928, Race.PC_ALL, 2000);
				npcId = switch (Rnd.get(1, 8)) {
					case 1 -> 217807;
					case 2 -> 217808;
					case 3 -> 217809;
					case 4 -> 217810;
					case 5 -> 217811;
					case 6 -> 217812;
					case 7 -> 217813;
					case 8 -> 217814;
					default -> npcId;
				};
				scheduleSpawn(npcId, 335.7365f, 337.93097f, 96.0909f, (byte) 0, 2000);
			break;
			case START_STAGE_6_ROUND_1:
				//第 %0 轮开始！ / Round %0 begins!
				sendMsgByRace(1400928, Race.PC_ALL, 2000);
				scheduleSpawn(217819, 1769.4579f, 1290.9342f, 389.11728f, (byte) 80, 2000);
			break;
		}
	}

	private void scheduleSpawn(final int npcId, final float x, final float y, final float z, final byte h, int time) {
		ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				if (!isInstanceDestroyed) {
					spawn(npcId, x, y, z, h);
				}
			}
		}, time);
	}

	private void setEvent(StageType type, int time) {
		this.stageType = type;
		ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				sendEventPacket();
			}
		}, time);
	}

	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 * npc
	 */
	@Override
	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		Integer object = instance.getSoloPlayerObj();
		switch (npcId) {
			case 217758: //Worthiness Ticket Box (Fin Stage 1)
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 186000124, 1)); // 败者复活券 / Worthiness Ticket.
			break;
			case 217833: //Bonus Box (Fin Stage 6 Bonus)
				switch (Rnd.get(1, 6)) {
				    case 1:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 168000135, 1)); //Godstone: Inggness's Calmness.
				    break;
					case 2:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 168000136, 1)); //Godstone: Vanktrist's Tears.
				    break;
					case 3:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 168000137, 1)); //Godstone: Tymora's Training.
				    break;
					case 4:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 168000138, 1)); //Godstone: Mazion's Order.
				    break;
					case 5:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 168000139, 1)); //Godstone: Kijan's Outcry.
				    break;
					case 6:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 168000140, 1)); //Godstone: Walzen's Vow.
				    break;
				} switch (Rnd.get(1, 5)) {
					case 1:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190080005, 2)); //低级随从契约。 / Lesser Minion Contract.
					break;
					case 2:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190080006, 2)); //高级随从契约。 / Greater Minion Contract.
					break;
					case 3:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190080007, 2)); //大型随从契约。 / Major Minion Contract.
					break;
					case 4:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190080008, 2)); //可爱随从契约。 / Cute Minion Contract.
					break;
					case 5:
					    dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190200000, 50)); //Minium.
					break;
				}
			break;
			case 218571: //Poppy Present (Fin Stage 2 Bonus)
				switch (Rnd.get(1, 8)) {
				    case 1:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 170490013, 1)); //[Souvenir] Barbecued Poppy.
				    break;
					case 2:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190000075, 1)); //Runaway Poppy Egg.
				    break;
					case 3:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 170490009, 1)); //[Souvenir] Returned Poppy.
				    break;
					case 4:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 170495012, 1)); //[Souvenir] Returned Poppy.
				    break;
					case 5:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 170495013, 1)); //[Souvenir] Returned Poppy.
				    break;
					case 6:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 182006429, 1)); //Poppy Snack.
				    break;
					case 7:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 182006430, 1)); //Tasty Poppy Snack.
				    break;
					case 8:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 182006431, 1)); //Nutritious Poppy Snack.
				    break;
				}
			break;
			case 217827: //Arminos' Treasure Chest.
			case 217828: //Arminos' Treasure Chest.
			case 217829: //Arminos' Treasure Chest.
				int count = 0;
				count = switch (rewardCount) {
					case 0 -> switch (Rnd.get(1, 3)) {
						case 1 -> 1;
						case 2 -> 10;
						case 3 -> 0;
						default -> count;
					};
					case 1 -> switch (Rnd.get(1, 3)) {
						case 1 -> 2;
						case 2 -> 18;
						case 3 -> 0;
						default -> count;
					};
					case 2 -> switch (Rnd.get(1, 3)) {
						case 1 -> 3;
						case 2 -> 26;
						case 3 -> 250;
						default -> count;
					};
					default -> 0;
				};
				switch (npcId) {
					case 217827: //Arminos' Treasure Chest.
						despawnNpc(getNpc(217828));
						despawnNpc(getNpc(217829));
					break;
					case 217828: //Arminos' Treasure Chest.
						despawnNpc(getNpc(217827));
						despawnNpc(getNpc(217829));
					break;
					case 217829: //Arminos' Treasure Chest.
						despawnNpc(getNpc(217827));
						despawnNpc(getNpc(217828));
					break;
				} if (count == 0) {
					if (rewardCount == 0) {
						scheduleSpawn(217837, npc.getX(), npc.getY(), npc.getZ(), (byte) 0, 0); //Pet Kirca.
					} else if (rewardCount == 1) {
						scheduleSpawn(217838, npc.getX(), npc.getY(), npc.getZ(), (byte) 0, 0); //Pet Manduri.
					} else if (rewardCount == 1) {
						scheduleSpawn(217839, npc.getX(), npc.getY(), npc.getZ(), (byte) 0, 0); //Pet Starcrab.
					}
					despawnNpc(npc);
					return;
				}
				rewardCount++;
				Player player = null;
				if (!instance.getPlayersInside().isEmpty()) {
					player = instance.getPlayersInside().getFirst();
				} if (player != null) {
					if (player.isInsideZone(ZoneName.get("TRAINING_ROOM_04B_300320000"))) {
						setEvent(StageType.PASS_STAGE_4, 0);
						//你已通过第 %0 阶段！ / You have passed Stage %0!
						sendMsgByRace(1400930, Race.PC_ALL, 4000);
						scheduleSpawn(205667, 1258.8464f, 237.85518f, 405.39673f, (byte) 0, 0);
					} else if (player.isInsideZone(ZoneName.get("TRAINING_ROOM_04A_300320000"))) {
						setEvent(StageType.PASS_STAGE_4, 0);
						//你已通过第 %0 阶段！ / You have passed Stage %0!
						sendMsgByRace(1400930, Race.PC_ALL, 4000);
						scheduleSpawn(205677, 1271.5472f, 791.36145f, 436.64017f, (byte) 0, 0);
					}
				}
				dropItems.clear();
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, object, npcId, 186000130, count));
			break;
		}
	}
}
