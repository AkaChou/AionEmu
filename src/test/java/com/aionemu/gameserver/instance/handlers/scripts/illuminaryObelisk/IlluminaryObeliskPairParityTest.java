package com.aionemu.gameserver.instance.handlers.scripts.illuminaryObelisk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 锁定两种模式共享完全相同的区域与波次几何。
 * Locks the identical area and wave geometry shared by both modes.
 */
class IlluminaryObeliskPairParityTest {

	@Test
	void bothModesShareTheSameAreaGeometry() {
		List<AbstractIlluminaryObeliskInstance.ShieldArea> normal = new IlluminaryObeliskInstance().shieldAreas();
		List<AbstractIlluminaryObeliskInstance.ShieldArea> infernal =
			new Infernal_IlluminaryObeliskInstance().shieldAreas();

		assertEquals(normal, infernal);
		assertEquals(4, normal.size());
	}

	@Test
	void onlyTemplatesAndTwoMessagesDiffer() {
		AbstractIlluminaryObeliskInstance.ObeliskVariant normal = new IlluminaryObeliskInstance().variant();
		AbstractIlluminaryObeliskInstance.ObeliskVariant infernal =
			new Infernal_IlluminaryObeliskInstance().variant();

		assertNotEquals(normal.mobWaveBase(), infernal.mobWaveBase());
		assertNotEquals(normal.bossNpcId(), infernal.bossNpcId());
		assertNotEquals(normal.shieldCollapsedMessageId(), infernal.shieldCollapsedMessageId());
		assertNotEquals(normal.teleporterDestroyedMessageId(), infernal.teleporterDestroyedMessageId());
		assertEquals(1000, infernal.mobWaveBase() - normal.mobWaveBase());
	}
}
