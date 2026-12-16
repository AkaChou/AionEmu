package com.aionemu.gameserver.ai.instance.drakenseerLair;

import java.util.List;
import java.util.Map;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.AIState;
import com.aionemu.gameserver.ai2.AbstractAI;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 龙识者巢穴三座龙族神器强化装置共用的阶段公告、护盾门刷新和增援冲锋流程。
 * Shared phase announcements, shield-gate spawning and reinforcement rush flow for all three Drakenseer Lair dragon
 * artifact boosts.
 */
@AIName("IDF6_Dragon_Artifact_Boost_A, IDF6_Dragon_Artifact_Boost_B, IDF6_Dragon_Artifact_Boost_C")
public class DragonArtifactBoostAI2 extends NpcAI2 {

	private static final int SHIELD_GATE_NPC_ID = 703159;
	private static final int WALKING_STATE = 1;
	private static final int SHIELD_ANNOUNCEMENT_DELAY_MILLIS = 0;
	private static final int FIRST_SHOUT_DELAY_MILLIS = 10_000;
	private static final int SECOND_SHOUT_DELAY_MILLIS = 20_000;
	private static final int THIRD_SHOUT_DELAY_MILLIS = 30_000;
	private static final int FIRST_SHOUT_MESSAGE_ID = 1402785;
	private static final int SECOND_SHOUT_MESSAGE_ID = 1402833;
	private static final int THIRD_SHOUT_MESSAGE_ID = 1402834;
	private static final Map<Integer, Integer> PHASE_BY_HP_PERCENT =
		Map.of(99, 1, 80, 2, 60, 3, 40, 4, 8, 5);
	private static final Map<Integer, BoostProfile> PROFILES = Map.of(
		857974, new BoostProfile(
			new SpawnPoint(238.9179f, 292.35995f, 318.56708f, (byte) 111),
			new SpawnPoint(243.8898f, 288.99213f, 318.18826f, (byte) 115),
			new MoveTarget(272.1099f, 271.96097f, 318.85516f),
			List.of(220432, 220433, 220432, 220434, 220435, 220438)),
		857975, new BoostProfile(
			new SpawnPoint(271.6446f, 200.95601f, 318.28824f, (byte) 18),
			new SpawnPoint(274.73267f, 204.81718f, 318.10443f, (byte) 18),
			new MoveTarget(292.63412f, 227.10744f, 318.7312f),
			List.of(220432, 220433, 220432, 220435, 220436, 220439)),
		857976, new BoostProfile(
			new SpawnPoint(335.19684f, 323.7957f, 319.2191f, (byte) 82),
			new SpawnPoint(333.3891f, 319.6643f, 318.8283f, (byte) 82),
			new MoveTarget(312.16144f, 285.48962f, 318.85556f),
			List.of(220432, 220433, 220432, 220435, 220436, 220440)));

	private Npc dragonGate;
	private int completedPhase;

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		BoostProfile profile = PROFILES.get(getNpcId());
		if (profile == null) {
			return;
		}
		if (dragonGate == null) {
			SpawnPoint gateSpawn = profile.gateSpawn();
			dragonGate = (Npc) spawn(SHIELD_GATE_NPC_ID, gateSpawn.x(), gateSpawn.y(),
				gateSpawn.z(), gateSpawn.heading());
		}
		checkPercentage(getLifeStats().getHpPercentage(), profile);
	}

	private void checkPercentage(int hpPercentage, BoostProfile profile) {
		Integer phase = PHASE_BY_HP_PERCENT.get(hpPercentage);
		if (phase != null && completedPhase < phase) {
			completedPhase = phase;
			startDragonRaid(profile);
		}
	}

	private void startDragonRaid(BoostProfile profile) {
		// 增援已抵达，保护护盾导管。 / Reinforcements have arrived to defend the Shielding Conduits.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDF6_Dragon_Attack_Tower,
			SHIELD_ANNOUNCEMENT_DELAY_MILLIS);
		// 准备战斗！敌人接近！ / Prepare for combat! Enemies approaching!
		NpcShoutsService.getInstance().sendMsg(getOwner(), FIRST_SHOUT_MESSAGE_ID, FIRST_SHOUT_DELAY_MILLIS);
		// 再坚持一下就能活下来。 / Hold a little longer and you will survive.
		NpcShoutsService.getInstance().sendMsg(getOwner(), SECOND_SHOUT_MESSAGE_ID, SECOND_SHOUT_DELAY_MILLIS);
		// 只剩少数敌人！ / Only a few enemies left!
		NpcShoutsService.getInstance().sendMsg(getOwner(), THIRD_SHOUT_MESSAGE_ID, THIRD_SHOUT_DELAY_MILLIS);
		SpawnPoint spawnPoint = profile.reinforcementSpawn();
		for (Integer npcId : profile.reinforcementNpcIds()) {
			Npc npc = (Npc) spawn(npcId, spawnPoint.x(), spawnPoint.y(), spawnPoint.z(), spawnPoint.heading());
			startPursuit(npc, profile.moveTarget());
		}
	}

	private void startPursuit(Npc npc, MoveTarget moveTarget) {
		((AbstractAI) npc.getAi2()).setStateIfNot(AIState.WALKING);
		npc.setState(WALKING_STATE);
		npc.getMoveController().moveToPoint(moveTarget.x(), moveTarget.y(), moveTarget.z());
		PacketSendUtility.broadcastPacket(npc,
			new SM_EMOTION(npc, EmotionType.START_EMOTE2, 0, npc.getObjectId()));
	}

	private record BoostProfile(SpawnPoint gateSpawn, SpawnPoint reinforcementSpawn, MoveTarget moveTarget,
		List<Integer> reinforcementNpcIds) {
	}

	private record SpawnPoint(float x, float y, float z, byte heading) {
	}

	private record MoveTarget(float x, float y, float z) {
	}
}
