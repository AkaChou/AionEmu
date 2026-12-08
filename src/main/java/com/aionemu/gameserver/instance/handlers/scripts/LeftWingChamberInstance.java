package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 左翼密室副本事件处理器。
 * Instance event handler for Left Wing Chamber.
 *
 * @author Encom
 */
@InstanceID(300080000)
public class LeftWingChamberInstance extends AbstractTreasureBoxChamberInstance {
	private static final int TREASURE_BOX_NPC_ID = 700465;
	private static final int COUNTDOWN_TRIGGER_NPC_ID = 215424;

	@Override
	protected int treasureBoxNpcId() {
		return TREASURE_BOX_NPC_ID;
	}

	@Override
	protected int countdownTriggerNpcId() {
		return COUNTDOWN_TRIGGER_NPC_ID;
	}
}
