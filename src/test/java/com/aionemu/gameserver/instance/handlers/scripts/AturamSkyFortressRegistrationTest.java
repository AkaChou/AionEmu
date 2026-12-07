package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.instance.handlers.scripts.event.Event_AturamSkyFortressInstance;

/**
 * 核对阿图拉姆普通版与活动版的注册和掉落差异。
 * Verifies registration and drop differences for the normal and event Aturam Sky Fortress maps.
 */
class AturamSkyFortressRegistrationTest {
	@Test
	void concreteHandlersKeepTheirInstanceIds() {
		assertEquals(300240000, AturamSkyFortressInstance.class.getAnnotation(InstanceID.class).value());
		assertEquals(300241000, Event_AturamSkyFortressInstance.class.getAnnotation(InstanceID.class).value());
	}

	@Test
	void sharedBaseIsAbstractAndNotRegistered() {
		assertTrue(Modifier.isAbstract(AbstractAturamSkyFortressInstance.class.getModifiers()));
		assertNull(AbstractAturamSkyFortressInstance.class.getAnnotation(InstanceID.class));
	}

	@Test
	void onlyNormalMapAddsMinionContracts() throws ReflectiveOperationException {
		assertTrue(new AturamSkyFortressInstance().dropsMinionContracts());
		Method eventDropPolicy = Event_AturamSkyFortressInstance.class
			.getDeclaredMethod("dropsMinionContracts");
		eventDropPolicy.setAccessible(true);
		assertFalse((boolean) eventDropPolicy.invoke(new Event_AturamSkyFortressInstance()));
	}

	@Test
	void concreteHandlersArePublicAndConstructible() throws NoSuchMethodException {
		assertFalse(Modifier.isAbstract(AturamSkyFortressInstance.class.getModifiers()));
		assertFalse(Modifier.isAbstract(Event_AturamSkyFortressInstance.class.getModifiers()));
		assertFalse(Modifier.isAbstract(AturamSkyFortressInstance.class.getConstructor().getModifiers()));
		assertFalse(Modifier.isAbstract(Event_AturamSkyFortressInstance.class.getConstructor().getModifiers()));
	}
}
