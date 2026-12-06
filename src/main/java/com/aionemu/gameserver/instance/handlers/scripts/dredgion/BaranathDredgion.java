package com.aionemu.gameserver.instance.handlers.scripts.dredgion;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.DescriptionId;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

import java.util.Set;

/**
 * 巴拉纳特无渊号副本事件处理器。
 * Instance event handler for Baranath Dredgion.
 *
 * @author Encom
 * @author MATTY
 */

@InstanceID(300110000)
public class BaranathDredgion extends DredgionInstance {
	/**
	 * 隔板 / bulkhead
	 */
	private int bulkhead;
	/**
	 * 秘密缓存 / secret cache
	 */
	private int secretCache;
	/**
	 * 苏卡纳击杀 / surkana kills
	 */
	private int surkanaKills;
	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 *
	 * @param npc 掉落 NPC / dropper NPC
	 */

	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		int index = dropItems.size() + 1;
		switch (npcId) {
			case 214823: //Captain Adhati.
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053788, 1)); //Greater Stigma Support Bundle.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
					}
				}
				break;
			case 215082: //Technician Sarpa.
			case 215083: //Navigator Nevikah.
			case 215084: //Assistant Malakun.
			case 215085: //Adjutant Kundhan.
			case 215086: //First Mate Aznaya.
			case 215089: //Air Captain Girana.
			case 215090: //Vice Air Captain Kai.
			case 215091: //Vice Gun Captain Zha.
			case 215092: //Gun Captain Ankrana.
			case 215390: //Auditor Nirshaka.
			case 215391: //Quartermaster Vujara.
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
					}
				}
				break;
			case 215087: //Sentinel Garkusa.
				for (Player player : instance.getPlayersInside()) {
					dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000040, 1)); //Brig Key.
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
					}
				}
				break;
			case 215088: //Prison Guard Mahnena.
				for (Player player : instance.getPlayersInside()) {
					dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000072, 1)); //Secondary Brig Key.
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
					}
				}
				break;
			case 215093: //Adjutant Kalanadi.
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
						switch (Rnd.get(1, 4)) {
							case 1:
								dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 121000836, 1)); //Kalanadi's Necklace.
								break;
							case 2:
								dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 122001053, 1)); //Kalanadi's Ring.
								break;
							case 3:
								dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 123000941, 1)); //Kalanadi's Belt.
								break;
							case 4:
								dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 123000942, 1)); //Kalanadi's Band.
								break;
						}
					}
				}
				break;
			case 215427: //Supervisor Lakhane.
				for (Player player : instance.getPlayersInside()) {
					dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000189, 1)); //Secret Cache Key.
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
						switch (Rnd.get(1, 3)) {
							case 1:
								dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 125001995, 1)); //Lakhane's Kerchief.
								break;
							case 2:
								dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 121000837, 1)); //Lakhane's Necklace.
								break;
							case 3:
								dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 122001054, 1)); //Lakhane's Ring.
								break;
						}
					}
				}
				break;
		}
	}

	private void onDieSurkan(Npc npc, Player mostPlayerDamage, int points) {
		Race race = mostPlayerDamage.getRace();
		captureRoom(race, npc.getNpcId() + 14 - 700498); //Captain's Cabin Power Surkana.
		for (Player player : instance.getPlayersInside()) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400199, new DescriptionId(race.equals(Race.ASMODIANS) ? 1800483 : 1800481), new DescriptionId(npc.getObjectTemplate().getNameId() * 2 + 1)));
		}
		if (++surkanaKills == 5) {
			// 阿达蒂船长已出现在船长室。 / Captain Adhati has appeared in the Captain's Cabin.
			sendMsgByRace(1400405, Race.PC_ALL, 0);
			spawn(214823, 485.47916f, 812.4957f, 416.68475f, (byte) 31); //Captain Adhati.
		}
		getPlayerReward(mostPlayerDamage).captureZone();
		updateScore(mostPlayerDamage, npc, points, false);
		npc.getController().onDelete();
	}

	/**
	 * 启动副本计时/任务。
	 * Start instance timer/tasks.
	 */

	protected void startInstanceTask() {
		startScoreClock();
		trackScheduledTask(ThreadPoolManager.getInstance().schedule(() -> {
			openFirstDoors();
			// 舱壁已激活，第一军械库与重力控制室之间的通道已封闭。 / The bulkhead has been activated and the passage between the First Armory and Gravity Control has been sealed.
			sendMsgByRace(1400595, Race.PC_ALL, 5000);
			// 舱壁已激活，第二军械库与重力控制室之间的通道已封闭。 / The bulkhead has been activated and the passage between the Second Armory and Gravity Control has been sealed.
			sendMsgByRace(1400596, Race.PC_ALL, 10000);
			dredgionReward.setInstanceScoreType(InstanceScoreType.START_PROGRESS);
			broadcastScore();
			switch (Rnd.get(1, 2)) {
				case 1:
					spawn(215391, 415.2769f, 282.0216f, 409.7311f, (byte) 118); //Quartermaster Vujara.
					break;
				case 2:
					spawn(215391, 556.53534f, 279.2918f, 409.7311f, (byte) 33); //Quartermaster Vujara.
					break;
			}
			switch (Rnd.get(1, 2)) {
				case 1:
					spawn(215086, 485.25455f, 877.04614f, 405.01407f, (byte) 90); //First Mate Aznaya.
					break;
				case 2:
					spawn(215390, 485.25455f, 877.04614f, 405.01407f, (byte) 90); //Auditor Nirshaka.
					break;
			}
		}, 60000));
		trackScheduledTask(ThreadPoolManager.getInstance().schedule(() -> {
			// 紧急出口已生成核控制室传送器。 / A Nuclear Control Room Teleporter has been created at the Emergency Exit.
			sendMsgByRace(1400265, Race.PC_ALL, 0);
			spawn(730187, 398.45651f, 160.15234f, 432.2988f, (byte) 0, 10); //Portside Central Teleporter.
			spawn(730188, 571.88f, 160.62f, 432.29999f, (byte) 0, 9); //Starboard Central Teleporter.
		}, 600000));
		trackScheduledTask(ThreadPoolManager.getInstance().schedule(() -> {
			if (!dredgionReward.isRewarded()) {
				Race winningRace = dredgionReward.getWinningRaceByScore();
				stopInstance(winningRace);
			}
		}, 3600000));
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 *
	 * @param npc 死亡的 NPC / dying NPC
	 */
	@Override
	public void onDie(Npc npc) {
		int point = 0;
		Player mostPlayerDamage = npc.getAggroList().getMostPlayerDamage();
		if (mostPlayerDamage == null) {
			return;
		}
		Race race = mostPlayerDamage.getRace();
		switch (npc.getObjectTemplate().getTemplateId()) {
			case 798323: //Captured Elyos Scholar.
			case 798324: //Captured Guardian.
			case 798325: //Captured Guardian.
			case 798327: //Captured Asmodian Scholar.
			case 798328: //Captured Archon.
			case 798329: //Captured Archon.
				point = 100;
				despawnNpc(npc);
				break;
			case 700485: //Armory Maintenance Surkana.
			case 700486: //Armory Maintenance Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 500);
				break;
			case 700487: //Gravity Control Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 900);
				break;
			case 700488: //Nuclear Control Surkana.
			case 700489: //Nuclear Control Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 1100);
				break;
			case 700490: //Main Cannon Control Surkana.
			case 700491: //Main Cannon Control Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 800);
				break;
			case 700492: //Drop Device Surkana.
			case 700493: //Drop Device Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 600);
				break;
			case 700494: //Fighter Enhancing Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 700);
				break;
			case 700495: //Brig Power Surkana.
			case 700496: //Brig Power Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 500);
				break;
			case 700497: //Bridge Power Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 700);
				break;
			case 700498: //Captain's Cabin Power Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 1100);
				break;
			case 700503: //Portside Door Of Captain's Cabin.
				// 左舷船长室门已被摧毁。 / The Port Captain's Cabin Door has been destroyed.
				sendMsgByRace(1400230, Race.PC_ALL, 0);
				break;
			case 700504: //Starboard Door Of Captain's Cabin.
				// 右舷船长室门已被摧毁。 / The Starboard Captain's Cabin Door has been destroyed.
				sendMsgByRace(1400231, Race.PC_ALL, 0);
				break;
			case 215427: //Supervisor Lakhane.
				point = 1000;
				// 中庭尽头生成了可持续 3 分钟的船长室传送装置。 / A Captain's Cabin Teleport Device that lasts for 3 minutes has been generated at the end of the Atrium.
				sendMsgByRace(1400234, Race.PC_ALL, 0);
				spawn(730197, 484.72f, 761.41998f, 388.66f, (byte) 0, 91); //Captain's Cabin Teleport Device.
				break;
			case 700505: //Portside Teleporter Generator.
				despawnNpc(npc);
				// 左舷中央传送器已在逃生舱口生成。 / A Portside Central Teleporter has been generated at the Escape Hatch.
				sendMsgByRace(1400228, Race.PC_ALL, 0);
				spawn(730213, 402.33429f, 175.11707f, 432.2988f, (byte) 0, 64); //No.1 Nuclear Control Room Teleporter.
				break;
			case 700506: //Starboard Teleporter Generator.
				despawnNpc(npc);
				// 右舷中央传送器已在副逃生舱口生成。 / A Starboard Central Teleporter has been generated at the Secondary Escape Hatch.
				sendMsgByRace(1400229, Race.PC_ALL, 0);
				spawn(730214, 567.59119f, 175.19655f, 432.29999f, (byte) 0, 65); //No.2 Nuclear Control Room Teleporter.
				break;
			case 700501: //Portside Defense Shield.
			case 700502: //Starboard Defense Shield.
				despawnNpc(npc);
				break;
			case 700507: //Portside Defense Shield Generator.
				despawnNpc(npc);
				// 左舷防御护盾已在准备室 1 生成。 / The Portside Defense Shield has been generated in Ready Room 1.
				sendMsgByRace(1400226, Race.PC_ALL, 0);
				spawn(700501, 448.39151f, 493.64182f, 394.13174f, (byte) 0, 12);  // 生成屏障 / spawn barrier

				break;
			case 700508: //Starboard Defense Shield Generator.
				despawnNpc(npc);
				// 右舷防御护盾已在准备室 2 生成。 / The Starboard Defense Shield has been generated in Ready Room 2.
				sendMsgByRace(1400227, Race.PC_ALL, 0);
				spawn(700502, 520.87555f, 493.40115f, 394.43292f, (byte) 0, 16);  // 生成屏障 / spawn barrier

				break;
			case 700598: //Port Bulkhead.
			case 700599: //Starboard Bulkhead.
				bulkhead++;
				if (bulkhead == 2) {
					switch (Rnd.get(1, 2)) {
						case 1:
							spawn(215082, 456.3946f, 319.65912f, 402.69315f, (byte) 28); //Technician Sarpa.
							break;
						case 2:
							spawn(215093, 513.9867f, 319.86224f, 402.68634f, (byte) 4); //Adjutant Kalanadi.
							break;
					}
				}
				despawnNpc(npc);
				break;
			case 215083: //Navigator Nevikah.
			case 215084: //Assistant Malakun.
			case 215085: //Adjutant Kundhan.
			case 215087: //Sentinel Garkusa.
			case 215088: //Prison Guard Mahnena.
			case 215089: //Air Captain Girana.
			case 215090: //Vice Air Captain Kai.
			case 215091: //Vice Gun Captain Zha.
			case 215092: //Gun Captain Ankrana.
				secretCache++;
				if (secretCache == 5) {
					// 战舰宝箱已出现在投放区！ / A Dredgion Treasure Chest has appeared in the Drop Zone!
					sendMsgByRace(1401421, Race.PC_ALL, 0);
					spawn(701455, 482.82455f, 496.16556f, 397.28323f, (byte) 92); //Dredgion Opportunity Bundle.
				}
				point = 200;
				break;
			case 215082: //Technician Sarpa.
			case 215086: //First Mate Aznaya.
			case 215093: //Adjutant Kalanadi.
			case 215390: //Auditor Nirshaka.
			case 215391: //Quartermaster Vujara.
				point = 1000;
				break;
			case 214823: //Captain Adhati.
				point = 1000;
				ThreadPoolManager.getInstance().schedule(() -> {
					if (!dredgionReward.isRewarded()) {
						Race winningRace = dredgionReward.getWinningRaceByScore();
						stopInstance(winningRace);
					}
				}, 30000);
				break;
		}
		updateScore(mostPlayerDamage, npc, point, false);
	}

	/**
	 * 打开副本初始阶段的舱门。
	 * Open the doors for the initial phase of the instance.
	 */

	protected void openFirstDoors() {
		openDoor(17);
		openDoor(18);
	}


}
