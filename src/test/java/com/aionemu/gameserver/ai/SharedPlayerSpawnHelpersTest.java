package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AbstractAI;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * 核对延迟玩家坐标召唤与人数分支选择助手保持共享契约。
 * Verifies the shared contracts for delayed player-position spawning and player-count target selection.
 */
class SharedPlayerSpawnHelpersTest {

	private static final Path AI_ROOT = Path.of("src/main/java/com/aionemu/gameserver/ai");
	private static final List<String> DELAYED_SPAWN_CALLERS = List.of(
		"instance/darkPoeta/TahabataPyrelordAI2.java",
		"instance/drakenspireDepths/Lava_ProtectorAI2.java",
		"instance/drakenspireDepths/Heatvent_ProtectorAI2.java",
		"instance/drakenspireDepths/OrissanAI2.java",
		"instance/tiamatStronghold/BrigadeGeneralLaksyakaAI2.java",
		"instance/tiamatStronghold/InvincibleShabokanAI2.java",
		"instance/tiamatStronghold/TraitorKumbandaAI2.java",
		"instance/empyreanCrucible/KingConsierdAI2.java",
		"instance/dragonLordRefuge/AbstractDragonLordAttackAI2.java");
	private static final List<String> RANDOM_SUBSET_CALLERS = List.of(
		"instance/darkPoeta/TahabataPyrelordAI2.java",
		"instance/drakenspireDepths/Lava_ProtectorAI2.java",
		"instance/drakenspireDepths/Heatvent_ProtectorAI2.java",
		"instance/drakenspireDepths/OrissanAI2.java",
		"instance/tiamatStronghold/BrigadeGeneralLaksyakaAI2.java",
		"instance/tiamatStronghold/InvincibleShabokanAI2.java",
		"instance/tiamatStronghold/TraitorKumbandaAI2.java",
		"instance/dragonLordRefuge/AbstractDragonLordAttackAI2.java",
		"worlds/inggison/OmegaAI2.java",
		"worlds/gelkmaros/RagnarokAI2.java",
		"AbstractPeriodicSummonBossAI2.java");

	@Test
	void helpersKeepTheirProtectedFinalContracts() throws NoSuchMethodException {
		Method delayedSpawn = AbstractAI.class.getDeclaredMethod("spawnNpcAtPlayerWithDelay", Player.class, int.class,
			int.class);
		Method groupSpawn = AbstractAI.class.getDeclaredMethod("spawnNpcGroupAtPlayerWithDelay", Player.class, int.class,
			int[].class);
		Method selection = AggressiveNpcAI2.class.getDeclaredMethod("forEachLivingPlayerOrRandomSubset", int.class,
			int.class, Consumer.class);

		assertProtectedFinal(delayedSpawn);
		assertProtectedFinal(groupSpawn);
		assertProtectedFinal(selection);
	}

	@Test
	void callersUseTheSharedDelayedSpawnAndSelectionFlow() throws IOException {
		for (String caller : DELAYED_SPAWN_CALLERS) {
			String path = AI_ROOT.resolve(caller).toString();
			String source = Files.readString(Path.of(path));
			assertTrue(source.contains("spawnNpcAtPlayerWithDelay(") || source.contains("spawnNpcGroupAtPlayerWithDelay("),
				path);
			assertFalse(source.contains("final float x = player.getX()"), path);
		}
		for (String caller : RANDOM_SUBSET_CALLERS) {
			String path = AI_ROOT.resolve(caller).toString();
			String source = Files.readString(Path.of(path));
			assertTrue(source.contains("forEachLivingPlayerOrRandomSubset("), path);
			assertFalse(source.contains("players.isEmpty()) {\n\t\t\t\t\t\tbreak;"), path);
		}
	}

	private static void assertProtectedFinal(Method method) {
		assertTrue(Modifier.isProtected(method.getModifiers()), method.getName());
		assertTrue(Modifier.isFinal(method.getModifiers()), method.getName());
	}
}
