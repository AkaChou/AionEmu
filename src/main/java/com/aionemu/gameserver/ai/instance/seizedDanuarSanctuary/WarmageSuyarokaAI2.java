package com.aionemu.gameserver.ai.instance.seizedDanuarSanctuary;

import com.aionemu.gameserver.ai.AbstractTyrhundSummonerAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 被占领的达努亚尔秘术馆的战争法师苏亚罗卡。
 * Warmage Suyaroka in Seized Danuar Sanctuary.
 */
@AIName("suyaroka")
public class WarmageSuyarokaAI2 extends AbstractTyrhundSummonerAI2 {

	@Override
	protected SpawnPoint firstTyrhundSpawn() {
		return spawnPoint(1051.3069f, 694.83075f, 282.0391f, (byte) 14);
	}

	@Override
	protected SpawnPoint secondTyrhundSpawn() {
		return spawnPoint(1062.1957f, 694.9131f, 282.0391f, (byte) 51);
	}
}
