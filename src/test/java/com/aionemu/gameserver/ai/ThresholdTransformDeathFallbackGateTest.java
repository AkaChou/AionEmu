package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.instance.azoturanFortress.BetrayerIcaronixAI2;
import com.aionemu.gameserver.ai.instance.darkPoeta.CrazyScarAI2;
import com.aionemu.gameserver.ai.instance.drakenspireDepths.FountlessHeatventProtectorAI2;
import com.aionemu.gameserver.ai.instance.drakenspireDepths.FountlessLavaProtectorAI2;
import com.aionemu.gameserver.ai.instance.drakenspireDepths.ImmortalOrissanAI2;
import com.aionemu.gameserver.ai.worlds.brusthonin.UnfaithfulNtuamuAI2;
import com.aionemu.gameserver.ai.worlds.tiamaranta_eye.AideIranatiAI2;
import com.aionemu.gameserver.ai.worlds.tiamaranta_eye.DrakanPagatiNamed60AI2;
import com.aionemu.gameserver.ai.worlds.tiamaranta_eye.DrakanSikaraNamed60AI2;
import com.aionemu.gameserver.ai.worlds.tiamaranta_eye.MasterAtArmsRaniganAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 阈值变身 AI 的幂等、死亡兜底和共享基类配置闸门。
 * Gate for idempotent threshold transformations, lethal-blow fallback and shared-base configuration.
 */
class ThresholdTransformDeathFallbackGateTest {

	private static final Path AI_ROOT = Path.of("src/main/java/com/aionemu/gameserver/ai");
	private static final Path BASE_SOURCE = AI_ROOT.resolve("AbstractThresholdTransformAI2.java");

	private record Entry(Class<? extends AbstractThresholdTransformAI2> type, String registrationName,
		int transformedNpcId, int threshold, boolean respawns) {
	}

	private static final List<Entry> FAMILY = List.of(
		new Entry(BetrayerIcaronixAI2.class, "betrayer_icaronix", 214599, 75, false),
		new Entry(CrazyScarAI2.class, "crazy_scar", 281116, 75, false),
		new Entry(FountlessHeatventProtectorAI2.class, "fountless_heatvent_protector", 236228, 30, true),
		new Entry(FountlessLavaProtectorAI2.class, "fountless_lava_protector", 236227, 30, true),
		new Entry(ImmortalOrissanAI2.class, "immortal_orissan_quest", 237231, 80, false),
		new Entry(UnfaithfulNtuamuAI2.class, "unfaithfulntuamu", 214583, 50, false),
		new Entry(AideIranatiAI2.class, "Aide_Iranati", 218555, 50, false),
		new Entry(MasterAtArmsRaniganAI2.class, "Master_At_Arms_Ranigan", 218558, 50, false),
		new Entry(DrakanPagatiNamed60AI2.class, "TDown_M_Drakan_Pagati_Named_60_Ae", 249099, 50, false),
		new Entry(DrakanSikaraNamed60AI2.class, "TDown_M_Drakan_Sikara_Named_60_Ae", 249102, 50, false));

	@Test
	void familyKeepsItsRegistrationThresholdsAndTransformedNpcs() throws ReflectiveOperationException {
		for (Entry entry : FAMILY) {
			AbstractThresholdTransformAI2 ai = entry.type().getDeclaredConstructor().newInstance();
			assertSame(AbstractThresholdTransformAI2.class, entry.type().getSuperclass());
			assertEquals(entry.registrationName(), entry.type().getAnnotation(AIName.class).value());
			assertEquals(entry.transformedNpcId(), ai.transformedNpcId());
			assertEquals(entry.threshold(), ai.transformHpThreshold());
			assertEquals(entry.respawns(), ai.respawnsOwner());
		}
	}

	@Test
	void sharedBaseSpawnsOnceOnBothThresholdAndDeathPaths() throws IOException {
		String source = Files.readString(BASE_SOURCE);
		assertTrue(source.contains("compareAndSet(false, true)"));
		assertTrue(methodBody(source, "protected void handleDied()").contains("spawnTransformedOnce();"));
		String thresholdPath = methodBody(source, "private void checkPercentage(int hpPercentage)");
		assertTrue(thresholdPath.contains("spawnTransformedOnce()"));
		assertTrue(thresholdPath.contains("AI2Actions.deleteOwner(this)"));
		assertTrue(thresholdPath.contains("AI2Actions.scheduleRespawn(this)"));
	}

	@Test
	void betrayerStillPropagatesAggroToNearbyNpcsBeforeTheThresholdCheck() throws IOException {
		String source = Files.readString(AI_ROOT.resolve("instance/azoturanFortress/BetrayerIcaronixAI2.java"));
		assertTrue(methodBody(source, "protected void afterAttack(Creature creature)").contains("checkForSupport(creature)"));
		String support = methodBody(source, "private void checkForSupport(Creature creature)");
		assertTrue(support.contains("AIEventType.CREATURE_AGGRO"));
		assertTrue(support.contains("isInRange(object, 40)"));
	}

	private static String methodBody(String source, String signature) {
		int start = source.indexOf(signature);
		assertTrue(start >= 0, signature + " must exist");
		int brace = source.indexOf('{', start);
		assertTrue(brace >= 0, signature + " must have a body");
		int depth = 0;
		for (int i = brace; i < source.length(); i++) {
			char ch = source.charAt(i);
			if (ch == '{') {
				depth++;
			} else if (ch == '}') {
				depth--;
				if (depth == 0) {
					return source.substring(brace + 1, i);
				}
			}
		}
		throw new AssertionError(signature + " was not closed");
	}
}
