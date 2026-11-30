package com.aionemu.gameserver.instance.handlers.scripts.illuminaryObelisk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Modifier;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 锁定两种模式的实例注册合同。
 * Locks the instance-registration contract for both modes.
 */
class IlluminaryObeliskRegistrationTest {

	@Test
	void concreteHandlersKeepTheirInstanceIds() {
		assertEquals(301230000, IlluminaryObeliskInstance.class.getAnnotation(InstanceID.class).value());
		assertEquals(301370000, Infernal_IlluminaryObeliskInstance.class.getAnnotation(InstanceID.class).value());
	}

	@Test
	void sharedBaseIsAbstractAndNotRegistered() {
		assertTrue(Modifier.isAbstract(AbstractIlluminaryObeliskInstance.class.getModifiers()));
		assertNull(AbstractIlluminaryObeliskInstance.class.getAnnotation(InstanceID.class));
	}

	@Test
	void concreteHandlersArePublicAndHaveNoArgConstructors() throws Exception {
		assertFalse(Modifier.isAbstract(IlluminaryObeliskInstance.class.getModifiers()));
		assertTrue(GeneralInstanceHandler.class.isAssignableFrom(IlluminaryObeliskInstance.class));
		assertNotNull(IlluminaryObeliskInstance.class.getConstructor());
		assertNotNull(Infernal_IlluminaryObeliskInstance.class.getConstructor());
	}
}
