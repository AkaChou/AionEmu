package com.aionemu.gameserver.ai.rvr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.rvr.kenovikan.ArmoredTransportAlphaAI2;
import com.aionemu.gameserver.ai.rvr.kenovikan.ArmoredTransportBetaAI2;
import com.aionemu.gameserver.ai.rvr.kenovikan.ArmoredTransportDeltaAI2;
import com.aionemu.gameserver.ai.rvr.kenovikan.ArmoredTransportGammaAI2;
import com.aionemu.gameserver.ai.rvr.tetran.LightArmoredCarrierAlphaAI2;
import com.aionemu.gameserver.ai.rvr.tetran.LightArmoredCarrierBetaAI2;
import com.aionemu.gameserver.ai.rvr.tetran.LightArmoredCarrierDeltaAI2;
import com.aionemu.gameserver.ai.rvr.tetran.LightArmoredCarrierGammaAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 核对八辆 RvR 奖励运输载具的注册名、行走路线、NPC 模板与公告。
 * Verifies registration names, walker IDs, NPC templates and notices for all eight RvR reward transports.
 */
class RewardTransportAiTest {

	private static final List<TransportConfig> TRANSPORTS = List.of(
		new TransportConfig(ArmoredTransportAlphaAI2.class, "Armored_Transport_Alpha", "220110001", 246463,
			SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_Sumatta01_Dark, SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_SumKill01_Dark),
		new TransportConfig(ArmoredTransportBetaAI2.class, "Armored_Transport_Beta", "220110002", 246464,
			SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_Sumatta01_Dark, SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_SumKill02_Dark),
		new TransportConfig(ArmoredTransportGammaAI2.class, "Armored_Transport_Gamma", "220110003", 246465,
			SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_Sumatta01_Light, SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_SumKill03_Dark),
		new TransportConfig(ArmoredTransportDeltaAI2.class, "Armored_Transport_Delta", "220110004", 246466,
			SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_Sumatta01_Light, SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_SumKill04_Dark),
		new TransportConfig(LightArmoredCarrierAlphaAI2.class, "Light_Armored_Carrier_Alpha", "210100001", 246481,
			SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_Sumatta01_Dark, SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_SumKill01_Light),
		new TransportConfig(LightArmoredCarrierBetaAI2.class, "Light_Armored_Carrier_Beta", "210100002", 246482,
			SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_Sumatta01_Dark, SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_SumKill02_Light),
		new TransportConfig(LightArmoredCarrierGammaAI2.class, "Light_Armored_Carrier_Gamma", "210100003", 246483,
			SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_Sumatta01_Light, SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_SumKill03_Light),
		new TransportConfig(LightArmoredCarrierDeltaAI2.class, "Light_Armored_Carrier_Delta", "210100004", 246484,
			SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_Sumatta01_Light, SM_SYSTEM_MESSAGE.STR_MSG_F6_Raid_SumKill04_Light));

	@Test
	void transportsKeepTheirWalkerNpcAndNoticeConfiguration() throws ReflectiveOperationException {
		for (TransportConfig config : TRANSPORTS) {
			AbstractRewardTransportAI2 transport = config.type().getDeclaredConstructor().newInstance();
			assertSame(AbstractRewardTransportAI2.class, config.type().getSuperclass());
			assertEquals(config.registrationName(), config.type().getAnnotation(AIName.class).value());
			assertEquals(config.walkerId(), transport.walkerId());
			assertEquals(config.npcId(), transport.transportNpcId());
			assertSame(config.attackMessage(), transport.attackMessage());
			assertSame(config.destroyedMessage(), transport.destroyedMessage());
			assertTrue(transport.canThink());
		}
	}

	private record TransportConfig(Class<? extends AbstractRewardTransportAI2> type, String registrationName,
		String walkerId, int npcId, SM_SYSTEM_MESSAGE attackMessage, SM_SYSTEM_MESSAGE destroyedMessage) {
	}
}
