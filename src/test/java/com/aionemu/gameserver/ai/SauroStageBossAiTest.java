package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.AbstractTyrhundSummonerAI2.SpawnPoint;
import com.aionemu.gameserver.ai.instance.sauroSupplyBase.BrigadeGeneralShebaAI2;
import com.aionemu.gameserver.ai.instance.sauroSupplyBase.ChiefGunnerKurmataAI2;
import com.aionemu.gameserver.ai.instance.sauroSupplyBase.CommanderRanodimAI2;
import com.aionemu.gameserver.ai.instance.sauroSupplyBase.DerakanakTheReaverAI2;
import com.aionemu.gameserver.ai.instance.sauroSupplyBase.GuardCaptainRohukaAI2;
import com.aionemu.gameserver.ai.instance.sauroSupplyBase.ResearchTeselikAI2;
import com.aionemu.gameserver.ai.instance.seizedDanuarSanctuary.VirulentUkahimAI2;
import com.aionemu.gameserver.ai.instance.seizedDanuarSanctuary.WarmageSuyarokaAI2;
import com.aionemu.gameserver.ai.worlds.idianDepths.InspectorAvanohaAI2;
import com.aionemu.gameserver.ai.worlds.idianDepths.InspectorCharduAI2;
import com.aionemu.gameserver.ai.worlds.idianDepths.InspectorPidaraAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对索罗补给基地、达努亚尔秘术馆与伊迪安深渊阶段首领的注册、继承和共享阶段配置。
 * Verifies registrations, inheritance and shared stage configuration for the stage bosses in Sauro Supply
 * Base, Seized Danuar Sanctuary and Idian Depths.
 */
class SauroStageBossAiTest {

	private static final Path AI_ROOT = Path.of("src/main/java/com/aionemu/gameserver/ai");
	private static final List<Class<?>> VENOM_BOSSES = List.of(
		GuardCaptainRohukaAI2.class,
		VirulentUkahimAI2.class,
		InspectorAvanohaAI2.class,
		InspectorCharduAI2.class,
		InspectorPidaraAI2.class);

	@Test
	void bossesKeepTheirRegistrationNamesAndDirectBases() {
		assertBoss(GuardCaptainRohukaAI2.class, "guard_captain_rohuka", AbstractVenomStageBossAI2.class);
		assertBoss(VirulentUkahimAI2.class, "ukahim", AbstractVenomStageBossAI2.class);
		assertBoss(InspectorAvanohaAI2.class, "inspector_avanoha", AbstractVenomStageBossAI2.class);
		assertBoss(InspectorCharduAI2.class, "inspector_chardu", AbstractVenomStageBossAI2.class);
		assertBoss(InspectorPidaraAI2.class, "inspector_pidara", AbstractVenomStageBossAI2.class);
		assertBoss(ResearchTeselikAI2.class, "research_teselik", AbstractTyrhundSummonerAI2.class);
		assertBoss(WarmageSuyarokaAI2.class, "suyaroka", AbstractTyrhundSummonerAI2.class);
		assertBoss(ChiefGunnerKurmataAI2.class, "chief_gunner_kurmata", AbstractStageBossAI2.class);
		assertBoss(CommanderRanodimAI2.class, "commander_ranodim", AbstractStageBossAI2.class);
		assertBoss(DerakanakTheReaverAI2.class, "derakanak_the_reaver", AbstractStageBossAI2.class);
		assertBoss(BrigadeGeneralShebaAI2.class, "the_brigade_general_sheba", AbstractStageBossAI2.class);
		assertEquals(21135, AbstractStageBossAI2.BERITRA_FAVOR_SKILL_ID);
	}

	@Test
	void tyrHundSummonersKeepBothSpawnPoints() throws ReflectiveOperationException {
		AbstractTyrhundSummonerAI2 research = ResearchTeselikAI2.class.getDeclaredConstructor().newInstance();
		assertEquals(new SpawnPoint(482.25043f, 337.24167f, 181.71579f, (byte) 30),
			research.firstTyrhundSpawn());
		assertEquals(new SpawnPoint(476.00104f, 337.45627f, 181.71579f, (byte) 30),
			research.secondTyrhundSpawn());
		AbstractTyrhundSummonerAI2 warmage = WarmageSuyarokaAI2.class.getDeclaredConstructor().newInstance();
		assertEquals(new SpawnPoint(1051.3069f, 694.83075f, 282.0391f, (byte) 14),
			warmage.firstTyrhundSpawn());
		assertEquals(new SpawnPoint(1062.1957f, 694.9131f, 282.0391f, (byte) 51),
			warmage.secondTyrhundSpawn());
	}

	@Test
	void sharedLifecycleKeepsTheAggroWakeUpAndResetOrder() throws IOException {
		String source = Files.readString(AI_ROOT.resolve("AbstractStageBossAI2.java"));
		String aggro = methodBody(source, "protected void handleCreatureAggro(Creature creature)");
		assertTrue(aggro.indexOf("super.handleCreatureAggro(creature)") < aggro.indexOf("started = true"));
		String attack = methodBody(source, "protected void handleAttack(Creature creature)");
		assertTrue(attack.indexOf("super.handleAttack(creature)") < attack.indexOf("checkPercentage("));
		assertTrue(attack.indexOf("checkPercentage(") < attack.indexOf("started = true"));
		for (String signature : List.of("protected void handleBackHome()", "protected void handleDied()")) {
			String body = methodBody(source, signature);
			assertTrue(body.indexOf("super.") < body.indexOf("onReset()"));
			assertTrue(body.indexOf("onReset()") < body.indexOf("reset()"));
		}
		String reset = methodBody(source, "private void reset()");
		assertTrue(reset.contains("started = false"));
		assertTrue(reset.contains("stage = 0"));
	}

	@Test
	void stageProfilesKeepTheirThresholdsAndSpecialCases() throws IOException {
		assertVenomStages();
		assertTyrhundStage();
		assertThreshold(AI_ROOT.resolve("instance/sauroSupplyBase/ChiefGunnerKurmataAI2.java"), 90, 50);
		assertThreshold(AI_ROOT.resolve("instance/sauroSupplyBase/CommanderRanodimAI2.java"), 80, 50, 20);
		assertThreshold(AI_ROOT.resolve("instance/sauroSupplyBase/BrigadeGeneralShebaAI2.java"), 90, 70, 50, 30);
		String derakanak = methodBody(Files.readString(
			AI_ROOT.resolve("instance/sauroSupplyBase/DerakanakTheReaverAI2.java")),
			"protected void checkPercentage(int hpPercentage)");
		assertTrue(derakanak.contains("hpPercentage <= 80"));
		assertTrue(derakanak.contains("hpPercentage <= 40"));
		assertEquals(2, stage1Calls(derakanak),
			"the 40% branch must keep triggering stage1 instead of stage2");
		String sheba = Files.readString(
			AI_ROOT.resolve("instance/sauroSupplyBase/BrigadeGeneralShebaAI2.java"));
		String backHome = methodBody(sheba, "protected void handleBackHome()");
		assertTrue(backHome.indexOf("despawnDanuars()") < backHome.indexOf("super.handleBackHome()"));
		String died = methodBody(sheba, "protected void handleDied()");
		assertTrue(died.indexOf("despawnDanuars()") < died.indexOf("super.handleDied()"));
	}

	private static void assertVenomStages() throws IOException {
		String venom = Files.readString(AI_ROOT.resolve("AbstractVenomStageBossAI2.java"));
		String stages = methodBody(venom, "protected void checkPercentage(int hpPercentage)");
		assertTrue(stages.indexOf("hpPercentage <= 90") < stages.indexOf("hpPercentage <= 50"));
		assertTrue(stages.indexOf("hpPercentage <= 50") < stages.indexOf("hpPercentage <= 20"));
		assertTrue(venom.contains("WRATHFUL_VENOM_BURST_SKILL_ID = 18158"));
		assertTrue(venom.contains("VIRULENCE_SKILL_ID = 18160"));
		assertTrue(venom.contains("RETARGET_RANGE = 16"));
		for (Class<?> boss : VENOM_BOSSES) {
			assertSame(AbstractVenomStageBossAI2.class, boss.getSuperclass());
		}
	}

	private static void assertTyrhundStage() throws IOException {
		String tyr = Files.readString(AI_ROOT.resolve("AbstractTyrhundSummonerAI2.java"));
		String stages = methodBody(tyr, "protected void checkPercentage(int hpPercentage)");
		assertTrue(stages.contains("hpPercentage <= 90"));
		assertTrue(tyr.contains("TYRHUND_NPC_ID = 284455"));
		assertTrue(tyr.contains("SUMMONING_RITUAL_SKILL_ID = 20657"));
		assertTrue(methodBody(tyr, "protected void onReset()").contains("despawnNpc(TYRHUND_NPC_ID)"));
	}

	private static void assertThreshold(Path path, int... thresholds) throws IOException {
		String source = Files.readString(path);
		String stages = methodBody(source, "protected void checkPercentage(int hpPercentage)");
		for (int threshold : thresholds) {
			assertTrue(stages.contains("hpPercentage <= " + threshold), path + " must keep threshold " + threshold);
		}
	}

	private static void assertBoss(Class<?> boss, String registrationName, Class<?> base) {
		assertSame(base, boss.getSuperclass());
		assertEquals(registrationName, boss.getAnnotation(AIName.class).value());
	}

	private static int stage1Calls(String text) {
		String needle = "stage1();";
		int count = 0;
		int index = 0;
		while ((index = text.indexOf(needle, index)) >= 0) {
			count++;
			index += needle.length();
		}
		return count;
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
