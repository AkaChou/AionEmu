package com.aionemu.gameserver.ai.instance.dredgionDefense;

import com.aionemu.gameserver.ai2.AIName;

/**
 * Dredgion Defense 副本 NPC AI：Sanctum Tank 2（@AIName "Sanctum_Tank_2"）。
 * Dredgion Defense instance NPC AI: Sanctum Tank 2 (@AIName "Sanctum_Tank_2").
 * @author Encom
 */
@AIName("Sanctum_Tank_2")
public class Sanctum_Tank_2AI2 extends AbstractDredgionDefenseTankAI2 {

	private static final TankProfile TANK = new TankProfile("302200002", 220821, 185000286, 244800,
		new SpawnPoint(834307, 1582.9324f, 1387.7535f, 563.50085f, (byte) 23),
		new SpawnPoint(220823, 1577.0764f, 1390.6205f, 563.50085f, (byte) 0),
		new int[] {3, 7, 10, 12, 15},
		new SpawnPoint(834306, 1382.1947f, 1687.0924f, 573.12286f, (byte) 9));

	public Sanctum_Tank_2AI2() {
		super(TANK);
	}
}
