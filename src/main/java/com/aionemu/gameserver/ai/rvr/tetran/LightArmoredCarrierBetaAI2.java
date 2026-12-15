package com.aionemu.gameserver.ai.rvr.tetran;

import com.aionemu.gameserver.ai.rvr.AbstractRewardTransportAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 泰特兰轻甲运输贝塔。
 * Light Armored Carrier Beta in Tetran.
 */
@AIName("Light_Armored_Carrier_Beta")
public class LightArmoredCarrierBetaAI2 extends AbstractRewardTransportAI2 {

	@Override
	protected String walkerId() {
		return "210100002";
	}

	@Override
	protected int transportNpcId() {
		return 246482;
	}

	@Override
	protected SM_SYSTEM_MESSAGE attackMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_Sumatta01_Dark;
	}

	@Override
	protected SM_SYSTEM_MESSAGE destroyedMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_SumKill02_Light;
	}
}
