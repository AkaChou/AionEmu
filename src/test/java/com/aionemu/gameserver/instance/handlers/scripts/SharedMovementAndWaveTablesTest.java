package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.gameobjects.Npc;

/**
 * 核对副本处理器共享的移动与波次表。
 * Verifies the movement helper and wave tables shared by instance handlers.
 */
class SharedMovementAndWaveTablesTest {
	private static final String SCRIPTS = "src/main/java/com/aionemu/gameserver/instance/handlers/scripts/";
	private static final Path NIGHTMARE = Path.of(SCRIPTS + "NightmareCircusInstance.java");
	private static final Path ETERNAL_BASTION = Path.of(SCRIPTS + "TheEternalBastionInstance.java");

	@Test
	void movementHelperKeepsProtectedFinalContract() throws NoSuchMethodException {
		Method helper = GeneralInstanceHandler.class.getDeclaredMethod("moveNpcToPoint", Npc.class, float.class,
			float.class, float.class);

		assertTrue(Modifier.isProtected(helper.getModifiers()));
		assertTrue(Modifier.isFinal(helper.getModifiers()));
	}

	@Test
	void movementCallersDoNotBroadcastTheStepEmotionThemselves() throws IOException {
		List<Path> callers = List.of(
			NIGHTMARE,
			Path.of(SCRIPTS + "TheEternalBastionInstance.java"),
			Path.of(SCRIPTS + "TiamatStrongholdInstance.java"),
			Path.of(SCRIPTS + "DragonLordRefugeInstance.java"),
			Path.of(SCRIPTS + "AnguishedDragonLordRefugeInstance.java"));

		for (Path caller : callers) {
			String source = Files.readString(caller);
			assertTrue(source.contains("moveNpcToPoint("), caller.toString());
			assertFalse(source.contains("SM_EMOTION"), caller.toString());
		}
	}

	@Test
	void nightmareCircusKeepsTheNineteenWaveSchedule() throws IOException {
		String source = Files.readString(NIGHTMARE);
		Matcher matcher = Pattern.compile("int\\[] waveNpcIds = \\{([^}]*)}").matcher(source);
		assertTrue(matcher.find(), "the wave table must exist");

		List<Integer> npcIds = Stream.of(matcher.group(1).split(","))
			.map(String::trim)
			.map(Integer::valueOf)
			.toList();
		assertEquals(List.of(
			233149, 233144, 233149, 233144, 233144, 233149, 233144, 233144, 233149, 233144,
			233144, 233144, 233149, 233144, 233144, 233144, 233144, 233149, 233144), npcIds);
		assertTrue(source.contains("1000L + wave * 10000L"));
	}

	@Test
	void eternalBastionKeepsItsRaidEntryPoints() throws IOException {
		String source = Files.readString(ETERNAL_BASTION);

		for (int wave : List.of(1, 2, 3, 4, 6, 7)) {
			assertTrue(source.contains("public void startRaidBastion" + wave + "()"),
				"missing raid entry " + wave);
		}
		assertTrue(source.contains("RAID_WAVE_6 = RAID_WAVE_2"));
	}
}
