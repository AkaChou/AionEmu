package com.aionemu.gameserver.instance.handlers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * 核对副本处理器共享的随机掉落注册助手。
 * Verifies the random-drop registration helper shared by instance handlers.
 */
class SharedRandomDropTest {
	private static final String SCRIPTS = "src/main/java/com/aionemu/gameserver/instance/handlers/scripts/";
	private static final List<Path> CALLERS = List.of(
		Path.of(SCRIPTS + "AbstractShugoEmperorVaultInstance.java"),
		Path.of(SCRIPTS + "SealedDanuarMysticariumInstance.java"),
		Path.of(SCRIPTS + "SealedArgentManorInstance.java"));

	@Test
	void helperKeepsProtectedStaticContract() throws NoSuchMethodException {
		Method helper = GeneralInstanceHandler.class.getDeclaredMethod("addRandomDrop",
			Set.class, int.class, int[].class);

		assertTrue(Modifier.isProtected(helper.getModifiers()));
		assertTrue(Modifier.isStatic(helper.getModifiers()));
	}

	@Test
	void callersUseTheSharedHelperWithoutLocalCopies() throws IOException {
		for (Path caller : CALLERS) {
			String source = Files.readString(caller);

			assertTrue(source.contains("addRandomDrop(dropItems, npcId"), caller.toString());
			assertFalse(source.contains("private static void addRandomDrop"), caller.toString());
		}
	}
}
