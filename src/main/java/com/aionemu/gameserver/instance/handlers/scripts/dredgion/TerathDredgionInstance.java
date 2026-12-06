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
 * 特拉斯无渊号副本事件处理器。
 * Instance event handler for Terath Dredgion.
 *
 * @author Encom
 * @author MATTY
 */

@InstanceID(300440000)
public class TerathDredgionInstance extends DredgionInstance {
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
			case 219264: //Captain Anusa.
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053789, 1)); //大型烙印之石支援包。 / Major Stigma Support Bundle.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
					}
				}
				break;
			case 219255: //Supervisor Chitan.
			case 219256: //Chief Navigator Adhari.
			case 219257: //Assistant Navigator Kurta.
			case 219258: //Vice Gun Captain Faniran.
			case 219259: //Gun Captain Pahala.
			case 219260: //Vice Air Captain Lukar.
			case 219261: //Air Captain Misalus.
			case 219262: //Engineer Tapisha.
			case 219263: //First Mate Kamital.
			case 219265: //Bosun Kuchuran.
			case 219267: //Supply Captain Marahane.
			case 219268: //Quartermaster Gashar.
			case 219270: //Enforcer Udara.
			case 219286: //Auditor Zhantri.
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
					}
				}
				break;
			case 219266: //Archivist Davorkar.
			case 219271: //Master At Arms Vandukar.
				for (Player player : instance.getPlayersInside()) {
					dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 123001270, 1)); //Ksanat's Belt.
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
					}
				}
				break;
			case 219269: //Gatekeeper Payad.
				for (Player player : instance.getPlayersInside()) {
					dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000117, 1)); //Captain's Cabin Passage Key.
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
		captureRoom(race, npc.getNpcId() + 14 - 701454); //Cabin Power Surkana.
		for (Player player : instance.getPlayersInside()) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400199, new DescriptionId(race.equals(Race.ASMODIANS) ? 1800483 : 1800481), new DescriptionId(npc.getObjectTemplate().getNameId() * 2 + 1)));
		}
		if (++surkanaKills == 5) {
			// 阿努萨船长已出现在船长室。 / Captain Anusa has appeared in the Captain's Cabin.
			sendMsgByRace(1401416, Race.PC_ALL, 0);
			spawn(219264, 485.47916f, 812.4957f, 416.68475f, (byte) 31); //Captain Anusa.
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
					spawn(219255, 415.2769f, 282.0216f, 409.7311f, (byte) 118); //Supervisor Chitan.
					break;
				case 2:
					spawn(219255, 556.53534f, 279.2918f, 409.7311f, (byte) 33); //Supervisor Chitan.
					break;
			}
			switch (Rnd.get(1, 2)) {
				case 1:
					spawn(219263, 485.25455f, 877.04614f, 405.01407f, (byte) 90); //First Mate Kamital.
					break;
				case 2:
					spawn(219286, 485.25455f, 877.04614f, 405.01407f, (byte) 90); //Auditor Zhantri.
					break;
			}
		}, 60000));
		trackScheduledTask(ThreadPoolManager.getInstance().schedule(() -> {
			// 紧急出口传送装置已激活。 / A teleport device has been activated in the Emergency Exit.
			sendMsgByRace(1401424, Race.PC_ALL, 0);
			spawn(730558, 415.07663f, 173.85265f, 432.53436f, (byte) 0, 34); //Port Midship Teleporter.
			spawn(730559, 554.83081f, 173.87158f, 432.52448f, (byte) 0, 9); //Starboard Midship Teleporter.
		}, 600000));
		trackScheduledTask(ThreadPoolManager.getInstance().schedule(() -> {
			// 执行者乌达拉已出现在重力控制室。 / Enforcer Udara has appeared in the Gravity Control Room.
			sendMsgByRace(1401417, Race.PC_ALL, 0);
			spawn(219270, 485.4811f, 313.925f, 403.71857f, (byte) 36); //Enforcer Udara.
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
			case 701439: //Weapons Locker.
				point = 100;
				despawnNpc(npc);
				break;
			case 701441: //Armory Maintenance Surkana.
			case 701442: //Armory Maintenance Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 500);
				break;
			case 701443: //Gravity Control Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 900);
				break;
			case 701444: //Port Thrust Control Surkana.
			case 701445: //Starboard Thrust Control Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 1100);
				break;
			case 701446: //Cannon Control Surkana.
			case 701447: //Cannon Control Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 800);
				break;
			case 701448: //Drop Authority Surkana.
			case 701449: //Drop Authority Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 600);
				break;
			case 701450: //Weapons Charge Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 700);
				break;
			case 701451: //Flywheel Surkana.
			case 701452: //Flywheel Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 500);
				break;
			case 701453: //Bridge Power Surkana .
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 700);
				break;
			case 701454: //Cabin Power Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 1100);
				break;
			case 219271: //Master At Arms Vandukar.
				if (race.equals(Race.ELYOS)) {
					// 船长室传送装置已激活。 / A teleport device has been activated in the Captain's Cabin.
					sendMsgByRace(1401419, Race.ELYOS, 0);
					spawn(730562, 473.62231f, 761.99506f, 388.66f, (byte) 0, 33); //Elyos Captain's Cabin Teleporter.
				} else if (race.equals(Race.ASMODIANS)) {
					// 船长室传送装置已激活。 / A teleport device has been activated in the Captain's Cabin.
					sendMsgByRace(1401419, Race.ASMODIANS, 0);
					spawn(730563, 496.52225f, 761.99506f, 388.66f, (byte) 0, 186); //Asmodian Captain's Cabin Teleporter.
				}
				point = 1000;
				break;
			case 730570: //Port Teleporter Generator.
				despawnNpc(npc);
				// 物资仓库中的传送装置已激活。 / A teleport device has been activated in the Supplies Storage Room.
				sendMsgByRace(1401415, Race.PC_ALL, 0);
				spawn(730560, 397.11661f, 184.29782f, 432.8032f, (byte) 0, 42); //Port Supply Room Teleporter.
				break;
			case 730571: //Starboard Teleporter Generator.
				despawnNpc(npc);
				// 物资仓库中第二个传送装置已激活。 / A second teleport device has been activated in the Supplies Storage room.
				sendMsgByRace(1401418, Race.PC_ALL, 0);
				spawn(730561, 572.10443f, 185.23933f, 432.56024f, (byte) 0, 10); //Starboard Supply Room Teleporter.
				break;
			case 730566: //Portside Defense Shield.
			case 730567: //Starboard Defense Shield.
				despawnNpc(npc);
				break;
			case 730572: //Portside Defense Shield Generator.
				despawnNpc(npc);
				// 左舷防御护盾已在准备室 1 生成。 / The Portside Defense Shield has been generated in Ready Room 1.
				sendMsgByRace(1400226, Race.PC_ALL, 0);
				spawn(730566, 448.39151f, 493.64182f, 394.13174f, (byte) 0, 12);  // 生成屏障 / spawn barrier
				break;
			case 730573: //Starboard Defense Shield Generator.
				despawnNpc(npc);
				// 右舷防御护盾已在准备室 2 生成。 / The Starboard Defense Shield has been generated in Ready Room 2.
				sendMsgByRace(1400227, Race.PC_ALL, 0);
				spawn(730567, 520.87555f, 493.40115f, 394.43292f, (byte) 0, 133);  // 生成屏障 / spawn barrier
				break;
			case 730574: //Port Bulkhead.
			case 730575: //Starboard Bulkhead.
				bulkhead++;
				if (bulkhead == 2) {
					spawn(219265, 456.3946f, 319.65912f, 402.69315f, (byte) 28); //Bosun Kuchuran.
				}
				despawnNpc(npc);
				break;
			case 219256: //Chief Navigator Adhari.
			case 219257: //Assistant Navigator Kurta.
			case 219258: //Vice Gun Captain Faniran.
			case 219259: //Gun Captain Pahala.
			case 219260: //Vice Air Captain Lukar.
			case 219261: //Air Captain Misalus.
			case 219262: //Engineer Tapisha.
			case 219266: //Archivist Davorkar.
			case 219267: //Supply Captain Marahane.
			case 219268: //Quartermaster Gashar.
				secretCache++;
				if (secretCache == 6) {
					// 战舰宝箱已出现在投放区！ / A Dredgion Treasure Chest has appeared in the Drop Zone!
					sendMsgByRace(1401421, Race.PC_ALL, 0);
					spawn(701455, 482.82455f, 496.16556f, 397.28323f, (byte) 92); //Dredgion Opportunity Bundle.
				}
				point = 200;
				break;
			case 219263: //First Mate Kamital.
			case 219286: //Auditor Zhantri.
				point = 500;
				break;
			case 219255: //Supervisor Chitan.
			case 219265: //Bosun Kuchuran.
			case 219269: //Gatekeeper Payad.
			case 219270: //Enforcer Udara.
				point = 1000;
				break;
			case 219264: //Captain Anusa.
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
