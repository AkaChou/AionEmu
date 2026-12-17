package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 欧比斯碎片副本事件处理器。
 * Instance event handler for Abyssal Splinter.
 */
@InstanceID(300220000)
public class AbyssalSplinterInstance extends AbstractAbyssalSplinterInstance {
	private static final EncounterNpcIds ENCOUNTER_NPC_IDS =
		new EncounterNpcIds(216945, 216948, 216949, 216950, 216951, 216952, 216960, 281909);
	private static final TreasureBoxIds TREASURE_BOX_IDS =
		new TreasureBoxIds(700934, 700936, 700935, 700860, 700937, 700938);
	private static final SplinterProfile PROFILE = new SplinterProfile(ENCOUNTER_NPC_IDS, TREASURE_BOX_IDS,
		PazuzuTreasureOrder.GENESIS_FIRST, true);

	/**
	 * {@inheritDoc}
	 */
	@Override
	protected SplinterProfile profile() {
		return PROFILE;
	}
}
