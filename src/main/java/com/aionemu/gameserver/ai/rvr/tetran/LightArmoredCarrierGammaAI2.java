package com.aionemu.gameserver.ai.rvr.tetran;

import com.aionemu.gameserver.ai.rvr.AbstractRewardTransportAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 泰特兰轻甲运输伽马。
 * Light Armored Carrier Gamma in Tetran.
 */
@AIName("Light_Armored_Carrier_Gamma")
public class LightArmoredCarrierGammaAI2 extends AbstractRewardTransportAI2 {

	@Override
	protected String walkerId() {
		return "210100003";
	}

	@Override
	protected int transportNpcId() {
		return 246483;
	}

	@Override
	protected SM_SYSTEM_MESSAGE attackMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_Sumatta01_Light;
	}

	@Override
	protected SM_SYSTEM_MESSAGE destroyedMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_SumKill03_Light;
	}
}
