package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * 锁定忘却之裂缝空气墙、唯一房间触发器和任务出口的生成与清理合同。
 * Locks the spawn and cleanup contracts for Fissure of Oblivion air walls, its single room trigger, and quest exit.
 */
class FissureOfOblivionInstanceTest {

	private static final Path INSTANCE_SOURCE = Path.of(
			"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/FissureOfOblivionInstance.java");
	private static final Path ABSTRACT_INSTANCE_SOURCE = Path.of(
			"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/AbstractFissureOfOblivionInstance.java");
	private static final Path OPPORTUNITY_INSTANCE_SOURCE = Path.of(
			"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/event/Opportunity_FissureOfOblivionInstance.java");
	private static final Path FIRST_ROOM_AI_SOURCE = Path.of(
			"src/main/java/com/aionemu/gameserver/ai/instance/fissureOfOblivion/TransformRoom01AI2.java");
	private static final Path FOURTH_ROOM_AI_SOURCE = Path.of(
			"src/main/java/com/aionemu/gameserver/ai/instance/fissureOfOblivion/TransformRoom04AI2.java");
	private static final Path ABSTRACT_ROOM_AI_SOURCE = Path.of(
			"src/main/java/com/aionemu/gameserver/ai/instance/fissureOfOblivion/AbstractTransformRoomAI2.java");
	private static final Path INSTANCE_SPAWNS = Path.of(
			"src/main/resources/aion/data/static_data/spawns/Instances/302100000_Fissure_Of_Oblivion.xml");
	private static final Path NPC_TEMPLATES = Path.of(
		"src/main/resources/aion/data/static_data/npcs");

	@Test
	void fourthMinionKillDeletesEveryFirstRoomAirWallController() throws Exception {
		String handleKill = methodBody(Files.readString(ABSTRACT_INSTANCE_SOURCE),
				"protected final void handleMonsterKill(int monsterLevel)");
		int firstStageStart = handleKill.indexOf("if (kills == 4)");
		assertTrue(firstStageStart >= 0, "the fourth minion kill must trigger the first-stage cleanup");
		String firstStage = blockBody(handleKill, firstStageStart);
		assertTrue(firstStage.contains("clearRoomController(245402);"),
				"the first stage must clear controller 245402");

		String clearController = methodBody(Files.readString(INSTANCE_SOURCE),
				"protected void clearRoomController(int controllerId)");
		int killControllers = clearController.indexOf("super.clearRoomController(controllerId);");
		int deleteControllers = clearController.indexOf("deleteNpcs(controllerId);");
		assertTrue(killControllers >= 0, "the override must kill controller 245402 through the base implementation");
		assertTrue(deleteControllers > killControllers, "every controller must be deleted after it is killed");
		assertTrue(handleKill.contains("else if (kills == 12)"),
				"the three room gates must keep their 4/8/12 progression");
	}

	@Test
	void firstRoomSpawnsTwoControllersAndCleanupDeletesBoth() throws Exception {
		String immediateSpawns = methodBody(Files.readString(FIRST_ROOM_AI_SOURCE), "immediateSpawns()");
		assertTrue(immediateSpawns.contains("new RoomSpawn(245402, 762.08215f, 514.16248f, 346.31735f, (byte) 0, 18)"));
		assertTrue(immediateSpawns.contains("new RoomSpawn(245402, 762.08215f, 514.16248f, 346.31735f, (byte) 0, 107)"));

		String clearController = methodBody(Files.readString(INSTANCE_SOURCE),
				"protected void clearRoomController(int controllerId)");
		assertTrue(clearController.contains("deleteNpcs(controllerId);"),
			"cleanup must delete every matching air-wall controller");
		String instanceSource = Files.readString(INSTANCE_SOURCE);
		assertFalse(instanceSource.contains("private void deleteNpcs(int npcId)"),
			"the handler must reuse the shared delete-by-template helper");
		assertFalse(instanceSource.contains("getNpc(controllerId)"),
			"cleanup must not stop after the first matching controller");
	}

	@Test
	void firstRoomKeepsOnlyTheRetailTransformationTrigger() throws Exception {
		NodeList spots = nodes(INSTANCE_SPAWNS,
				"/spawns/spawn_map[@map_id='302100000']/spawn[@npc_id='245396']/spot");
		assertEquals(1, spots.getLength(), "a second trigger can recreate the paired air walls after cleanup");

		Element spot = (Element) spots.item(0);
		assertEquals("745.604980", spot.getAttribute("x"));
		assertEquals("513.935608", spot.getAttribute("y"));
		assertEquals("340.437042", spot.getAttribute("z"));
	}

	@Test
	void bothMapsShareTheKillSettlementEntryPoint() throws Exception {
		String base = Files.readString(ABSTRACT_INSTANCE_SOURCE);
		String handleDeath = methodBody(base, "public final void onDie(Npc npc)");

		assertTrue(handleDeath.contains("isRegularKill(npcId)"));
		assertTrue(handleDeath.contains("isGuardKill(npcId)"));
		assertTrue(handleDeath.contains("awardKill(npc, points)"));
		assertFalse(Files.readString(INSTANCE_SOURCE).contains("public void onDie(Npc npc)"));
		assertFalse(Files.readString(OPPORTUNITY_INSTANCE_SOURCE).contains("public void onDie(Npc npc)"));
	}

	@Test
	void hiddenRoomControllersCannotInterceptBossAttacks() throws Exception {
		for (int npcId = 245402; npcId <= 245405; npcId++) {
			Element controller = npcTemplate(npcId);
			assertNotNull(controller, "hidden room controller " + npcId + " must have a template");
			assertEquals("NON_ATTACKABLE", controller.getAttribute("npc_type"),
					"hidden room controller " + npcId + " must not become a hostile client target");
		}

		for (int npcId = 244490; npcId <= 244494; npcId++) {
			Element boss = npcTemplate(npcId);
			assertNotNull(boss, "Shadow of Oblivion form " + npcId + " must have a template");
			assertEquals("ATTACKABLE", boss.getAttribute("npc_type"),
					"Shadow of Oblivion form " + npcId + " must remain attackable");
		}

		String roomSource = Files.readString(FOURTH_ROOM_AI_SOURCE);
		assertTrue(roomSource.contains("245405, 301.12494f, 513.34650f, 352.99631f, (byte) 0, 33"),
				"the fourth-room air-wall controller must still spawn");
		assertTrue(roomSource.contains("FIRST_LEVEL_NPC_ID = 244490"),
				"the attackable boss must still use the level-66 Shadow of Oblivion form");
		assertTrue(roomSource.contains("301.1525f, 512.97736f, 350.8281f"),
				"the attackable boss must still spawn at its original point");
		String abstractSource = Files.readString(ABSTRACT_ROOM_AI_SOURCE);
		String transform = methodBody(abstractSource, "private void transformRoom(int playerLevel)");
		assertTrue(transform.indexOf("spawnAll(immediateSpawns())") < transform.indexOf("delayedSpawns(playerLevel)"),
				"the attackable boss must spawn after the overlapping non-attackable controller");
	}

	private static NodeList nodes(Path path, String expression) throws Exception {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		try (InputStream input = Files.newInputStream(path)) {
			return (NodeList) XPathFactory.newInstance().newXPath().evaluate(expression,
					factory.newDocumentBuilder().parse(input), XPathConstants.NODESET);
		}
	}

	private static Element npcTemplate(int npcId) throws Exception {
		try (var paths = Files.list(NPC_TEMPLATES)) {
			for (Path path : paths.filter(file -> file.getFileName().toString()
				.matches("npc_template_\\d+_\\d+\\.xml")).sorted().toList()) {
				NodeList templates = nodes(path, "/npc_templates/npc_template[@npc_id='" + npcId + "']");
				if (templates.getLength() > 0) {
					return (Element) templates.item(0);
				}
			}
		}
		return null;
	}

	private static String methodBody(String source, String signature) {
		int signatureStart = source.indexOf(signature);
		assertTrue(signatureStart >= 0, signature + " must exist");
		return blockBody(source, signatureStart);
	}

	private static String blockBody(String source, int blockStart) {
		int bodyStart = source.indexOf('{', blockStart);
		assertTrue(bodyStart >= 0, "block must have a body");

		int depth = 0;
		for (int i = bodyStart; i < source.length(); i++) {
			char ch = source.charAt(i);
			if (ch == '{') {
				depth++;
			} else if (ch == '}') {
				depth--;
				if (depth == 0) {
					return source.substring(bodyStart + 1, i);
				}
			}
		}
		throw new AssertionError("block body was not closed");
	}
}
