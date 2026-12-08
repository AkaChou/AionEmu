package com.aionemu.gameserver.instance.handlers.scripts.danuarReliquary;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 炼狱达努亚尔圣物匣副本事件处理器。
 * Instance event handler for Infernal Danuar Reliquary.
 * @author Encom
 */
@InstanceID(301360000)
public class Infernal_DanuarReliquaryInstance extends AbstractDanuarReliquaryInstance {
	private static final int[] BOX_ITEMS = { 188053789, 188052388, 188053083, 188053099 };

	@Override
	protected int firstBossNpcId() {
		return 234690;
	}

	@Override
	protected FinalBoss finalBoss() {
		return new FinalBoss(855244, 234691);
	}

	@Override
	protected int[] rewardedBoxItems() {
		return BOX_ITEMS;
	}

	@Override
	protected int exitNpcId() {
		return 730843;
	}
}
