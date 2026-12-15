package com.aionemu.gameserver.ai.instance.trialsOfEternity;

import com.aionemu.gameserver.ai.AbstractPeriodicSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.List;

/**
 * Trials of Eternity 迦内什的能量节点、周期增援与清理流程。
 * Energy nodes, periodic reinforcements and cleanup flow for Ganesh in Trials of Eternity.
 */
@AIName("IDEternity_03_Def_Boss_75")
public class GaneshAI2 extends AbstractPeriodicSummonBossAI2 {

	private static final int SUMMON_NPC_ID = 246419;
	private static final int SUMMON_SPAWN_DELAY_MILLIS = 3000;
	private static final List<EnergySpawn> ENERGY_SPAWNS = List.of(
		new EnergySpawn(246421, 408.66196f, 1013.1304f, 711.93115f, 177),
		new EnergySpawn(246422, 408.77426f, 1037.3873f, 711.90881f, 179),
		new EnergySpawn(246423, 386.68903f, 1037.3842f, 711.95770f, 181),
		new EnergySpawn(246424, 386.68146f, 1013.2744f, 711.93091f, 183));

	@Override
	protected int phaseHealthPercent() {
		return 90;
	}

	@Override
	protected void onPhaseStarted() {
		for (EnergySpawn energySpawn : ENERGY_SPAWNS) {
			spawn(energySpawn.npcId(), energySpawn.x(), energySpawn.y(), energySpawn.z(), (byte) 0,
				energySpawn.entityId());
		}
	}

	@Override
	protected void runPhaseTick() {
		spawnPhaseHelpers(this::spawnDefBossSummon);
	}

	private void spawnDefBossSummon(Player player) {
		float x = player.getX();
		float y = player.getY();
		float z = player.getZ();
		if (x > 0 && y > 0 && z > 0) {
			spawn(SUMMON_NPC_ID, x, y, z, (byte) 0);
			ThreadPoolManager.getInstance().schedule(() -> {
				if (!isAlreadyDead()) {
					spawn(SUMMON_NPC_ID, x, y, z, (byte) 0);
				}
			}, SUMMON_SPAWN_DELAY_MILLIS);
		}
	}

	@Override
	protected void deletePhaseHelpers(WorldMapInstance instance) {
		deleteNpcs(instance.getNpcs(SUMMON_NPC_ID));
		for (EnergySpawn energySpawn : ENERGY_SPAWNS) {
			deleteNpcs(instance.getNpcs(energySpawn.npcId()));
		}
	}

	@Override
	protected boolean resetsFirstAggroOnBackHome() {
		return true;
	}

	/**
	 * 一个带固定实体标识的能量节点出生点。
	 * An energy node spawn point with a fixed entity identifier.
	 */
	private record EnergySpawn(int npcId, float x, float y, float z, int entityId) {
	}
}
