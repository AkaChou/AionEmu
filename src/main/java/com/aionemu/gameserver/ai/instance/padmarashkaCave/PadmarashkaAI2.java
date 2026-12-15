package com.aionemu.gameserver.ai.instance.padmarashkaCave;

import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;
import com.aionemu.gameserver.world.WorldPosition;

/**
 * 帕德玛拉什卡洞穴副本首领的五阶段喊话、蛋与岩石猛击生成，
 * 以及周期伏泰克之柱流程。
 * Five-phase dialogue, egg and Rockslam spawning, and periodic Votaic Columns for Padmarashka.
 */
@AIName("padmarashka")
public class PadmarashkaAI2 extends AggressiveNpcAI2 {

	private static final int VOTAIC_COLUMN_NPC_ID = 281829;
	private static final int ROCKSLAM_NPC_ID = 283137;
	private static final int PADMARASHKA_EGG_NPC_ID = 282613;
	private static final int HUGE_PADMARASHKA_EGG_NPC_ID = 282614;
	private static final int PHASE_SKILL_ID = 19938;
	private static final int PHASE_SKILL_LEVEL = 1;
	private static final int PHASE_INITIAL_DELAY_MILLIS = 3000;
	private static final int PHASE_PERIOD_MILLIS = 15000;
	private static final int HELPER_SPAWN_DELAY_MILLIS = 3000;
	private static final int PLAYERS_FOR_RANDOM_COLUMN_SELECTION = 6;
	private static final int MINIMUM_RANDOM_COLUMN_COUNT = 6;
	private static final int FIRST_SHOUT_DELAY_MILLIS = 1000;
	private static final int SECOND_SHOUT_DELAY_MILLIS = 9000;
	private static final int EGG_SPAWN_MESSAGE_ID = 1401214;
	private static final int ROCKSLAM_SPAWN_MESSAGE_ID = 1401215;
	private static final List<Stage> STAGES = List.of(
		new Stage(95, 1400527, 1400528, StageAction.PADMARASHKA_EGGS),
		new Stage(75, 1400537, 1400538, StageAction.HUGE_PADMARASHKA_EGGS),
		new Stage(55, 1400539, 1400540, StageAction.ROCKSLAMS),
		new Stage(35, 1400541, 1400542, StageAction.PERIODIC_COLUMNS),
		new Stage(15, 1400541, 1400542, StageAction.PERIODIC_COLUMNS));
	private static final List<SpawnPoint> EGG_SPAWNS = List.of(
		new SpawnPoint(560.94006f, 157.98532f, 66.83846f, (byte) 55),
		new SpawnPoint(555.14465f, 160.22182f, 66.76151f, (byte) 114),
		new SpawnPoint(556.0417f, 154.67441f, 67.04825f, (byte) 22),
		new SpawnPoint(597.1474f, 152.99193f, 66.61924f, (byte) 115),
		new SpawnPoint(608.31226f, 151.27039f, 66.90845f, (byte) 59),
		new SpawnPoint(603.01324f, 148.44322f, 66.87395f, (byte) 33),
		new SpawnPoint(603.347f, 160.63982f, 67.17431f, (byte) 89));
	private static final List<SpawnPoint> ROCKSLAM_SPAWNS = List.of(
		new SpawnPoint(520.99585f, 270.23776f, 66.25f, (byte) 0),
		new SpawnPoint(506.8137f, 238.60612f, 66.57414f, (byte) 0),
		new SpawnPoint(495.94504f, 218.84671f, 67.58238f, (byte) 0),
		new SpawnPoint(502.39307f, 196.61835f, 67.5513f, (byte) 0),
		new SpawnPoint(510.88928f, 178.31491f, 66.869156f, (byte) 0),
		new SpawnPoint(530.8308f, 160.27686f, 65.926926f, (byte) 0),
		new SpawnPoint(551.6416f, 145.72856f, 67.93133f, (byte) 0),
		new SpawnPoint(567.2481f, 162.51135f, 66.09399f, (byte) 0),
		new SpawnPoint(585.17523f, 188.57863f, 66.125f, (byte) 0),
		new SpawnPoint(611.51733f, 186.78618f, 66.25f, (byte) 0),
		new SpawnPoint(624.74023f, 205.0654f, 66.255615f, (byte) 0),
		new SpawnPoint(627.2288f, 228.05437f, 66.3268f, (byte) 0),
		new SpawnPoint(619.18396f, 258.662f, 69.37874f, (byte) 0),
		new SpawnPoint(604.1967f, 284.47342f, 66.71312f, (byte) 0),
		new SpawnPoint(589.62775f, 293.01245f, 66.75f, (byte) 0),
		new SpawnPoint(599.13367f, 264.5496f, 66.25f, (byte) 0),
		new SpawnPoint(517.9813f, 220.19554f, 66.86278f, (byte) 0),
		new SpawnPoint(533.5666f, 194.63768f, 66.125f, (byte) 0));
	private static final List<Integer> PHASE_NPC_IDS = List.of(
		VOTAIC_COLUMN_NPC_ID, ROCKSLAM_NPC_ID, PADMARASHKA_EGG_NPC_ID, HUGE_PADMARASHKA_EGG_NPC_ID);

	private final AtomicBoolean[] triggeredStages = createTriggerFlags();
	private Future<?> phaseTask;

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		for (int i = 0; i < STAGES.size(); i++) {
			Stage stage = STAGES.get(i);
			if (hpPercentage <= stage.hpPercent() && triggeredStages[i].compareAndSet(false, true)) {
				sendStageDialogue(stage.firstMessageId(), stage.secondMessageId());
				switch (stage.action()) {
					case PADMARASHKA_EGGS -> spawnEggs(PADMARASHKA_EGG_NPC_ID);
					case HUGE_PADMARASHKA_EGGS -> spawnEggs(HUGE_PADMARASHKA_EGG_NPC_ID);
					case ROCKSLAMS -> spawnRockslams();
					case PERIODIC_COLUMNS -> startPhaseTask();
				}
			}
		}
	}

	private void sendStageDialogue(int firstMessageId, int secondMessageId) {
		NpcShoutsService.getInstance().sendMsg(getOwner(), firstMessageId, getOwner().getObjectId(), 0,
			FIRST_SHOUT_DELAY_MILLIS);
		NpcShoutsService.getInstance().sendMsg(getOwner(), secondMessageId, getOwner().getObjectId(), 0,
			SECOND_SHOUT_DELAY_MILLIS);
	}

	private void startPhaseTask() {
		phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			} else {
				SkillEngine.getInstance().getSkill(getOwner(), PHASE_SKILL_ID, PHASE_SKILL_LEVEL, getOwner())
					.useNoAnimationSkill();
				List<Player> players = getLifedPlayers();
				if (!players.isEmpty()) {
					if (players.size() < PLAYERS_FOR_RANDOM_COLUMN_SELECTION) {
						for (Player player : players) {
							spawnVotaicColumn(player);
						}
					} else {
						int count = Rnd.get(MINIMUM_RANDOM_COLUMN_COUNT, players.size());
						for (int i = 0; i < count; i++) {
							spawnVotaicColumn(players.get(Rnd.get(players.size())));
						}
					}
				}
			}
		}, PHASE_INITIAL_DELAY_MILLIS, PHASE_PERIOD_MILLIS);
	}

	private void spawnEggs(int npcId) {
		NpcShoutsService.getInstance().sendMsg(getOwner(), EGG_SPAWN_MESSAGE_ID, 0);
		for (SpawnPoint point : EGG_SPAWNS) {
			spawn(npcId, point.x(), point.y(), point.z(), point.heading());
		}
	}

	private void spawnRockslams() {
		NpcShoutsService.getInstance().sendMsg(getOwner(), ROCKSLAM_SPAWN_MESSAGE_ID, 0);
		for (SpawnPoint point : ROCKSLAM_SPAWNS) {
			spawn(ROCKSLAM_NPC_ID, point.x(), point.y(), point.z(), point.heading());
		}
	}

	private void spawnVotaicColumn(Player player) {
		float x = player.getX();
		float y = player.getY();
		float z = player.getZ();
		if (x > 0 && y > 0 && z > 0) {
			ThreadPoolManager.getInstance().schedule(() -> {
				if (!isAlreadyDead()) {
					spawn(VOTAIC_COLUMN_NPC_ID, x, y, z, (byte) 0);
				}
			}, HELPER_SPAWN_DELAY_MILLIS);
		}
	}

	private void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isDone()) {
			phaseTask.cancel(true);
		}
	}

	private void deletePhaseNpcs(WorldMapInstance instance) {
		for (int npcId : PHASE_NPC_IDS) {
			deleteNpcs(instance.getNpcs(npcId));
		}
	}

	@Override
	protected void handleDied() {
		WorldPosition position = getPosition();
		if (position != null) {
			deletePhaseNpcs(position.getWorldMapInstance());
		}
		cancelPhaseTask();
		super.handleDied();
	}

	@Override
	protected void handleBackHome() {
		WorldPosition position = getPosition();
		if (position != null) {
			deletePhaseNpcs(position.getWorldMapInstance());
		}
		cancelPhaseTask();
		for (AtomicBoolean triggeredStage : triggeredStages) {
			triggeredStage.set(false);
		}
		super.handleBackHome();
	}

	private static AtomicBoolean[] createTriggerFlags() {
		AtomicBoolean[] flags = new AtomicBoolean[STAGES.size()];
		for (int i = 0; i < flags.length; i++) {
			flags[i] = new AtomicBoolean(false);
		}
		return flags;
	}

	/**
	 * 血量阶段触发的生成动作。
	 * Spawn action triggered by a health stage.
	 */
	private enum StageAction {
		PADMARASHKA_EGGS,
		HUGE_PADMARASHKA_EGGS,
		ROCKSLAMS,
		PERIODIC_COLUMNS,
	}

	/**
	 * 一个血量阶段对应的对白和生成动作。
	 * Dialogue and spawning action associated with one health stage.
	 */
	private record Stage(int hpPercent, int firstMessageId, int secondMessageId, StageAction action) {
	}

	/**
	 * 固定坐标生成点。
	 * Fixed-coordinate spawn point.
	 */
	private record SpawnPoint(float x, float y, float z, byte heading) {
	}
}
