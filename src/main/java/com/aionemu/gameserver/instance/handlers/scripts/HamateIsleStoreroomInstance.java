package com.aionemu.gameserver.instance.handlers.scripts;

import java.util.List;
import java.util.Set;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.utils3d.Point3D;

/**
 * 哈马特岛储藏室副本事件处理器。
 * Instance event handler for Hamate Isle Storeroom.
 *
 * @author Encom
 */
@InstanceID(300070000)
public class HamateIsleStoreroomInstance extends AbstractRingStartedStoreroomInstance {
	private static final int GOLDEN_RUINS_OF_ROAH_KEY_ID = 185000036;
	private static final int JEWELED_RUINS_OF_ROAH_KEY_ID = 185000037;
	private static final int MAGIC_RUINS_OF_ROAH_KEY_ID = 185000038;

	@Override
	protected String flyingRingName() {
		return "HAMATE_ISLE_STOREROOM";
	}

	@Override
	protected RingDefinition flyingRing() {
		return new RingDefinition("HAMATE_ISLE_STOREROOM",
			new Point3D(501.77, 409.53, 94.12),
			new Point3D(503.93, 409.65, 98.9),
			new Point3D(506.26, 409.7, 94.15), 10);
	}

	@Override
	protected List<ChestSpawn> treasureChests() {
		return List.of(
			new ChestSpawn(700472, 377.06046f, 512.4419f, 102.618126f, (byte) 114),
			new ChestSpawn(700473, 628.6996f, 451.98642f, 102.63267f, (byte) 48),
			new ChestSpawn(700474, 503.7779f, 630.8419f, 104.54881f, (byte) 90));
	}

	@Override
	protected List<GuardKeyDrop> guardKeyDrops() {
		return List.of(
			new GuardKeyDrop(Set.of(214780, 214781), GOLDEN_RUINS_OF_ROAH_KEY_ID),
			new GuardKeyDrop(Set.of(214782, 214784), JEWELED_RUINS_OF_ROAH_KEY_ID),
			new GuardKeyDrop(Set.of(215449, 215450), MAGIC_RUINS_OF_ROAH_KEY_ID));
	}

	@Override
	protected List<Integer> removedKeyItemIds() {
		return List.of(GOLDEN_RUINS_OF_ROAH_KEY_ID, JEWELED_RUINS_OF_ROAH_KEY_ID, MAGIC_RUINS_OF_ROAH_KEY_ID);
	}

	@Override
	protected void spawnGuards() {
		switch (Rnd.get(1, 2)) {
			case 1:
				spawn(214780, 381.35986f, 510.61307f, 102.618126f, (byte) 111); //Dakaer Diabolist.
			break;
			case 2:
				spawn(214781, 381.35986f, 510.61307f, 102.618126f, (byte) 111); //Dakaer Bloodmender.
			break;
		} switch (Rnd.get(1, 2)) {
			case 1:
				spawn(214782, 625.4933f, 455.0907f, 102.63267f, (byte) 47); //Dakaer Adjutant.
			break;
			case 2:
				spawn(214784, 625.4933f, 455.0907f, 102.63267f, (byte) 47); //Dakaer Physician.
			break;
		} switch (Rnd.get(1, 2)) {
			case 1:
				spawn(215449, 503.947f, 623.82227f, 103.695724f, (byte) 90); //Relic Protector Kael.
			break;
			case 2:
				spawn(215450, 503.947f, 623.82227f, 103.695724f, (byte) 90); //Ebonlord Vasana.
			break;
		}
	}
}
