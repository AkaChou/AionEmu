package com.aionemu.gameserver.instance.handlers.scripts.illuminaryObelisk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 锁定辉耀方尖碑两种模式及共享区域数据。
 * Locks the two Illuminary Obelisk modes and their shared area data.
 */
class IlluminaryObeliskInstanceDataTest {

	@Test
	void normalModeUsesRetailTemplates() {
		AbstractIlluminaryObeliskInstance.ObeliskVariant variant = new IlluminaryObeliskInstance().variant();

		assertEquals(233720, variant.mobWaveBase());
		assertEquals(233740, variant.bossNpcId());
		assertEquals(1402236, variant.shieldCollapsedMessageId());
		assertEquals(1402212, variant.teleporterDestroyedMessageId());
	}

	@Test
	void infernalModeUsesRetailTemplates() {
		AbstractIlluminaryObeliskInstance.ObeliskVariant variant =
			new Infernal_IlluminaryObeliskInstance().variant();

		assertEquals(234720, variant.mobWaveBase());
		assertEquals(234686, variant.bossNpcId());
		assertEquals(1402424, variant.shieldCollapsedMessageId());
		assertEquals(1402429, variant.teleporterDestroyedMessageId());
	}

	@Test
	void areasAreOrderedEastWestSouthNorth() {
		List<AbstractIlluminaryObeliskInstance.ShieldArea> areas = new IlluminaryObeliskInstance().shieldAreas();

		assertEquals(4, areas.size());
		assertEquals(List.of(702010, 702011, 702012, 702013),
			areas.stream().map(AbstractIlluminaryObeliskInstance.ShieldArea::generatorNpcId).toList());
		assertEquals(List.of(702014, 702015, 702016, 702017),
			areas.stream().map(AbstractIlluminaryObeliskInstance.ShieldArea::gateNpcId).toList());
		assertEquals(List.of(1402224, 1402225, 1402226, 1402227),
			areas.stream().map(AbstractIlluminaryObeliskInstance.ShieldArea::gateMessageId).toList());
		assertTrue(areas.stream().allMatch(area -> area.chargeNpcIds().size() == 3));
		assertTrue(areas.stream().allMatch(area -> area.waveSpawns().size() == 5));
	}
}
