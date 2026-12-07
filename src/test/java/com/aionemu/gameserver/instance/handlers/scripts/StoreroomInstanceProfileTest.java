package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Modifier;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.instance.handlers.scripts.AbstractStoreroomInstance.BossAppearance;
import com.aionemu.gameserver.instance.handlers.scripts.AbstractStoreroomInstance.KeyRewards;
import com.aionemu.gameserver.instance.handlers.scripts.AbstractStoreroomInstance.StoreroomProfile;

/**
 * 核对三张储藏室地图的注册与专属配置。
 * Verifies registration and map-specific configuration for the three storeroom maps.
 */
class StoreroomInstanceProfileTest {
	@Test
	void concreteHandlersKeepTheirInstanceIds() {
		assertEquals(300120000, GraveOfSteelStoreroomInstance.class.getAnnotation(InstanceID.class).value());
		assertEquals(300130000, TwilightBattlefieldStoreroomInstance.class.getAnnotation(InstanceID.class).value());
		assertEquals(300140000, IsleOfRootsStoreroomInstance.class.getAnnotation(InstanceID.class).value());
	}

	@Test
	void sharedBaseIsAbstractAndNotRegistered() {
		assertTrue(Modifier.isAbstract(AbstractStoreroomInstance.class.getModifiers()));
		assertNull(AbstractStoreroomInstance.class.getAnnotation(InstanceID.class));
	}

	@Test
	void profilesKeepTheirArtifactsKeysAndDoors() {
		StoreroomProfile grave = new GraveOfSteelStoreroomInstance().profile();
		assertEquals(215414, grave.artifactNpcId());
		assertEquals(new KeyRewards(185000061, 185000062, 185000063, 185000065), grave.keyRewards());
		assertEquals(List.of(11, 15, 17, 18, 19, 20, 28, 74, 76, 79, 80), grave.escapeDoorIds());

		StoreroomProfile twilight = new TwilightBattlefieldStoreroomInstance().profile();
		assertEquals(215415, twilight.artifactNpcId());
		assertEquals(new KeyRewards(185000066, 185000067, 185000068, 185000070), twilight.keyRewards());
		assertEquals(List.of(2, 3, 5, 6, 17, 18, 28, 74, 76, 79, 80), twilight.escapeDoorIds());

		StoreroomProfile isle = new IsleOfRootsStoreroomInstance().profile();
		assertEquals(215413, isle.artifactNpcId());
		assertEquals(new KeyRewards(185000056, 185000057, 185000058, 185000060), isle.keyRewards());
		assertEquals(List.of(11, 15, 17, 18, 19, 20, 28, 74, 76, 79, 80), isle.escapeDoorIds());
	}

	@Test
	void profilesKeepTheirBossesAndRemovedItems() {
		StoreroomProfile grave = new GraveOfSteelStoreroomInstance().profile();
		assertEquals(new BossAppearance(215178, "<Weakened Kysis Duke> appear!!!"), grave.weakenedBoss());
		assertEquals(new BossAppearance(215179, "<Awakened Kysis Duke> appear!!!"), grave.awakenedBoss());
		assertEquals(List.of(185000061, 185000062, 185000063, 185000064, 185000065),
			grave.removedItemIds());

		StoreroomProfile twilight = new TwilightBattlefieldStoreroomInstance().profile();
		assertEquals(new BossAppearance(215221, "<Weakened Miren Prince> appear!!!"), twilight.weakenedBoss());
		assertEquals(new BossAppearance(215222, "<Awakened Miren Prince> appear!!!"), twilight.awakenedBoss());
		assertEquals(List.of(185000066, 185000067, 185000068, 185000069, 185000070),
			twilight.removedItemIds());

		StoreroomProfile isle = new IsleOfRootsStoreroomInstance().profile();
		assertEquals(new BossAppearance(215135, "<Weakened Krotan Lord> appear!!!"), isle.weakenedBoss());
		assertEquals(new BossAppearance(215136, "<Awakened Krotan Lord> appear!!!"), isle.awakenedBoss());
		assertEquals(List.of(185000056, 185000057, 185000058, 185000059, 185000060),
			isle.removedItemIds());
	}
}
