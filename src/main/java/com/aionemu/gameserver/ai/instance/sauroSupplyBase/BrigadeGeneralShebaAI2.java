package com.aionemu.gameserver.ai.instance.sauroSupplyBase;

import java.util.List;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AbstractStageBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 索罗补给基地的旅团将军谢巴，按 90%/70%/50%/30% 血量循环施放技能、喊话并刷新达努亚尔。
 * Brigade General Sheba in Sauro Supply Base, casting skills, shouts and spawning Danuars at 90%, 70%, 50% and
 * 30% HP.
 */
@AIName("the_brigade_general_sheba")
public class BrigadeGeneralShebaAI2 extends AbstractStageBossAI2 {

	private static final int CORRUPTED_DANUAR_NPC_ID = 284435;
	private static final int ENSLAVED_DANUAR_NPC_ID = 284436;
	private static final int LINGERING_DOOM_SKILL_ID = 21188;
	private static final int HENCHMAN_SKILL_ID = 21189;
	private static final int OUT_OF_BODY_SKILL_ID = 21183;
	private static final int CHANNELING_SKILL_ID = 21184;
	private static final int SPAWN_SKILL_LEVEL = 1;
	private static final int STAGE_SKILL_LEVEL = 60;
	private static final int SUMMON_SKILL_LEVEL = 0;
	private static final int STAGE_ONE_SHOUT_ID = 1500775;
	private static final int STAGE_TWO_SHOUT_ID = 1500774;
	private static final int STAGE_THREE_SHOUT_ID = 1500777;
	private static final int STAGE_FOUR_SHOUT_ID = 1500776;
	private static final int STAGE_ONE_INTERVAL_MILLIS = 25000;
	private static final int STAGE_THREE_INTERVAL_MILLIS = 40000;
	private static final int STAGE_FOUR_INTERVAL_MILLIS = 45000;
	private static final List<SpawnPoint> CORRUPTED_DANUAR_SPAWNS = List.of(
		new SpawnPoint(900.12497f, 879.17401f, 411.625f, (byte) 0),
		new SpawnPoint(887.1312f, 889.20688f, 411.875f, (byte) 0),
		new SpawnPoint(900.1312f, 901.20688f, 411.875f, (byte) 0));
	private static final List<SpawnPoint> ENSLAVED_DANUAR_SPAWNS = List.of(
		new SpawnPoint(913.12497f, 876.17401f, 412.1f, (byte) 45),
		new SpawnPoint(900.12497f, 870.17401f, 412.1f, (byte) 30),
		new SpawnPoint(886.12497f, 876.17401f, 412.1f, (byte) 16),
		new SpawnPoint(881.12497f, 889.17401f, 412.1f, (byte) 0),
		new SpawnPoint(899.12497f, 909.17401f, 412.1f, (byte) 90),
		new SpawnPoint(913.12497f, 902.17401f, 412.1f, (byte) 78),
		new SpawnPoint(918.12497f, 890.17401f, 412.1f, (byte) 61));

	@Override
	protected void applySpawnBuffs() {
		castSelfSkill(BERITRA_FAVOR_SKILL_ID, SPAWN_SKILL_LEVEL);
	}

	@Override
	protected void checkPercentage(int hpPercentage) {
		if (hpPercentage <= 90 && stage() < 1) {
			stage1();
			setStage(1);
		}
		if (hpPercentage <= 70 && stage() < 2) {
			stage2();
			setStage(2);
		}
		if (hpPercentage <= 50 && stage() < 3) {
			stage3();
			setStage(3);
		}
		if (hpPercentage <= 30 && stage() < 4) {
			stage4();
			setStage(4);
		}
	}

	private void stage1() {
		if (isAliveAndStarted()) {
			sendMsg(STAGE_ONE_SHOUT_ID);
			castSelfSkill(LINGERING_DOOM_SKILL_ID, STAGE_SKILL_LEVEL);
			scheduleStage1();
		}
	}

	private void stage2() {
		if (isAliveAndStarted()) {
			sendMsg(STAGE_TWO_SHOUT_ID);
			castSelfSkill(HENCHMAN_SKILL_ID, SUMMON_SKILL_LEVEL);
			for (SpawnPoint spawnPoint : CORRUPTED_DANUAR_SPAWNS) {
				spawn(CORRUPTED_DANUAR_NPC_ID, spawnPoint.x(), spawnPoint.y(), spawnPoint.z(),
					spawnPoint.heading());
			}
		}
	}

	private void stage3() {
		if (isAliveAndStarted()) {
			sendMsg(STAGE_THREE_SHOUT_ID);
			castSelfSkill(OUT_OF_BODY_SKILL_ID, STAGE_SKILL_LEVEL);
			scheduleStage3();
		}
	}

	private void stage4() {
		if (isAliveAndStarted()) {
			sendMsg(STAGE_FOUR_SHOUT_ID);
			castSelfSkill(CHANNELING_SKILL_ID, SUMMON_SKILL_LEVEL);
			if (Rnd.get(1, 2) == 1) {
				despawnNpc(ENSLAVED_DANUAR_NPC_ID);
				spawn(ENSLAVED_DANUAR_NPC_ID, 900.12497f, 889.17401f, 412.1f, (byte) 0);
			} else {
				despawnNpc(ENSLAVED_DANUAR_NPC_ID);
				for (SpawnPoint spawnPoint : ENSLAVED_DANUAR_SPAWNS) {
					spawn(ENSLAVED_DANUAR_NPC_ID, spawnPoint.x(), spawnPoint.y(), spawnPoint.z(),
						spawnPoint.heading());
				}
			}
			scheduleStage4();
		}
	}

	private void scheduleStage1() {
		if (isStarted() || isAlreadyDead()) {
			ThreadPoolManager.getInstance().schedule(this::stage1, STAGE_ONE_INTERVAL_MILLIS);
		}
	}

	private void scheduleStage3() {
		if (isStarted() || isAlreadyDead()) {
			ThreadPoolManager.getInstance().schedule(this::stage3, STAGE_THREE_INTERVAL_MILLIS);
		}
	}

	private void scheduleStage4() {
		if (isStarted() || isAlreadyDead()) {
			ThreadPoolManager.getInstance().schedule(this::stage4, STAGE_FOUR_INTERVAL_MILLIS);
		}
	}

	private void sendMsg(int msg) {
		NpcShoutsService.getInstance().sendMsg(getOwner(), msg, getObjectId(), 0, 0);
	}

	@Override
	protected void handleBackHome() {
		despawnDanuars();
		super.handleBackHome();
	}

	@Override
	protected void handleDied() {
		despawnDanuars();
		super.handleDied();
	}

	private void despawnDanuars() {
		despawnNpc(CORRUPTED_DANUAR_NPC_ID);
		despawnNpc(ENSLAVED_DANUAR_NPC_ID);
	}

	private record SpawnPoint(float x, float y, float z, byte heading) {
	}
}
