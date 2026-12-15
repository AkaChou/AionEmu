package com.aionemu.gameserver.ai.rvr.tetran;

import com.aionemu.gameserver.ai.rvr.AbstractRewardTransportAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 泰特兰轻甲运输德尔塔。
 * Light Armored Carrier Delta in Tetran.
 */
@AIName("Light_Armored_Carrier_Delta")
public class LightArmoredCarrierDeltaAI2 extends AbstractRewardTransportAI2 {

	@Override
	protected String walkerId() {
		return "210100004";
	}

	@Override
	protected int transportNpcId() {
		return 246484;
	}

	@Override
	protected SM_SYSTEM_MESSAGE attackMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_Sumatta01_Light;
	}

	@Override
	protected SM_SYSTEM_MESSAGE destroyedMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_SumKill04_Light;
	}
}
