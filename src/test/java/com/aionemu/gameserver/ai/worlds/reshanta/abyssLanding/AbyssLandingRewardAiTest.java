package com.aionemu.gameserver.ai.worlds.reshanta.abyssLanding;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.worlds.reshanta.abyssLanding.AbstractAbyssLandingMonumentAI2.MonumentReward;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对雷珊塔深渊降临点设施与纪念碑的注册、积分表和共享奖励流程。
 * Verifies registrations, point tables and shared reward flow for Reshanta Abyss Landing facilities and
 * monuments.
 */
class AbyssLandingRewardAiTest {

	private static final Path BASE_DIR = Path.of(
		"src/main/java/com/aionemu/gameserver/ai/worlds/reshanta/abyssLanding");

	@Test
	void structuresKeepTheirRegistrationsAndInheritance() {
		assertSame(AbstractAbyssLandingMonumentAI2.class, AnnihilationMonumentAI2.class.getSuperclass());
		assertSame(AbstractAbyssLandingMonumentAI2.class, DefeatMonumentAI2.class.getSuperclass());
		assertSame(AbstractAbyssLandingMonumentAI2.class, SpiritMonumentAI2.class.getSuperclass());
		assertSame(AbstractAbyssLandingFacilityAI2.class, HarbingerEquilibriumAI2.class.getSuperclass());
		assertSame(AbstractAbyssLandingFacilityAI2.class, RedemptionLightAI2.class.getSuperclass());
		assertSame(AbstractAbyssLandingFacilityAI2.class, StolenHarbingerCallAI2.class.getSuperclass());
		assertSame(AbstractAbyssLandingFacilityAI2.class, StolenLightOfRedemptionAI2.class.getSuperclass());
		assertRegistration(AnnihilationMonumentAI2.class, "annihilation_monument");
		assertRegistration(DefeatMonumentAI2.class, "defeat_monument");
		assertRegistration(SpiritMonumentAI2.class, "spirit_monument");
		assertRegistration(HarbingerEquilibriumAI2.class, "harbinger_equilibrium");
		assertRegistration(RedemptionLightAI2.class, "redemption_light");
		assertRegistration(StolenHarbingerCallAI2.class, "stolen_harbinger_call");
		assertRegistration(StolenLightOfRedemptionAI2.class, "stolen_light_of_redemption");
	}

	@Test
	void facilitiesKeepTheirEightTierPointMapping() throws ReflectiveOperationException {
		assertFacility(HarbingerEquilibriumAI2.class.getDeclaredConstructor().newInstance(), 883931);
		assertFacility(RedemptionLightAI2.class.getDeclaredConstructor().newInstance(), 883912);
		assertFacility(StolenHarbingerCallAI2.class.getDeclaredConstructor().newInstance(), 884030);
		assertFacility(StolenLightOfRedemptionAI2.class.getDeclaredConstructor().newInstance(), 884038);
		assertNotNull(StolenHarbingerCallAI2.class.getDeclaredMethod("applySpawnBuffs"));
		assertNotNull(StolenLightOfRedemptionAI2.class.getDeclaredMethod("applySpawnBuffs"));
	}

	@Test
	void monumentsKeepTheirNpcToMonumentRewardTables() {
		assertMonumentRewards(new AnnihilationMonumentAI2(), List.of(
			new MonumentReward(883925, 7, 10000),
			new MonumentReward(883926, 8, 10000),
			new MonumentReward(883927, 9, 10000),
			new MonumentReward(883928, 10, 10000),
			new MonumentReward(883929, 11, 15000),
			new MonumentReward(883930, 12, 15000)));
		assertMonumentRewards(new DefeatMonumentAI2(), List.of(
			new MonumentReward(883944, 19, 10000),
			new MonumentReward(883945, 20, 10000),
			new MonumentReward(883946, 21, 10000),
			new MonumentReward(883947, 22, 10000),
			new MonumentReward(883948, 23, 15000),
			new MonumentReward(883949, 24, 15000)));
		assertMonumentRewards(new SpiritMonumentAI2(), List.of(
			new MonumentReward(883922, 1, 20000),
			new MonumentReward(883923, 2, 20000),
			new MonumentReward(883924, 3, 20000),
			new MonumentReward(883941, 13, 20000),
			new MonumentReward(883942, 14, 20000),
			new MonumentReward(883943, 15, 20000)));
	}

	@Test
	void sharedStructureFlowKeepsTheRangeChecksAndSpawnBuffs() throws IOException {
		String base = Files.readString(BASE_DIR.resolve("AbstractAbyssLandingStructureAI2.java"));
		assertTrue(base.contains("REWARD_RANGE = 20"));
		assertTrue(base.contains("onRewardFacility(race, points)"));
		assertTrue(base.contains("onDieMonuments(race, monumentId, points)"));
		assertTrue(base.contains("AI2Actions.deleteOwner(this)"));
		String facility = Files.readString(BASE_DIR.resolve("AbstractAbyssLandingFacilityAI2.java"));
		assertTrue(facility.contains("GUARDIAN_SANCTUARY_ICON_SKILL_ID = 22781"));
		assertTrue(facility.contains("GUARDIAN_SANCTUARY_FIELD_SKILL_ID = 22783"));
	}

	private static void assertFacility(AbstractAbyssLandingFacilityAI2 facility, int expectedFirstNpcId) {
		assertEquals(expectedFirstNpcId, facility.firstNpcId());
		int[] expected = {6000, 6000, 6000, 10000, 10000, 16000, 16000, 30000};
		for (int offset = 0; offset < expected.length; offset++) {
			assertEquals(expected[offset], facility.deathPoints(expectedFirstNpcId + offset), "offset " + offset);
		}
		assertEquals(0, facility.deathPoints(expectedFirstNpcId - 1));
		assertEquals(0, facility.deathPoints(expectedFirstNpcId + expected.length));
	}

	private static void assertMonumentRewards(AbstractAbyssLandingMonumentAI2 monument,
		List<MonumentReward> expected) {
		assertEquals(expected, monument.monumentRewards());
	}

	private static void assertRegistration(Class<?> type, String registrationName) {
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
	}
}
