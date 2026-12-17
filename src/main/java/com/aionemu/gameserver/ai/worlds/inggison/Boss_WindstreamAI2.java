package com.aionemu.gameserver.ai.worlds.inggison;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.templates.spawns.SpawnTemplate;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.spawnengine.SpawnEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;

import java.util.Map;

import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.World;

/**
 * Inggison 区域 NPC AI：Boss Windstream（@AIName "boss_windstream"），继承 AggressiveNpcAI2。
 * Inggison zone NPC AI: Boss Windstream (@AIName "boss_windstream"), extends AggressiveNpcAI2.
 * @author Encom
 */
@AIName("boss_windstream")
public class Boss_WindstreamAI2 extends AggressiveNpcAI2
{
	private static final int WIND_BOX_NPC_ID = 281817;
	private static final int WIND_BOX_DURATION_MILLIS = 300_000;
	private static final int INSTANCE_ID = 1;
	private static final Map<Integer, WindBoxSpawn> WIND_BOX_SPAWNS = Map.of(
		215584, new WindBoxSpawn(338.26440f, 573.72168f, 458.27939f, 755),
		216849, new WindBoxSpawn(2602.6992f, 1526.0367f, 258.13651f, 754),
		216848, new WindBoxSpawn(1745.8660f, 1716.3790f, 226.37808f, 1039),
		217071, new WindBoxSpawn(2288.1091f, 1067.0475f, 285.73407f, 2311),
		217072, new WindBoxSpawn(1660.0439f, 928.57129f, 404.99213f, 2292),
		216846, new WindBoxSpawn(1719.2194f, 2301.7344f, 318.70938f, 1821));

	@Override
	protected void handleDied() {
		WindBoxSpawn spawn = WIND_BOX_SPAWNS.get(getNpcId());
		if (spawn != null) {
			spawnWindBox(spawn);
		}
		super.handleDied();
		AI2Actions.scheduleRespawn(this);
	}

	private void spawnWindBox(WindBoxSpawn spawn) {
		announceWindBox();
		SpawnTemplate template = SpawnEngine.addNewSingleTimeSpawn(getOwner().getWorldId(), WIND_BOX_NPC_ID,
			spawn.x(), spawn.y(), spawn.z(), (byte) 0);
		template.setEntityId(spawn.entityId());
		SpawnEngine.spawnObject(template, INSTANCE_ID);
		ThreadPoolManager.getInstance().schedule(() -> despawnNpc(WIND_BOX_NPC_ID), WIND_BOX_DURATION_MILLIS);
	}

	private void announceWindBox() {
		World.getInstance().doOnAllPlayers(player -> PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_JUMP_TRIGGER_ON_INFO));
	}

	private record WindBoxSpawn(float x, float y, float z, int entityId) {
	}
}
