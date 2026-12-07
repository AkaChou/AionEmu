package com.aionemu.gameserver.instance.handlers.scripts;

import java.util.List;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 根之岛储藏室副本事件处理器。
 * Instance event handler for Isle Of Roots Storeroom.
 *
 * @author Encom
 */
@InstanceID(300140000)
public class IsleOfRootsStoreroomInstance extends AbstractStoreroomInstance {
	private static final List<Integer> TREASURER_NPC_IDS = List.of(215130, 215131, 215132, 215133);
	private static final List<Integer> ESCAPE_DOOR_IDS =
		List.of(11, 15, 17, 18, 19, 20, 28, 74, 76, 79, 80);
	private static final List<GateNpc> GATE_NPCS = List.of(
		new GateNpc(215104, 731580),
		new GateNpc(215116, 700545),
		new GateNpc(215128, 700546),
		new GateNpc(215134, 700547));
	private static final List<Integer> REMOVED_ITEM_IDS =
		List.of(185000056, 185000057, 185000058, 185000059, 185000060);

	@Override
	protected StoreroomProfile profile() {
		return new StoreroomProfile(TREASURER_NPC_IDS,
			new BossAppearance(215135, "<Weakened Krotan Lord> appear!!!"),
			new BossAppearance(215136, "<Awakened Krotan Lord> appear!!!"),
			new KeyRewards(185000056, 185000057, 185000058, 185000060), 215413,
			"KROTAN_ARTIFACT_CONTROL_ROOM_300140000",
			"Use <Krotan Chamber Artifact> to receive a skill", ESCAPE_DOOR_IDS, GATE_NPCS,
			REMOVED_ITEM_IDS);
	}
}
