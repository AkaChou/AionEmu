package com.aionemu.gameserver.ai.instance.ophidanBridge;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 逃亡者希拉基基的 NPC 链和阶段消息配置。
 * NPC chain and stage-message configuration for Runaway Hirakiki.
 */
@AIName("runaway_hirakiki")
public class RunawayHirakikiAI2 extends AbstractOphidanBridgeFugitiveAI2 {

	private static final FugitiveProfile PROFILE = new FugitiveProfile(
		235781, 235760, 235761, 235788, 235762, 235763,
		SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Pr_Start,
		SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Pr_Point_01,
		SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Pr_Point_02,
		SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Pr_Point_03);

	public RunawayHirakikiAI2() {
		super(PROFILE);
	}
}
