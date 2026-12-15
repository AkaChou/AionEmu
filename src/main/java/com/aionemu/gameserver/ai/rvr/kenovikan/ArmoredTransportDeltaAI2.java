package com.aionemu.gameserver.ai.rvr.kenovikan;

import com.aionemu.gameserver.ai.rvr.AbstractRewardTransportAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 基诺维坎装甲运输德尔塔。
 * Armored Transport Delta in Kenovikan.
 */
@AIName("Armored_Transport_Delta")
public class ArmoredTransportDeltaAI2 extends AbstractRewardTransportAI2 {

	@Override
	protected String walkerId() {
		return "220110004";
	}

	@Override
	protected int transportNpcId() {
		return 246466;
	}

	@Override
	protected SM_SYSTEM_MESSAGE attackMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_Sumatta01_Light;
	}

	@Override
	protected SM_SYSTEM_MESSAGE destroyedMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_SumKill04_Dark;
	}
}
