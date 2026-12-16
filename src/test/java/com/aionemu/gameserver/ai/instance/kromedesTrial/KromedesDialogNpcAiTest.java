package com.aionemu.gameserver.ai.instance.kromedesTrial;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对克洛梅德斯试炼门和囚徒的注册名与共享基类。
 * Verifies registration names and shared base classes for Kromedes Trial doors and captives.
 */
class KromedesDialogNpcAiTest {

	@Test
	void doorsKeepTheirRegistrationNames() {
		assertNpc(ForbiddenBookRepositoryDoorAI2.class, AbstractKromedesDoorAI2.class,
			"forbidden_book_repository_door");
		assertNpc(TortureChamberDoorAI2.class, AbstractKromedesDoorAI2.class, "torture_chamber_door");
		assertNpc(BedRoomDoorAI2.class, AbstractKromedesDoorAI2.class, "bed_room_door");
	}

	@Test
	void captivesKeepTheirRegistrationNames() {
		assertNpc(TorturedCaptiveAI2.class, AbstractKromedesCaptiveAI2.class, "tortured_captive");
		assertNpc(TorturedPrisonerAI2.class, AbstractKromedesCaptiveAI2.class, "tortured_prisoner");
	}

	private static void assertNpc(Class<?> type, Class<?> expectedParent, String registrationName) {
		assertEquals(expectedParent, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
	}
}
