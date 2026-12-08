package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 锁定神性之塔两版共享基类的注册与波次合同。
 * Locks registration and wave contracts for the shared Divine Tower base.
 */
class DivineTowerInstanceTest {
	private static final Path BASE = Path.of(
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/AbstractDivineTowerInstance.java");

	@Test
	void concreteHandlersKeepTheirInstanceIds() {
		assertEquals(310160000, DivineTowerInstanceL.class.getAnnotation(InstanceID.class).value());
		assertEquals(320160000, DivineTowerInstanceD.class.getAnnotation(InstanceID.class).value());
	}

	@Test
	void sharedBaseIsAbstractAndNotRegistered() {
		assertTrue(Modifier.isAbstract(AbstractDivineTowerInstance.class.getModifiers()));
		assertNull(AbstractDivineTowerInstance.class.getAnnotation(InstanceID.class));
	}

	@Test
	void eachMapKeepsItsFinalBoss() {
		assertEquals(806731, new DivineTowerInstanceL().bossNpcId());
		assertEquals(806732, new DivineTowerInstanceD().bossNpcId());

		for (String handler : new String[] {"DivineTowerInstanceL.java", "DivineTowerInstanceD.java"}) {
			String source = read(handler);

			assertFalse(source.contains("onDie("), handler);
			assertFalse(source.contains("onDropRegistered("), handler);
		}
	}

	@Test
	void sharedWavesKeepAllFourDoorGates() throws IOException {
		String source = Files.readString(BASE);

		assertTrue(source.contains("FIRST_WAVE_DOOR_COUNT = 1"));
		assertTrue(source.contains("SECOND_WAVE_DOOR_COUNT = 2"));
		assertTrue(source.contains("THIRD_WAVE_DOOR_COUNT = 3"));
		assertTrue(source.contains("FOURTH_WAVE_DOOR_COUNT = 4"));
		assertTrue(source.contains("sp(bossNpcId()"));
	}

	private static String read(String fileName) {
		try {
			return Files.readString(Path.of(
				"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/" + fileName));
		} catch (IOException e) {
			throw new AssertionError(e);
		}
	}
}
