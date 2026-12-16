package com.aionemu.gameserver.ai.worlds.reshanta.abyssLanding;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对阿比斯降临守护圣所图标的多别名注册和共享行为。
 * Verifies multi-alias registration and shared behavior for the Abyss Landing protection icon.
 */
class AbyssLandingProtectionIconAiTest {

	@Test
	void protectionIconKeepsBothFactionRegistrations() {
		AIName registration = AbyssLandingProtectionIconAI2.class.getAnnotation(AIName.class);
		assertEquals("harbinger_protection_icon, redemption_protection_icon", registration.value());
		assertEquals(AggressiveNpcAI2.class, AbyssLandingProtectionIconAI2.class.getSuperclass());
		assertFalse(new AbyssLandingProtectionIconAI2().isMoveSupported());
	}
}
