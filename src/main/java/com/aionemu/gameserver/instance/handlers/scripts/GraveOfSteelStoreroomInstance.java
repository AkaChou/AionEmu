package com.aionemu.gameserver.instance.handlers.scripts;

import java.util.List;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 钢之墓储藏室副本事件处理器。
 * Instance event handler for Grave Of Steel Storeroom.
 *
 * @author Encom
 */
@InstanceID(300120000)
public class GraveOfSteelStoreroomInstance extends AbstractStoreroomInstance {
	private static final List<Integer> TREASURER_NPC_IDS = List.of(215173, 215174, 215175, 215176);
	private static final List<Integer> ESCAPE_DOOR_IDS =
		List.of(11, 15, 17, 18, 19, 20, 28, 74, 76, 79, 80);
	private static final List<GateNpc> GATE_NPCS = List.of(
		new GateNpc(215147, 731580),
		new GateNpc(215159, 700545),
		new GateNpc(215172, 700546),
		new GateNpc(215177, 700547));
	private static final List<Integer> REMOVED_ITEM_IDS =
		List.of(185000061, 185000062, 185000063, 185000064, 185000065);

	@Override
	protected StoreroomProfile profile() {
		return new StoreroomProfile(TREASURER_NPC_IDS,
			new BossAppearance(215178, "<Weakened Kysis Duke> appear!!!"),
			new BossAppearance(215179, "<Awakened Kysis Duke> appear!!!"),
			new KeyRewards(185000061, 185000062, 185000063, 185000065), 215414,
			"KYSIS_ARTIFACT_CONTROL_ROOM_300120000",
			"Use <Kysis Chamber Artifact> to receive a skill", ESCAPE_DOOR_IDS, GATE_NPCS,
			REMOVED_ITEM_IDS);
	}
}
