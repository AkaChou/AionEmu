package com.aionemu.gameserver.instance.handlers.scripts.crucible;


import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.DescriptionId;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.actions.NpcActions;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.StageType;
import com.aionemu.gameserver.model.instance.playerreward.CruciblePlayerReward;
import com.aionemu.gameserver.model.items.storage.Storage;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_STAGE_INFO;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.services.item.ItemService;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.*;

/**
 * 天界熔炉副本事件处理器。
 * Instance event handler for Empyrean Crucible.
 * @author Encom
 */

@InstanceID(300300000)
public class EmpyreanCrucibleInstance extends CrucibleInstance {
	private static final int ROUND_STARTED_MESSAGE = 1400928;
	private static final int ROUND_CLEARED_MESSAGE = 1400929;
	private static final int STAGE_PASSED_MESSAGE = 1400930;

	private static final Map<Integer, DeathHandler> DEATH_HANDLERS = deathHandlers();

	/** 阶段 / stage */
	private byte stage;
	/**
	 * 第 4 阶段是否完成。 / Whether stage 4 is complete.
	 */
	private boolean isDoneStage4 = false;
	/**
	 * 第 6 阶段第 2 回合是否完成。 / Whether stage 6 round 2 is complete.
	 */
	private boolean isDoneStage6Round2 = false;
	/**
	 * 第 6 阶段第 1 回合是否完成。 / Whether stage 6 round 1 is complete.
	 */
	private boolean isDoneStage6Round1 = false;
	/** NPC 列表 / NPC list */
	private final List<Npc> npcs = new ArrayList<>();
	/** 已刷出的 NPC 波次 / Spawned NPC waves */
	private final List<SpawnedWave> spawnedWaves = new ArrayList<>();

	/** 当前刷怪组及其清场判断。 / Tracks the spawned group until its last NPC leaves the world. */
	private final class SpawnedWave {
		private final List<Npc> npcs;

		private SpawnedWave(List<Npc> npcs) {
			this.npcs = npcs;
		}

		private boolean isCleared() {
			for (Npc npc : npcs) {
				if (instance.getNpcs().contains(npc)) {
					return false;
				}
			}
			return true;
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
		stage = 0;
		scheduleSpawn(799567, 345.25107f, 349.40176f, 96.09097f, (byte) 0, 10000);
	}

	private void addItems(Player player) {
        ItemService.addItem(player, 186000124, 5); // 败者复活券 / Worthiness Ticket.
    }

	/**
	 * 玩家进入副本时处理。
	 * Handle a player entering the instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(Player player) {
		boolean isNew = !instanceReward.containPlayer(player.getObjectId());
		super.onEnterInstance(player);
		addItems(player);
		if (isNew && stage > 0) {
			moveToReadyRoom(player);
			// 训练进行中。须留在准备室直至可加入。 / Training is in progress. You must stay in the Ready Room until you can join.
			sendMsgByRace(1401082, Race.PC_ALL, 2000);
		}
		CruciblePlayerReward playerReward = getPlayerReward(player.getObjectId());
		if (playerReward.isPlayerLeave()) {
			onExitInstance(player);
			return;
		} else if (playerReward.isRewarded()) {
			doReward(player);
		}
		PacketSendUtility.sendPacket(player, new SM_INSTANCE_SCORE(instanceReward));
		PacketSendUtility.sendPacket(player, new SM_INSTANCE_STAGE_INFO(2, stageType.getId(), stageType.getType()));
	}

	private void sendPacket(final int points, final int nameId) {
		instance.doOnAllPlayers(member -> {
			if (member.isOnline()) {
				CruciblePlayerReward playerReward = getPlayerReward(member.getObjectId());
				if (nameId != 0) {
					PacketSendUtility.sendPacket(member, new SM_SYSTEM_MESSAGE(1400237, new DescriptionId(nameId * 2 + 1), points));
				}
				if (!playerReward.isRewarded()) {
					playerReward.addPoints(points);
				}
				PacketSendUtility.sendPacket(member, new SM_INSTANCE_SCORE(instanceReward));
			}
		});
	}

	private void sendEventPacket(final StageType type, final int time) {
		this.stageType = type;
		ThreadPoolManager.getInstance().schedule(
			() -> instance.doOnAllPlayers(member -> PacketSendUtility.sendPacket(member, new SM_INSTANCE_STAGE_INFO(2, type.getId(), type.getType()))),
			time);
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 * @param npc npc
	 */
	@Override
	public void onDie(Npc npc) {
		npcs.remove(npc);
		SpawnedWave wave = findSpawnedWave(npc);
		int points = EmpyreanCruciblePoints.forNpc(npc.getNpcId());
		if (points != 0) {
			sendPacket(points, npc.getObjectTemplate().getNameId());
		}
		DeathHandler handler = DEATH_HANDLERS.get(npc.getNpcId());
		if (handler != null) {
			handler.handle(this, npc, wave);
		}
	}

	/** 根据死亡 NPC 推进所属回合。 / Advances the round for a registered NPC death. */
	@FunctionalInterface
	private interface DeathHandler {
		void handle(EmpyreanCrucibleInstance arena, Npc npc, SpawnedWave wave);
	}

	private static Map<Integer, DeathHandler> deathHandlers() {
		Map<Integer, DeathHandler> handlers = new HashMap<>();
		register(handlers, (arena, npc, _) -> arena.onKaisinelFirstWaveDeath(npc), 217476, 217477, 217478, 217479);
		register(handlers, (arena, npc, _) -> arena.onKaisinelSecondWaveDeath(npc), 217480, 217481, 217482, 217483);
		register(handlers, (arena, npc, _) -> arena.onKaisinelThirdWaveDeath(npc), 205395, 205396, 205397, 205398);
		register(handlers, (arena, npc, _) -> arena.onKaisinelFourthWaveDeath(npc), 205399, 205400, 205401, 205402);
		register(handlers, (arena, npc, _) -> arena.onMarchutanFirstWaveDeath(npc), 217485, 217486, 217487, 217488);
		register(handlers, (arena, npc, _) -> arena.onMarchutanSecondWaveDeath(npc), 217489, 217490, 217491, 217492);
		register(handlers, (arena, npc, _) -> arena.onMarchutanThirdWaveDeath(npc), 205404, 205405, 205406, 205407);
		register(handlers, (arena, npc, _) -> arena.onMarchutanFourthWaveDeath(npc), 205408, 205409, 205410, 205411);
		register(handlers, (arena, npc, _) -> arena.onInstructorDeath(npc), 217484, 217493);
		register(handlers, (arena, npc, _) -> arena.onNunuWarriorDeath(npc), 217502);
		register(handlers, (arena, npc, _) -> arena.onNunuGathererDeath(npc), 217503);
		register(handlers, (arena, npc, _) -> arena.onNunuLookoutDeath(npc), 217504);
		register(handlers, EmpyreanCrucibleInstance::onMistManeWatcherDeath, 217507);
		register(handlers, EmpyreanCrucibleInstance::onMistManeScratcherDeath, 217508);
		register(handlers, (arena, npc, _) -> arena.onKurkaDeath(npc), 217500, 217509);
		register(handlers, (arena, npc, _) -> arena.onMistManeShamanDeath(npc), 217505);
		register(handlers, EmpyreanCrucibleInstance::onMistManeHealerDeath, 217506);
		register(handlers, (arena, npc, _) -> arena.onChieftainDeath(npc), 217510, 217501);
		register(handlers, (arena, _, _) -> arena.onKingSaamDeath(), 217737);
		register(handlers, (arena, npc, _) -> arena.onDustSpiritsDeath(npc), 217511, 217512, 217513, 217514);
		register(handlers, (arena, npc, _) -> arena.onSoilSpiritsDeath(npc), 217515, 217516, 217517, 217518);
		register(handlers, (arena, npc, _) -> arena.onEarthSpiritsDeath(npc), 217519, 217520, 217521, 217522);
		register(handlers, (arena, npc, _) -> arena.onTerraSpiritsDeath(npc), 217523, 217524, 217525, 217526);
		register(handlers, (arena, npc, _) -> arena.onSpiritBossDeath(npc), 217527, 217528);
		register(handlers, EmpyreanCrucibleInstance::onAssailantWaveDeath, 217557, 217559, 217562);
		register(handlers, EmpyreanCrucibleInstance::onTrooperWaveDeath, 217558, 217561);
		register(handlers, EmpyreanCrucibleInstance::onDrakanDestroyersDeath, 217563, 217565, 217566);
		register(handlers, (arena, npc, _) -> arena.despawnNpc(npc),
			217564, 217560, 217745, 217746, 217747, 217748, 217576, 217577);
		register(handlers, (arena, npc, _) -> arena.onBakarmaDeath(npc), 217567);
		register(handlers, (arena, npc, _) -> arena.onDredgionReinforcementsDeath(npc), 217651, 217652, 217653);
		register(handlers, (arena, npc, _) -> arena.onEnhancedPretorDeath(npc), 217529);
		register(handlers, (arena, npc, _) -> arena.onTrainedTipolidsDeath(npc), 217530, 217531);
		register(handlers, (arena, npc, _) -> arena.onLepharistCaptainDeath(npc), 217543);
		register(handlers, (arena, npc, _) -> arena.onAzoturanWaveDeath(npc), 217532, 217533, 217534, 217535, 217536);
		register(handlers, (arena, npc, _) -> arena.onStageFiveBossDeath(npc), 217544, 217556);
		register(handlers, (arena, npc, _) -> arena.onSteelRakeWaveDeath(npc), 217547, 217548, 217549);
		register(handlers, (arena, npc, _) -> arena.onSteelRakeHealersDeath(npc), 217550, 217545);
		register(handlers, (arena, npc, _) -> arena.onFreedGeniesDeath(npc), 217551, 217552);
		register(handlers, (arena, npc, _) -> arena.onGoldenEyeMantutuDeath(npc), 217553);
		register(handlers, (arena, npc, _) -> arena.onEngineerLahulahuDeath(npc), 217554);
		register(handlers, (arena, npc, _) -> arena.onChiefGunnerKoakoaDeath(npc), 217555);
		register(handlers, (arena, npc, _) -> arena.onGraveknightDeath(npc), 217568);
		register(handlers, (arena, npc, _) -> arena.onLichWaveDeath(npc), 217569, 217570);
		register(handlers, (arena, npc, _) -> arena.onEquitatusWarriorDeath(npc), 217572);
		register(handlers, (arena, npc, _) -> arena.onSpectralWarriorDeath(npc), 217573);
		register(handlers, (arena, _, _) -> arena.onArminosDeath(), 217750);
		register(handlers, nextInstructor(StageType.START_STAGE_7_ROUND_2, 217579, false), 217578);
		register(handlers, nextInstructor(StageType.START_STAGE_7_ROUND_3, 217580, true), 217579);
		register(handlers, nextInstructor(StageType.START_STAGE_7_ROUND_4, 217581, true), 217580);
		register(handlers, nextInstructor(StageType.START_STAGE_7_ROUND_5, 217586, true), 217581);
		register(handlers, (arena, npc, _) -> arena.onStageSevenInstructorDeath(npc), 217586, 217587);
		register(handlers, nextInstructor(StageType.START_STAGE_7_ROUND_2, 217583, false), 217582);
		register(handlers, nextInstructor(StageType.START_STAGE_7_ROUND_3, 217584, false), 217583);
		register(handlers, nextInstructor(StageType.START_STAGE_7_ROUND_4, 217585, false), 217584);
		register(handlers, nextInstructor(StageType.START_STAGE_7_ROUND_5, 217587, false), 217585);
		register(handlers, (arena, npc, _) -> arena.onKromedeDeath(npc), 217588, 217589);
		register(handlers, (arena, npc, _) -> arena.onQueenAlukinaDeath(npc), 217590);
		register(handlers, (arena, npc, _) -> arena.onBollvigDeath(npc), 217591);
		register(handlers, (arena, npc, _) -> arena.onRM138CDeath(npc), 217592);
		register(handlers, (arena, npc, _) -> arena.onRM1337CDeath(npc), 217593);
		register(handlers, (arena, npc, _) -> arena.onCrabNorrisDeath(npc), 217594);
		register(handlers, (arena, npc, _) -> arena.onKingConsierdDeath(npc), 217595);
		register(handlers, (arena, npc, _) -> arena.onTakunPairDeath(npc), 217596, 217597);
		register(handlers, (arena, npc, _) -> arena.onAndreDeath(npc), 217598);
		register(handlers, (arena, npc, _) -> arena.onKamaraDeath(npc), 217599);
		register(handlers, (arena, npc, _) -> arena.onAnuhartScourgesDeath(npc), 217600, 217601, 217602);
		register(handlers, (arena, npc, _) -> arena.onAnuhartVindicatorsDeath(npc), 217603, 217604, 217605, 217606);
		register(handlers, (arena, npc, _) -> arena.onMarabataDeath(npc), 217607);
		register(handlers, (arena, npc, _) -> arena.onTahabataDeath(npc), 217608);
		register(handlers, (arena, npc, _) -> arena.onVanktristDeath(npc), 217609);
		return Map.copyOf(handlers);
	}

	private static void register(Map<Integer, DeathHandler> handlers, DeathHandler handler, int... npcIds) {
		for (int id : npcIds) {
			if (handlers.putIfAbsent(id, handler) != null) {
				throw new IllegalStateException("Duplicate Empyrean Crucible death handler for " + id);
			}
		}
	}

	private static DeathHandler nextInstructor(StageType nextRound, int instructorId, boolean announceClear) {
		return (arena, npc, _) -> {
			arena.despawnNpc(npc);
			if (announceClear) {
				arena.sendMsg(ROUND_CLEARED_MESSAGE);
			}
			arena.advanceRound(nextRound);
			arena.scheduleSpawn(instructorId, 1783.0873f, 796.8426f, 469.35013f, (byte) 0, 2000);
		};
	}

	private void advanceRound(StageType nextRound) {
		sendEventPacket(nextRound, 2000);
		sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
		sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
	}

	private void passStage(StageType completedStage) {
		sendEventPacket(completedStage, 0);
		sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 2000);
		sendMsgByRace(STAGE_PASSED_MESSAGE, Race.PC_ALL, 4000);
	}

	private boolean waveCleared(int... npcIds) {
		for (int npcId : npcIds) {
			if (!getNpcs(npcId).isEmpty()) {
				return false;
			}
		}
		return true;
	}

	private boolean allNpcsAbsent(int... npcIds) {
		for (int npcId : npcIds) {
			if (getNpc(npcId) != null) {
				return false;
			}
		}
		return true;
	}

	private void onKaisinelFirstWaveDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(217476, 217477, 217478, 217479)) {
			advanceRound(StageType.START_STAGE_1_ROUND_2);
			scheduleSpawn(217480, 336.585f, 341.21777f, 96.090935f, (byte) 11, 2000);
			scheduleSpawn(217481, 333.94592f, 349.2856f, 96.090935f, (byte) 119, 3000);
			scheduleSpawn(217482, 335.89075f, 356.3005f, 96.090935f, (byte) 109, 4000);
			scheduleSpawn(217483, 346.5103f, 336.82236f, 96.090935f, (byte) 29, 5000);
		}
	}

	private void onKaisinelSecondWaveDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(217480, 217481, 217482, 217483)) {
			advanceRound(StageType.START_STAGE_1_ROUND_3);
			scheduleSpawn(205395, 336.585f, 341.21777f, 96.090935f, (byte) 11, 2000);
			scheduleSpawn(205396, 333.94592f, 349.2856f, 96.090935f, (byte) 119, 3000);
			scheduleSpawn(205397, 335.89075f, 356.3005f, 96.090935f, (byte) 109, 4000);
			scheduleSpawn(205398, 346.5103f, 336.82236f, 96.090935f, (byte) 29, 5000);
		}
	}

	private void onKaisinelThirdWaveDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(205395, 205396, 205397, 205398)) {
			advanceRound(StageType.START_STAGE_1_ROUND_4);
			scheduleSpawn(205399, 336.585f, 341.21777f, 96.090935f, (byte) 11, 2000);
			scheduleSpawn(205400, 333.94592f, 349.2856f, 96.090935f, (byte) 119, 3000);
			scheduleSpawn(205401, 335.89075f, 356.3005f, 96.090935f, (byte) 109, 4000);
			scheduleSpawn(205402, 346.5103f, 336.82236f, 96.090935f, (byte) 29, 5000);
		}
	}

	private void onKaisinelFourthWaveDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(205399, 205400, 205401, 205402)) {
			advanceRound(StageType.START_STAGE_1_ROUND_5);
			scheduleSpawn(217484, 345.3899f, 349.10034f, 96.09097f, (byte) 0, 2000); //Instructor Munus.
		}
	}

	private void onMarchutanFirstWaveDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(217485, 217486, 217487, 217488)) {
			advanceRound(StageType.START_STAGE_1_ROUND_2);
			scheduleSpawn(217489, 336.585f, 341.21777f, 96.090935f, (byte) 11, 2000);
			scheduleSpawn(217490, 333.94592f, 349.2856f, 96.090935f, (byte) 119, 3000);
			scheduleSpawn(217491, 335.89075f, 356.3005f, 96.090935f, (byte) 109, 4000);
			scheduleSpawn(217492, 346.5103f, 336.82236f, 96.090935f, (byte) 29, 5000);
		}
	}

	private void onMarchutanSecondWaveDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(217489, 217490, 217491, 217492)) {
			advanceRound(StageType.START_STAGE_1_ROUND_3);
			scheduleSpawn(205404, 336.585f, 341.21777f, 96.090935f, (byte) 11, 2000);
			scheduleSpawn(205405, 333.94592f, 349.2856f, 96.090935f, (byte) 119, 3000);
			scheduleSpawn(205406, 335.89075f, 356.3005f, 96.090935f, (byte) 109, 4000);
			scheduleSpawn(205407, 346.5103f, 336.82236f, 96.090935f, (byte) 29, 5000);
		}
	}

	private void onMarchutanThirdWaveDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(205404, 205405, 205406, 205407)) {
			advanceRound(StageType.START_STAGE_1_ROUND_4);
			scheduleSpawn(205408, 336.585f, 341.21777f, 96.090935f, (byte) 11, 2000);
			scheduleSpawn(205409, 333.94592f, 349.2856f, 96.090935f, (byte) 119, 3000);
			scheduleSpawn(205410, 335.89075f, 356.3005f, 96.090935f, (byte) 109, 4000);
			scheduleSpawn(205411, 346.5103f, 336.82236f, 96.090935f, (byte) 29, 5000);
		}
	}

	private void onMarchutanFourthWaveDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(205408, 205409, 205410, 205411)) {
			advanceRound(StageType.START_STAGE_1_ROUND_5);
			scheduleSpawn(217493, 345.3899f, 349.10034f, 96.09097f, (byte) 0, 2000); //Instructor Geor.
		}
	}

	private void onInstructorDeath(Npc npc) {
		despawnNpc(npc);
		passStage(StageType.PASS_GROUP_STAGE_1);
		// 准备室出现了资格票箱。 / A Worthiness Ticket Box has appeared in the Illusion Stadium.
		sendMsgByRace(1400975, Race.PC_ALL, 6000);
		spawn(217756, 345.66763f, 355.47922f, 96.154961f, (byte) 0, 79); //Worthiness Ticket Box.
		spawn(217756, 349.04822f, 357.50226f, 96.154961f, (byte) 0, 280); //Worthiness Ticket Box.
		spawn(217756, 345.66718f, 359.32202f, 96.154961f, (byte) 0, 282); //Worthiness Ticket Box.
		spawn(217756, 342.62552f, 357.31348f, 96.154961f, (byte) 0, 283); //Worthiness Ticket Box.
		spawn(217756, 342.56638f, 353.64630f, 96.154961f, (byte) 0, 289); //Worthiness Ticket Box.
		spawn(217756, 342.57877f, 360.80563f, 96.154961f, (byte) 0, 290); //Worthiness Ticket Box.
		spawn(799568, 345.25f, 349.24f, 96.09097f, (byte) 0); //Empyrean RecordKeeper.
	}

	private void onNunuWarriorDeath(Npc npc) {
		despawnNpc(npc);
		switch (stageType) {
			case START_STAGE_2_ROUND_1:
				if (allNpcsAbsent(217503, 217504)) {
					startStage2Round2();
					sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
				}
				break;
			case START_STAGE_2_ROUND_2:
				if (allNpcsAbsent(217508, 217507, 217504)) {
					startStage2Round3();
					sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
				}
				break;
		}
	}

	private void onNunuGathererDeath(Npc npc) {
		despawnNpc(npc);
		if (stageType == StageType.START_STAGE_2_ROUND_1 &&
		allNpcsAbsent(217502, 217504)) {
			startStage2Round2();
			sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
		}
	}

	private void onNunuLookoutDeath(Npc npc) {
		despawnNpc(npc);
		switch (stageType) {
			case START_STAGE_2_ROUND_1:
				if (allNpcsAbsent(217502, 217503)) {
					startStage2Round2();
					sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
				}
				break;
			case START_STAGE_2_ROUND_2:
				if (allNpcsAbsent(217502, 217507, 217508)) {
					startStage2Round3();
					sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
				}
				break;
		}
	}

	private void onMistManeWatcherDeath(Npc npc, SpawnedWave wave) {
		despawnNpc(npc);
		if (stageType.equals(StageType.START_STAGE_2_ROUND_2) && allNpcsAbsent(217502, 217504, 217508)) {
			startStage2Round3();
			sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
		}
		if (wave != null && wave.isCleared()) {
			startStage2Round5();
			sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
		}
	}

	private void onMistManeScratcherDeath(Npc npc, SpawnedWave wave) {
		despawnNpc(npc);
		if (wave != null) {
			return;
		}
		switch (stageType) {
			case START_STAGE_2_ROUND_2:
				if (allNpcsAbsent(217502, 217504, 217507)) {
					startStage2Round3();
					sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
				}
				break;
			case START_STAGE_2_ROUND_4:
				if (getNpc(217505) == null) {
					startStage4Round4_1();
					sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
				}
				break;
		}
	}

	private void onKurkaDeath(Npc npc) {
		despawnNpc(npc);
		sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
		sendEventPacket(StageType.START_STAGE_2_ROUND_4, 2000);
		sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
		scheduleSpawn(217505, 341.95056f, 334.77692f, 96.09093f, (byte) 0, 2000);
		scheduleSpawn(217508, 344.17813f, 334.42462f, 96.090935f, (byte) 0, 2000);
	}

	private void onMistManeShamanDeath(Npc npc) {
		despawnNpc(npc);
		sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
		if (getNpc(217508) == null) {
			startStage4Round4_1();
		}
	}

	private void onMistManeHealerDeath(Npc npc, SpawnedWave wave) {
		despawnNpc(npc);
		sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
		if (wave != null && wave.isCleared()) {
			startStage2Round5();
		}
	}

	private void onChieftainDeath(Npc npc) {
		despawnNpc(npc);
		ThreadPoolManager.getInstance().schedule(() -> {
			scheduleSpawn(217737, 334.49496f, 349.2322f, 96.090935f, (byte) 0, 4000);
			advanceRound(StageType.START_BONUS_STAGE_2);
			// 若捕获萨阿姆王可获得额外奖励。 / You can earn an additional reward if you catch the Saam King.
			sendMsgByRace(1400978, Race.PC_ALL, 6000);
			// 萨阿姆王将在 30 秒后消失！ / King Saam will disappear in 30 seconds!
			sendMsgByRace(1400979, Race.PC_ALL, 10000);
			scheduleSpawn(799569, 345.25f, 349.24f, 96.09097f, (byte) 0, 60000);
			ThreadPoolManager.getInstance().schedule(() -> {
				if (getNpc(217737) != null) {
					ThreadPoolManager.getInstance().schedule(() -> {
						if (getNpc(217737) != null) {
							despawnNpc(getNpc(217737));
							passStage(StageType.PASS_GROUP_STAGE_2);
						}
					}, 30000);
				}
			}, 30000);
		}, 8000);
	}

	private void onKingSaamDeath() {
		passStage(StageType.PASS_GROUP_STAGE_2);
	}

	private void onDustSpiritsDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(217511, 217512, 217513, 217514)) {
			advanceRound(StageType.START_STAGE_3_ROUND_2);
			scheduleSpawn(217515, 336.32092f, 345.0251f, 96.090935f, (byte) 0, 6000);
			scheduleSpawn(217516, 347.16144f, 361.89084f, 96.09093f, (byte) 0, 6000);
			scheduleSpawn(217518, 352.77557f, 360.97845f, 96.09091f, (byte) 0, 6000);
			scheduleSpawn(217518, 340.2231f, 351.10208f, 96.09098f, (byte) 0, 6000);
			scheduleSpawn(217517, 354.132f, 337.14255f, 96.09089f, (byte) 0, 6000);
			scheduleSpawn(217517, 353.7888f, 354.4324f, 96.091064f, (byte) 0, 6000);
			scheduleSpawn(217516, 350.0108f, 342.09482f, 96.090935f, (byte) 0, 6000);
			scheduleSpawn(217515, 349.16327f, 335.63864f, 96.09095f, (byte) 0, 6000);
			scheduleSpawn(217517, 341.23633f, 344.55603f, 96.09096f, (byte) 0, 6000);
			scheduleSpawn(217518, 354.66513f, 343.31537f, 96.091095f, (byte) 0, 6000);
			scheduleSpawn(217516, 334.60898f, 352.01447f, 96.09095f, (byte) 0, 6000);
			scheduleSpawn(217515, 348.87338f, 354.90146f, 96.09096f, (byte) 0, 6000);
		}
	}

	private void onSoilSpiritsDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(217515, 217516, 217517, 217518)) {
			advanceRound(StageType.START_STAGE_3_ROUND_3);
			scheduleSpawn(217519, 351.08026f, 341.61298f, 96.090935f, (byte) 0, 2000);
			scheduleSpawn(217521, 333.4532f, 354.7357f, 96.09094f, (byte) 0, 2000);
			scheduleSpawn(217522, 342.1805f, 360.534f, 96.09092f, (byte) 0, 2000);
			scheduleSpawn(217520, 334.2686f, 342.60797f, 96.09091f, (byte) 0, 2000);
			scheduleSpawn(217522, 350.34537f, 356.18558f, 96.09094f, (byte) 0, 2000);
			scheduleSpawn(217520, 343.7485f, 336.2869f, 96.09092f, (byte) 0, 2000);
		}
	}

	private void onEarthSpiritsDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(217519, 217520, 217521, 217522)) {
			advanceRound(StageType.START_STAGE_3_ROUND_4);
			scheduleSpawn(217524, 349.66446f, 341.4752f, 96.090965f, (byte) 0, 2000);
			scheduleSpawn(217525, 338.32742f, 356.29636f, 96.090935f, (byte) 0, 2000);
			scheduleSpawn(217526, 349.31473f, 358.43762f, 96.09096f, (byte) 0, 2000);
			scheduleSpawn(217523, 338.73138f, 342.35876f, 96.09094f, (byte) 0, 2000);
		}
	}

	private void onTerraSpiritsDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(217523, 217524, 217525, 217526)) {
			advanceRound(StageType.START_STAGE_3_ROUND_5);
			scheduleSpawn(217527, 335.37524f, 346.34567f, 96.09094f, (byte) 0, 2000);
			scheduleSpawn(217528, 335.36105f, 353.16922f, 96.09094f, (byte) 0, 2000);
		}
	}

	private void onSpiritBossDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(217527, 217528)) {
			advanceRound(StageType.START_BONUS_STAGE_3);
			scheduleSpawn(217744, 342.45215f, 349.339f, 96.09096f, (byte) 0, 2000); //Administrator Arminos.
			ThreadPoolManager.getInstance().schedule(() -> {
				startBonusStage3();
			}, 39000);
		}
	}

	private void onAssailantWaveDeath(Npc npc, SpawnedWave wave) {
		despawnNpc(npc);
		switch (stageType) {
			case START_STAGE_4_ROUND_1:
				if (waveCleared(217557, 217559)) {
					sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
					scheduleSpawn(217558, 330.27792f, 339.2779f, 96.09093f, (byte) 6);
					scheduleSpawn(217558, 328.08972f, 346.3553f, 96.090904f, (byte) 1);
				}
				break;
			case START_STAGE_4_ROUND_2:
				if (wave != null && wave.isCleared()) {
					startStage4Round3();
				}
				break;
		}
	}

	private void onTrooperWaveDeath(Npc npc, SpawnedWave wave) {
		despawnNpc(npc);
		switch (stageType) {
			case START_STAGE_4_ROUND_1:
				if (getNpcs(217558).isEmpty()) {
					sendEventPacket(StageType.START_STAGE_4_ROUND_2, 2000);
					sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
					scheduleSpawn(217559, 330.53665f, 349.23523f, 96.09093f, (byte) 0, 6000);
					scheduleSpawn(217562, 334.89508f, 363.78442f, 96.090904f, (byte) 105, 6000);
					scheduleSpawn(217560, 334.61942f, 334.80353f, 96.090904f, (byte) 15, 6000);
					ThreadPoolManager.getInstance().schedule(() -> {
						List<Npc> round = new ArrayList<>();
						round.add(scheduleSpawn(217557, 357.24625f, 338.30093f, 96.09104f, (byte) 65));
						round.add(scheduleSpawn(217558, 357.20663f, 359.28714f, 96.091064f, (byte) 75));
						round.add(scheduleSpawn(217561, 365.109f, 349.1218f, 96.09114f, (byte) 60));
						spawnedWaves.add(new SpawnedWave(round));
					}, 47000);
				}
				break;
			case START_STAGE_4_ROUND_2:
				if (wave != null && wave.isCleared()) {
					startStage4Round3();
				}
				break;
		}
	}

	private void onDrakanDestroyersDeath(Npc npc, SpawnedWave wave) {
		despawnNpc(npc);
		if (wave != null && wave.isCleared()) {
			advanceRound(StageType.START_STAGE_4_ROUND_4);
			scheduleSpawn(217567, 345.73895f, 349.49786f, 96.09097f, (byte) 0, 6000);
		}
	}

	private void onBakarmaDeath(Npc npc) {
		despawnNpc(npc);
		sendEventPacket(StageType.START_STAGE_4_ROUND_5, 2000);
		sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 3000);
		sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
		// 大批龙族士兵从战舰降下。 / A large number of Balaur Troopers descend from the Dredgion.
		sendMsgByRace(1400999, Race.PC_ALL, 6000);
		// 大批龙族士兵从战舰降下。 / A large number of Balaur Troopers descend from the Dredgion.
		sendMsgByRace(1400999, Race.PC_ALL, 54000);
		// 大批龙族士兵从战舰降下。 / A large number of Balaur Troopers descend from the Dredgion.
		sendMsgByRace(1400999, Race.PC_ALL, 110000);
		scheduleSpawn(217653, 327.76917f, 349.26215f, 96.09092f, (byte) 0, 6000);
		scheduleSpawn(217651, 364.8972f, 349.25653f, 96.09114f, (byte) 60, 18000);
		scheduleSpawn(217652, 361.1795f, 339.99252f, 96.09112f, (byte) 50, 35000);
		scheduleSpawn(217653, 354.4119f, 333.6749f, 96.09091f, (byte) 40, 54000);
		scheduleSpawn(217651, 331.61502f, 358.4374f, 96.09091f, (byte) 110, 69000);
		scheduleSpawn(217652, 338.38858f, 364.91507f, 96.090904f, (byte) 100, 83000);
		scheduleSpawn(217651, 346.39847f, 368.19427f, 96.090904f, (byte) 90, 99000);
		scheduleSpawn(217652, 353.92606f, 364.92636f, 96.090904f, (byte) 80, 110000);
		scheduleSpawn(217653, 361.13452f, 358.90424f, 96.091156f, (byte) 65, 130000);
		scheduleSpawn(217652, 346.34402f, 329.9449f, 96.09091f, (byte) 30, 142000);
		ThreadPoolManager.getInstance().schedule(() -> {
			scheduleSpawn(217653, 331.53894f, 339.8832f, 96.09091f, (byte) 10);
			isDoneStage4 = true;
		}, 174000);
	}

	private void onDredgionReinforcementsDeath(Npc npc) {
		despawnNpc(npc);
		if (isDoneStage4 &&
		waveCleared(217651, 217652, 217653)) {
			scheduleSpawn(217749, 340.59f, 349.32166f, 96.09096f, (byte) 0, 2000); //Administrator Arminos.
			advanceRound(StageType.START_BONUS_STAGE_4);
			ThreadPoolManager.getInstance().schedule(() -> {
				startBonusStage4();
			}, 33000);
		}
	}

	private void onEnhancedPretorDeath(Npc npc) {
		despawnNpc(npc);
		if (getNpcs(217529).isEmpty()) {
			advanceRound(StageType.START_STAGE_5_ROUND_2);
			scheduleSpawn(217530, 1263.1987f, 778.4129f, 358.6056f, (byte) 30, 4000);
			scheduleSpawn(217531, 1260.1381f, 778.84644f, 358.60562f, (byte) 30, 4000);
			scheduleSpawn(217530, 1257.3065f, 778.35016f, 358.60562f, (byte) 30, 4000);
		}
	}

	private void onTrainedTipolidsDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(217530, 217531)) {
			advanceRound(StageType.START_STAGE_5_ROUND_3);
			scheduleSpawn(217543, 1260.0372f, 796.80334f, 358.60562f, (byte) 30, 4000);
		}
	}

	private void onLepharistCaptainDeath(Npc npc) {
		despawnNpc(npc);
		advanceRound(StageType.START_STAGE_5_ROUND_4);
		scheduleSpawn(217532, 1246.4855f, 796.90735f, 358.6056f, (byte) 2000);
		scheduleSpawn(217533, 1259.5508f, 784.5548f, 358.60562f, (byte) 3000);
		scheduleSpawn(217534, 1276.6561f, 812.5499f, 358.60565f, (byte) 4000);
		scheduleSpawn(217535, 1243.2113f, 813.0927f, 358.60565f, (byte) 5000);
		scheduleSpawn(217536, 1272.9266f, 797.1055f, 358.60562f, (byte) 6000);
	}

	private void onAzoturanWaveDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(217532, 217533, 217534, 217535, 217536)) {
			advanceRound(StageType.START_STAGE_5_ROUND_5);
			scheduleSpawn(217544, 1260.0372f, 796.80334f, 358.60562f, (byte) 30, 4000);
		}
	}

	private void onStageFiveBossDeath(Npc npc) {
		despawnNpc(npc);
		passStage(StageType.PASS_GROUP_STAGE_5);
		scheduleSpawn(205339, 1260.1465f, 795.07495f, 358.60562f, (byte) 30);
	}

	private void onSteelRakeWaveDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(217547, 217548, 217549)) {
			scheduleSpawn(217550, 1266.293f, 778.3254f, 358.60574f, (byte) 30, 4000);
			scheduleSpawn(217545, 1254.261f, 778.3817f, 358.6056f, (byte) 30, 4000);
		}
	}

	private void onSteelRakeHealersDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(217550, 217545)) {
			advanceRound(StageType.START_STAGE_5_ROUND_2);
			switch (Rnd.get(1, 2)) {
				case 1:
					scheduleSpawn(217551, 1260.0372f, 796.80334f, 358.60562f, (byte) 30, 4000); //Freed Genie.
					break;
				case 2:
					scheduleSpawn(217552, 1260.0372f, 796.80334f, 358.60562f, (byte) 30, 4000); //Madame Bovariki.
					break;
			}
		}
	}

	private void onFreedGeniesDeath(Npc npc) {
		despawnNpc(npc);
		advanceRound(StageType.START_STAGE_5_ROUND_3);
		scheduleSpawn(281128, 1253.3123f, 789.38385f, 358.60562f, (byte) 119); //Manduri Feed.
		scheduleSpawn(281129, 1260.2015f, 800.14886f, 358.6056f, (byte) 16); //Manduri Water Barrel.
		scheduleSpawn(217553, 1260.0372f, 796.80334f, 358.60562f, (byte) 30, 4000);
	}

	private void onGoldenEyeMantutuDeath(Npc npc) {
		despawnNpc(npc);
		despawnNpcs(getNpcs(281128)); //Manduri Feed.
		despawnNpcs(getNpcs(281129)); //Manduri Water Barrel.
		advanceRound(StageType.START_STAGE_5_ROUND_4);
		switch (Rnd.get(1, 2)) {
			case 1:
				scheduleSpawn(281111, 1246.4855f, 796.90735f, 358.6056f, (byte) 0);
				scheduleSpawn(281110, 1259.5508f, 784.5548f, 358.60562f, (byte) 0);
				scheduleSpawn(281112, 1276.6561f, 812.5499f, 358.60565f, (byte) 0);
				scheduleSpawn(281322, 1243.2113f, 813.0927f, 358.60565f, (byte) 0);
				scheduleSpawn(281109, 1272.9266f, 797.1055f, 358.60562f, (byte) 0);
				scheduleSpawn(281113, 1275.894f, 780.51544f, 358.60565f, (byte) 0);
				scheduleSpawn(281108, 1260.003f, 810.555f, 358.6056f, (byte) 0);
				scheduleSpawn(281114, 1244.3293f, 780.4284f, 358.60562f, (byte) 0);
				scheduleSpawn(217554, 1260.0372f, 796.80334f, 358.60562f, (byte) 30, 2000); //Engineer Lahulahu.
				break;
			case 2:
				scheduleSpawn(217555, 1260.0372f, 796.80334f, 358.60562f, (byte) 30, 2000); //Chief Gunner Koakoa.
				break;
		}
	}

	private void onEngineerLahulahuDeath(Npc npc) {
		despawnNpc(npc);
		despawnNpc(getNpc(281108));
		despawnNpc(getNpc(281109));
		despawnNpc(getNpc(281110));
		despawnNpc(getNpc(281111));
		despawnNpc(getNpc(281112));
		despawnNpc(getNpc(281113));
		despawnNpc(getNpc(281114));
		despawnNpc(getNpc(281322));
		advanceRound(StageType.START_STAGE_5_ROUND_5);
		scheduleSpawn(217556, 1260.0372f, 796.80334f, 358.60562f, (byte) 30, 4000);
	}

	private void onChiefGunnerKoakoaDeath(Npc npc) {
		despawnNpc(npc);
		despawnNpcs(getNpcs(701199));
		advanceRound(StageType.START_STAGE_5_ROUND_5);
		scheduleSpawn(217556, 1260.0372f, 796.80334f, 358.60562f, (byte) 30, 4000);
	}

	private void onGraveknightDeath(Npc npc) {
		despawnNpc(npc);
		sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
		sendMsgByRace(ROUND_CLEARED_MESSAGE, Race.PC_ALL, 0);
		if (isDoneStage6Round1 && getNpcs(217568).isEmpty()) {
			sendEventPacket(StageType.START_STAGE_6_ROUND_2, 2000);
			scheduleSpawn(217570, 1629.4642f, 154.8044f, 126f, (byte) 30, 6000);
			scheduleSpawn(217569, 1643.7776f, 161.63562f, 126f, (byte) 46, 6000);
			scheduleSpawn(217569, 1639.7843f, 142.09268f, 126f, (byte) 40, 6000);
			ThreadPoolManager.getInstance().schedule(() -> {
				scheduleSpawn(217569, 1614.6377f, 164.04999f, 126.00113f, (byte) 3);
				scheduleSpawn(217569, 1625.8965f, 135.62509f, 126f, (byte) 30);
				isDoneStage6Round2 = true;
			}, 12000);
		}
	}

	private void onLichWaveDeath(Npc npc) {
		despawnNpc(npc);
		if (stageType == StageType.START_STAGE_6_ROUND_2 && isDoneStage6Round2 &&
		waveCleared(217569, 217570)) {
			advanceRound(StageType.START_STAGE_6_ROUND_3);
			scheduleSpawn(217572, 1629.5837f, 138.38435f, 126f, (byte) 30, 2000);
			scheduleSpawn(217569, 1635.01535f, 150.01535f, 126f, (byte) 45, 2000);
			scheduleSpawn(217569, 1638.3817f, 152.84074f, 126f, (byte) 45, 2000);
		}
	}

	private void onEquitatusWarriorDeath(Npc npc) {
		despawnNpc(npc);
		advanceRound(StageType.START_STAGE_6_ROUND_4);
		scheduleSpawn(217573, 1626.7312f, 156.94821f, 126.0f, (byte) 91, 2000); //Spectral Warrior.
		// 准备室出现了资格票箱。 / A Worthiness Ticket Box has appeared in the Ready Room.
		sendMsgByRace(1400977, Race.PC_ALL, 1000);
		spawn(218783, 1589.1693f, 149.36415f, 128.20398f, (byte) 0, 86); //Treasure Box.
		spawn(218783, 1590.0830f, 153.50758f, 128.20398f, (byte) 0, 292); //Treasure Box.
	}

	private void onSpectralWarriorDeath(Npc npc) {
		despawnNpc(npc);
		advanceRound(StageType.START_BONUS_STAGE_6);
		// 管理员阿尔米诺斯将在 30 秒后消失！ / Administrator Arminos will disappear in 30 seconds!
		sendMsgByRace(1401016, Race.PC_ALL, 8000);
		// 管理员阿尔米诺斯将在 10 秒后消失！ / Administrator Arminos will disappear in 10 seconds!
		sendMsgByRace(1401017, Race.PC_ALL, 20000);
		// 管理员阿尔米诺斯将在 5 秒后消失！ / Administrator Arminos will disappear in 5 seconds!
		sendMsgByRace(1401018, Race.PC_ALL, 25000);
		scheduleSpawn(217750, 1626.7312f, 156.94821f, 126.0f, (byte) 91, 2000);
		ThreadPoolManager.getInstance().schedule(() -> {
			if (getNpc(217750) != null) { //Administrator Arminos.
				ThreadPoolManager.getInstance().schedule(() -> {
					if (getNpc(217750) != null) {
						despawnNpc(getNpc(217750));
						passStage(StageType.PASS_GROUP_STAGE_6);
						scheduleSpawn(205340, 1625.08f, 159.15f, 126f, (byte) 0);
					}
				}, 30000);
			}
		}, 30000);
	}

	private void onArminosDeath() {
		passStage(StageType.PASS_GROUP_STAGE_6);
		scheduleSpawn(205340, 1625.08f, 159.15f, 126f, (byte) 0);
	}

	private void onStageSevenInstructorDeath(Npc npc) {
		despawnNpc(npc);
		passStage(StageType.PASS_GROUP_STAGE_7);
		scheduleSpawn(205341, 1783.0873f, 796.8426f, 469.35013f, (byte) 0);
		scheduleSpawn(217759, 1784.4686f, 792.8891f, 469.35013f, (byte) 0); //Empyrean Box.
	}

	private void onKromedeDeath(Npc npc) {
		despawnNpc(npc);
		advanceRound(StageType.START_STAGE_8_ROUND_2);
		scheduleSpawn(217590, 1794.9225f, 1756.2131f, 304.1f, (byte) 55, 2000);
	}

	private void onQueenAlukinaDeath(Npc npc) {
		despawnNpc(npc);
		advanceRound(StageType.START_STAGE_8_ROUND_3);
		scheduleSpawn(217591, 1791.1407f, 1777.92f, 304.1f, (byte) 76, 2000);
	}

	private void onBollvigDeath(Npc npc) {
		despawnNpc(npc);
		advanceRound(StageType.START_STAGE_8_ROUND_4);
		scheduleSpawn(217592, 1764.3282f, 1744.4377f, 304.1f, (byte) 80, 2000);
	}

	private void onRM138CDeath(Npc npc) {
		despawnNpc(npc);
		advanceRound(StageType.START_STAGE_8_ROUND_5);
		scheduleSpawn(217593, 1786.7078f, 1757.4915f, 303.8f, (byte) 49, 2000);
	}

	private void onRM1337CDeath(Npc npc) {
		despawnNpc(npc);
		passStage(StageType.PASS_GROUP_STAGE_8);
		scheduleSpawn(205342, 1776.757f , 1764.624f, 303.695f, (byte) 90);
	}

	private void onCrabNorrisDeath(Npc npc) {
		despawnNpc(npc);
		advanceRound(StageType.START_STAGE_9_ROUND_2);
		scheduleSpawn(217595, 1328.4663f, 1711.2297f, 317.6f, (byte) 44, 2000);
	}

	private void onKingConsierdDeath(Npc npc) {
		despawnNpc(npc);
		advanceRound(StageType.START_STAGE_9_ROUND_3);
		scheduleSpawn(217596, 1311.87f, 1731.36f, 315.674f, (byte) 43, 2000);
		scheduleSpawn(217597, 1298.89f, 1743.77f, 316.07f, (byte) 108, 2000);
	}

	private void onTakunPairDeath(Npc npc) {
		Npc counterpart = getNpc(npc.getNpcId() == 217596 ? 217597: 217596);
		if (counterpart != null && !NpcActions.isAlreadyDead(counterpart)) {
			SkillEngine.getInstance().getSkill(counterpart, 19624, 10, counterpart).useNoAnimationSkill();
		}
		despawnNpc(npc);
		if (waveCleared(217596, 217597)) {
			advanceRound(StageType.START_STAGE_9_ROUND_4);
			scheduleSpawn(217598, 1311.5238f, 1755.2079f, 317.1f, (byte) 97, 2000);
		}
	}

	private void onAndreDeath(Npc npc) {
		despawnNpc(npc);
		advanceRound(StageType.START_STAGE_9_ROUND_5);
		scheduleSpawn(217599, 1304.2659f, 1722.2467f, 316.5f, (byte) 23, 2000);
	}

	private void onKamaraDeath(Npc npc) {
		despawnNpc(npc);
		passStage(StageType.PASS_GROUP_STAGE_9);
		scheduleSpawn(205343, 1324.5742f, 1739.683f, 316.4109f, (byte) 8, 2000);
	}

	private void onAnuhartScourgesDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(217600, 217601, 217602)) {
			advanceRound(StageType.START_STAGE_10_ROUND_2);
			scheduleSpawn(217603, 1744.6332f, 1280.0349f, 394.3f, (byte) 9, 2000);
			scheduleSpawn(217604, 1756.2661f, 1305.561f, 394.3f, (byte) 97, 6000);
			scheduleSpawn(217605, 1763.1177f, 1268.2404f, 394.3f, (byte) 22, 8000);
			scheduleSpawn(217606, 1765.2681f, 1306.5621f, 394.3f, (byte) 89, 10000);
		}
	}

	private void onAnuhartVindicatorsDeath(Npc npc) {
		despawnNpc(npc);
		if (waveCleared(217603, 217604, 217605, 217606)) {
			advanceRound(StageType.START_STAGE_10_ROUND_3);
			scheduleSpawn(700441, 1742.39f, 1289.59f, 394.237f, (byte) 9, 2000);
			scheduleSpawn(700441, 1782.32f, 1272.74f, 394.237f, (byte) 36, 2000);
			scheduleSpawn(217607, 1771.2675f, 1304.7964f, 394.3f, (byte) 82, 2000);
		}
	}

	private void onMarabataDeath(Npc npc) {
		despawnNpc(npc);
		despawnNpcs(getNpcs(700441));
		advanceRound(StageType.START_STAGE_10_ROUND_4);
		scheduleSpawn(217608, 1754.8065f, 1303.702f, 394.3f, (byte) 100, 2000);
	}

	private void onTahabataDeath(Npc npc) {
		despawnNpc(npc);
		advanceRound(StageType.START_STAGE_10_ROUND_5);
		scheduleSpawn(217609, 1765.6692f, 1288.092f, 394.3f, (byte) 30, 2000);
	}

	private void onVanktristDeath(Npc npc) {
		despawnNpc(npc);
		passStage(StageType.PASS_GROUP_STAGE_10);
		scheduleSpawn(205344, 1764.6368f, 1288.831f, 394.23755f, (byte) 77);
	}

	private void startBonusStage3() {
		scheduleSpawn(217740, 360.76f, 349.42f, 96.1f, (byte) 0);
		scheduleSpawn(217741, 346.27f, 363.35f, 96.1f, (byte) 11);
		scheduleSpawn(217742, 332.12f, 349.22f, 96.1f, (byte) 0);
		scheduleSpawn(217743, 346.42f, 335.1f, 96.1f, (byte) 87);
		ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				// 精灵将在 30 秒后消失！ / Spirits will disappear in 30 seconds!
				sendMsgByRace(1401010, Race.PC_ALL, 0);
				ThreadPoolManager.getInstance().schedule(new Runnable() {
					/**
					 * 处理 run。
					 * Handle run.
					 */
					@Override
					public void run() {
						// 精灵将在 10 秒后消失！ / Spirits will disappear in 10 seconds!
						sendMsgByRace(1401011, Race.PC_ALL, 0);
						ThreadPoolManager.getInstance().schedule(new Runnable() {
							/**
							 * 处理 run。
							 * Handle run.
							 */
							@Override
							public void run() {
								// 精灵将在 5 秒后消失！ / Spirits will disappear in 5 seconds!
								sendMsgByRace(1401012, Race.PC_ALL, 0);
								ThreadPoolManager.getInstance().schedule(new Runnable() {
									/**
									 * 处理 run。
									 * Handle run.
									 */
									@Override
									public void run() {
										despawnNpc(getNpc(217740));
										despawnNpc(getNpc(217741));
										despawnNpc(getNpc(217742));
										despawnNpc(getNpc(217743));
										despawnNpc(getNpc(217744)); //Administrator Arminos.
										passStage(StageType.PASS_GROUP_STAGE_3);
										// 准备室出现了资格票箱。 / A Worthiness Ticket Box has appeared in the Ready Room.
										sendMsgByRace(1400976, Race.PC_ALL, 6000);
										scheduleSpawn(205331, 345.25f, 349.24f, 96.09097f, (byte) 0);
										scheduleSpawn(217735, 378.9331f, 346.74878f, 96.74762f, (byte) 0);
									}
								}, 5000);
							}
						}, 5000);
					}
				}, 20000);
			}
		}, 30000);
	}

	private void startBonusStage4() {

		sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 3000);
		scheduleSpawn(217778, 346.2f, 366.85f, 96.55f, (byte) 1);
		scheduleSpawn(217747, 346.2204f, 367.52002f, 96.090904f, (byte) 60, 3000);
		scheduleSpawn(217747, 346.2204f, 367.52002f, 96.090904f, (byte) 60, 6000);
		scheduleSpawn(217748, 346.65222f, 366.3634f, 96.09092f, (byte) 60, 9000);
		scheduleSpawn(217748, 346.65222f, 366.3634f, 96.09092f, (byte) 60, 12000);
		scheduleSpawn(217748, 345.7578f, 366.7986f, 96.09094f, (byte) 60, 15000);
		scheduleSpawn(217748, 345.863f, 367.471f, 96.09094f, (byte) 60, 18000);
		scheduleSpawn(217747, 346.9996f, 366.3978f, 96.09092f, (byte) 60, 21000);
		scheduleSpawn(217746, 345.7872f, 366.3056f, 96.09092f, (byte) 60, 24000);
		scheduleSpawn(217745, 346.4504f, 367.8004f, 96.09094f, (byte) 60, 27000);
		scheduleSpawn(217747, 346.75043f, 367.467f, 96.09094f, (byte) 60, 30000);
		scheduleSpawn(217747, 346.535f, 367.3128f, 96.090904f, (byte) 60, 33000);
		scheduleSpawn(217747, 345.8452f, 367.2468f, 96.09092f, (byte) 60, 36000);
		scheduleSpawn(217746, 345.428f, 366.2954f, 96.09093f, (byte) 60, 39000);
		scheduleSpawn(217747, 346.71082f, 366.7156f, 96.090904f, (byte) 60, 42000);
		scheduleSpawn(217747, 346.38782f, 366.1606f, 96.09093f, (byte) 60, 45000);
		scheduleSpawn(217747, 345.36002f, 366.0284f, 96.09093f, (byte) 60, 48000);
		scheduleSpawn(217747, 345.5378f, 366.1876f, 96.09092f, (byte) 60, 51000);
		scheduleSpawn(217747, 346.5176f, 365.8592f, 96.09092f, (byte) 60, 54000);
		scheduleSpawn(217745, 345.8434f, 367.8082f, 96.090904f, (byte) 60, 57000);
		scheduleSpawn(217747, 345.297f, 366.3014f, 96.09093f, (byte) 60, 60000);
		scheduleSpawn(217747, 346.0346f, 367.2426f, 96.090904f, (byte) 60, 63000);
		scheduleSpawn(217747, 345.52863f, 366.62622f, 96.09092f, (byte) 60, 66000);
		scheduleSpawn(217745, 345.80862f, 366.9388f, 96.09092f, (byte) 60, 69000);
		scheduleSpawn(217747, 346.393f, 366.9766f, 96.090904f, (byte) 60, 72000);
		scheduleSpawn(217746, 345.5726f, 366.3462f, 96.09092f, (byte) 60, 75000);
		scheduleSpawn(217745, 345.2004f, 366.36902f, 96.09092f, (byte) 60, 78000);
		scheduleSpawn(217746, 346.2528f, 365.9208f, 96.09093f, (byte) 60, 81000);
		scheduleSpawn(217747, 346.0686f, 366.9096f, 96.090904f, (byte) 60, 84000);
		scheduleSpawn(217746, 345.4606f, 367.14862f, 96.090904f, (byte) 60, 87000);
		scheduleSpawn(217747, 345.8016f, 367.7212f, 96.090904f, (byte) 60, 90000);
		scheduleSpawn(217747, 347.1144f, 365.875f, 96.09092f, (byte) 60, 93000);
		scheduleSpawn(217747, 345.3226f, 367.7414f, 96.0909f, (byte) 60, 96000);
		scheduleSpawn(217747, 345.4836f, 367.3886f, 96.090904f, (byte) 60, 99000);
		scheduleSpawn(217747, 345.80862f, 366.0682f, 96.09092f, (byte) 60, 102000);
		ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				despawnNpcs(getNpcs(217745));
				despawnNpcs(getNpcs(217746));
				despawnNpcs(getNpcs(217747));
				despawnNpcs(getNpcs(217748));
				despawnNpc(getNpc(217749)); //Administrator Arminos.
				despawnNpc(getNpc(217778)); //Gate.
				passStage(StageType.PASS_GROUP_STAGE_4);
				scheduleSpawn(205338, 345.25f, 349.24f, 96.09097f, (byte) 0);
			}
		}, 102000);
	}

	private void startStage4Round4_1() {
		List<Npc> round = new ArrayList<>();
		round.add(scheduleSpawn(217508, 334.06754f, 339.84393f, 96.09091f, (byte) 0));
		spawnedWaves.add(new SpawnedWave(round));
		ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				List<Npc> round1 = new ArrayList<>();
				round1.add(scheduleSpawn(217506, 342.12405f, 364.4922f, 96.09093f, (byte) 0));
				round1.add(scheduleSpawn(217507, 344.4953f, 365.14444f, 96.09092f, (byte) 0));
				spawnedWaves.add(new SpawnedWave(round1));
			}
		}, 5000);
	}

	private void startStage4Round3() {
		sendEventPacket(StageType.START_STAGE_4_ROUND_3, 2000);

		sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
		scheduleSpawn(217563, 339.70975f, 333.54272f, 96.090904f, (byte) 20, 6000);
		scheduleSpawn(217564, 342.92892f, 333.43994f, 96.09092f, (byte) 18, 6000);
		scheduleSpawn(217565, 341.55396f, 330.70847f, 96.09093f, (byte) 23, 16000);
		ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				List<Npc> round = new ArrayList<>();
				round.add(scheduleSpawn(217566, 362.87164f, 357.87164f, 96.091125f, (byte) 73));
				round.add(scheduleSpawn(217563, 359.1135f, 359.6953f, 96.091125f, (byte) 80));
				spawnedWaves.add(new SpawnedWave(round));
			}
		}, 43000);
	}

	private void startStage2Round2() {
		sendEventPacket(StageType.START_STAGE_2_ROUND_2, 2000);

		sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
		scheduleSpawn(217502, 328.78433f, 348.77353f, 96.09092f, (byte) 0, 2000);
		scheduleSpawn(217508, 329.01874f, 343.79257f, 96.09092f, (byte) 0, 2000);
		scheduleSpawn(217507, 329.2849f, 355.2314f, 96.090935f, (byte) 0, 2000);
		scheduleSpawn(217504, 328.90808f, 351.6184f, 96.09092f, (byte) 0, 2000);
	}

	private void startStage2Round3() {

		sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
		sendEventPacket(StageType.START_STAGE_2_ROUND_3, 2000);
		switch (Rnd.get(1, 2)) {
		    case 1:
				scheduleSpawn(217500, 332.24298f, 349.49286f, 96.090935f, (byte) 0, 2000); //Chieftain Kurka.
			break;
			case 2:
				scheduleSpawn(217509, 332.24298f, 349.49286f, 96.090935f, (byte) 0, 2000); //Chieftain Nuaka.
			break;
		}
	}

	private void startStage2Round5() {

		sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
		sendEventPacket(StageType.START_STAGE_2_ROUND_5, 2000);
		switch (Rnd.get(1, 2)) {
		    case 1:
				scheduleSpawn(217501, 332.0035f, 349.55893f, 96.09093f, (byte) 0, 2000); //Grand Chieftain Saendukal.
			break;
			case 2:
				scheduleSpawn(217510, 332.0035f, 349.55893f, 96.09093f, (byte) 0, 2000); //Grand Chieftain Kasika.
			break;
		}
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
			playerReward.setInsignia((int) reward);
			ItemService.addItem(player, 186000130, (int) reward); //Crucible Insignia.
		} else {
			TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
		}
		PacketSendUtility.sendPacket(player, new SM_INSTANCE_SCORE(instanceReward, InstanceScoreType.END_PROGRESS));
	}

	/**
	 * 副本销毁时清理资源。
	 * Clean up resources when the instance is destroyed.
	 */
	@Override
	public void onInstanceDestroy() {
		super.onInstanceDestroy();
		npcs.clear();
		spawnedWaves.clear();
	}

	/**
	 * 处理玩家复活事件。
	 * Handle a player revive event.
	 * 玩家 / player
	 * result
	 */
	@Override
	public boolean onReviveEvent(final Player player) {
		super.onReviveEvent(player);
		moveToReadyRoom(player);
		instance.doOnAllPlayers(member -> PacketSendUtility.sendPacket(member, readyRoomMessage(player, member)));
		return true;
	}

	static SM_SYSTEM_MESSAGE readyRoomMessage(Player player, Player recipient) {
		if (Objects.equals(player.getObjectId(), recipient.getObjectId())) {
			return SM_SYSTEM_MESSAGE.STR_MSG_INSTANCE_MOVE_BIRTHAREA_ME_IDARENA;
		}
		return SM_SYSTEM_MESSAGE.STR_MSG_INSTANCE_MOVE_BIRTHAREA_FRIENDLY_IDARENA(player.getName());
	}

	private SpawnedWave findSpawnedWave(Npc npc) {
		for (SpawnedWave wave : spawnedWaves) {
			if (wave.npcs.contains(npc)) {
				return wave;
			}
		}
		return null;
	}

	/**
	 * 副本阶段变更时处理。
	 * Handle instance stage change.
	 * @param type 阶段类型 / stage type
	 */
	@Override
	public void onChangeStage(final StageType type) {
		switch (type) {
			case START_STAGE_1_ELEVATOR:
				sendEventPacket(type, 0);

				sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
				stage = 1;
				scheduleSpawn(799573, 384.51f, 352.61078f, 96.747635f, (byte) 83);
				switch (Rnd.get(1, 2)) {
					case 1: //Stage 1 [Kaisinel Version]
						sendEventPacket(StageType.START_KAISINEL_STAGE_1_ROUND_1, 2000);
						scheduleSpawn(217476, 336.585f, 341.21777f, 96.090935f, (byte) 11, 2000);
				        scheduleSpawn(217477, 333.94592f, 349.2856f, 96.090935f, (byte) 119, 3000);
				        scheduleSpawn(217478, 335.89075f, 356.3005f, 96.090935f, (byte) 109, 4000);
				        scheduleSpawn(217479, 346.5103f, 336.82236f, 96.090935f, (byte) 29, 5000);
					break;
					case 2: //Stage 1 [Marchutan Version]
						sendEventPacket(StageType.START_MARCHUTAN_STAGE_1_ROUND_1, 2000);
						scheduleSpawn(217485, 336.585f, 341.21777f, 96.090935f, (byte) 11, 2000);
				        scheduleSpawn(217486, 333.94592f, 349.2856f, 96.090935f, (byte) 119, 3000);
				        scheduleSpawn(217487, 335.89075f, 356.3005f, 96.090935f, (byte) 109, 4000);
				        scheduleSpawn(217488, 346.5103f, 336.82236f, 96.090935f, (byte) 29, 5000);
					break;
				}
			break;
			case START_STAGE_2_ELEVATOR:
				sendEventPacket(type, 0);
				despawnNpcs(getNpcs(217756)); //Worthiness Ticket Box.
				stage = 2;
				sendEventPacket(StageType.START_STAGE_2_ROUND_1, 2000);

				sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
				scheduleSpawn(217503, 325.71194f, 352.81027f, 96.09092f, (byte) 0, 2000);
				scheduleSpawn(217502, 325.78696f, 346.07263f, 96.090904f, (byte) 0, 3000);
				scheduleSpawn(217504, 325.06122f, 349.4784f, 96.090904f, (byte) 0, 4000);
			break;
			case START_STAGE_3_ELEVATOR:
				sendEventPacket(type, 0);
				despawnNpcs(getNpcs(217737)); //King Saam.
				despawnNpcs(getNpcs(799569));
				stage = 3;
				sendEventPacket(StageType.START_STAGE_3_ROUND_1, 2000);

				sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
				scheduleSpawn(217512, 344.23056f, 347.89594f, 96.09096f, (byte) 0, 3000);
				scheduleSpawn(217513, 341.09082f, 337.95187f, 96.09097f, (byte) 0, 3000);
				scheduleSpawn(217512, 342.06656f, 361.16135f, 96.090935f, (byte) 0, 3000);
				scheduleSpawn(217511, 356.75006f, 335.27487f, 96.09096f, (byte) 0, 3000);
				scheduleSpawn(217514, 345.4355f, 365.05215f, 96.09093f, (byte) 0, 3000);
				scheduleSpawn(217512, 352.8222f, 358.33463f, 96.09092f, (byte) 0, 3000);
				scheduleSpawn(217513, 342.32755f, 365.00473f, 96.09093f, (byte) 0, 3000);
				scheduleSpawn(217514, 356.19113f, 362.22543f, 96.090965f, (byte) 0, 3000);
				scheduleSpawn(217511, 344.25127f, 334.1194f, 96.090935f, (byte) 0, 3000);
				scheduleSpawn(217511, 344.07086f, 346.8839f, 96.09092f, (byte) 0, 3000);
				scheduleSpawn(217514, 334.01746f, 350.76382f, 96.090935f, (byte) 0, 3000);
				scheduleSpawn(217513, 344.49155f, 351.73932f, 96.09093f, (byte) 0, 3000);
				scheduleSpawn(217513, 353.0832f, 362.178f, 96.09092f, (byte) 0, 3000);
				scheduleSpawn(217511, 356.24454f, 358.34552f, 96.09103f, (byte) 0, 3000);
				scheduleSpawn(217512, 330.64853f, 346.87302f, 96.09091f, (byte) 0, 3000);
				scheduleSpawn(217512, 353.32773f, 335.26398f, 96.09092f, (byte) 0, 3000);
				scheduleSpawn(217514, 356.69666f, 339.1548f, 96.09103f, (byte) 0, 3000);
				scheduleSpawn(217511, 347.6529f, 347.90683f, 96.09098f, (byte) 0, 3000);
				scheduleSpawn(217514, 347.5995f, 351.78674f, 96.09099f, (byte) 0, 3000);
				scheduleSpawn(217512, 340.82983f, 334.1085f, 96.09093f, (byte) 0, 3000);
				scheduleSpawn(217514, 344.19876f, 337.9993f, 96.09094f, (byte) 0, 3000);
				scheduleSpawn(217513, 353.5887f, 339.10763f, 96.09092f, (byte) 0, 3000);
				scheduleSpawn(217511, 345.4889f, 361.17224f, 96.090935f, (byte) 0, 3000);
				scheduleSpawn(217513, 330.90952f, 350.7164f, 96.09093f, (byte) 0, 3000);
			break;
			case START_STAGE_4_ELEVATOR:
				sendEventPacket(type, 0);
				despawnNpc(getNpc(217735));
				sendEventPacket(StageType.START_STAGE_4_ROUND_1, 2000);

				sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
				stage = 4;
				scheduleSpawn(217557, 328.88104f, 349.55392f, 96.090904f, (byte) 0, 3000);
				scheduleSpawn(217559, 328.38922f, 342.39066f, 96.09091f, (byte) 5, 3000);
				scheduleSpawn(217557, 333.17947f, 336.4504f, 96.090904f, (byte) 8, 3000);
			break;
			case START_STAGE_5:
				stage = 5;
				scheduleSpawn(205426, 1256.2872f, 834.28986f, 358.60565f, (byte) 103);
				scheduleSpawn(205332, 1260.1292f, 795.06964f, 358.60562f, (byte) 30, 10000);
				crucibleTeleport(1260.15f, 812.34f, 358.6056f, (byte) 90);
				sendEventPacket(type, 2000);
			break;
			// 第 5 阶段【阿佐图兰版本】 / Stage 5 [Azoturan Version]
			case START_AZOTURAN_STAGE_5_ROUND_1:

				sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
				sendEventPacket(type, 2000);
				scheduleSpawn(217529, 1263.1987f, 778.4129f, 358.6056f, (byte) 30, 2000);
                scheduleSpawn(217529, 1260.1381f, 778.84644f, 358.60562f, (byte) 30, 2000);
                scheduleSpawn(217529, 1257.3065f, 778.35016f, 358.60562f, (byte) 30, 2000);
			break;
			// 第 5 阶段【钢耙版本】 / Stage 5 [Steel Rake Version]
			case START_STEEL_RAKE_STAGE_5_ROUND_1:

				sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
				sendEventPacket(type, 2000);
				scheduleSpawn(217549, 1263.1987f, 778.4129f, 358.6056f, (byte) 30, 2000);
                scheduleSpawn(217548, 1260.1381f, 778.84644f, 358.60562f, (byte) 30, 2000);
                scheduleSpawn(217547, 1257.3065f, 778.35016f, 358.60562f, (byte) 30, 2000);
			break;
			case START_STAGE_6:
				stage = 6;
				scheduleSpawn(205427, 1594.4756f, 145.26898f, 128.67778f, (byte) 16);
				scheduleSpawn(205333, 1625.1771f, 159.15244f, 126f, (byte) 70, 10000);
				crucibleTeleport(1616.0248f, 154.43837f, 126f, (byte) 10);
				sendEventPacket(type, 2000);
			break;
			case START_STAGE_6_ROUND_1:
				sendEventPacket(type, 2000);

				sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
				scheduleSpawn(217568, 1636.7102f, 166.87984f, 126f, (byte) 60, 2000);
                scheduleSpawn(217568, 1619.4432f, 153.83188f, 126f, (byte) 60, 2000);
                scheduleSpawn(217568, 1636.6416f, 164.15344f, 126f, (byte) 60, 2000);
				ThreadPoolManager.getInstance().schedule(new Runnable() {
					/**
					 * 处理 run。
					 * Handle run.
					 */
					@Override
					public void run() {
						scheduleSpawn(217568, 1638.7107f, 165.40533f, 126f, (byte) 60);
						scheduleSpawn(217568, 1638.6783f, 162.67389f, 126f, (byte) 60);
						isDoneStage6Round1 = true;
					}
				}, 12000);
			break;
			case START_STAGE_7:
				stage = 7;
				scheduleSpawn(205428, 1820.39f, 800.81805f, 470.1394f, (byte) 86);
				scheduleSpawn(205334, 1781.6106f, 796.9224f, 469.35016f, (byte) 0, 10000);
				crucibleTeleport(1793.9233f, 796.92f, 469.36542f, (byte) 60);
				sendEventPacket(type, 2000);
			break;
			case START_STAGE_7_ROUND_1:
				sendEventPacket(type, 2000);

				sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
			break;
			case START_STAGE_8:
				stage = 8;
				scheduleSpawn(205429, 1784.7867f, 1726.0922f, 304.17697f, (byte) 51);
                scheduleSpawn(205335, 1771.407f, 1762.9862f, 303.6954f, (byte) 102, 10000);
                crucibleTeleport(1776.4169f, 1749.9952f, 303.69553f, (byte) 0);
				sendEventPacket(type, 2000);
			break;
			case START_STAGE_8_ROUND_1:
				sendEventPacket(type, 2000);

				sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
				switch (Rnd.get(1, 2)) {
				    case 1:
					    scheduleSpawn(217588, 1758.1841f, 1770.473f, 303.7f, (byte) 107, 2000); //Kromede The Corrupt.
					break;
					case 2:
					    scheduleSpawn(217589, 1758.1841f, 1770.473f, 303.7f, (byte) 107, 2000); //Vile Judge Kromede.
					break;
				}
			break;
			case START_STAGE_9:
				stage = 9;
				scheduleSpawn(205430, 1356.3973f, 1759.6832f, 319.625f, (byte) 83);
                scheduleSpawn(205336, 1324.5742f, 1739.683f, 316.4109f, (byte) 8, 10000);
                crucibleTeleport(1328.935f, 1742.0771f, 316.74188f, (byte) 0);
                sendEventPacket(type, 2000);
			break;
			case START_STAGE_9_ROUND_1:
				sendEventPacket(type, 2000);

				sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
				scheduleSpawn(217594, 1282.5399f, 1755.8711f, 317.4f, (byte) 105, 2000);
			break;
			case START_STAGE_10:
                stage = 10;
				scheduleSpawn(205431, 1755.709f, 1253.4136f, 394.2378f, (byte) 33);
                scheduleSpawn(205337, 1766.5986f, 1291.2572f, 394.23755f, (byte) 82, 10000);
                crucibleTeleport(1760.9441f, 1278.033f, 394.23764f, (byte) 0);
                sendEventPacket(type, 2000);
            break;
			case START_STAGE_10_ROUND_1:
                sendEventPacket(type, 2000);

				sendMsgByRace(ROUND_STARTED_MESSAGE, Race.PC_ALL, 4000);
                scheduleSpawn(217600, 1771.213f, 1302.0781f, 394.3f, (byte) 82, 2000);
                scheduleSpawn(217601, 1774.4563f, 1302.1516f, 394.3f, (byte) 82, 2000);
                scheduleSpawn(217602, 1765.1488f, 1305.1216f, 394.3f, (byte) 84, 2000);
            break;
			case START_BONUS_STAGE_9:
				if (stageType != type) {
					sendEventPacket(type, 0);
				}
			break;
		}
	}

	private void crucibleTeleport(float x, float y, float z, byte h) {
		for (Player player: instance.getPlayersInside()) {
			if (player.isOnline()) {
				TeleportService2.teleportTo(player, mapId, instanceId, x, y, z, h);
			}
		}
	}

	protected void readyRoomTeleport(Player player, float x, float y, float z, byte h) {
		TeleportService2.teleportTo(player, mapId, instanceId, x, y, z, h);
	}

	private void moveToReadyRoom(Player player) {
		switch (stage) {
			case 1:
			case 2:
			case 3:
			case 4:
				readyRoomTeleport(player, 381.41684f, 346.78162f, 96.74763f, (byte) 43);
			break;
			case 5:
				readyRoomTeleport(player, 1260.9495f, 832.87317f, 358.60562f, (byte) 92);
			break;
			case 6:
				readyRoomTeleport(player, 1592.8813f, 149.78166f, 128.81355f, (byte) 117);
			break;
			case 7:
				readyRoomTeleport(player, 1820.8805f, 795.80914f, 470.18304f, (byte) 51);
			break;
			case 8:
				readyRoomTeleport(player, 1780.103f, 1723.458f, 304.039f, (byte) 53);
			break;
			case 9:
				readyRoomTeleport(player, 1359.5046f, 1751.7952f, 319.59406f, (byte) 30);
			break;
			case 10:
			    readyRoomTeleport(player, 1755.709f, 1253.4136f, 394.2378f, (byte) 33);
			break;
		}
	}

	/**
	 * 玩家离开副本时处理。
	 * Handle a player leaving the instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onLeaveInstance(Player player) {
		CruciblePlayerReward reward = getPlayerReward(player.getObjectId());
		removeItems(player);
		if (reward != null) {
			reward.setPlayerLeave();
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
	}

	/**
	 * 玩家请求退出副本时处理。
	 * Handle a player exit request.
	 * @param player 玩家 / player
	 */
	@Override
	public void onExitInstance(Player player) {
		removeItems(player);
		TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
		// “玩家名”退出训练并离开了试炼场。 / "Player Name" dropped out of training and left the Crucible.
		PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400962, player.getName()));
	}

	private void removeItems(Player player) {
		Storage storage = player.getInventory();
        storage.decreaseByItemId(186000124, storage.getItemCountByItemId(186000124)); // 败者复活券 / Worthiness Ticket.
		storage.decreaseByItemId(186000125, storage.getItemCountByItemId(186000125)); // 败者复活券 / Worthiness Ticket.
		storage.decreaseByItemId(186000134, storage.getItemCountByItemId(186000134)); // 败者复活券 / Worthiness Ticket.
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

	private void scheduleSpawn(final int npcId, final float x, final float y, final float z, final byte h, final int time) {
		ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				if (!isInstanceDestroyed) {
					npcs.add((Npc) spawn(npcId, x, y, z, h));
				}
			}
		}, time);
	}

	private Npc scheduleSpawn(int npcId ,float x, float y, float z, byte h) {
		Npc npc = null;
		if (!isInstanceDestroyed) {
			npc = (Npc) spawn(npcId, x, y, z, h);
			npcs.add(npc);
		}
		return npc;
	}

	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 * @param npc npc
	 */
	@Override
	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		int index = dropItems.size() + 1;
		switch (npcId) {
			case 217735: //Worthiness Ticket Box (Fin Stage 3)
			case 217756: //Worthiness Ticket Box (Fin Stage 1)
				for (Player player: instance.getPlayersInside()) {
				    if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 186000124, 1)); // 败者复活券 / Worthiness Ticket.
					}
				}
			break;
			case 217737: //King Saam.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 125001563, 1)); //Saam's Laurel.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 123000768, 1)); //Golden Saam's Belt.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 115000674, 1)); //Golden Saam's Shield.
				switch (Rnd.get(1, 4)) {
					case 1:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190020070, 1)); //Centennial Golden Saam Egg.
				    break;
					case 2:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190020071, 1)); //Ten-Thousand-Year-Old Golden Saam Egg.
				    break;
					case 3:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190020180, 1)); //Golden Pack Saam.
				    break;
					case 4:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 170170031, 1)); //[Souvenir] Centennial Golden Saam Statue.
				    break;
				}
			break;
			case 217738: //Cut Saam.
				for (Player player: instance.getPlayersInside()) {
				    if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(index++, player.getObjectId(), npcId, 162000107, 10)); //Saam King's Herbs.
					}
				}
			break;
			case 217740: //Seismik.
			    dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 125002593, 1)); //Kagas's Hat.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 162000108, 5)); //Spirit Rune.
			break;
			case 217741: //Splashdown.
			    dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 125002595, 1)); //Splashdown's Hat.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 162000108, 5)); //Spirit Rune.
			break;
			case 217742: //Crematorux.
			    dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 125002592, 1)); //Crematorux's Mask.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 162000108, 5)); //Spirit Rune.
			break;
			case 217743: //Windlash.
			    dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 125002594, 1)); //Windlash's Hat.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 162000108, 5)); //Spirit Rune.
			break;
			case 217750: //Administrator Arminos.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 162000109, 5)); //Soul Crystal.
				switch (Rnd.get(1, 13)) {
					case 1:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 102100723, 1)); //Arminos' Mirage Cipher-Blade.
					break;
					case 2:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 101900830, 1)); //Arminos' Mirage Aethercannon.
					break;
					case 3:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 101700911, 1)); //Arminos' Mirage Bow.
					break;
					case 4:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 100201003, 1)); //Arminos' Mirage Dagger.
					break;
					case 5:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 100900869, 1)); //Arminos' Mirage Greatsword.
					break;
					case 6:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 102000864, 1)); //Arminos' Mirage Harp.
					break;
					case 7:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 100100874, 1)); //Arminos' Mirage Mace.
					break;
					case 8:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 100500886, 1)); //Arminos' Mirage Orb.
					break;
					case 9:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 101800826, 1)); //Arminos' Mirage Pistol.
					break;
					case 10:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 101300836, 1)); //Arminos' Mirage Polearm.
					break;
					case 11:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 100600944, 1)); //Arminos' Mirage Spellbook.
					break;
					case 12:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 101500895, 1)); //Arminos' Mirage Staff.
					break;
					case 13:
						dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 100001135, 1)); //Arminos' Mirage Sword.
					break;
				}
			break;
			case 217759: //Empyrean Box.
				switch (Rnd.get(1, 4)) {
				    case 1:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190020080, 1)); //Worg Of The Dead Egg.
				    break;
					case 2:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190000020, 1)); //Button-Eye Mookie Egg.
				    break;
					case 3:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 168000130, 1)); //Godstone: Tiamat's Fury.
				    break;
					case 4:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 168000132, 1)); //Godstone: Vaizel's Vow.
				    break;
				}
			break;
			case 218783: //Ride Treasure Box.
				switch (Rnd.get(1, 10)) {
					case 1:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190100128, 1)); //Snowkissed Aetherboard.
				    break;
					case 2:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190100127, 1)); //Flamekissed Aetherboard.
				    break;
					case 3:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190100115, 1)); //Palomeno Heorn.
				    break;
					case 4:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190100109, 1)); //Ruddytail Heorn.
				    break;
					case 5:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190100101, 1)); //[Stick On] Sharptooth Cruiser.
				    break;
					case 6:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190100100, 1)); //[Stick On] Flying Pagati.
				    break;
					case 7:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190100099, 1)); //[Stick On] Quick Crestlich.
				    break;
					case 8:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190100096, 1)); //[Event] Touring Pagati.
				    break;
					case 9:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190100015, 1)); //[Event] Stratowisp.
				    break;
					case 10:
				        dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 190100018, 1)); //[Event] Cirruspeed.
				    break;
				}
			break;
		}
	}
}
