package com.aionemu.gameserver.ai.instance.evergaleCanyon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai.instance.evergaleCanyon.AbstractEvergaleTeleportAI2.NodeState;
import com.aionemu.gameserver.ai.instance.evergaleCanyon.AbstractEvergaleTeleportAI2.TeleportDestination;
import com.aionemu.gameserver.ai.instance.evergaleCanyon.AbstractEvergaleTeleportAI2.TeleportNode;
import com.aionemu.gameserver.ai.instance.evergaleCanyon.AbstractEvergaleTeleportAI2.TeleportSite;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 核对常青峡谷十二个传送节点的注册名、配置表、交互方式与传送目的地。
 * Verifies registration names, configuration table, interaction style and destinations for all twelve
 * Evergale Canyon teleport nodes.
 */
class EvergaleTeleportAiTest {

	private static final List<NodeConfig> NODES = List.of(
		node(EvergaleTeleportB3NeutralAI2.class, "IDEternity_W_Tele_B3_To_OP_Up", NodeState.NEUTRAL,
			EvergaleTeleportSites.B3, false),
		node(EvergaleTeleportB3ElyosAI2.class, "IDEternity_W_Tele_B3_To_OP_L_Up", NodeState.ELYOS,
			EvergaleTeleportSites.B3, true),
		node(EvergaleTeleportB3AsmodianAI2.class, "IDEternity_W_Tele_B3_To_OP_D_Up", NodeState.ASMODIANS,
			EvergaleTeleportSites.B3, true),
		node(EvergaleTeleportENeutralAI2.class, "IDEternity_W_Tele_E_To_OP_Up", NodeState.NEUTRAL,
			EvergaleTeleportSites.E, false),
		node(EvergaleTeleportEElyosAI2.class, "IDEternity_W_Tele_E_To_OP_L_Up", NodeState.ELYOS,
			EvergaleTeleportSites.E, true),
		node(EvergaleTeleportEAsmodianAI2.class, "IDEternity_W_Tele_E_To_OP_D_Up", NodeState.ASMODIANS,
			EvergaleTeleportSites.E, true),
		node(EvergaleTeleportGNeutralAI2.class, "IDEternity_W_Tele_G_To_OP_Up", NodeState.NEUTRAL,
			EvergaleTeleportSites.G, false),
		node(EvergaleTeleportGElyosAI2.class, "IDEternity_W_Tele_G_To_OP_L_Up", NodeState.ELYOS,
			EvergaleTeleportSites.G, true),
		node(EvergaleTeleportGAsmodianAI2.class, "IDEternity_W_Tele_G_To_OP_D_Up", NodeState.ASMODIANS,
			EvergaleTeleportSites.G, true),
		node(EvergaleTeleportINeutralAI2.class, "IDEternity_W_Tele_I_To_OP_Up", NodeState.NEUTRAL,
			EvergaleTeleportSites.I, false),
		node(EvergaleTeleportIElyosAI2.class, "IDEternity_W_Tele_I_To_OP_L_Up", NodeState.ELYOS,
			EvergaleTeleportSites.I, true),
		node(EvergaleTeleportIAsmodianAI2.class, "IDEternity_W_Tele_I_To_OP_D_Up", NodeState.ASMODIANS,
			EvergaleTeleportSites.I, true));

	@Test
	void nodesKeepTheirRegistrationStateAndInteractionStyle() throws ReflectiveOperationException {
		for (NodeConfig config : NODES) {
			AbstractEvergaleTeleportAI2 node = config.type().getDeclaredConstructor().newInstance();
			assertSame(AbstractEvergaleTeleportAI2.class, config.type().getSuperclass());
			assertEquals(config.registrationName(), config.type().getAnnotation(AIName.class).value());
			assertEquals(config.state(), invoke(node, "nodeState"));
			assertSame(config.site(), invoke(node, "teleportSite"));
			assertEquals(config.actionItemDialog(), node.usesActionItemDialog());
			assertFalse(node.isMoveSupported());
		}
		assertTrue(new ActionItemNpcAI2().usesActionItemDialog());
	}

	@Test
	void sitesKeepTheirNpcsCoordinatesAndMessages() {
		assertSite(EvergaleTeleportSites.B3, 835278, 323, 835290, 327,
			746.86560f, 850.73126f, 347.88959f, 257,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_09,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_01,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_02);
		assertSite(EvergaleTeleportSites.E, 835279, 302, 835291, 303,
			451.62146f, 1079.1924f, 347.28760f, 258,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_10,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_03,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_04);
		assertSite(EvergaleTeleportSites.G, 835277, 306, 835289, 319,
			719.26935f, 396.20844f, 305.75839f, 256,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_12,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_07,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_08);
		assertSite(EvergaleTeleportSites.I, 835280, 300, 835292, 298,
			1035.4257f, 1065.4717f, 350.2265f, 56,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_11,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_05,
			SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_06);
	}

	@Test
	void nodeSelectionUsesTheRequestedFactionSlot() {
		for (TeleportSite site : List.of(EvergaleTeleportSites.B3, EvergaleTeleportSites.E,
			EvergaleTeleportSites.G, EvergaleTeleportSites.I)) {
			assertSame(site.elyos(), AbstractEvergaleTeleportAI2.nodeFor(site, NodeState.ELYOS));
			assertSame(site.asmodian(), AbstractEvergaleTeleportAI2.nodeFor(site, NodeState.ASMODIANS));
		}
	}

	@Test
	void destinationsKeepTheirWorldCoordinatesAndHeadings() throws ReflectiveOperationException {
		assertDestination(AbstractEvergaleTeleportAI2.class.getDeclaredField("ELYOS_DESTINATION"),
			428.87717f, 752.3248f, (byte) 114);
		assertDestination(AbstractEvergaleTeleportAI2.class.getDeclaredField("ASMODIAN_DESTINATION"),
			1067.8562f, 752.53455f, (byte) 60);
		Field range = AbstractEvergaleTeleportAI2.class.getDeclaredField("ACTIVATION_RANGE");
		range.setAccessible(true);
		assertEquals(10.0f, range.get(null));
		Field heading = AbstractEvergaleTeleportAI2.class.getDeclaredField("SPAWN_HEADING");
		heading.setAccessible(true);
		assertEquals((byte) 0, heading.get(null));
	}

	private static void assertSite(TeleportSite site, int elyosNpcId, int elyosMarkerEntityId, int asmodianNpcId,
		int asmodianMarkerEntityId, float x, float y, float z, int npcEntityId, SM_SYSTEM_MESSAGE spawnMessage,
		SM_SYSTEM_MESSAGE elyosMessage, SM_SYSTEM_MESSAGE asmodianMessage) {
		assertEquals(new TeleportNode(elyosNpcId, 835453, elyosMarkerEntityId), site.elyos());
		assertEquals(new TeleportNode(asmodianNpcId, 835454, asmodianMarkerEntityId), site.asmodian());
		assertEquals(x, site.x());
		assertEquals(y, site.y());
		assertEquals(z, site.z());
		assertEquals(npcEntityId, site.npcEntityId());
		assertSame(spawnMessage, site.spawnMessage());
		assertSame(elyosMessage, site.elyosActivationMessage());
		assertSame(asmodianMessage, site.asmodianActivationMessage());
	}

	private static void assertDestination(Field field, float x, float y, byte heading)
		throws IllegalAccessException {
		field.setAccessible(true);
		TeleportDestination destination = (TeleportDestination) field.get(null);
		assertEquals(302350000, destination.worldId());
		assertEquals(x, destination.x());
		assertEquals(y, destination.y());
		assertEquals(336.36725f, destination.z());
		assertEquals(heading, destination.heading());
	}

	private static Object invoke(AbstractEvergaleTeleportAI2 node, String methodName)
		throws ReflectiveOperationException {
		var method = AbstractEvergaleTeleportAI2.class.getDeclaredMethod(methodName);
		method.setAccessible(true);
		return method.invoke(node);
	}

	private static NodeConfig node(Class<? extends AbstractEvergaleTeleportAI2> type, String registrationName,
		NodeState state, TeleportSite site, boolean actionItemDialog) {
		return new NodeConfig(type, registrationName, state, site, actionItemDialog);
	}

	private record NodeConfig(Class<? extends AbstractEvergaleTeleportAI2> type, String registrationName,
		NodeState state, TeleportSite site, boolean actionItemDialog) {
	}
}
