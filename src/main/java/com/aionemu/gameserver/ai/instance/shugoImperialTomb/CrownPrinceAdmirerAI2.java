package com.aionemu.gameserver.ai.instance.shugoImperialTomb;

import java.util.List;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 术古皇陵皇太子纪念碑的开战入口、变身装置清理和守军配置。
 * Battle entry, transformation-device cleanup and guard configuration for the Shugo Imperial Tomb royal monument.
 */
@AIName("Crown_Prince_Admirer")
public class CrownPrinceAdmirerAI2 extends AbstractShugoImperialTombAdmirerAI2 {

	private static final int TRIGGER_NPC_ID = 831110;
	private static final int BATTLE_MESSAGE_ID = 1401582;
	private static final int TRANSFORMATION_DEVICE_NPC_ID = 831095;
	private static final TombRoute EAST_RIDGE_ROUTE =
		new TombRoute(201.46498f, 279.1183f, 550.49426f, (byte) 78,
			167.5225f, 239.59024f, 535.81213f);
	private static final TombRoute EAST_GATE_ROUTE =
		new TombRoute(220.23207f, 268.67975f, 550.4942f, (byte) 78,
			189.45801f, 229.36856f, 535.81213f);
	private static final List<TombRoute> WAVE_ROUTES = List.of(EAST_RIDGE_ROUTE, EAST_GATE_ROUTE);
	private static final List<TombWave> OPENING_WAVES = List.of(
		wave(10_000, 219508, WAVE_ROUTES),
		wave(30_000, 219509, WAVE_ROUTES),
		wave(50_000, 219510, WAVE_ROUTES),
		wave(70_000, 219508, WAVE_ROUTES),
		wave(90_000, 219509, WAVE_ROUTES),
		wave(110_000, 219510, WAVE_ROUTES),
		wave(130_000, 219508, WAVE_ROUTES));
	private static final List<OpeningSpawn> OPENING_SPAWNS = List.of(
		new OpeningSpawn(831130, 174.11159f, 226.21033f, 536.16974f, (byte) 20),
		new OpeningSpawn(831250, 184.92825f, 229.44f, 536.16974f, (byte) 54),
		new OpeningSpawn(831251, 170.58969f, 237.13005f, 536.16974f, (byte) 108));

	@Override
	protected int triggerNpcId() {
		return TRIGGER_NPC_ID;
	}

	@Override
	protected int battleMessageId() {
		return BATTLE_MESSAGE_ID;
	}

	@Override
	protected void beforeBattleAnnouncement() {
		despawnNpc(TRANSFORMATION_DEVICE_NPC_ID);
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
