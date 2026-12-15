package com.aionemu.gameserver.ai.rvr.tetran;

import com.aionemu.gameserver.ai.rvr.AbstractRewardTransportAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 泰特兰轻甲运输阿尔法。
 * Light Armored Carrier Alpha in Tetran.
 */
@AIName("Light_Armored_Carrier_Alpha")
public class LightArmoredCarrierAlphaAI2 extends AbstractRewardTransportAI2 {

	@Override
	protected String walkerId() {
		return "210100001";
	}

	@Override
	protected int transportNpcId() {
		return 246481;
	}

	@Override
	protected SM_SYSTEM_MESSAGE attackMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_Sumatta01_Dark;
	}

	@Override
	protected SM_SYSTEM_MESSAGE destroyedMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_SumKill01_Light;
	}
}
