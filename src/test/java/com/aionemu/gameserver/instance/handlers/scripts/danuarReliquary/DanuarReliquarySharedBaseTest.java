package com.aionemu.gameserver.instance.handlers.scripts.danuarReliquary;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * 核对三个达努亚尔圣物匣变体共用生命周期且保留各自的奖励差异。
 * Verifies the three Danuar Reliquary variants share their lifecycle and keep their own rewards.
 */
class DanuarReliquarySharedBaseTest {
	private static final String SOURCE_DIR =
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/danuarReliquary/";

	@Test
	void allVariantsShareOneLifecycleBase() {
		assertTrue(Modifier.isAbstract(AbstractDanuarReliquaryInstance.class.getModifiers()));
		assertEquals(AbstractDanuarReliquaryInstance.class, DanuarReliquaryInstance.class.getSuperclass());
		assertEquals(AbstractDanuarReliquaryInstance.class, Infernal_DanuarReliquaryInstance.class.getSuperclass());
		assertEquals(AbstractDanuarReliquaryInstance.class, Lucky_DanuarReliquaryInstance.class.getSuperclass());
	}

	@Test
	void variantsKeepTheirBoxItemSets() throws ReflectiveOperationException {
		assertArrayEquals(new int[] {188053789, 188052388, 188053083, 188053099, 188052951},
			boxItems(DanuarReliquaryInstance.class));
		assertArrayEquals(new int[] {188053789, 188052388, 188053083, 188053099},
			boxItems(Infernal_DanuarReliquaryInstance.class));
		assertArrayEquals(new int[] {188053789, 188052388, 188053083, 188053353},
			boxItems(Lucky_DanuarReliquaryInstance.class));
	}

	@Test
	void sharedLifecycleKeepsThreeIdeanAndFiveCloneThresholds() throws IOException {
		String source = Files.readString(Path.of(SOURCE_DIR + "AbstractDanuarReliquaryInstance.java"));

		assertTrue(source.contains("IDEAN_KILLS_TO_START_TIMER = 3"));
		assertTrue(source.contains("CLONE_KILLS_BEFORE_FINAL_BOSS = 5"));
		assertTrue(source.contains("FIFTEEN_MINUTES_MS = 900_000"));
		assertFalse(source.contains("cloneKills == 4"));
	}

	private static int[] boxItems(Class<?> type) throws ReflectiveOperationException {
		Method method = type.getDeclaredMethod("rewardedBoxItems");
		method.setAccessible(true);
		return (int[]) method.invoke(type.getDeclaredConstructor().newInstance());
	}
}
