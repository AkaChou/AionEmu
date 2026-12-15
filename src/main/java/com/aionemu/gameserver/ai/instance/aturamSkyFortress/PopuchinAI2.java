package com.aionemu.gameserver.ai.instance.aturamSkyFortress;

import com.aionemu.gameserver.ai.AbstractPeriodicSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * Aturam Sky Fortress 波普钦的炸弹召唤、房间门和死亡清理流程。
 * Bomb summon, chamber door and death cleanup flow for Popuchin in Aturam Sky Fortress.
 */
@AIName("popuchin")
public class PopuchinAI2 extends AbstractPeriodicSummonBossAI2 {

	private static final int CHAMBER_DOOR_ID = 126;
	private static final int GUIDED_BOMB_NPC_ID = 217374;
	private static final int THERMO_BOMB_NPC_ID = 217375;
	private static final int DROP_DRANA_BOMB_SKILL_ID = 19412;
	private static final int SKILL_LEVEL = 1;
	private static final int BOMB_SPAWN_DELAY_MILLIS = 1000;

	@Override
	protected int phaseHealthPercent() {
		return 90;
	}

	@Override
	protected void onFirstAggro() {
		getPosition().getWorldMapInstance().getDoors().get(CHAMBER_DOOR_ID).setOpen(false);
	}

	@Override
	protected void runPhaseTick() {
		SkillEngine.getInstance().getSkill(getOwner(), DROP_DRANA_BOMB_SKILL_ID, SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
		spawnRandomPhaseHelpers(this::spawnShulackBomb);
	}

	private void spawnShulackBomb(Player player) {
		spawnRandomPhaseHelperAtPlayerWithDelay(player, BOMB_SPAWN_DELAY_MILLIS,
			GUIDED_BOMB_NPC_ID, THERMO_BOMB_NPC_ID);
	}

	@Override
	protected void deletePhaseHelpers(WorldMapInstance instance) {
		deleteNpcs(instance.getNpcs(GUIDED_BOMB_NPC_ID));
		deleteNpcs(instance.getNpcs(THERMO_BOMB_NPC_ID));
	}

	@Override
	protected void onPhaseDied() {
		getPosition().getWorldMapInstance().getDoors().get(CHAMBER_DOOR_ID).setOpen(false);
	}

	@Override
	protected void onPhaseBackHome() {
		getPosition().getWorldMapInstance().getDoors().get(CHAMBER_DOOR_ID).setOpen(true);
	}

	@Override
	protected boolean resetsFirstAggroOnBackHome() {
		return true;
	}
}
