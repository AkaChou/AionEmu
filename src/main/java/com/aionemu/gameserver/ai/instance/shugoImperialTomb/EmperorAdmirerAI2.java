package com.aionemu.gameserver.ai.instance.shugoImperialTomb;

import java.util.List;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 术古皇陵创始人纪念碑的开战入口和守军配置。
 * Battle entry and guard configuration for the Shugo Imperial Tomb founder monument.
 */
@AIName("Emperor_Admirer")
public class EmperorAdmirerAI2 extends AbstractShugoImperialTombAdmirerAI2 {

	private static final int TRIGGER_NPC_ID = 831112;
	private static final int BATTLE_MESSAGE_ID = 1401584;
	private static final TombRoute NORTH_WEST_ROUTE =
		new TombRoute(425.89014f, 58.281246f, 222.14124f, (byte) 15,
			451.03403f, 84.020836f, 214.33578f);
	private static final TombRoute WEST_ROUTE =
		new TombRoute(419.153f, 91.08885f, 214.33856f, (byte) 9,
			449.21487f, 104.769394f, 212.20023f);
	private static final TombRoute SOUTH_WEST_ROUTE =
		new TombRoute(395.60565f, 117.61483f, 222.1441f, (byte) 1,
			433.06375f, 120.66558f, 214.33475f);
	private static final List<TombRoute> WAVE_ROUTES =
		List.of(NORTH_WEST_ROUTE, WEST_ROUTE, SOUTH_WEST_ROUTE);
	private static final List<TombWave> OPENING_WAVES = List.of(
		wave(10_000, 219521, WAVE_ROUTES),
		wave(30_000, 219522, WAVE_ROUTES),
		wave(50_000, 219523, WAVE_ROUTES),
		wave(70_000, 219521, WAVE_ROUTES),
		wave(90_000, 219522, WAVE_ROUTES),
		wave(110_000, 219523, WAVE_ROUTES));
	private static final List<OpeningSpawn> OPENING_SPAWNS = List.of(
		new OpeningSpawn(831130, 452.43765f, 106.14462f, 212.20023f, (byte) 68),
		new OpeningSpawn(831250, 452.92874f, 85.73192f, 214.3359f, (byte) 75),
		new OpeningSpawn(831251, 435.34854f, 120.64044f, 214.336f, (byte) 62));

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
