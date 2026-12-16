package com.aionemu.gameserver.ai.instance.shugoImperialTomb;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.instance.shugoImperialTomb.AbstractShugoImperialTombAdmirerAI2.OpeningSpawn;
import com.aionemu.gameserver.ai.instance.shugoImperialTomb.AbstractShugoImperialTombAdmirerAI2.TombRoute;
import com.aionemu.gameserver.ai.instance.shugoImperialTomb.AbstractShugoImperialTombAdmirerAI2.TombUnit;
import com.aionemu.gameserver.ai.instance.shugoImperialTomb.AbstractShugoImperialTombAdmirerAI2.TombWave;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对三座术古皇陵纪念碑的注册名、开战入口、守军和波次配置。
 * Verifies registration names, battle entries, opening guards and waves for all three tomb monuments.
 */
class ShugoImperialTombAdmirerAiTest {

	private static final Path SHUGO_TOMB_AI_DIRECTORY =
		Path.of("src/main/java/com/aionemu/gameserver/ai/instance/shugoImperialTomb");

	@Test
	void monumentsPreserveRegistrationEntryAndOpeningGuards() {
		assertMonument(EmperorAdmirerAI2.class, "Emperor_Admirer", 831112, 1401584,
			List.of(
				new OpeningSpawn(831130, 452.43765f, 106.14462f, 212.20023f, (byte) 68),
				new OpeningSpawn(831250, 452.92874f, 85.73192f, 214.3359f, (byte) 75),
				new OpeningSpawn(831251, 435.34854f, 120.64044f, 214.336f, (byte) 62)));
		assertMonument(CrownPrinceAdmirerAI2.class, "Crown_Prince_Admirer", 831110, 1401582,
			List.of(
				new OpeningSpawn(831130, 174.11159f, 226.21033f, 536.16974f, (byte) 20),
				new OpeningSpawn(831250, 184.92825f, 229.44f, 536.16974f, (byte) 54),
				new OpeningSpawn(831251, 170.58969f, 237.13005f, 536.16974f, (byte) 108)));
		assertMonument(EmpressAdmirerAI2.class, "Empress_Admirer", 831111, 1401583,
			List.of(
				new OpeningSpawn(831130, 340.27893f, 426.2435f, 294.7574f, (byte) 56),
				new OpeningSpawn(831304, 337.75626f, 415.45035f, 294.76086f, (byte) 56),
				new OpeningSpawn(831305, 342.7412f, 436.7674f, 294.75598f, (byte) 56)));
	}

	@Test
	void emperorWavesKeepTemplatesDelaysAndApproaches() {
		EmperorAdmirerAI2 emperor = new EmperorAdmirerAI2();
		List<TombRoute> routes = List.of(
			new TombRoute(425.89014f, 58.281246f, 222.14124f, (byte) 15,
				451.03403f, 84.020836f, 214.33578f),
			new TombRoute(419.153f, 91.08885f, 214.33856f, (byte) 9,
				449.21487f, 104.769394f, 212.20023f),
			new TombRoute(395.60565f, 117.61483f, 222.1441f, (byte) 1,
				433.06375f, 120.66558f, 214.33475f));

		assertEquals(List.of(
			uniformWave(10_000, 219521, routes),
			uniformWave(30_000, 219522, routes),
			uniformWave(50_000, 219523, routes),
			uniformWave(70_000, 219521, routes),
			uniformWave(90_000, 219522, routes),
			uniformWave(110_000, 219523, routes)), emperor.openingWaves());
	}

	@Test
	void crownPrinceWavesKeepTransformationDeviceRemovalAndRoutes() throws ReflectiveOperationException {
		CrownPrinceAdmirerAI2 crownPrince = new CrownPrinceAdmirerAI2();
		List<TombRoute> routes = List.of(
			new TombRoute(201.46498f, 279.1183f, 550.49426f, (byte) 78,
				167.5225f, 239.59024f, 535.81213f),
			new TombRoute(220.23207f, 268.67975f, 550.4942f, (byte) 78,
				189.45801f, 229.36856f, 535.81213f));

		assertEquals(List.of(
			uniformWave(10_000, 219508, routes),
			uniformWave(30_000, 219509, routes),
			uniformWave(50_000, 219510, routes),
			uniformWave(70_000, 219508, routes),
			uniformWave(90_000, 219509, routes),
			uniformWave(110_000, 219510, routes),
			uniformWave(130_000, 219508, routes)), crownPrince.openingWaves());
		Field deviceField = CrownPrinceAdmirerAI2.class.getDeclaredField("TRANSFORMATION_DEVICE_NPC_ID");
		deviceField.setAccessible(true);
		assertEquals(831095, deviceField.get(null));
	}

	@Test
	void empressWavesKeepMixedTemplatesAndHistoricalDuplicateRoute() {
		EmpressAdmirerAI2 empress = new EmpressAdmirerAI2();
		TombRoute outerRidge = new TombRoute(313.3913f, 443.98557f, 296.40808f, (byte) 13,
			333.79936f, 453.9313f, 296.40808f);
		TombRoute eastern = new TombRoute(316.16348f, 431.76547f, 294.58875f, (byte) 78,
			335.83118f, 427.14017f, 294.7588f);
		TombRoute innerRidge = new TombRoute(307.97067f, 422.196f, 296.40808f, (byte) 78,
			322.31113f, 405.27344f, 296.40808f);
		List<TombUnit> firstWave = List.of(
			new TombUnit(219514, outerRidge),
			new TombUnit(219519, outerRidge),
			new TombUnit(219514, eastern),
			new TombUnit(219519, eastern),
			new TombUnit(219514, innerRidge),
			new TombUnit(219519, eastern));
		List<TombUnit> secondWave = List.of(
			new TombUnit(219515, outerRidge),
			new TombUnit(219519, outerRidge),
			new TombUnit(219515, eastern),
			new TombUnit(219519, eastern),
			new TombUnit(219515, innerRidge),
			new TombUnit(219519, eastern));

		assertEquals(List.of(
			new TombWave(10_000, firstWave),
			new TombWave(30_000, secondWave),
			new TombWave(50_000, firstWave)), empress.openingWaves());
	}

	@Test
	void sharedFlowSchedulesOnInstanceAndCleansUpBeforeAnnouncement() throws Exception {
		String source = Files.readString(
			SHUGO_TOMB_AI_DIRECTORY.resolve("AbstractShugoImperialTombAdmirerAI2.java"));

		assertTrue(source.contains("handler.scheduleTask("));
		assertTrue(source.indexOf("beforeBattleAnnouncement();")
			< source.indexOf("new SM_SYSTEM_MESSAGE"));
		assertTrue(source.indexOf("new SM_SYSTEM_MESSAGE")
			< source.indexOf("for (OpeningSpawn spawn : openingSpawns())"));
		assertSame(CrownPrinceAdmirerAI2.class,
			CrownPrinceAdmirerAI2.class.getDeclaredMethod("beforeBattleAnnouncement").getDeclaringClass());
	}

	private static void assertMonument(Class<? extends AbstractShugoImperialTombAdmirerAI2> type,
		String registrationName, int triggerNpcId, int battleMessageId, List<OpeningSpawn> openingSpawns) {
		AbstractShugoImperialTombAdmirerAI2 monument;
		try {
			monument = type.getDeclaredConstructor().newInstance();
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
		assertEquals(AbstractShugoImperialTombAdmirerAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		assertEquals(triggerNpcId, monument.triggerNpcId());
		assertEquals(battleMessageId, monument.battleMessageId());
		assertEquals(openingSpawns, monument.openingSpawns());
	}

	private static TombWave uniformWave(int delayMillis, int npcId, List<TombRoute> routes) {
		return new TombWave(delayMillis, routes.stream().map(route -> new TombUnit(npcId, route)).toList());
	}

}
