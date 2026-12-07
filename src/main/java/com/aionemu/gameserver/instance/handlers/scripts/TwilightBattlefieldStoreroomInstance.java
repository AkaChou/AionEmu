package com.aionemu.gameserver.instance.handlers.scripts;

import java.util.List;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 暮光战场储藏室副本事件处理器。
 * Instance event handler for Twilight Battlefield Storeroom.
 *
 * @author Encom
 */
@InstanceID(300130000)
public class TwilightBattlefieldStoreroomInstance extends AbstractStoreroomInstance {
	private static final List<Integer> TREASURER_NPC_IDS = List.of(215216, 215217, 215218, 215219);
	private static final List<Integer> ESCAPE_DOOR_IDS =
		List.of(2, 3, 5, 6, 17, 18, 28, 74, 76, 79, 80);
	private static final List<GateNpc> GATE_NPCS = List.of(
		new GateNpc(215189, 731580),
		new GateNpc(215200, 700545),
		new GateNpc(215214, 700546),
		new GateNpc(215220, 700547));
	private static final List<Integer> REMOVED_ITEM_IDS =
		List.of(185000066, 185000067, 185000068, 185000069, 185000070);

	@Override
	protected StoreroomProfile profile() {
		return new StoreroomProfile(TREASURER_NPC_IDS,
			new BossAppearance(215221, "<Weakened Miren Prince> appear!!!"),
			new BossAppearance(215222, "<Awakened Miren Prince> appear!!!"),
			new KeyRewards(185000066, 185000067, 185000068, 185000070), 215415,
			"MIREN_ARTIFACT_CONTROL_ROOM_300130000",
			"Use <Miren Chamber Artifact> to receive a skill", ESCAPE_DOOR_IDS, GATE_NPCS,
			REMOVED_ITEM_IDS);
	}
}
