package com.aionemu.gameserver.ai.portals;

import java.util.Set;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 荣誉之路与荣耀之路传送门，低于等级门槛时提示仅一星及以上军官可进入。
 * Walk of Honor and Walk of Glory portal, informing sub-level players that only one-star officers may enter.
 */
@AIName("walk_of_honor")
public class WalkOfHonorAI2 extends AbstractPanesterraPortalAI2 {

	private static final Set<Integer> DIALOG_NPC_IDS = Set.of(731193, 731194);
	private static final SM_SYSTEM_MESSAGE LEVEL_DENIED_MESSAGE = SM_SYSTEM_MESSAGE.STR_MSG_Telepoter_GAb1_User07;

	@Override
	protected Set<Integer> dialogNpcIds() {
		return DIALOG_NPC_IDS;
	}

	@Override
	protected SM_SYSTEM_MESSAGE levelDeniedMessage() {
		return LEVEL_DENIED_MESSAGE;
	}
}
