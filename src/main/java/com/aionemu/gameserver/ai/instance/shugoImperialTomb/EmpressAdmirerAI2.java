package com.aionemu.gameserver.ai.instance.shugoImperialTomb;

import java.util.List;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 术古皇陵女皇纪念碑的开战入口和混合守军波次配置。
 * Battle entry and mixed guard-wave configuration for the Shugo Imperial Tomb empress monument.
 */
@AIName("Empress_Admirer")
public class EmpressAdmirerAI2 extends AbstractShugoImperialTombAdmirerAI2 {

	private static final int TRIGGER_NPC_ID = 831111;
	private static final int BATTLE_MESSAGE_ID = 1401583;
	private static final int FIRST_WAVE_NPC_ID = 219514;
	private static final int SECOND_WAVE_NPC_ID = 219515;
	private static final int SHARED_WAVE_NPC_ID = 219519;
	private static final TombRoute OUTER_RIDGE_ROUTE =
		new TombRoute(313.3913f, 443.98557f, 296.40808f, (byte) 13,
			333.79936f, 453.9313f, 296.40808f);
	private static final TombRoute EASTERN_ROUTE =
		new TombRoute(316.16348f, 431.76547f, 294.58875f, (byte) 78,
			335.83118f, 427.14017f, 294.7588f);
	private static final TombRoute INNER_RIDGE_ROUTE =
		new TombRoute(307.97067f, 422.196f, 296.40808f, (byte) 78,
			322.31113f, 405.27344f, 296.40808f);
	private static final List<TombUnit> FIRST_WAVE_UNITS = List.of(
		new TombUnit(FIRST_WAVE_NPC_ID, OUTER_RIDGE_ROUTE),
		new TombUnit(SHARED_WAVE_NPC_ID, OUTER_RIDGE_ROUTE),
		new TombUnit(FIRST_WAVE_NPC_ID, EASTERN_ROUTE),
		new TombUnit(SHARED_WAVE_NPC_ID, EASTERN_ROUTE),
		new TombUnit(FIRST_WAVE_NPC_ID, INNER_RIDGE_ROUTE),
		new TombUnit(SHARED_WAVE_NPC_ID, EASTERN_ROUTE));
	private static final List<TombUnit> SECOND_WAVE_UNITS = List.of(
		new TombUnit(SECOND_WAVE_NPC_ID, OUTER_RIDGE_ROUTE),
		new TombUnit(SHARED_WAVE_NPC_ID, OUTER_RIDGE_ROUTE),
		new TombUnit(SECOND_WAVE_NPC_ID, EASTERN_ROUTE),
		new TombUnit(SHARED_WAVE_NPC_ID, EASTERN_ROUTE),
		new TombUnit(SECOND_WAVE_NPC_ID, INNER_RIDGE_ROUTE),
		new TombUnit(SHARED_WAVE_NPC_ID, EASTERN_ROUTE));
	private static final List<TombWave> OPENING_WAVES = List.of(
		new TombWave(10_000, FIRST_WAVE_UNITS),
		new TombWave(30_000, SECOND_WAVE_UNITS),
		new TombWave(50_000, FIRST_WAVE_UNITS));
	private static final List<OpeningSpawn> OPENING_SPAWNS = List.of(
		new OpeningSpawn(831130, 340.27893f, 426.2435f, 294.7574f, (byte) 56),
		new OpeningSpawn(831304, 337.75626f, 415.45035f, 294.76086f, (byte) 56),
		new OpeningSpawn(831305, 342.7412f, 436.7674f, 294.75598f, (byte) 56));

	@Override
	protected int triggerNpcId() {
		return TRIGGER_NPC_ID;
	}

	@Override
	protected int battleMessageId() {
		return BATTLE_MESSAGE_ID;
	}

	@Override
	protected List<OpeningSpawn> openingSpawns() {
		return OPENING_SPAWNS;
	}

	@Override
	protected List<TombWave> openingWaves() {
		return OPENING_WAVES;
	}
}
