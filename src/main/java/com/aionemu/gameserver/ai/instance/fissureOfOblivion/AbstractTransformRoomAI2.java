package com.aionemu.gameserver.ai.instance.fissureOfOblivion;

import java.util.ArrayList;
import java.util.List;

import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 忘却之裂缝四间房间变换触发器共用的接近检测、清理和按等级延迟刷怪流程。
 * Shared proximity detection, cleanup and level-based delayed spawning for the four Fissure of Oblivion
 * room transformation triggers.
 */
public abstract class AbstractTransformRoomAI2 extends NpcAI2 {

	private static final float TRIGGER_RANGE = 15;
	private static final int FIRST_PLAYER_LEVEL = 66;
	private static final int LAST_PLAYER_LEVEL = 75;
	private static final int LEVEL_NPC_STEP = 41;
	private static final long SPAWN_DELAY_MILLIS = 2000;

	@Override
	protected void handleCreatureSee(Creature creature) {
		triggerForNearbyPlayer(creature);
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		triggerForNearbyPlayer(creature);
	}

	private void triggerForNearbyPlayer(Creature creature) {
		if (!(creature instanceof Player) || creature.getLifeStats().isAlreadyDead()) {
			return;
		}
		if (!MathUtil.isIn3dRange(getOwner(), creature, TRIGGER_RANGE)) {
			return;
		}
		int playerLevel = creature.getLevel();
		if (playerLevel < FIRST_PLAYER_LEVEL || playerLevel > LAST_PLAYER_LEVEL) {
			return;
		}
		transformRoom(playerLevel);
	}

	private void transformRoom(int playerLevel) {
		for (int npcId : despawnNpcIds()) {
			despawnNpc(npcId);
		}
		spawnAll(immediateSpawns());
		AI2Actions.deleteOwner(this);
		ThreadPoolManager.getInstance().schedule(() -> spawnAll(delayedSpawns(playerLevel)), SPAWN_DELAY_MILLIS);
	}

	private void spawnAll(List<RoomSpawn> spawns) {
		for (RoomSpawn spawn : spawns) {
			spawn(spawn.npcId(), spawn.x(), spawn.y(), spawn.z(), spawn.heading(), spawn.entityId());
		}
	}

	/**
	 * 返回房间变换前需要清除的 NPC 模板 ID。
	 * Returns the NPC template IDs that must be removed before transforming the room.
	 */
	protected abstract int[] despawnNpcIds();

	/**
	 * 返回房间变换时立即刷新的控制器和标记物。
	 * Returns the controllers and markers spawned immediately when the room transforms.
	 */
	protected abstract List<RoomSpawn> immediateSpawns();

	/**
	 * 返回延迟刷新的按等级选出的怪物。
	 * Returns the level-specific monsters spawned after the delay.
	 */
	protected abstract List<RoomSpawn> delayedSpawns(int playerLevel);

	/**
	 * 按等级步进给固定刷新点依次分配连续 NPC 模板 ID。
	 * Assigns consecutive NPC template IDs at each fixed spawn point using the level step.
	 */
	protected final List<RoomSpawn> levelSpawns(int firstNpcId, int playerLevel, List<SpawnPoint> points) {
		int baseNpcId = firstNpcId + (playerLevel - FIRST_PLAYER_LEVEL) * LEVEL_NPC_STEP;
		List<RoomSpawn> spawns = new ArrayList<>(points.size());
		for (int i = 0; i < points.size(); i++) {
			SpawnPoint point = points.get(i);
			spawns.add(new RoomSpawn(baseNpcId + i, point.x(), point.y(), point.z(), point.heading(), 0));
		}
		return spawns;
	}

	/**
	 * 延迟刷新的一组 NPC 模板与坐标。
	 * A delayed NPC template and coordinate.
	 */
	protected record RoomSpawn(int npcId, float x, float y, float z, byte heading, int entityId) {
	}

	/**
	 * 按等级族顺序分配模板 ID 的固定刷新点。
	 * A fixed spawn point whose template IDs are assigned in level-family order.
	 */
	protected record SpawnPoint(float x, float y, float z, byte heading) {
	}
}
