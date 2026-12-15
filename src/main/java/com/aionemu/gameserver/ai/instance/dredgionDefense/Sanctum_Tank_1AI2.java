package com.aionemu.gameserver.ai.instance.dredgionDefense;

import com.aionemu.gameserver.ai2.AIName;

/**
 * Dredgion Defense 副本 NPC AI：Sanctum Tank 1（@AIName "Sanctum_Tank_1"）。
 * Dredgion Defense instance NPC AI: Sanctum Tank 1 (@AIName "Sanctum_Tank_1").
 * @author Encom
 */
@AIName("Sanctum_Tank_1")
public class Sanctum_Tank_1AI2 extends AbstractDredgionDefenseTankAI2 {

	private static final TankProfile TANK = new TankProfile("302200001", 220820, 185000286, 213000,
		new SpawnPoint(834307, 1366.033f, 1506.3276f, 569.1809f, (byte) 68),
		new SpawnPoint(220822, 1363.2576f, 1511.7175f, 569.1623f, (byte) 90),
		new int[] {3, 6, 10, 12, 15},
		new SpawnPoint(834305, 1380.8705f, 1689.9844f, 573.12286f, (byte) 0));

	public Sanctum_Tank_1AI2() {
		super(TANK);
	}
}
