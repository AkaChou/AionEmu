package com.aionemu.gameserver.ai;

import java.util.List;

import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 玩家进入范围后删除自身并刷新替换 NPC、公告与标记物的接近触发 AI。
 * Proximity-triggered AI that removes itself and spawns replacement NPCs, notices and markers when a player
 * enters range.
 */
public abstract class AbstractProximitySpawnAI2 extends AbstractProximityTriggerAI2 {

	/** 激活后刷新的公共交互 NPC 模板 ID。 / Common interactive NPC template spawned on activation. */
	protected static final int ACTIVATION_NPC_ID = 281446;

	@Override
	protected float activationRange() {
		return 10;
	}

	@Override
	protected void activate(Player player) {
		SM_SYSTEM_MESSAGE message = activationMessage();
		if (message != null) {
			broadcast(message);
		}
		AI2Actions.deleteOwner(this);
		for (ProximitySpawn spawn : activationSpawns()) {
			spawnReplacement(spawn);
		}
	}

	private void spawnReplacement(ProximitySpawn spawn) {
		if (spawn.atOwner()) {
			spawn(spawn.npcId(), getOwner().getX(), getOwner().getY(), getOwner().getZ(), getOwner().getHeading(),
				spawn.entityId());
		} else {
			spawn(spawn.npcId(), spawn.x(), spawn.y(), spawn.z(), spawn.heading(), spawn.entityId());
		}
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		SM_SYSTEM_MESSAGE message = spawnMessage();
		if (message != null) {
			broadcast(message);
		}
	}

	/**
	 * 激活时需要刷新的替换 NPC 列表。
	 * Returns the replacement NPCs spawned on activation.
	 */
	protected abstract List<ProximitySpawn> activationSpawns();

	/**
	 * 激活前广播的消息，没有消息时返回 {@code null}。
	 * Returns the message broadcast before activation, or {@code null} when there is none.
	 */
	protected SM_SYSTEM_MESSAGE activationMessage() {
		return null;
	}

	/**
	 * 出生时广播的消息，没有消息时返回 {@code null}。
	 * Returns the message broadcast on spawn, or {@code null} when there is none.
	 */
	protected SM_SYSTEM_MESSAGE spawnMessage() {
		return null;
	}

	/**
	 * 向同一世界地图实例中的在线玩家广播系统消息。
	 * Broadcasts a system message to online players in the same world map instance.
	 */
	protected final void broadcast(SM_SYSTEM_MESSAGE message) {
		getPosition().getWorldMapInstance().doOnAllPlayers(player -> {
			if (player.isOnline()) {
				PacketSendUtility.sendPacket(player, message);
			}
		});
	}

	/**
	 * 在激活物原位置刷新的替换 NPC。
	 * Replacement NPC spawned at the activated object's position.
	 */
	protected static ProximitySpawn atOwner(int npcId) {
		return new ProximitySpawn(npcId, true, 0, 0, 0, (byte) 0, 0);
	}

	/**
	 * 在固定坐标刷新的替换 NPC。
	 * Replacement NPC spawned at fixed coordinates.
	 */
	protected static ProximitySpawn at(int npcId, float x, float y, float z, byte heading, int entityId) {
		return new ProximitySpawn(npcId, false, x, y, z, heading, entityId);
	}

	/**
	 * 替换 NPC 的模板与坐标。
	 * Template and coordinates for a replacement NPC.
	 */
	protected record ProximitySpawn(int npcId, boolean atOwner, float x, float y, float z, byte heading,
		int entityId) {
	}
}
