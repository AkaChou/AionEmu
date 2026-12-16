package com.aionemu.gameserver.ai.instance.ophidanBridge;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 逃犯阿萨钦的 NPC 链和阶段消息配置。
 * NPC chain and stage-message configuration for Escapee Asachin.
 */
@AIName("escapee_asachin")
public class EscapeeAsachinAI2 extends AbstractOphidanBridgeFugitiveAI2 {

	private static final FugitiveProfile PROFILE = new FugitiveProfile(
		235782, 235764, 235765, 235789, 235766, 235767,
		SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Start,
		SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Point_01,
		SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Point_02,
		SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Point_03);

	public EscapeeAsachinAI2() {
		super(PROFILE);
	}
}
