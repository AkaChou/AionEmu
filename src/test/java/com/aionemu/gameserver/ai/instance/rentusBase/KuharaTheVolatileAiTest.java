package com.aionemu.gameserver.ai.instance.rentusBase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对两种库哈拉的注册名、共用基类与死亡宝箱 NPC。
 * Verifies the registration names, shared base and death treasure-box NPCs of both Kuhara variants.
 */
class KuharaTheVolatileAiTest {

	@Test
	void variantsKeepTheirRegistrationAndTreasureBox() {
		KuharaTheVolatileAI2 standard = new KuharaTheVolatileAI2();
		InfernalKuharaTheVolatileAI2 infernal = new InfernalKuharaTheVolatileAI2();

		assertEquals(AbstractKuharaTheVolatileAI2.class, standard.getClass().getSuperclass());
		assertEquals(AbstractKuharaTheVolatileAI2.class, infernal.getClass().getSuperclass());
		assertEquals("kuhara_the_volatile", standard.getClass().getAnnotation(AIName.class).value());
		assertEquals("infernal_kuhara_the_volatile", infernal.getClass().getAnnotation(AIName.class).value());
		assertEquals(219215, standard.treasureBoxNpcId());
		assertEquals(236705, infernal.treasureBoxNpcId());
		assertTrue(standard.canThink());
		assertTrue(infernal.canThink());
	}
}
