package com.aionemu.gameserver.instance.handlers.scripts.danuarReliquary;

import java.util.Set;

import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.services.drop.DropRegistrationService;

/**
 * 达努亚尔圣物匣副本事件处理器。
 * Instance event handler for Danuar Reliquary.
 * @author Encom
 */
@InstanceID(301110000)
public class DanuarReliquaryInstance extends AbstractDanuarReliquaryInstance {
	private static final int[] BOX_ITEMS = {
		188053789, 188052388, 188053083, 188053099, 188052951
	};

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
		return 730843;
	}

	@Override
	protected int extraRewardNpcId() {
		return 802183;
	}

	@Override
	protected void registerExtraRewardDrops(Set<DropItem> dropItems,
		int npcId) {
		dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 186000051, 30));
		dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 186000052, 30));
		dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 186000236, 50));
		dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 186000237, 50));
	}
}
