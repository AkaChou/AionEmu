package com.aionemu.gameserver.ai.instance.ophidanBridge;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 逃犯马兹金的 NPC 链和阶段消息配置。
 * NPC chain and stage-message configuration for Fugitive Mazikin.
 */
@AIName("fugitive_mazikin")
public class FugitiveMazikinAI2 extends AbstractOphidanBridgeFugitiveAI2 {

	private static final FugitiveProfile PROFILE = new FugitiveProfile(
		235780, 235756, 235757, 235787, 235758, 235759,
		SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Wi_Start,
		SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Wi_Point_01,
		SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Wi_Point_02,
		SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Wi_Point_03);

	public FugitiveMazikinAI2() {
		super(PROFILE);
	}
}
