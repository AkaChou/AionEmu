package com.aionemu.gameserver.ai.instance.kamarBattlefield;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对卡马尔战场四个单次使用交互物的注册名和共享基类。
 * Verifies registration names and shared base for the four single-use Kamar Battlefield interactables.
 */
class KamarBattlefieldInteractableAiTest {

	@Test
	void interactablesKeepTheirRegistrationNames() {
		assertNpc(ReianPrisonerAI2.class, "reian_prisoner");
		assertNpc(ReianSupplyAI2.class, "reian_supply");
		assertNpc(ReianGuardianStatueAI2.class, "reian_guardian_statue");
		assertNpc(FuelBarrelAI2.class, "fuel_barrel");
	}

	private static void assertNpc(Class<? extends AbstractKamarBattlefieldInteractableAI2> type,
		String registrationName) {
		assertEquals(AbstractKamarBattlefieldInteractableAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
	}
}
