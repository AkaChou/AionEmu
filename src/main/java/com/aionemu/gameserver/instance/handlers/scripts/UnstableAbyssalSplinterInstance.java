package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 不稳定欧比斯碎片副本事件处理器。
 * Instance event handler for Unstable Abyssal Splinter.
 */
@InstanceID(300600000)
public class UnstableAbyssalSplinterInstance extends AbstractAbyssalSplinterInstance {
	private static final EncounterNpcIds ENCOUNTER_NPC_IDS =
		new EncounterNpcIds(219548, 219551, 219552, 219553, 219554, 219555, 219563, 219570);
	private static final TreasureBoxIds TREASURE_BOX_IDS =
		new TreasureBoxIds(701576, 701578, 701577, 701575, 701579, 701580);
	private static final SplinterProfile PROFILE = new SplinterProfile(ENCOUNTER_NPC_IDS, TREASURE_BOX_IDS,
		PazuzuTreasureOrder.SPECIAL_FIRST, false);

	/**
	 * {@inheritDoc}
	 */
	@Override
	protected SplinterProfile profile() {
		return PROFILE;
	}
}
