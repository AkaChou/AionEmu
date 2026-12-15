package com.aionemu.gameserver.ai.instance.dredgionDefense;

import com.aionemu.gameserver.ai.instance.dredgionDefense.AbstractDredgionDefenseTankAI2.SpawnPoint;
import com.aionemu.gameserver.ai.instance.dredgionDefense.AbstractDredgionDefenseTankAI2.TankProfile;
import com.aionemu.gameserver.ai2.AIName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 核对德雷得奇安防御四辆战车的注册名、路线和阶段生成配置。
 * Verifies registration names, routes and phase spawns of the four Dredgion Defense tanks.
 */
class DredgionDefenseTankAiTest {

	@Test
	void sanctumTanksKeepTheirRoutesAndRewards() throws ReflectiveOperationException {
		assertTank(new Sanctum_Tank_1AI2(), "Sanctum_Tank_1",
			new TankProfile("302200001", 220820, 185000286, 213000,
				new SpawnPoint(834307, 1366.033f, 1506.3276f, 569.1809f, (byte) 68),
				new SpawnPoint(220822, 1363.2576f, 1511.7175f, 569.1623f, (byte) 90),
				new int[] {3, 6, 10, 12, 15},
				new SpawnPoint(834305, 1380.8705f, 1689.9844f, 573.12286f, (byte) 0)));
		assertTank(new Sanctum_Tank_2AI2(), "Sanctum_Tank_2",
			new TankProfile("302200002", 220821, 185000286, 244800,
				new SpawnPoint(834307, 1582.9324f, 1387.7535f, 563.50085f, (byte) 23),
				new SpawnPoint(220823, 1577.0764f, 1390.6205f, 563.50085f, (byte) 0),
				new int[] {3, 7, 10, 12, 15},
				new SpawnPoint(834306, 1382.1947f, 1687.0924f, 573.12286f, (byte) 9)));
	}

	@Test
	void pandaemoniumTanksKeepTheirRoutesAndRewards() throws ReflectiveOperationException {
		assertTank(new Pandaemonium_Tank_1AI2(), "Pandaemonium_Tank_1",
			new TankProfile("302300001", 220824, 185000287, 306000,
				new SpawnPoint(834257, 1002.60626f, 1545.8975f, 242.58997f, (byte) 29),
				new SpawnPoint(220827, 1010.98220f, 1524.0913f, 242.58997f, (byte) 16),
				new int[] {4, 5, 10, 13},
				new SpawnPoint(834255, 1211.1102f, 1502.938f, 213.83618f, (byte) 6)));
		assertTank(new Pandaemonium_Tank_2AI2(), "Pandaemonium_Tank_2",
			new TankProfile("302300002", 220825, 185000287, 318000,
				new SpawnPoint(834257, 941.10925f, 1129.3489f, 206.85745f, (byte) 16),
				new SpawnPoint(220826, 947.12330f, 1124.4325f, 206.84692f, (byte) 35),
				new int[] {3, 5, 7, 9, 13},
				new SpawnPoint(834256, 1219.054f, 1505.9453f, 213.83618f, (byte) 67)));
	}

	private static void assertTank(AbstractDredgionDefenseTankAI2 ai, String registrationName,
		TankProfile expected) throws ReflectiveOperationException {
		assertEquals(registrationName, ai.getClass().getAnnotation(AIName.class).value());
		TankProfile profile = tankProfile(ai);
		assertEquals(expected.walkerId(), profile.walkerId());
		assertEquals(expected.tankNpcId(), profile.tankNpcId());
		assertEquals(expected.energyItemId(), profile.energyItemId());
		assertEquals(expected.arrivalDelayMillis(), profile.arrivalDelayMillis());
		assertEquals(expected.energyNpc(), profile.energyNpc());
		assertEquals(expected.carrierNpc(), profile.carrierNpc());
		assertArrayEquals(expected.routePoints(), profile.routePoints());
		assertEquals(expected.deathNpc(), profile.deathNpc());
	}

	private static TankProfile tankProfile(AbstractDredgionDefenseTankAI2 ai)
		throws ReflectiveOperationException {
		Field field = AbstractDredgionDefenseTankAI2.class.getDeclaredField("profile");
		field.setAccessible(true);
		return (TankProfile) field.get(ai);
	}
}
