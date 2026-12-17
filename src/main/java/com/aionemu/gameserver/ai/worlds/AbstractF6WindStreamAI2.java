package com.aionemu.gameserver.ai.worlds;

import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.dataholders.DataManager;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.templates.windstreams.Location2D;
import com.aionemu.gameserver.model.templates.windstreams.WindstreamTemplate;
import com.aionemu.gameserver.network.aion.serverpackets.SM_WINDSTREAM_ANNOUNCE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 伊鲁玛与诺斯沃德 F6 区域风道控制器共用的切换、广播和旧实体清理流程。
 * Shared switch, announcement and old-entity cleanup flow for the Iluma and Norsvold F6 windstream controllers.
 */
public abstract class AbstractF6WindStreamAI2 extends NpcAI2 {

	private static final int ANNOUNCE_TYPE = 1;
	private static final int INITIAL_STATE = 0;
	private static final int ACTIVE_STATE = 1;
	private static final int NEW_SPAWN_ENTITY_ID = 0;
	private static final int INSTANCE_ID = 1;
	private static final byte DEFAULT_HEADING = 0;
	private static final long SWITCH_DELAY_MILLIS = 5_000L;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		startWindStream();
		afterStartScheduled();
		announceWindStream(getOwner(), INITIAL_STATE);
	}

	private void startWindStream() {
		WindStreamSetup setup = windStreamSetup();
		Npc owner = getOwner();
		ThreadPoolManager.getInstance().schedule(() -> {
			Npc activeWindStream = (Npc) spawn(setup.worldId(), setup.spawnedNpcId(), setup.spawnedX(),
				setup.spawnedY(), setup.spawnedZ(), DEFAULT_HEADING, NEW_SPAWN_ENTITY_ID, INSTANCE_ID);
			announceWindStream(activeWindStream, ACTIVE_STATE);
			despawnNpc(setup.oldNpcId());
			spawn(setup.spawnedNpcId(), setup.replacementX(), setup.replacementY(), setup.replacementZ(),
				DEFAULT_HEADING, setup.entityId());
			PacketSendUtility.broadcastPacket(activeWindStream,
				new SM_WINDSTREAM_ANNOUNCE(ANNOUNCE_TYPE, setup.worldId(), setup.windStreamId(), ACTIVE_STATE));
			activeWindStream.getController().onDelete();
			owner.getController().onDelete();
		}, SWITCH_DELAY_MILLIS);
	}

	private void announceWindStream(Npc npc, int state) {
		WindStreamSetup setup = windStreamSetup();
		WindstreamTemplate template = DataManager.WINDSTREAM_DATA.getStreamTemplate(npc.getPosition().getMapId());
		for (Location2D wind : template.getLocations().getLocation()) {
			if (wind.getId() == setup.windStreamId()) {
				wind.setState(state);
				break;
			}
		}
		npc.getPosition().getWorld().doOnAllPlayers(player -> PacketSendUtility.sendPacket(player,
			new SM_WINDSTREAM_ANNOUNCE(ANNOUNCE_TYPE, setup.worldId(), setup.windStreamId(), state)));
	}

	/**
	 * 返回当前区域的风道配置。
	 * Returns the windstream configuration for this zone.
	 */
	protected abstract WindStreamSetup windStreamSetup();

	/**
	 * 创建一份 F6 风道控制器配置。
	 * Creates an F6 windstream controller configuration.
	 */
	protected static WindStreamSetup createWindStreamSetup(int worldId, int oldNpcId, int spawnedNpcId,
		float spawnedX, float spawnedY, float spawnedZ, float replacementX, float replacementY,
		float replacementZ, int entityId, int windStreamId) {
		return new WindStreamSetup(worldId, oldNpcId, spawnedNpcId, spawnedX, spawnedY, spawnedZ, replacementX,
			replacementY, replacementZ, entityId, windStreamId);
	}

	/**
	 * 在初始风道广播前执行的区域钩子，默认没有。
	 * Zone hook executed before the initial windstream announcement; no-op by default.
	 */
	protected void afterStartScheduled() {
	}

	/**
	 * F6 风道控制器的世界、NPC、坐标、实体与风道配置。
	 * World, NPC, coordinates, entity and windstream configuration for an F6 windstream controller.
	 */
	protected record WindStreamSetup(int worldId, int oldNpcId, int spawnedNpcId, float spawnedX, float spawnedY,
		float spawnedZ, float replacementX, float replacementY, float replacementZ, int entityId, int windStreamId) {
	}
}
