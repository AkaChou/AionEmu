package com.aionemu.gameserver.ai.portals;

import java.util.Set;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 指挥官晋升走廊传送门，低于等级门槛时提示仅总指挥官可进入。
 * Commander advancement corridor portal, informing sub-level players that only the commander-in-chief may enter.
 */
@AIName("panesterra_commanders")
public class PanesterraCommandersAI2 extends AbstractPanesterraPortalAI2 {

	private static final Set<Integer> DIALOG_NPC_IDS = Set.of(730940, 730941);
	private static final SM_SYSTEM_MESSAGE LEVEL_DENIED_MESSAGE = SM_SYSTEM_MESSAGE.STR_MSG_Telepoter_GAb1_User05;

	@Override
	protected Set<Integer> dialogNpcIds() {
		return DIALOG_NPC_IDS;
	}

	@Override
	protected SM_SYSTEM_MESSAGE levelDeniedMessage() {
		return LEVEL_DENIED_MESSAGE;
	}
}
