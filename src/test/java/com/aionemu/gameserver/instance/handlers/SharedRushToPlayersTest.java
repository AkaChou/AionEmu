package com.aionemu.gameserver.instance.handlers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.model.gameobjects.Npc;

/**
 * 核对副本处理器统一复用玩家冲锋调度。
 * Verifies that instance handlers share the player-rush scheduling helper.
 */
class SharedRushToPlayersTest {
	private static final String SCRIPTS = "src/main/java/com/aionemu/gameserver/instance/handlers/scripts/";
	private static final List<String> RUSHING_HANDLERS = List.of(
		"AnguishedDragonLordRefugeInstance.java",
		"AturamSkyFortressInstance.java",
		"BastionOfSoulsInstance.java",
		"DragonLordRefugeInstance.java",
		"DrakenspireDepthsInstance.java",
		"DrakenspireDepthsQInstance.java",
		"DraupnirCaveInstance.java",
		"RaksangRuinsInstance.java",
		"SealedDanuarMysticariumInstance.java",
		"StonespearReachInstance.java",
		"TrialsOfEternityInstance.java",
		"event/Event_AturamSkyFortressInstance.java",
		"illuminaryObelisk/AbstractIlluminaryObeliskInstance.java");

	@Test
	void helperKeepsProtectedFinalContract() throws NoSuchMethodException {
		Method helper = GeneralInstanceHandler.class.getDeclaredMethod("scheduleRushToPlayers", Npc.class);

		assertTrue(Modifier.isProtected(helper.getModifiers()));
		assertTrue(Modifier.isFinal(helper.getModifiers()));
	}

	@Test
	void everyRushingHandlerDelegatesToTheSharedHelper() throws IOException {
		for (String handler : RUSHING_HANDLERS) {
			String sourcePath = SCRIPTS + handler;
			String source = Files.readString(Path.of(sourcePath));

			assertTrue(source.contains("scheduleRushToPlayers(npc)"), sourcePath);
			assertFalse(source.contains("npc.getMoveController().moveToTargetObject()"), sourcePath);
			assertFalse(source.contains("npc.setTarget(player)"), sourcePath);
		}
	}
}
