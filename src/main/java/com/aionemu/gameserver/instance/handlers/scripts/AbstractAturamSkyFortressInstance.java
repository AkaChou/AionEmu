package com.aionemu.gameserver.instance.handlers.scripts;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.controllers.effect.PlayerEffectController;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.flyring.FlyRing;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.items.storage.Storage;
import com.aionemu.gameserver.model.templates.flyring.FlyRingTemplate;
import com.aionemu.gameserver.model.utils3d.Point3D;
import com.aionemu.gameserver.network.aion.serverpackets.SM_ATTACK_STATUS;
import com.aionemu.gameserver.network.aion.serverpackets.SM_PLAY_MOVIE;
import com.aionemu.gameserver.services.abyss.AbyssPointsService;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.services.item.ItemService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.skillengine.effect.AbnormalState;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 阿图拉姆天空要塞普通版与活动版的共享事件处理器。
 * Shared event handler for the normal and event Aturam Sky Fortress maps.
 * <p>
 * 两版的生命周期、首领掉落、死亡分派、飞行环与使用物品行为一致；
 * 活动版不追加随从契约掉落。
 * Both maps share lifecycle, boss drops, death dispatch, flying rings and item-use
 * behavior; the event map omits the minion-contract roll.
 *
 * @author Encom
 */
public abstract class AbstractAturamSkyFortressInstance extends GeneralInstanceHandler {
	private static final int ENTRY_MOVIE_ID = 467;
	private static final int[] MINION_CONTRACT_ITEM_IDS = {190080005, 190080006, 190080007, 190080008};
	private static final int MINIUM_ITEM_ID = 190200000;
	private static final int MINIUM_QUANTITY = 50;
	private static final int CONTRACT_QUANTITY = 2;
	private static final int MINION_CONTRACT_ROLL_MAX = 5;
	private static final int SERUM_DROP_COUNT = 5;
	private static final int DROP_INDEX = 1;
	private static final int WAREHOUSE_LATCH_DOOR_ID = 90;
	private static final int TALON_LABORATORY_DOOR_ID = 68;
	private static final int FIFTH_GENERATOR_DOOR_ID = 126;
	private static final int READY_ROOM_DOOR_ID = 230;
	private static final int FIRST_WING_DOOR_ID = 174;
	private static final int SECOND_WING_DOOR_ID = 175;
	private static final int CENTRAL_DOOR_ID = 177;
	private static final int CHIEF_OF_STAFF_DOOR_ID = 178;
	private static final int FORTRESS_DOOR_ID_307 = 307;
	private static final int FORTRESS_DOOR_ID_308 = 308;
	private static final int HUGEN_NPC_ID = 217371;
	private static final int ASHUNATAL_NPC_ID = 217376;
	private static final int BARRIER_CONTROLLER_ID = 701043;
	private static final int ENHANCED_BARRIER_ID = 701110;
	private static final int POWER_GENERATOR_ID = 701029;
	private static final int HUGEN_SLEEP_SKILL_ID = 21571;
	private static final int WEAPON_HUGEN_SKILL_LEVEL = 60;
	private static final int BUFF_DURATION_MS = 20_000;
	private static final int REWARD_DELAY_MS = 3_000;
	private static final int REWARD_MESSAGE_DELAY_MS = 2_000;
	private static final int GENERATOR_MESSAGE_DELAY_MS = 3_000;
	private static final int GENERATOR_PROGRESS_DELAY_MS = 5_000;
	private static final int WAREHOUSE_ALERT_DELAY_MS = 10_000;
	private static final int TACHYSPHERE_SKILL_ID = 21807;
	private static final int TACHYSPHERE_SKILL_ID_2 = 21808;
	private static final int FLAGON_SKILL_ID = 19520;
	private static final int FLAGON_SKILL_LEVEL = 51;
	private static final int FLAGON_LARGE_RESTORE = 100_000;
	private static final int FLAGON_SMALL_RESTORE = 20_000;
	private static final int[] REMOVED_EFFECT_IDS = {19407, 19408, 19520, 21807, 21808};
	private static final int[] REMOVED_ITEM_IDS = {164000163, 164000202};

	private int energyGenerators;
	private int drakanChiefOfStaff;
	private int drakanPettyOfficer;
	private Map<Integer, StaticDoor> doors;
	private final List<Integer> movies = new ArrayList<>();

	/**
	 * 返回本版本是否追加三名首领的随从契约掉落。
	 * Return whether this map adds the minion-contract roll to the three bosses.
	 * @return 是否追加 / whether to add the contract roll
	 */
	protected abstract boolean dropsMinionContracts();

	/**
	 * 副本创建时初始化逻辑。
	 * Initialize logic when the instance is created.
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		doors = instance.getDoors();
		spawnRings();
		doors.get(FORTRESS_DOOR_ID_307).setOpen(false);
		doors.get(FORTRESS_DOOR_ID_308).setOpen(false);
		Npc weaponHugen = instance.getNpc(HUGEN_NPC_ID);
		if (weaponHugen != null) {
			weaponHugen.getEffectController().unsetAbnormal(AbnormalState.SLEEP.getId());
			SkillEngine.getInstance().getSkill(weaponHugen, HUGEN_SLEEP_SKILL_ID, WEAPON_HUGEN_SKILL_LEVEL, weaponHugen)
				.useNoAnimationSkill();
		}
	}

	/**
	 * 玩家进入副本时处理。
	 * Handle a player entering the instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(Player player) {
		super.onInstanceCreate(instance);
		doors = instance.getDoors();
		if (movies.contains(ENTRY_MOVIE_ID)) {
			return;
		}
		sendEntryMovie(player);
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
		switch (npcId) {
			case 219185: //Aldreen [Kaichin Engineering League]
				addDrop(dropItems, npcId, 110900259, 1); //Shulack Work Clothes.
				break;
			case HUGEN_NPC_ID: //Weapon Hugen.
				addBossDrop(dropItems, npcId, 188051566, 188051567, 188051573);
				break;
			case 217373: //Popuchin.
				addBossDrop(dropItems, npcId, 188051569, 188051570, 188051572);
				break;
			case ASHUNATAL_NPC_ID: //Ashunatal Shadowslip.
				addDrop(dropItems, npcId, 188053789, 1); //大型烙印之石支援包。 / Major Stigma Support Bundle.
				addBossDrop(dropItems, npcId, 188051565, 188051568, 188051571);
				break;
			case 701033: //Balaur Armament Box.
				addDrop(dropItems, npcId, Rnd.get(1, 2) == 1 ? 164000110 : 164000111, SERUM_DROP_COUNT);
				break;
		}
	}

	private void addBossDrop(Set<DropItem> dropItems, int npcId, int firstItemId, int secondItemId, int thirdItemId) {
		int rewardItemId = switch (Rnd.get(1, 3)) {
			case 1 -> firstItemId;
			case 2 -> secondItemId;
			default -> thirdItemId;
		};
		addDrop(dropItems, npcId, rewardItemId, 1);
		if (dropsMinionContracts()) {
			addMinionContractDrop(dropItems, npcId);
		}
	}

	private void addMinionContractDrop(Set<DropItem> dropItems, int npcId) {
		int roll = Rnd.get(1, MINION_CONTRACT_ROLL_MAX);
		if (roll <= MINION_CONTRACT_ITEM_IDS.length) {
			addDrop(dropItems, npcId, MINION_CONTRACT_ITEM_IDS[roll - 1], CONTRACT_QUANTITY);
		} else {
			addDrop(dropItems, npcId, MINIUM_ITEM_ID, MINIUM_QUANTITY);
		}
	}

	private void addDrop(Set<DropItem> dropItems, int npcId, int itemId, int quantity) {
		dropItems.add(DropRegistrationService.getInstance().regDropItem(DROP_INDEX, 0, npcId, itemId, quantity));
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 * @param npc NPC / npc
	 */
	@Override
	public void onDie(Npc npc) {
		// 无玩家归属（无主/非玩家击杀，或主人已离开已知列表）时回退到发生器自身坐标，
		// 守护者链条照常出现。
		// Without a player attribution (masterless or non-player kill, or a master gone
		// from the known list) the protector falls back to the generator's own
		// coordinates so the encounter chain still spawns.
		Player player = npc.getAggroList().getMostPlayerDamage();
		SpawnPosition spawn = positionOf(player, npc);
		switch (npc.getObjectTemplate().getTemplateId()) {
			case 702654: //Dredgion Generator I.
				// 1 号能量发生器被摧毁。出现发生器守护者。
				// Power Generator No.1 has been destroyed. A Power Generator Protector appears.
				sendMsgByRace(1402734, Race.PC_ALL, GENERATOR_MESSAGE_DELAY_MS);
				sp(282277, spawn.x(), spawn.y(), spawn.z(), (byte) 0, GENERATOR_MESSAGE_DELAY_MS, 0, null); //Craftsman Sutchin.
				break;
			case 702653: //Dredgion Generator II.
				// 2 号能量发生器被摧毁。出现发生器守护者。
				// Power Generator No.2 has been destroyed. A Power Generator Protector appears.
				sendMsgByRace(1402735, Race.PC_ALL, GENERATOR_MESSAGE_DELAY_MS);
				sp(282280, spawn.x(), spawn.y(), spawn.z(), (byte) 0, GENERATOR_MESSAGE_DELAY_MS, 0, null); //Craftsman Wichichi.
				break;
			case 702650: //Dredgion Generator III.
				// 3 号能量发生器被摧毁。出现发生器守护者。
				// Power Generator No.3 has been destroyed. A Power Generator Protector appears.
				sendMsgByRace(1402736, Race.PC_ALL, GENERATOR_MESSAGE_DELAY_MS);
				sp(282281, spawn.x(), spawn.y(), spawn.z(), (byte) 0, GENERATOR_MESSAGE_DELAY_MS, 0, null); //Craftsman Prichichi.
				break;
			case 702651: //Dredgion Generator IV.
				// 4 号能量发生器被摧毁。出现发生器守护者。
				// Power Generator No.4 has been destroyed. A Power Generator Protector appears.
				sendMsgByRace(1402737, Race.PC_ALL, GENERATOR_MESSAGE_DELAY_MS);
				sp(282279, spawn.x(), spawn.y(), spawn.z(), (byte) 0, GENERATOR_MESSAGE_DELAY_MS, 0, null); //Craftsman Pituchin.
				break;
			case 702652: //Dredgion Generator V.
				doors.get(FIFTH_GENERATOR_DOOR_ID).setOpen(true);
				// 5 号能量发生器被摧毁。出现发生器守护者。
				// Power Generator No. 5 has been destroyed. A Power Generator Protector appears.
				sendMsgByRace(1402738, Race.PC_ALL, GENERATOR_MESSAGE_DELAY_MS);
				sp(282278, spawn.x(), spawn.y(), spawn.z(), (byte) 0, GENERATOR_MESSAGE_DELAY_MS, 0, null); //Craftsman Duduchin.
				break;
			case 217373: //Popuchin.
				// 激活的龙族瞬间移动装置 / Activated Balaur Teleporter.
				sp(702664, 352.29132f, 424.08679f, 655.74670f, (byte) 0, 297, REWARD_DELAY_MS, 0, null);
				sp(730375, 374.85000f, 424.32000f, 653.52000f, (byte) 0, 0, REWARD_DELAY_MS, 0, null); //Popukin's Treasure Box.
				break;
			case 217343: //Talon Guardian.
				doors.get(TALON_LABORATORY_DOOR_ID).setOpen(true);
				// 全部间谍水晶已摧毁，通往利爪实验室的门已打开。
				// All Spy Crystals have been destroyed and the door to the Talon Laboratory has opened.
				sendMsgByRace(1402740, Race.PC_ALL, 0);
				break;
			case BARRIER_CONTROLLER_ID: //Energy Generator.
				despawnNpc(npc);
				despawnNpc(getNpc(ENHANCED_BARRIER_ID)); //Enhanced Barrier.
				// 能量发生器被摧毁，防护盾已消失。
				// The Energy Generator has been destroyed and the Protective Shield has disappeared.
				sendMsgByRace(1400913, Race.PC_ALL, 0);
				// 外层防护墙已消失，武器 H 正从休眠中苏醒。
				// The Outer Protective Wall is gone, and Weapon H is waking from its dormant state.
				sendMsgByRace(1400909, Race.PC_ALL, GENERATOR_PROGRESS_DELAY_MS);
				break;
			case HUGEN_NPC_ID: //Weapon Hugen.
				// 激活的龙族瞬间移动装置 / Activated Balaur Teleporter.
				sp(730392, 814.94000f, 303.36319f, 603.42773f, (byte) 0, 97, REWARD_DELAY_MS, 0, null);
				sp(730390, 637.00262f, 497.52673f, 658.33716f, (byte) 0, 86, REWARD_DELAY_MS, 0, null); //Shulack Flitter.
				sp(730374, 815.39700f, 288.39000f, 602.76400f, (byte) 91, 0, REWARD_DELAY_MS, 0, null); //H-Core.
				break;
			case 217370: //Drakan Petty Officer.
				drakanPettyOfficer++;
				if (drakanPettyOfficer == 4) {
					doors.get(FIRST_WING_DOOR_ID).setOpen(true);
					doors.get(FORTRESS_DOOR_ID_307).setOpen(true);
					doors.get(FORTRESS_DOOR_ID_308).setOpen(true);
					startOfficerWalkerEvent();
				} else if (drakanPettyOfficer == 8) {
					doors.get(SECOND_WING_DOOR_ID).setOpen(true);
					startMarbataWalkerEvent();
				}
				despawnNpc(npc);
				break;
			case 217656: //Drakan Chief Of Staff.
				drakanChiefOfStaff++;
				if (drakanChiefOfStaff == 1) {
					startOfficerWalkerEvent();
				} else if (drakanChiefOfStaff == 2) {
					doors.get(CHIEF_OF_STAFF_DOOR_ID).setOpen(true);
				}
				despawnNpc(npc);
				break;
			case 217382: //Commander Barus.
				doors.get(READY_ROOM_DOOR_ID).setOpen(true);
				// 无玩家归属时跳过 AP/GP 奖励，开门与提示照常执行。
				// Without a player attribution the AP/GP rewards are skipped; the door and messages still run.
				if (player != null) {
					AbyssPointsService.addGp(player, 100);
					AbyssPointsService.addAp(player, 2000);
				}
				// 通往阿舒纳塔尔准备室的门已打开。
				// The door to Ashunatal's Ready Room is now open. You can see Ashunatal behind the door.
				sendMsgByRace(1401048, Race.PC_ALL, REWARD_MESSAGE_DELAY_MS);
				break;
			case 218577: //Marabata Watchman.
				despawnNpc(npc);
				spawn(217382, 258.3894f, 796.7554f, 901.6453f, (byte) 80); //Commander Barus.
				break;
			case POWER_GENERATOR_ID: //Energy Generator.
				Npc weaponHugen = instance.getNpc(HUGEN_NPC_ID); //Weapon Hugen.
				energyGenerators++;
				if (weaponHugen != null) {
					if (energyGenerators == 1) {
						// 能量发生器变得不稳定。 / The Energy Generator is becoming unstable.
						sendMsgByRace(1400910, Race.PC_ALL, 0);
					} else if (energyGenerators == 2) {
						// 能量发生器被摧毁，防护盾力量减弱。
						// The Energy Generator has been destroyed and the power of the Protective Shield has been reduced.
						sendMsgByRace(1400911, Race.PC_ALL, 0);
					} else if (energyGenerators == 3) {
						// 能量发生器被摧毁，防护盾力量大幅减弱。
						// The Energy Generator has been destroyed and the power of the Protective Shield has been greatly reduced.
						sendMsgByRace(1400912, Race.PC_ALL, 0);
					} else if (energyGenerators == 4) {
						weaponHugen.getEffectController().removeEffect(HUGEN_SLEEP_SKILL_ID);
						// Barrier Controller.
						sp(BARRIER_CONTROLLER_ID, 815.66711f, 249.08171f, 603.10529f, (byte) 0, 18, REWARD_DELAY_MS, 0,
							null);
					}
				}
				despawnNpc(npc);
				break;
			case ASHUNATAL_NPC_ID: //Ashunatal Shadowslip.
				// 无玩家归属时跳过 AP/GP 奖励，提示与后续逻辑照常执行。
				// Without a player attribution the AP/GP rewards are skipped; the messages and later logic still run.
				if (player != null) {
					AbyssPointsService.addAp(player, 2000);
					AbyssPointsService.addGp(player, 200);
				}
				// 这里有巨大的苏卡纳装置。 / There is a huge Surkana device here.
				// 既然阿舒纳塔尔拼死保护它，就该摧毁它并干扰龙族计划。
				// Since Ashunatal risked her life to protect it, you should destroy it and interfere with the Balaur's plans.
				sendMsgByRace(1401401, Race.PC_ALL, REWARD_MESSAGE_DELAY_MS);
				break;
			case 217369: //Drakan Crewhand.
			case 217368: //Drakan Combatant.
			case 217655: //Veteran Escort Officer.
				despawnNpc(npc);
				break;
		}
	}

	private void spawnRings() {
		spawnRing("ATURAM_SKY_FORTRESS_1", 435.79208, 421.96408, 625.9659,
			435.13388, 424.68580, 658.3014, 435.42896, 427.36942, 652.9659, 61);
		spawnRing("ATURAM_SKY_FORTRESS_2", 819.41113, 212.29883, 605.6249,
			815.09174, 211.83253, 615.6375, 810.67690, 212.15894, 605.6249, 90);
		spawnRing("ATURAM_SKY_FORTRESS_3", 167.87286, 654.69824, 901.0089,
			172.81534, 652.12440, 913.8702, 176.82208, 649.07650, 901.0089, 20);
	}

	private void spawnRing(String ringId, double startX, double startY, double startZ,
		double endX, double endY, double endZ, double leftX, double leftY, double leftZ, int minLevel) {
		FlyRing ring = new FlyRing(new FlyRingTemplate(ringId, mapId,
			new Point3D(startX, startY, startZ), new Point3D(endX, endY, endZ),
			new Point3D(leftX, leftY, leftZ), minLevel), instanceId);
		ring.spawn();
	}

	/**
	 * 玩家通过飞行环时处理。
	 * Handle a player passing a flying ring.
	 * @param player 玩家 / player
	 * @param flyingRing 飞行环标识 / flying-ring id
	 * @return 是否已处理 / whether handled
	 */
	@Override
	public boolean onPassFlyingRing(Player player, String flyingRing) {
		switch (flyingRing) {
			case "ATURAM_SKY_FORTRESS_1":
			case "ATURAM_SKY_FORTRESS_2":
				instance.doOnAllPlayers(member -> {
					if (member.isOnline()) {
						removeEffects(member);
					}
				});
				break;
			case "ATURAM_SKY_FORTRESS_3":
				instance.doOnAllPlayers(member -> {
					if (member.isOnline()) {
						doors.get(CENTRAL_DOOR_ID).setOpen(true);
					}
				});
				break;
		}
		return false;
	}

	private void startMarbataWalkerEvent() {
		// 等候室警报响起。高战力龙族正朝你而来！
		// Alarms rang in the Waiting Room. High-powered Drakan are heading your way!
		sendMsgByRace(1401050, Race.PC_ALL, 0);
		scheduleRushToPlayers((Npc) spawn(218577, 193.45583f, 802.1455f, 900.7575f, (byte) 103)); //Marabata Watchman.
		scheduleRushToPlayers((Npc) spawn(217655, 198.34431f, 801.4107f, 900.66125f, (byte) 110)); //Veteran Escort Officer.
		scheduleRushToPlayers((Npc) spawn(217655, 197.13315f, 798.7863f, 900.6499f, (byte) 110)); //Veteran Escort Officer.
	}

	private void startOfficerWalkerEvent() {
		// 机组室门已打开。击杀龙族！ / The door of the Aircrew Room is now open. Kill the Drakan!
		sendMsgByRace(1401049, Race.PC_ALL, 0);
		scheduleRushToPlayers((Npc) spawn(217655, 146.53816f, 713.5974f, 901.0108f, (byte) 111)); //Veteran Escort Officer.
		scheduleRushToPlayers((Npc) spawn(217655, 144.84991f, 720.9318f, 901.0604f, (byte) 96)); //Veteran Escort Officer.
		scheduleRushToPlayers((Npc) spawn(217655, 146.19899f, 709.60455f, 901.0078f, (byte) 110)); //Veteran Escort Officer.
		scheduleRushToPlayers((Npc) spawn(217656, 144.11845f, 716.8327f, 901.046f, (byte) 100)); //Drakan Chief Of Staff.
		scheduleRushToPlayers((Npc) spawn(217369, 144.96825f, 712.83344f, 901.0133f, (byte) 110)); //Drakan Crewhand.
		scheduleRushToPlayers((Npc) spawn(217369, 144.75804f, 718.4293f, 901.05493f, (byte) 80)); //Drakan Crewhand.
	}

	private void removeItems(Player player) {
		Storage storage = player.getInventory();
		for (int itemId : REMOVED_ITEM_IDS) {
			storage.decreaseByItemId(itemId, storage.getItemCountByItemId(itemId));
		}
	}

	private void removeEffects(Player player) {
		PlayerEffectController effectController = player.getEffectController();
		for (int effectId : REMOVED_EFFECT_IDS) {
			effectController.removeEffect(effectId);
		}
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

	/**
	 * 玩家离开副本时处理。
	 * Handle a player leaving the instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onLeaveInstance(Player player) {
		removeItems(player);
		removeEffects(player);
	}

	/**
	 * 副本销毁时清理资源。
	 * Clean up resources when the instance is destroyed.
	 */
	@Override
	public void onInstanceDestroy() {
		isInstanceDestroyed = true;
		movies.clear();
		doors.clear();
	}

	/**
	 * 玩家对 NPC 使用物品完成时处理。
	 * Handle item-use finish on an NPC.
	 * @param player 玩家 / player
	 * @param npc 目标 NPC / target NPC
	 */
	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		switch (npc.getNpcId()) {
			case 205494: // 军需品保管箱 / Hariken's Supply Chest.
				if (player.getInventory().isFull()) {
					sendMsgByRace(1390149, Race.PC_ALL, 0);
				}
				despawnNpc(npc);
				addHarikenItems(player);
				break;
			case 731533: //Magma Tachysphere.
				despawnNpc(npc);
				sp(731533, npc.getX(), npc.getY(), npc.getZ(), (byte) 0, 0, BUFF_DURATION_MS, 0, null); //Board Swift Runner.
				SkillEngine.getInstance().getSkill(npc, TACHYSPHERE_SKILL_ID, WEAPON_HUGEN_SKILL_LEVEL, player)
					.useNoAnimationSkill(); //Board Swift Runner.
				break;
			case 731534: //Magma Tachysphere.
				despawnNpc(npc);
				sp(731534, npc.getX(), npc.getY(), npc.getZ(), (byte) 0, 0, BUFF_DURATION_MS, 0, null); //Board Swift Runner.
				SkillEngine.getInstance().getSkill(npc, TACHYSPHERE_SKILL_ID_2, WEAPON_HUGEN_SKILL_LEVEL, player)
					.useNoAnimationSkill(); //Board Swift Runner.
				break;
			case 730397: //Recharger.
				despawnNpc(npc);
				// 能量覆盖你，你感到体格更强健。 / You feel more physically fit as the energy covers you.
				sendMsgByRace(1400926, Race.PC_ALL, 0);
				SkillEngine.getInstance().getSkill(npc, FLAGON_SKILL_ID, FLAGON_SKILL_LEVEL, player)
					.useNoAnimationSkill(); //Overclock.
				break;
			case 730398: //Flagon.
				despawnNpc(npc);
				// 你从舒拉克饮料恢复了生命值。 / You have recovered HP from the Shulack Drink.
				sendMsgByRace(1400927, Race.PC_ALL, 0);
				int restoredAmount = hasBoardBuff(player) ? FLAGON_LARGE_RESTORE : FLAGON_SMALL_RESTORE;
				player.getLifeStats().increaseHp(SM_ATTACK_STATUS.TYPE.HP, restoredAmount);
				player.getLifeStats().increaseMp(SM_ATTACK_STATUS.TYPE.MP, restoredAmount);
				break;
			case 730410: //Warehouse Latch.
				doors.get(WAREHOUSE_LATCH_DOOR_ID).setOpen(true);
				// 墙上有个未标记的把手。敢的话就扳它。
				// You see an unlabeled handle on the wall. Switch it if you dare.
				sendMsgByRace(1401027, Race.PC_ALL, 0);
				// 你被监控灯发现！敌人来了！ / You have been detected by the Monitoring Lamp! Enemies are coming!
				sendMsgByRace(1401028, Race.PC_ALL, WAREHOUSE_ALERT_DELAY_MS);
				break;
		}
	}

	private boolean hasBoardBuff(Player player) {
		return player.getEffectController().hasAbnormalEffect(TACHYSPHERE_SKILL_ID)
			|| player.getEffectController().hasAbnormalEffect(TACHYSPHERE_SKILL_ID_2);
	}

	private void addHarikenItems(Player player) {
		ItemService.addItem(player, 164000163, 1); //Talon Summoning Device.
		ItemService.addItem(player, 164000202, 1); //Bottomless Bucket.
	}

	private void sendEntryMovie(Player player) {
		if (player == null) {
			return;
		}
		if (!movies.contains(ENTRY_MOVIE_ID)) {
			movies.add(ENTRY_MOVIE_ID);
			PacketSendUtility.sendPacket(player, new SM_PLAY_MOVIE(0, ENTRY_MOVIE_ID));
		}
	}
}
