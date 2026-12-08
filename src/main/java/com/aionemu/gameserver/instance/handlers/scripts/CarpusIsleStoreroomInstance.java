package com.aionemu.gameserver.instance.handlers.scripts;

import java.util.List;
import java.util.Set;

import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.utils3d.Point3D;

/**
 * 卡普斯岛储藏室副本事件处理器。
 * Instance event handler for Carpus Isle Storeroom.
 *
 * @author Encom
 */
@InstanceID(300050000)
public class CarpusIsleStoreroomInstance extends AbstractRingStartedStoreroomInstance {
	private static final int GOLDEN_ABYSS_KEY_ID = 185000033;
	private static final int JEWELED_ABYSS_KEY_ID = 185000034;
	private static final int MAGIC_ABYSS_KEY_ID = 185000035;

	@Override
	protected String flyingRingName() {
		return "CARPUS_ISLE_STOREROOM";
	}

	@Override
	protected RingDefinition flyingRing() {
		return new RingDefinition("CARPUS_ISLE_STOREROOM",
			new Point3D(479.24, 572.57, 202.72),
			new Point3D(477.95, 567.64, 212.9),
			new Point3D(477.97, 563.35, 202.12), 10);
	}

	@Override
	protected List<ChestSpawn> treasureChests() {
		return List.of(
			new ChestSpawn(700475, 524.4908f, 706.2591f, 191.8985f, (byte) 90),
			new ChestSpawn(700476, 522.22754f, 421.55646f, 199.75935f, (byte) 29),
			new ChestSpawn(700477, 671.581f, 565.1735f, 206.14534f, (byte) 60));
	}

	@Override
	protected List<GuardKeyDrop> guardKeyDrops() {
		return List.of(
			new GuardKeyDrop(Set.of(214762), GOLDEN_ABYSS_KEY_ID),
			new GuardKeyDrop(Set.of(214766), JEWELED_ABYSS_KEY_ID),
			new GuardKeyDrop(Set.of(215444), MAGIC_ABYSS_KEY_ID));
	}

	@Override
	protected List<Integer> removedKeyItemIds() {
		return List.of(GOLDEN_ABYSS_KEY_ID, JEWELED_ABYSS_KEY_ID, MAGIC_ABYSS_KEY_ID);
	}
}
