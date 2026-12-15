package com.aionemu.gameserver.ai.instance.infinityShard;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.AIState;
import com.aionemu.gameserver.ai2.AbstractAI;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldPosition;

/**
 * 无限碎片副本希佩里安的谐振器充能、阶段技能、施法循环与增援冲锋流程。
 * Ide-resonator charging, phase skills, cast cycles and reinforcement rushes for Hyperion in Infinity Shard.
 */
@AIName("hyperion")
public class HyperionAI2 extends AggressiveNpcAI2 {

	private static final int FIRST_CAST_SKILL_ID = 21241;
	private static final int CAST_INITIAL_DELAY_MILLIS = 1000;
	private static final int FIRST_CAST_PERIOD_MILLIS = 5000;
	private static final int THIRD_CAST_PERIOD_MILLIS = 3000;
	private static final int THIRD_CAST_STOP_INDEX = 4;
	private static final int DEFAULT_CAST_STOP_INDEX = 3;
	private static final int INFINITY_SHARD_RUSH_STATE = 1;
	private static final float RUSH_TARGET_X = 133.75711f;
	private static final float RUSH_TARGET_Y = 137.96413f;
	private static final float RUSH_TARGET_Z = 112.17429f;
	private static final int[] SECOND_CAST_SKILL_IDS = {21250, 21251};
	private static final int[] THIRD_CAST_SKILL_IDS = {21250, 21251, 21245, 21253};
	private static final int[] FOURTH_CAST_SKILL_IDS = {21250, 21251, 21253};
	private static final int[] FIFTH_CAST_SKILL_IDS = {21241, 21245};
	private static final List<Integer> HEALTH_THRESHOLDS = List.of(
		99, 85, 80, 70, 60, 55, 54, 50, 46, 45, 40, 35, 25, 23, 20, 18, 10, 8, 5, 3);
	private static final int[] RESONATOR_NPC_IDS = {276519, 231093, 231094, 231095};
	private static final int[] RESONATOR_DELAYS = {3000, 9000, 15000, 21000};
	private static final int[] RESONATOR_ROTATIONS = {0, 3, 2, 1};
	private static final List<SpawnPoint> RESONATOR_SPAWN_POINTS = List.of(
		new SpawnPoint(108.55013f, 138.96940f, 132.60164f, (byte) 0),
		new SpawnPoint(126.54710f, 154.47961f, 131.47116f, (byte) 0),
		new SpawnPoint(146.72450f, 139.12267f, 132.68515f, (byte) 0),
		new SpawnPoint(129.41306f, 121.34766f, 131.47110f, (byte) 0));
	private static final List<WaveSpawn> FIRST_WAVE = List.of(
		new WaveSpawn(231103, 123.10f, 145.36f, 112.12f),
		new WaveSpawn(231103, 123.26f, 130.70f, 112.17f),
		new WaveSpawn(231103, 135.74f, 129.67f, 112.17f));
	private static final List<WaveSpawn> SECOND_WAVE = List.of(
		new WaveSpawn(231096, 123.10f, 145.36f, 112.12f),
		new WaveSpawn(231097, 123.26f, 130.70f, 112.17f),
		new WaveSpawn(231098, 135.74f, 129.67f, 112.17f),
		new WaveSpawn(233297, 123.26f, 130.70f, 112.17f),
		new WaveSpawn(233298, 135.26f, 117.27f, 116.74f));
	private static final List<WaveSpawn> THIRD_WAVE = List.of(
		new WaveSpawn(231103, 139.07f, 142.46f, 112.17f),
		new WaveSpawn(231103, 135.26f, 117.27f, 116.74f),
		new WaveSpawn(231096, 123.10f, 145.36f, 112.12f),
		new WaveSpawn(233297, 139.07f, 142.46f, 112.17f),
		new WaveSpawn(233298, 135.74f, 129.67f, 112.17f));
	private static final List<Integer> RESONATOR_CLEANUP_NPC_IDS =
		List.of(231093, 231094, 231095, 276519);
	private static final List<Integer> DEFENDER_CLEANUP_NPC_IDS =
		List.of(231096, 231097, 231098, 233297, 233298, 233299, 231103);

	private int castIndex;
	private Future<?> castTask;
	private final List<Integer> percentages = new ArrayList<>();

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void spawnIdeResonator() {
		// 伊德谐振器正在为希佩里安充能。 / Ide Resonators are charging the Hyperion.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDRuneWP_Charging, 0);
		// 伊德能量充能第 1 阶段完成。 / Phase 1 of the Ide energy charging complete.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDRuneWP_Charger1_Completed, 3000);
		// 伊德能量充能第 2 阶段完成。 / Phase 2 of the Ide energy charging complete.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDRuneWP_Charger2_Completed, 9000);
		// 伊德能量充能第 3 阶段完成。 / Phase 3 of the Ide energy charging complete.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDRuneWP_Charger3_Completed, 15000);
		// 伊德能量充能各阶段完成。希佩里安终极攻击即将来临。
		// All phases of Ide energy charging complete. Hyperion ultimate attack imminent.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDRuneWP_Charger4_Completed, 21000);

		int rotationStart = RESONATOR_ROTATIONS[Rnd.get(0, RESONATOR_ROTATIONS.length - 1)];
		for (int i = 0; i < RESONATOR_NPC_IDS.length; i++) {
			SpawnPoint point = RESONATOR_SPAWN_POINTS.get((rotationStart + i) % RESONATOR_SPAWN_POINTS.size());
			int npcId = RESONATOR_NPC_IDS[i];
			ThreadPoolManager.getInstance().schedule(
				() -> spawn(npcId, point.x(), point.y(), point.z(), point.heading()), RESONATOR_DELAYS[i]);
		}
	}

	private void resetHealthThresholds() {
		percentages.clear();
		percentages.addAll(HEALTH_THRESHOLDS);
	}

	private void checkPercentage(int hpPercentage) {
		for (Integer percent : percentages) {
			if (hpPercentage <= percent) {
				handleHealthThreshold(percent);
				percentages.remove(percent);
				break;
			}
		}
	}

	private void handleHealthThreshold(int percent) {
		switch (percent) {
			case 99 -> {
				startFirstCastCycle();
				spawnIdeResonator();
			}
			case 85 -> {
				castIndex = 1;
				startFirstCastCycle();
			}
			case 80 -> {
				AI2Actions.useSkill(this, 21253);
				firstWaveEvent();
			}
			case 70 -> {
				castIndex = 1;
				startSecondCastCycle();
				firstWaveEvent();
			}
			case 60 -> {
				castIndex = 0;
				startThirdCastCycle();
				secondWaveEvent();
			}
			case 55, 50 -> {
				castIndex = 0;
				startFourthCastCycle();
				secondWaveEvent();
			}
			case 54, 46, 23, 18 -> AI2Actions.useSkill(this, 21244);
			case 45 -> {
				castIndex = 1;
				startFifthCastCycle();
				secondWaveEvent();
			}
			case 40 -> AI2Actions.useSkill(this, 21248);
			case 35 -> {
				castIndex = 1;
				startSecondCastCycle();
			}
			case 25 -> {
				castIndex = 1;
				startFifthCastCycle();
				thirdWaveEvent();
			}
			case 20, 5 -> {
				castIndex = 0;
				startFourthCastCycle();
				thirdWaveEvent();
			}
			case 10 -> AI2Actions.useSkill(this, 21246);
			case 8, 3 -> AI2Actions.useSkill(this, 21249);
		}
	}

	private void startFirstCastCycle() {
		scheduleCastCycle(DEFAULT_CAST_STOP_INDEX, FIRST_CAST_PERIOD_MILLIS,
			() -> AI2Actions.useSkill(this, FIRST_CAST_SKILL_ID));
	}

	private void startSecondCastCycle() {
		scheduleCastCycle(DEFAULT_CAST_STOP_INDEX, THIRD_CAST_PERIOD_MILLIS,
			() -> useCastSkillAt(1, SECOND_CAST_SKILL_IDS));
	}

	private void startThirdCastCycle() {
		scheduleCastCycle(THIRD_CAST_STOP_INDEX, THIRD_CAST_PERIOD_MILLIS,
			() -> useCastSkillAt(0, THIRD_CAST_SKILL_IDS));
	}

	private void startFourthCastCycle() {
		scheduleCastCycle(DEFAULT_CAST_STOP_INDEX, THIRD_CAST_PERIOD_MILLIS,
			() -> useCastSkillAt(0, FOURTH_CAST_SKILL_IDS));
	}

	private void startFifthCastCycle() {
		scheduleCastCycle(DEFAULT_CAST_STOP_INDEX, FIRST_CAST_PERIOD_MILLIS,
			() -> useCastSkillAt(1, FIFTH_CAST_SKILL_IDS));
	}

	private void scheduleCastCycle(int stopIndex, int periodMillis, Runnable castAction) {
		castTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (castIndex >= stopIndex) {
				castTask.cancel(false);
			}
			castAction.run();
			castIndex++;
		}, CAST_INITIAL_DELAY_MILLIS, periodMillis);
	}

	private void useCastSkillAt(int firstIndex, int... skillIds) {
		int index = castIndex - firstIndex;
		if (index >= 0 && index < skillIds.length) {
			AI2Actions.useSkill(this, skillIds[index]);
		}
	}

	private void rushInfinityShard(Npc npc) {
		((AbstractAI) npc.getAi2()).setStateIfNot(AIState.WALKING);
		npc.setState(INFINITY_SHARD_RUSH_STATE);
		npc.getMoveController().moveToPoint(RUSH_TARGET_X, RUSH_TARGET_Y, RUSH_TARGET_Z);
		PacketSendUtility.broadcastPacket(npc, new SM_EMOTION(npc, EmotionType.START_EMOTE2, 0, npc.getObjectId()));
	}

	private void firstWaveEvent() {
		spawnRushingWave(FIRST_WAVE);
	}

	private void secondWaveEvent() {
		spawnRushingWave(SECOND_WAVE);
	}

	private void thirdWaveEvent() {
		spawnRushingWave(THIRD_WAVE);
	}

	private void spawnRushingWave(List<WaveSpawn> wave) {
		for (WaveSpawn spawn : wave) {
			Npc npc = (Npc) spawn(spawn.npcId(), spawn.x(), spawn.y(), spawn.z(), (byte) 0);
			rushInfinityShard(npc);
		}
	}

	@Override
	protected void handleBackHome() {
		WorldPosition position = getPosition();
		if (position != null) {
			deletePhaseNpcs(position, RESONATOR_CLEANUP_NPC_IDS);
		}
		resetHealthThresholds();
		super.handleBackHome();
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		resetHealthThresholds();
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		percentages.clear();
	}

	@Override
	protected void handleDied() {
		WorldPosition position = getPosition();
		if (position != null) {
			deletePhaseNpcs(position, DEFENDER_CLEANUP_NPC_IDS);
		}
		percentages.clear();
		if (castTask != null) {
			castTask.cancel(false);
		}
		super.handleDied();
	}

	private void deletePhaseNpcs(WorldPosition position, List<Integer> npcIds) {
		for (int npcId : npcIds) {
			deleteNpcs(position.getWorldMapInstance().getNpcs(npcId));
		}
	}

	/**
	 * 固定坐标生成点。
	 * Fixed-coordinate spawn point.
	 */
	private record SpawnPoint(float x, float y, float z, byte heading) {
	}

	/**
	 * 增援冲锋波的 NPC 与生成坐标。
	 * NPC and spawn coordinates for one reinforcement rush wave.
	 */
	private record WaveSpawn(int npcId, float x, float y, float z) {
	}
}
