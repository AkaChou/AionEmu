package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.AbstractProximitySpawnAI2.ProximitySpawn;
import com.aionemu.gameserver.ai.instance.abyssalSplinter.DayshadeAI2;
import com.aionemu.gameserver.ai.instance.abyssalSplinter.UnstableDayshadeAI2;
import com.aionemu.gameserver.ai.instance.archivesOfEternity.ArchivesTeleporterAI2;
import com.aionemu.gameserver.ai.instance.cradleOfEternity.CoreOfKnowledgeBindPointAI2;
import com.aionemu.gameserver.ai.instance.cradleOfEternity.GardenTempleBindPointAI2;
import com.aionemu.gameserver.ai.instance.cradleOfEternity.LibraryGapBindPointAI2;
import com.aionemu.gameserver.ai.instance.cradleOfEternity.WalkingPathBindPointAI2;
import com.aionemu.gameserver.ai.instance.fissureOfOblivion.FallenOrkiaFortressTeleportStoneAI2;
import com.aionemu.gameserver.ai.instance.fissureOfOblivion.FissureOfOblivionBindPointAI2;
import com.aionemu.gameserver.ai.instance.fissureOfOblivion.OrkiaObservatoryTeleportStoneAI2;
import com.aionemu.gameserver.ai.instance.fissureOfOblivion.OrkiaSpireTeleportStoneAI2;
import com.aionemu.gameserver.ai.instance.kromedesTrial.BloodWingAI2;
import com.aionemu.gameserver.ai.instance.sealedArgentManor.CelestialObservationChamberPassageAI2;
import com.aionemu.gameserver.ai.instance.trialsOfEternity.ActivatedKiskAAI2;
import com.aionemu.gameserver.ai.instance.trialsOfEternity.ActivatedKiskBAI2;
import com.aionemu.gameserver.ai.instance.trialsOfEternity.ActivatedKiskCAI2;
import com.aionemu.gameserver.ai.instance.trialsOfEternity.ActivatedKiskDAI2;
import com.aionemu.gameserver.ai.instance.trialsOfEternity.ActivatedKiskEAI2;
import com.aionemu.gameserver.ai.worlds.panesterra.DistrictGroupTeleportAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 核对接近触发和传送点 AI 的注册名、触发距离、公告及替换 NPC 配置。
 * Verifies registration names, trigger ranges, notices and replacement NPCs for proximity trigger and teleport AIs.
 */
class ProximityTriggerAiTest {

	private static final int ACTIVATED_NPC_ID = 281446;

	private static final List<PortalConfig> PORTALS = List.of(
		new PortalConfig(CoreOfKnowledgeBindPointAI2.class, "Core_Of_Knowledge_Bind_Point", 10,
			List.of(owned(ACTIVATED_NPC_ID), owned(730844)), SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_14, null),
		new PortalConfig(GardenTempleBindPointAI2.class, "Garden_Temple_Bind_Point", 10,
			List.of(owned(ACTIVATED_NPC_ID), owned(834043)), SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_12, null),
		new PortalConfig(LibraryGapBindPointAI2.class, "Library_Gap_Bind_Point", 10,
			List.of(owned(ACTIVATED_NPC_ID), owned(834044)), SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_13, null),
		new PortalConfig(WalkingPathBindPointAI2.class, "Walking_Path_Bind_Point", 10,
			List.of(owned(ACTIVATED_NPC_ID), owned(806037)), SM_SYSTEM_MESSAGE.STR_IDEternity_02_SYSTEM_MSG_11, null),
		new PortalConfig(FallenOrkiaFortressTeleportStoneAI2.class, "Fallen_Orkia_Fortress_Teleport_Stone", 10,
			fixedPair(834189, 58, 594.41882f, 564.05542f, 352.56454f),
			SM_SYSTEM_MESSAGE.STR_MSG_IDTransform_SavePoint_02, null),
		new PortalConfig(FissureOfOblivionBindPointAI2.class, "Fissure_Of_Oblivion_Bind_Point", 10,
			fixedPair(730845, 56, 404.32239f, 513.28625f, 342.31073f), null, null),
		new PortalConfig(OrkiaObservatoryTeleportStoneAI2.class, "OAFOSTS", 10,
			fixedPair(834188, 54, 855.54144f, 465.55255f, 351.57367f),
			SM_SYSTEM_MESSAGE.STR_MSG_IDTransform_SavePoint_01, null),
		new PortalConfig(OrkiaSpireTeleportStoneAI2.class, "Orkia_Spire_Teleport_Stone", 10,
			fixedPair(834190, 55, 522.48053f, 573.51971f, 321.80389f),
			SM_SYSTEM_MESSAGE.STR_MSG_IDTransform_SavePoint_03, null),
		new PortalConfig(ActivatedKiskAAI2.class, "IDEternity_03_A_Save_Point", 15,
			List.of(owned(ACTIVATED_NPC_ID), owned(731731)), null,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_03_teleporter_1),
		new PortalConfig(ActivatedKiskBAI2.class, "IDEternity_03_B_Save_Point", 15,
			List.of(owned(ACTIVATED_NPC_ID), owned(731732)), null,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_03_teleporter_2),
		new PortalConfig(ActivatedKiskCAI2.class, "IDEternity_03_C_Save_Point", 15,
			List.of(owned(ACTIVATED_NPC_ID), owned(731733)), null,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_03_teleporter_3),
		new PortalConfig(ActivatedKiskDAI2.class, "IDEternity_03_D_Save_Point", 15,
			List.of(owned(ACTIVATED_NPC_ID), owned(731734)), null,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_03_teleporter_4),
		new PortalConfig(ActivatedKiskEAI2.class, "IDEternity_03_E_Save_Point", 15,
			List.of(owned(ACTIVATED_NPC_ID), owned(731735)), null,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_03_teleporter_5));

	@Test
	void portalsKeepTheirRegistrationRangeNoticesAndReplacementNpcs() throws ReflectiveOperationException {
		for (PortalConfig config : PORTALS) {
			AbstractProximitySpawnAI2 portal = config.type().getDeclaredConstructor().newInstance();
			assertSame(AbstractProximitySpawnAI2.class, config.type().getSuperclass());
			assertEquals(config.registrationName(), config.type().getAnnotation(AIName.class).value());
			assertEquals(config.range(), portal.activationRange());
			assertEquals(config.spawns(), portal.activationSpawns());
			assertSame(config.spawnMessage(), portal.spawnMessage());
			assertSame(config.activationMessage(), portal.activationMessage());
			assertFalse(portal.isMoveSupported());
		}
	}

	@Test
	void archivesTeleporterRandomlySelectsOneOfFourTeleporters() throws ReflectiveOperationException {
		AbstractProximitySpawnAI2 portal = ArchivesTeleporterAI2.class.getDeclaredConstructor().newInstance();
		assertSame(AbstractProximitySpawnAI2.class, ArchivesTeleporterAI2.class.getSuperclass());
		assertEquals("IDEternity01Teleporter", ArchivesTeleporterAI2.class.getAnnotation(AIName.class).value());
		assertEquals(10f, portal.activationRange());
		for (int attempt = 0; attempt < 20; attempt++) {
			List<ProximitySpawn> spawns = portal.activationSpawns();
			assertEquals(2, spawns.size());
			assertEquals(owned(ACTIVATED_NPC_ID), spawns.get(0));
			ProximitySpawn teleporter = spawns.get(1);
			assertTrue(teleporter.atOwner());
			assertTrue(teleporter.npcId() >= 731809 && teleporter.npcId() <= 731812);
		}
	}

	@Test
	void nonPortalTriggersKeepTheirRangesAndRegistrations() throws ReflectiveOperationException {
		assertTrigger(CelestialObservationChamberPassageAI2.class, "Celestial_Observation_Chamber_Passage", 15);
		assertTrigger(BloodWingAI2.class, "blood_wing", 15);
		assertTrigger(DistrictGroupTeleportAI2.class, "teleport_district", 5);
		assertTrigger(DayshadeAI2.class, "Dayshade", 30);
		assertTrigger(UnstableDayshadeAI2.class, "Unstable_Dayshade", 30);
	}

	private static void assertTrigger(Class<? extends AbstractProximityTriggerAI2> type, String registrationName,
		float range) throws ReflectiveOperationException {
		AbstractProximityTriggerAI2 trigger = type.getDeclaredConstructor().newInstance();
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		assertEquals(range, trigger.activationRange());
		assertFalse(trigger.isMoveSupported());
	}

	private static ProximitySpawn owned(int npcId) {
		return new ProximitySpawn(npcId, true, 0, 0, 0, (byte) 0, 0);
	}

	private static List<ProximitySpawn> fixedPair(int markerNpcId, int markerEntityId, float x, float y, float z) {
		return List.of(
			new ProximitySpawn(ACTIVATED_NPC_ID, false, x, y, z, (byte) 0, 0),
			new ProximitySpawn(markerNpcId, false, x, y, z, (byte) 0, markerEntityId));
	}

	private record PortalConfig(Class<? extends AbstractProximitySpawnAI2> type, String registrationName, float range,
		List<ProximitySpawn> spawns, SM_SYSTEM_MESSAGE spawnMessage, SM_SYSTEM_MESSAGE activationMessage) {
	}
}
