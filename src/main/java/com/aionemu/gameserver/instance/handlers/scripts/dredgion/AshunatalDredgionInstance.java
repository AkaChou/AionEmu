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
import com.aionemu.gameserver.services.abyss.AbyssPointsService;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

import java.util.Set;

/**
 * 阿舒纳塔尔无渊号副本事件处理器。
 * Instance event handler for Ashunatal Dredgion.
 *
 * @author Encom
 * @author MATTY
 */

@InstanceID(301650000)
public class AshunatalDredgionInstance extends DredgionInstance {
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
			case 243816: //Frigate Commander Ashunatal.
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053789, 1)); //大型烙印之石支援包。 / Major Stigma Support Bundle.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
					}
				}
				break;
			case 243807: //Supervisor Gayaba.
			case 243808: //Chief Navigator Yatri.
			case 243809: //Assistant Navigator Magoyart.
			case 243810: //Arebusqeirs Sub Captain Darma.
			case 243811: //Arebusqeirs Captain Magus.
			case 243812: //Airborne Captain Lagabrinta.
			case 243813: //Airborne Captain Filitu.
			case 243814: //Technician Mursillis.
			case 243815: //Vice Captain Anggiras.
			case 243817: //Menehune The Sprightly.
			case 243819: //Supply Captain Varuk.
			case 243820: //Supply Vice Captain Aketaton.
			case 243822: //Large Bagitara.
			case 243852: //Auditor Agwe.
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
					}
				}
				break;
			case 243818: //Raima The Cruel.
			case 243823: //Lieutenant Renuka.
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188052582, 1)); //龙之征服者印记箱。 / Dragon's Conquerer Mark Box.
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 188053083, 1)); //淬炼溶液箱。 / Tempering Solution Chest.
					}
				}
				break;
			case 243821: //Gatekeeper Menes.
				for (Player player : instance.getPlayersInside()) {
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
		captureRoom(race, npc.getNpcId() + 14 - 801987); //Basic Systems Surkana.
		for (Player player : instance.getPlayersInside()) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400199, new DescriptionId(race.equals(Race.ASMODIANS) ? 1800483 : 1800481), new DescriptionId(npc.getObjectTemplate().getNameId() * 2 + 1)));
		}
		if (++surkanaKills == 5) {
			// 护卫舰指挥官阿舒纳塔尔现已在船长室。 / Frigate Commander Ashunatal is now in the Captain's Cabin.
			PacketSendUtility.sendSys3Message(mostPlayerDamage,
				"\uE050", "<Frigate Commander Ashunatal> is now in the Captain's Cabin");
			spawn(243816, 485.47916f, 812.4957f, 416.68475f, (byte) 31); //Frigate Commander Ashunatal.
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
					spawn(243807, 415.2769f, 282.0216f, 409.7311f, (byte) 118); //Supervisor Gayaba.
					break;
				case 2:
					spawn(243807, 556.53534f, 279.2918f, 409.7311f, (byte) 33); //Supervisor Gayaba.
					break;
			}
			switch (Rnd.get(1, 2)) {
				case 1:
					spawn(243815, 485.25455f, 877.04614f, 405.01407f, (byte) 90); //Vice Captain Anggiras.
					break;
				case 2:
					spawn(243852, 485.25455f, 877.04614f, 405.01407f, (byte) 90); //Auditor Agwe.
					break;
			}
		}, 60000));
		trackScheduledTask(ThreadPoolManager.getInstance().schedule(() -> {
			// 紧急出口的传送装置现已可用。 / The teleportation device at the Emergency Exit is now operational.
			sendMsgByRace(1401903, Race.PC_ALL, 0);
			spawn(801989, 415.07663f, 173.85265f, 432.53436f, (byte) 0, 34); //Port Side Teleporter.
			spawn(801990, 554.83081f, 173.87158f, 432.52448f, (byte) 0, 9); //Starboard Side Teleporter.
		}, 600000));
		trackScheduledTask(ThreadPoolManager.getInstance().schedule(() -> {
			spawn(243822, 485.4811f, 313.925f, 403.71857f, (byte) 36); //Large Bagitara.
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
			case 801972: //Weapons Locker.
				point = 100;
				despawnNpc(npc);
				break;
			case 801974: //Armory Surkana.
			case 801975: //Armory Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 500);
				break;
			case 801976: //Gravity Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 900);
				break;
			case 801977: //Nuclear Surkana.
			case 801978: //Nuclear Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 1100);
				break;
			case 801979: //Main Cannon Surkana.
			case 801980: //Main Cannon Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 800);
				break;
			case 801981: //Drop Authority Surkana.
			case 801982: //Drop Authority Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 600);
				break;
			case 801983: //Combatant Enhancing Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 700);
				break;
			case 801984: //Flywheel Surkana.
			case 801985: //Flywheel Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 500);
				break;
			case 801986: //Bridge Power Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 700);
				break;
			case 801987: //Basic Systems Surkana.
				despawnNpc(npc);
				onDieSurkan(npc, mostPlayerDamage, 1100);
				break;
			case 243823: //Lieutenant Renuka.
				if (race.equals(Race.ELYOS)) {
					// 中庭尽头现可使用通往船长室的传送装置。 / A teleportation device to the Captain's Cabin is now available at the end of the Atrium.
					sendMsgByRace(1401901, Race.ELYOS, 0);
					spawn(801993, 473.62231f, 761.99506f, 388.66f, (byte) 0, 33); //Elyos Captain's Cabin Teleporter.
				} else if (race.equals(Race.ASMODIANS)) {
					// 中庭尽头现可使用通往船长室的传送装置。 / A teleportation device to the Captain's Cabin is now available at the end of the Atrium.
					sendMsgByRace(1401901, Race.ASMODIANS, 0);
					spawn(801994, 473.62231f, 761.99506f, 388.66f, (byte) 0, 186); //Asmodian Captain's Cabin Teleporter.
				}
				point = 1000;
				break;
			case 802001: //Portside Teleporter Generator.
				despawnNpc(npc);
				// 逃生舱口已生成通往后勤区的传送装置。 / A teleport device to the Logistics area has been created at the Escape Hatch.
				sendMsgByRace(1401897, Race.PC_ALL, 0);
				spawn(801991, 397.11661f, 184.29782f, 432.8032f, (byte) 0, 42); //Port Supply Room Teleporter.
				break;
			case 802002: //Starboard Teleporter Generator.
				despawnNpc(npc);
				// 副逃生舱口已生成通往后勤区的传送装置。 / A teleport device to the Logistics area has been created at the Secondary Escape Hatch.
				sendMsgByRace(1401900, Race.PC_ALL, 0);
				spawn(801992, 572.10443f, 185.23933f, 432.56024f, (byte) 0, 10); //Starboard Supply Room Teleporter.
				break;
			case 801997: //Portside Defense Shield.
			case 801998: //Starboard Defense Shield.
				despawnNpc(npc);
				break;
			case 802003: //Portside Defense Shield Generator.
				despawnNpc(npc);
				// 左舷防御护盾已在准备室 1 生成。 / The Portside Defense Shield has been generated in Ready Room 1.
				sendMsgByRace(1400226, Race.PC_ALL, 0);
				spawn(801997, 448.39151f, 493.64182f, 394.13174f, (byte) 0, 12);  // 生成屏障 / spawn barrier
				break;
			case 802004: //Starboard Defense Shield Generator.
				despawnNpc(npc);
				// 右舷防御护盾已在准备室 2 生成。 / The Starboard Defense Shield has been generated in Ready Room 2.
				sendMsgByRace(1400227, Race.PC_ALL, 0);
				spawn(801998, 520.87555f, 493.40115f, 394.43292f, (byte) 0, 133);  // 生成屏障 / spawn barrier
				break;
			case 802005: //Port Bulkhead.
			case 802006: //Starboard Bulkhead.
				bulkhead++;
				if (bulkhead == 2) {
					spawn(243817, 456.3946f, 319.65912f, 402.69315f, (byte) 28); //Menehune The Sprightly.
				}
				despawnNpc(npc);
				break;
			case 243808: //Chief Navigator Yatri.
			case 243809: //Assistant Navigator Magoyart.
			case 243810: //Arebusqeirs Sub Captain Darma.
			case 243811: //Arebusqeirs Captain Magus.
			case 243812: //Airborne Captain Lagabrinta.
			case 243813: //Airborne Captain Filitu.
			case 243814: //Technician Mursillis.
			case 243819: //Supply Captain Varuk.
			case 243820: //Supply Vice Captain Aketaton.
				secretCache++;
				if (secretCache == 5) {
					// 投放区现有战舰宝箱可用！ / A Dredgion Treasure Chest is now available in the Drop Zone!
					sendMsgByRace(1401902, Race.PC_ALL, 0);
					spawn(701455, 482.82455f, 496.16556f, 397.28323f, (byte) 92); //Dredgion Opportunity Bundle.
				}
				break;
			case 243815: //Vice Captain Anggiras.
			case 243852: //Auditor Agwe.
				point = 500;
				break;
			case 243807: //Supervisor Gayaba.
			case 243821: //Gatekeeper Menes.
			case 243822: //Large Bagitara.
				point = 1000;
				break;
			case 243817: //Menehune The Sprightly.
				point = 1000;
				AbyssPointsService.addGp(mostPlayerDamage, 300);
				break;
			case 243818: //Raima The Cruel.
				AbyssPointsService.addGp(mostPlayerDamage, 300);
				break;
			case 243816: //Frigate Commander Ashunatal.
				point = 1000;
				AbyssPointsService.addGp(mostPlayerDamage, 540);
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
