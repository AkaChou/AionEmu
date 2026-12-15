package com.aionemu.gameserver.ai.instance.dredgionDefense;

import com.aionemu.gameserver.ai2.AIName;

/**
 * Dredgion Defense 副本 NPC AI：Pandaemonium Tank 1（@AIName "Pandaemonium_Tank_1"）。
 * Dredgion Defense instance NPC AI: Pandaemonium Tank 1 (@AIName "Pandaemonium_Tank_1").
 * @author Encom
 */
@AIName("Pandaemonium_Tank_1")
public class Pandaemonium_Tank_1AI2 extends AbstractDredgionDefenseTankAI2 {

	private static final TankProfile TANK = new TankProfile("302300001", 220824, 185000287, 306000,
		new SpawnPoint(834257, 1002.60626f, 1545.8975f, 242.58997f, (byte) 29),
		new SpawnPoint(220827, 1010.98220f, 1524.0913f, 242.58997f, (byte) 16),
		new int[] {4, 5, 10, 13},
		new SpawnPoint(834255, 1211.1102f, 1502.938f, 213.83618f, (byte) 6));

	public Pandaemonium_Tank_1AI2() {
		super(TANK);
	}
}
