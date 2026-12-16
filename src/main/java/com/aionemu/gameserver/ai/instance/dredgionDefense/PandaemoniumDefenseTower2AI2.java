package com.aionemu.gameserver.ai.instance.dredgionDefense;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 伏魔殿二号防御炮塔的 NPC 配置。
 * NPC configuration for the second Pandaemonium defense tower.
 */
@AIName("Defence_Tower_Of_Pandaemonium_2")
public class PandaemoniumDefenseTower2AI2 extends AbstractDredgionDefenseTowerAI2 {

	private static final int COOLANT_ITEM_ID = 185000285;
	private static final int TARGET_NPC_ID = 220967;
	private static final int TOWER_NPC_ID = 221139;

	@Override
	protected int coolantItemId() {
		return COOLANT_ITEM_ID;
	}

	@Override
	protected int targetNpcId() {
		return TARGET_NPC_ID;
	}

	@Override
	protected int towerNpcId() {
		return TOWER_NPC_ID;
	}
}
