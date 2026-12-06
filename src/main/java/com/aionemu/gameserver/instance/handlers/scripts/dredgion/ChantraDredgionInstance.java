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
 * 钱特拉无渊号副本事件处理器。
 * Instance event handler for Chantra Dredgion.
 *
 * @author Encom
 * @author MATTY
 */

@InstanceID(300210000)
public class ChantraDredgionInstance extends DredgionInstance {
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
			case 216886: //Captain Zanata.
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053788, 1)); //Greater Stigma Support Bundle.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
					}
				}
				break;
			case 216875: //Shipmate Badala.
			case 216876: //Horizonist Anuta.
			case 216877: //First Mate Rukana.
			case 216878: //Skylord Vundar.
			case 216879: //First Mate Dubakar.
			case 216880: //Chief Daraka.
			case 216881: //Trigger.
			case 216882: //Sahadena The Abettor.
			case 216883: //Quartermaster Nupakun.
			case 216884: //Takahan.
			case 216885: //Hookmatan.
			case 216887: //Skyguard Parishka.
			case 216888: //Quartermaster Bhati.
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
					}
				}
				break;
			case 216889: //Rajaya The Inquisitor.
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
						switch (Rnd.get(1, 4)) {
							case 1:
								dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 123001097, 1)); //Rajaya's Belt.
								break;
							case 2:
								dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 120001117, 1)); //Rajaya's Earrings.
								break;
							case 3:
								dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 123000941, 1)); //Rajaya's Corundum Necklace.
								break;
							case 4:
								dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 121001032, 1)); //Rajaya's Turquoise Necklace.
								break;
						}
					}
				}
				break;
			case 216890: //Windfinder Kumar.
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
						switch (Rnd.get(1, 4)) {
							case 1:
								dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 123001096, 1)); //Kumar's Belt.
								break;
							case 2:
								dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 120001118, 1)); //Kumar's Earrings.
								break;
							case 3:
								dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 122001266, 1)); //Kumar's Corundum Ring.
								break;
							case 4:
								dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 122001267, 1)); //Kumar's Turquoise Ring.
								break;
						}
					}
				}
				break;
			case 217037: //Gatekeeper Sarta.
				for (Player player : instance.getPlayersInside()) {
					dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000105, 1)); //Captain's Cabin Passage Key.
					dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000189, 1)); //Secret Cache Key.
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
					}
				}
				break;
		}
	}

	private void onDieSurkan(Npc npc, Player mostPlayerDamage, int points) {
		Race race = mostPlayerDamage.getRace();
		captureRoom(race, npc.getNpcId() + 14 - 700851); //Captain's Cabin Power Surkana.
		for (Player player : instance.getPlayersInside()) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400199, new DescriptionId(race.equals(Race.ASMODIANS) ? 1800483 : 1800481), new DescriptionId(npc.getObjectTemplate().getNameId() * 2 + 1)));
		}
		if (++surkanaKills == 5) {
			// 扎纳塔船长已出现在船长室。 / Captain Zanata has appeared in the Captain's Cabin.
			sendMsgByRace(1400632, Race.PC_ALL, 0);
			spawn(216886, 485.47916f, 812.4957f, 416.68475f, (byte) 31); //Captain Zanata.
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
			sendMsgByRace(1400604, Race.PC_ALL, 5000);
			// 舱壁已激活，第二军械库与重力控制室之间的通道已封闭。 / The bulkhead has been activated and the passage between the Second Armory and Gravity Control has been sealed.
			sendMsgByRace(1400605, Race.PC_ALL, 10000);
			dredgionReward.setInstanceScoreType(InstanceScoreType.START_PROGRESS);
			broadcastScore();
			switch (Rnd.get(1, 2)) {
				case 1:
					spawn(216888, 415.2769f, 282.0216f, 409.7311f, (byte) 118); //Quartermaster Bhati.
					break;
				case 2:
					spawn(216888, 556.53534f, 279.2918f, 409.7311f, (byte) 33); //Quartermaster Bhati.
					break;
			}
			switch (Rnd.get(1, 2)) {
				case 1:
					spawn(216887, 485.25455f, 877.04614f, 405.01407f, (byte) 90); //Skyguard Parishka.
					break;
				case 2:
					spawn(216885, 485.25455f, 877.04614f, 405.01407f, (byte) 90); //Hookmatan.
					break;
			}
		}, 60000));
		trackScheduledTask(ThreadPoolManager.getInstance().schedule(() -> {
			// 紧急出口传送装置已激活。 / A teleport device has been activated in the Emergency Exit.
			sendMsgByRace(1401424, Race.PC_ALL, 0);
			spawn(730311, 415.07663f, 173.85265f, 432.53436f, (byte) 0, 34); //Portside Central Teleporter.
			spawn(730312, 554.83081f, 173.87158f, 432.52448f, (byte) 0, 9); //Starboard Central Teleporter.
		}, 600000));
		trackScheduledTask(ThreadPoolManager.getInstance().schedule(() -> {
			// 军官卡曼亚已出现在重力控制室。 / Officer Kamanya has appeared in Gravity Control.
			sendMsgByRace(1400633, Race.PC_ALL, 0);
			spawn(216941, 485.4811f, 313.925f, 403.71857f, (byte) 36); //Officer Kamanya.
		}, 900000));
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
			case 700836: //Weapon Chest.
				point = 100;
				despawnNpc(npc);
				break;
			case 700838: //Armory Maintenance Surkana.
			case 700839: //Armory Maintenance Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 500);
				break;
			case 700840: //Gravity Control Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 900);
				break;
			case 700841: //Nuclear Control Surkana.
			case 700842: //Nuclear Control Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 1100);
				break;
			case 700843: //Main Cannon Control Surkana.
			case 700844: //Main Cannon Control Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 800);
				break;
			case 700845: //Drop Device Surkana.
			case 700846: //Drop Device Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 600);
				break;
			case 700847: //Fighter Enhancing Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 700);
				break;
			case 700848: //Storage Power Surkana.
			case 700849: //Storage Power Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 500);
				break;
			case 700850: //Bridge Power Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 700);
				break;
			case 700851: //Captain's Cabin Power Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 1100);
				break;
			case 216882: //Sahadena The Abettor.
				if (race.equals(Race.ELYOS)) {
					// 船长室传送装置已在中庭尽头生成。 / Captain's Cabin teleport device has been created at the end of the Atrium.
					sendMsgByRace(1400652, Race.ELYOS, 0);
					spawn(730357, 473.62231f, 761.99506f, 388.66f, (byte) 0, 33); //Elyos Captain's Cabin Teleporter.
				} else if (race.equals(Race.ASMODIANS)) {
					// 船长室传送装置已在中庭尽头生成。 / Captain's Cabin teleport device has been created at the end of the Atrium.
					sendMsgByRace(1400652, Race.ASMODIANS, 0);
					spawn(730358, 496.52225f, 761.99506f, 388.66f, (byte) 0, 186); //Asmodian Captain's Cabin Teleporter.
				}
				point = 1000;
				break;
			case 730349: //Portside Teleporter Generator.
				despawnNpc(npc);
				// 物资仓库传送装置已在副逃生舱口生成。 / Supplies Storage teleport device has been created at Escape Hatch.
				sendMsgByRace(1400631, Race.PC_ALL, 0);
				spawn(730314, 397.11661f, 184.29782f, 432.8032f, (byte) 0, 42); //Port Supply Room Teleporter.
				break;
			case 730350: //Starboard Teleporter Generator.
				despawnNpc(npc);
				// 物资仓库传送装置已在副逃生舱口生成。 / Supplies Storage teleport device has been created at the Secondary Escape Hatch.
				sendMsgByRace(1400641, Race.PC_ALL, 0);
				spawn(730315, 572.10443f, 185.23933f, 432.56024f, (byte) 0, 10); //Starboard Supply Room Teleporter.
				break;
			case 730345: //Portside Defense Shield.
			case 730346: //Starboard Defense Shield.
				despawnNpc(npc);
				break;
			case 730351: //Portside Defense Shield Generator.
				despawnNpc(npc);
				// 左舷防御护盾已在准备室 1 生成。 / The Portside Defense Shield has been generated in Ready Room 1.
				sendMsgByRace(1400226, Race.PC_ALL, 0);
				spawn(730345, 448.39151f, 493.64182f, 394.13174f, (byte) 0, 12);  // 生成屏障 / spawn barrier
				break;
			case 730352: //Starboard Defense Shield Generator.
				despawnNpc(npc);
				// 右舷防御护盾已在准备室 2 生成。 / The Starboard Defense Shield has been generated in Ready Room 2.
				sendMsgByRace(1400227, Race.PC_ALL, 0);
				spawn(730346, 520.87555f, 493.40115f, 394.43292f, (byte) 0, 133);  // 生成屏障 / spawn barrier
				break;
			case 730353: //Port Bulkhead.
			case 730354: //Starboard Bulkhead.
				bulkhead++;
				if (bulkhead == 2) {
					switch (Rnd.get(1, 2)) {
						case 1:
							spawn(216889, 456.3946f, 319.65912f, 402.69315f, (byte) 28); //Rajaya The Inquisitor.
							break;
						case 2:
							spawn(216875, 513.9867f, 319.86224f, 402.68634f, (byte) 4); //Shipmate Badala.
							break;
					}
				}
				despawnNpc(npc);
				break;
			case 216875: //Shipmate Badala.
			case 216876: //Horizonist Anuta.
			case 216877: //First Mate Rukana.
			case 216878: //Skylord Vundar.
			case 216879: //First Mate Dubakar.
			case 216880: //Chief Daraka.
			case 216881: //Trigger.
			case 216883: //Quartermaster Nupakun.
			case 216884: //Takahan.
			case 217037: //Gatekeeper Sarta.
				secretCache++;
				if (secretCache == 6) {
					// 战舰宝箱已出现在投放区！ / A Dredgion Treasure Chest has appeared in the Drop Zone!
					sendMsgByRace(1401421, Race.PC_ALL, 0);
					spawn(701455, 482.82455f, 496.16556f, 397.28323f, (byte) 92); //Dredgion Opportunity Bundle.
				}
				point = 200;
				break;
			case 216885: //Hookmatan.
				point = 500;
				break;
			case 216887: //Skyguard Parishka.
			case 216889: //Rajaya The Inquisitor.
			case 216888: //Quartermaster Bhati.
			case 216890: //Windfinder Kumar.
			case 216941: //Officier Kamanya.
				point = 1000;
				break;
			case 216886: //Captain Zanata.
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
		openDoor(4);
		openDoor(173);
	}


}
