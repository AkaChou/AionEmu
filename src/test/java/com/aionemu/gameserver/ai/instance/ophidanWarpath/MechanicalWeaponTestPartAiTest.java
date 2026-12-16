package com.aionemu.gameserver.ai.instance.ophidanWarpath;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对奥菲丹战线武器测试部件与部件箱的注册名、共享基类和生命周期。
 * Verifies registration names, shared base and lifetime for Ophidan Warpath weapon test parts and boxes.
 */
class MechanicalWeaponTestPartAiTest {

	@Test
	void partsKeepRegistrationNamesAndLifetime() throws ReflectiveOperationException {
		assertNpc(MechanicalWeaponTestPartAI2.class, "Mechanical_Weapon_Test_Part");
		assertNpc(MechanicalWeaponTestPartBoxAI2.class, "Mechanical_Weapon_Test_Part_Box");
	}

	private static <T extends AbstractMechanicalWeaponTestPartAI2> void assertNpc(Class<T> type,
		String registrationName) throws ReflectiveOperationException {
		T ai = type.getDeclaredConstructor().newInstance();
		assertEquals(AbstractMechanicalWeaponTestPartAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		assertEquals(59_000, ai.lifetimeMillis());
	}
}
