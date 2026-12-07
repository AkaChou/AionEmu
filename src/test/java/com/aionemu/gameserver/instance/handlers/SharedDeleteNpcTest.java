package com.aionemu.gameserver.instance.handlers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 核对副本处理器统一复用按 NPC ID 删除的助手。
 * Verifies that instance handlers share the delete-by-id helper.
 */
class SharedDeleteNpcTest {
	private static final String SCRIPTS = "src/main/java/com/aionemu/gameserver/instance/handlers/scripts/";
	private static final List<String> DELETING_HANDLERS = List.of(
		"ArchivesOfEternityQInstance.java",
		"BastionOfSoulsInstance.java",
		"BeshmundirTempleInstance.java",
		"CradleOfEternityInstance.java",
		"DarkPoetaInstance.java",
		"DivineTowerInstanceD.java",
		"DivineTowerInstanceL.java",
		"DrakenspireDepthsInstance.java",
		"DrakenspireDepthsQInstance.java",
		"DraupnirCaveInstance.java",
		"ElementisForestInstance.java",
		"EngulfedOphidanBridgeInstance.java",
		"EsoterraceInstance.java",
		"EvergaleCanyonInstance.java",
		"FallenPoetaInstance.java",
		"GraveOfSteelStoreroomInstance.java",
		"InfinityShardInstance.java",
		"IronWallWarfrontInstance.java",
		"IsleOfRootsStoreroomInstance.java",
		"NightmareCircusInstance.java",
		"OccupiedRentusBaseInstance.java",
		"OphidanWarpathInstance.java",
		"PadmarashkaCaveInstance.java",
		"RentusBaseInstance.java",
		"SealedDanuarMysticariumInstance.java",
		"ShugoImperialTombInstance.java",
		"StonespearReachInstance.java",
		"TalocsHollowInstance.java",
		"TiamatStrongholdInstance.java",
		"TransidiumAnnexInstance.java",
		"TrialsOfEternityInstance.java",
		"TwilightBattlefieldStoreroomInstance.java",
		"crucible/CrucibleSpireInstance.java",
		"dredgionDefense/PandaemoniumInstance.java",
		"dredgionDefense/SanctumInstance.java",
		"event/EventDefenseInstance.java",
		"illuminaryObelisk/AbstractIlluminaryObeliskInstance.java");

	@Test
	void helperKeepsProtectedContract() throws NoSuchMethodException {
		Method helper = GeneralInstanceHandler.class.getDeclaredMethod("deleteNpc", int.class);

		assertTrue(Modifier.isProtected(helper.getModifiers()));
	}

	@Test
	void everyHandlerUsesTheSharedHelperWithoutPrivateCopies() throws IOException {
		for (String handler : DELETING_HANDLERS) {
			String sourcePath = SCRIPTS + handler;
			String source = Files.readString(Path.of(sourcePath));

			assertTrue(source.contains("deleteNpc("), sourcePath);
			assertFalse(source.contains("private void deleteNpc(int npcId)"), sourcePath);
		}
	}
}
