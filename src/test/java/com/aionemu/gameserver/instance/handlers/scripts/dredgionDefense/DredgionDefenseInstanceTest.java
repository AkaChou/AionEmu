package com.aionemu.gameserver.instance.handlers.scripts.dredgionDefense;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Modifier;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 核对圣所与伏魔殿防御战的注册和共享基类边界。
 * Verifies registration and shared-base boundaries for the Sanctum and Pandaemonium defenses.
 */
class DredgionDefenseInstanceTest {
	@Test
	void concreteHandlersKeepTheirInstanceIds() {
		assertEquals(302200000, SanctumInstance.class.getAnnotation(InstanceID.class).value());
		assertEquals(302300000, PandaemoniumInstance.class.getAnnotation(InstanceID.class).value());
	}

	@Test
	void sharedBaseIsAbstractAndNotRegistered() {
		assertTrue(Modifier.isAbstract(AbstractDredgionDefenseInstance.class.getModifiers()));
		assertNull(AbstractDredgionDefenseInstance.class.getAnnotation(InstanceID.class));
	}

	@Test
	void eachMapKeepsItsDestructionCutscene() {
		assertEquals(949, new SanctumInstance().destructionMovieId());
		assertEquals(950, new PandaemoniumInstance().destructionMovieId());
	}
}
