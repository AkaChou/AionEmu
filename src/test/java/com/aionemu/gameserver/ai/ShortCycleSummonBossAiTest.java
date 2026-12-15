package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.instance.crucibleChallenge.VanktristSpacetwineAI2;
import com.aionemu.gameserver.ai.instance.darkPoeta.AbstractMarabataAI2;
import com.aionemu.gameserver.ai.instance.darkPoeta.MarabataOfAetherAI2;
import com.aionemu.gameserver.ai.instance.darkPoeta.MarabataOfPoisoningAI2;
import com.aionemu.gameserver.ai.instance.darkPoeta.MarabataOfStrengthAI2;
import com.aionemu.gameserver.ai.instance.empyreanCrucible.VanktristAI2;
import com.aionemu.gameserver.ai.instance.beshmundirTemple.FlarestormAI2;
import com.aionemu.gameserver.ai.instance.darkPoeta.PowerGeneratorAI2;
import com.aionemu.gameserver.ai.instance.empyreanCrucible.RM1337AI2;
import com.aionemu.gameserver.ai.instance.kromedesTrial.ShadowJudgeKaligaAI2;
import com.aionemu.gameserver.ai.wealhtheowKeep.WealhtheowKeepBossAI2;
import com.aionemu.gameserver.ai.worlds.cygnea.ChromaleafFlowershotAI2;
import com.aionemu.gameserver.ai.worlds.cygnea.FierceSandmaneTigricAI2;
import com.aionemu.gameserver.ai.worlds.levinshor.CruelLamiaAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对七种短周期首领的启动时序、受击状态重置和阶段增援清理合同。
 * Verifies startup timing, aggro-state reset and phase-helper cleanup contracts for all seven short-cycle bosses.
 */
class ShortCycleSummonBossAiTest {

	private static final List<Variant> VARIANTS = List.of(
		new Variant(CruelLamiaAI2.class, "cruel_lamia", true, List.of()),
		new Variant(WealhtheowKeepBossAI2.class, "wealhtheow_keep_boss", false, List.of(855262)),
		new Variant(ChromaleafFlowershotAI2.class, "chromaleaf_flowershot", false, List.of(235964)),
		new Variant(FierceSandmaneTigricAI2.class, "fierce_sandmane_tigric", false, List.of(235974)),
		new Variant(FlarestormAI2.class, "flarestorm", true, List.of()),
		new Variant(PowerGeneratorAI2.class, "power_generator", false,
			List.of(281088, 281089, 281090, 281091, 281092)),
		new Variant(RM1337AI2.class, "rm_1337", true, List.of()));

	@Test
	void shortCycleBossesUseSharedTimingAndLifecycle() throws ReflectiveOperationException {
		for (Variant variant : VARIANTS) {
			AbstractShortCycleSummonBossAI2 ai = variant.type().getDeclaredConstructor().newInstance();
			assertEquals(AbstractShortCycleSummonBossAI2.class, ai.getClass().getSuperclass());
			assertEquals(variant.registrationName(), ai.getClass().getAnnotation(AIName.class).value());
			assertEquals(3000, ai.initialPhaseDelayMillis());
			assertEquals(15000, ai.phasePeriodMillis());
			assertTrue(ai.resetsFirstAggroOnBackHome());
			assertFalse(ai.cleansUpPhaseHelpersOnBackHome());
		}
	}

	@Test
	void variantsKeepTheirPhaseHelperCleanupOrder() throws ReflectiveOperationException {
		for (Variant variant : VARIANTS) {
			AbstractShortCycleSummonBossAI2 ai = variant.type().getDeclaredConstructor().newInstance();
			assertEquals(variant.helperNpcIds(), ai.phaseHelperNpcIds());
			assertEquals(variant.cancelsBeforeHelperCleanup(), ai.cancelsPhaseTaskBeforeHelperCleanup());
		}
	}

	@Test
	void derivedShortCycleBossesKeepTheirTriggerAndHelperConfig() throws ReflectiveOperationException {
		List<DerivedVariant> variants = List.of(
			new DerivedVariant(MarabataOfAetherAI2.class, AbstractMarabataAI2.class, "marabata_of_aether", 50,
				List.of(281096)),
			new DerivedVariant(MarabataOfPoisoningAI2.class, AbstractMarabataAI2.class, "marabata_of_poisoning", 50,
				List.of(281097)),
			new DerivedVariant(MarabataOfStrengthAI2.class, AbstractMarabataAI2.class, "marabata_of_strength", 50,
				List.of(281095)),
			new DerivedVariant(VanktristSpacetwineAI2.class, AbstractVanktristAI2.class, "vanktrist_spacetwine", 75,
				List.of(217804)),
			new DerivedVariant(VanktristAI2.class, AbstractVanktristAI2.class, "vanktrist", 75,
				List.of(217804)),
			new DerivedVariant(com.aionemu.gameserver.ai.instance.crucibleChallenge.KaligaTheUnjustAI2.class,
				AbstractKaligaAI2.class, "crucible_challenge_kaliga_the_unjust", 90, List.of(217112)),
			new DerivedVariant(com.aionemu.gameserver.ai.instance.kromedesTrial.KaligaTheUnjustAI2.class,
				AbstractKaligaAI2.class, "kaliga_the_unjust", 90, List.of(217112)),
			new DerivedVariant(ShadowJudgeKaligaAI2.class, AbstractKaligaAI2.class, "shadow_judge", 90,
				List.of(217111)));

		for (DerivedVariant variant : variants) {
			AbstractShortCycleSummonBossAI2 ai = variant.type().getDeclaredConstructor().newInstance();
			assertEquals(variant.baseType(), ai.getClass().getSuperclass());
			assertEquals(variant.registrationName(), ai.getClass().getAnnotation(AIName.class).value());
			assertEquals(variant.phaseHealthPercent(), ai.phaseHealthPercent());
			assertEquals(variant.helperNpcIds(), ai.phaseHelperNpcIds());
			assertFalse(ai.cancelsPhaseTaskBeforeHelperCleanup());
			assertEquals(3000, ai.initialPhaseDelayMillis());
			assertEquals(15000, ai.phasePeriodMillis());
		}
	}

	@Test
	void kaligaVariantsKeepTheirPeriodicShouts() throws ReflectiveOperationException {
		AbstractKaligaAI2 crucible =
			com.aionemu.gameserver.ai.instance.crucibleChallenge.KaligaTheUnjustAI2.class
				.getDeclaredConstructor().newInstance();
		AbstractKaligaAI2 kromedes =
			com.aionemu.gameserver.ai.instance.kromedesTrial.KaligaTheUnjustAI2.class
				.getDeclaredConstructor().newInstance();
		AbstractKaligaAI2 shadow = ShadowJudgeKaligaAI2.class.getDeclaredConstructor().newInstance();

		assertEquals(1500175, crucible.periodicMessageId());
		assertEquals(1500175, kromedes.periodicMessageId());
		assertEquals(1500165, shadow.periodicMessageId());
	}

	private record Variant(Class<? extends AbstractShortCycleSummonBossAI2> type, String registrationName,
		boolean cancelsBeforeHelperCleanup, List<Integer> helperNpcIds) {
	}

	private record DerivedVariant(Class<? extends AbstractShortCycleSummonBossAI2> type,
		Class<? extends AbstractShortCycleSummonBossAI2> baseType, String registrationName, int phaseHealthPercent,
		List<Integer> helperNpcIds) {
	}
}
