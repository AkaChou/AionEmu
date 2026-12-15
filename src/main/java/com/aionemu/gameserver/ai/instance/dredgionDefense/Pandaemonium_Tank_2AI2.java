package com.aionemu.gameserver.ai.instance.dredgionDefense;

import com.aionemu.gameserver.ai2.AIName;

/**
 * Dredgion Defense 副本 NPC AI：Pandaemonium Tank 2（@AIName "Pandaemonium_Tank_2"）。
 * Dredgion Defense instance NPC AI: Pandaemonium Tank 2 (@AIName "Pandaemonium_Tank_2").
 * @author Encom
 */
@AIName("Pandaemonium_Tank_2")
public class Pandaemonium_Tank_2AI2 extends AbstractDredgionDefenseTankAI2 {

	private static final TankProfile TANK = new TankProfile("302300002", 220825, 185000287, 318000,
		new SpawnPoint(834257, 941.10925f, 1129.3489f, 206.85745f, (byte) 16),
		new SpawnPoint(220826, 947.12330f, 1124.4325f, 206.84692f, (byte) 35),
		new int[] {3, 5, 7, 9, 13},
		new SpawnPoint(834256, 1219.054f, 1505.9453f, 213.83618f, (byte) 67));

	public Pandaemonium_Tank_2AI2() {
		super(TANK);
	}
}
