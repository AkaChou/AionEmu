package com.aionemu.gameserver.instance.handlers.scripts.danuarReliquary;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 幸运达努亚尔圣物匣副本事件处理器。
 * Instance event handler for Lucky Danuar Reliquary.
 * @author Encom
 */
@InstanceID(301330000)
public class Lucky_DanuarReliquaryInstance extends AbstractDanuarReliquaryInstance {
	private static final int[] BOX_ITEMS = { 188053789, 188052388, 188053083, 188053353 };

	@Override
	protected int firstBossNpcId() {
		return 231304;
	}

	@Override
	protected FinalBoss finalBoss() {
		return new FinalBoss(284383, 231305);
	}

	@Override
	protected int[] rewardedBoxItems() {
		return BOX_ITEMS;
	}

	@Override
	protected int exitNpcId() {
		return 730907;
	}
}
