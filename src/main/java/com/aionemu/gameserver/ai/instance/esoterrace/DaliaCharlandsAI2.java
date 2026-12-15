package com.aionemu.gameserver.ai.instance.esoterrace;

import com.aionemu.gameserver.ai.AbstractPeriodicSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * Esoterrace 达莉亚·查兰兹的周期召唤、死亡警报与清理流程。
 * Periodic summon, death alarm and cleanup flow for Dalia Charlands in Esoterrace.
 */
@AIName("daliacharlands")
public class DaliaCharlandsAI2 extends AbstractPeriodicSummonBossAI2 {

	private static final int DALIA_NPC_ID = 217185;
	private static final int WATCHER_NPC_ID = 217650;
	private static final int ALARM_NPC_ID = 282178;
	private static final int SACCAGE_DE_SOUFFRANCE_SKILL_ID = 19323;
	private static final int SKILL_LEVEL = 10;
	private static final int DEATH_MESSAGE_ID = 1500239;
	private static final int PLAYERS_FOR_RANDOM_WATCHERS = 6;
	private static final int MINIMUM_RANDOM_WATCHERS = 1;
	private static final float ALARM_X = 1234.8602f;
	private static final float ALARM_Y = 654.7392f;
	private static final float ALARM_Z = 296.61374f;

	@Override
	protected int phaseHealthPercent() {
		return 90;
	}

	@Override
	protected void runPhaseTick() {
		SkillEngine.getInstance().getSkill(getOwner(), SACCAGE_DE_SOUFFRANCE_SKILL_ID, SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
		spawnPhaseHelpers(PLAYERS_FOR_RANDOM_WATCHERS, MINIMUM_RANDOM_WATCHERS, this::spawnDaliaWatcher);
	}

	private void spawnDaliaWatcher(Player player) {
		spawnPhaseHelperAtPlayer(player, WATCHER_NPC_ID);
	}

	@Override
	protected void deletePhaseHelpers(WorldMapInstance instance) {
		deleteNpcs(instance.getNpcs(WATCHER_NPC_ID));
	}

	@Override
	protected void onPhaseDied() {
		if (getNpcId() == DALIA_NPC_ID) {
			NpcShoutsService.getInstance().sendMsg(getPosition().getWorldMapInstance(), DEATH_MESSAGE_ID,
				getObjectId(), false, 0, 0);
			spawn(ALARM_NPC_ID, ALARM_X, ALARM_Y, ALARM_Z, (byte) 0);
		}
	}

	@Override
	protected boolean resetsFirstAggroOnBackHome() {
		return true;
	}
}
