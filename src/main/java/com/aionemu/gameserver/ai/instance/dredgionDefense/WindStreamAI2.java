package com.aionemu.gameserver.ai.instance.dredgionDefense;

import java.util.Map;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.dataholders.DataManager;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.templates.windstreams.Location2D;
import com.aionemu.gameserver.model.templates.windstreams.WindstreamTemplate;
import com.aionemu.gameserver.network.aion.serverpackets.SM_WINDSTREAM_ANNOUNCE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 红鬃防御战十座风道控制器共用的阶段切换、风道状态广播和旧实体清理流程。
 * Shared phase switch, windstream announcement and old-entity cleanup flow for the ten Dredgion Defense
 * windstream controllers.
 */
@AIName("WindStream_01_Da, WindStream_01_Li, WindStream_02_Da, WindStream_02_Li, "
	+ "WindStream_03_Da, WindStream_03_Li, WindStream_04_Da, WindStream_04_Li, "
	+ "WindStream_05_Da, WindStream_05_Li")
public class WindStreamAI2 extends NpcAI2 {

	private static final int WINDSTREAM_NPC_ID = 220970;
	private static final int WINDSTREAM_TYPE = 1;
	private static final int WINDSTREAM_STATE_CLOSED = 0;
	private static final int WINDSTREAM_STATE_OPEN = 1;
	private static final int INITIAL_SPAWN_INSTANCE_ID = 1;
	private static final long SWITCH_DELAY_MILLIS = 5_000L;

	private static final Map<Integer, WindStreamProfile> PROFILES = Map.of(
		220974, new WindStreamProfile(302300000, 1275.5642f, 1408.0000f, 208.47737f, 367, 1270),
		220968, new WindStreamProfile(302200000, 1519.9136f, 1559.5645f, 573.25140f, 360, 563),
		220975, new WindStreamProfile(302300000, 1328.5240f, 1360.0000f, 208.47737f, 368, 1271),
		220969, new WindStreamProfile(302200000, 1570.5824f, 1537.7861f, 573.25537f, 361, 658),
		220976, new WindStreamProfile(302300000, 1306.0000f, 1319.3477f, 204.75140f, 370, 1282),
		220971, new WindStreamProfile(302200000, 1520.0000f, 1463.0000f, 573.25000f, 363, 744),
		220977, new WindStreamProfile(302300000, 1223.5588f, 1358.0000f, 208.47737f, 366, 1283),
		220972, new WindStreamProfile(302200000, 1455.0000f, 1511.5394f, 573.43011f, 359, 749),
		220981, new WindStreamProfile(302300000, 1245.9900f, 1319.3500f, 204.75000f, 369, 1284),
		220973, new WindStreamProfile(302200000, 1569.3729f, 1484.9878f, 573.33221f, 362, 762));

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		WindStreamProfile profile = PROFILES.get(getNpcId());
		if (profile == null) {
			return;
		}
		startWindStream(getOwner(), profile);
		windStreamAnnounce(getOwner(), profile, WINDSTREAM_STATE_CLOSED);
	}

	private void startWindStream(Npc owner, WindStreamProfile profile) {
		ThreadPoolManager.getInstance().schedule(() -> {
			Npc windStream = (Npc) spawn(profile.worldId(), WINDSTREAM_NPC_ID, profile.x(), profile.y(),
				profile.z(), (byte) 0, 0, INITIAL_SPAWN_INSTANCE_ID);
			windStreamAnnounce(windStream, profile, WINDSTREAM_STATE_OPEN);
			despawnNpc(getNpcId());
			spawn(WINDSTREAM_NPC_ID, profile.x(), profile.y(), profile.z(), (byte) 0, profile.entityId());
			PacketSendUtility.broadcastPacket(windStream, new SM_WINDSTREAM_ANNOUNCE(WINDSTREAM_TYPE,
				profile.worldId(), profile.windId(), WINDSTREAM_STATE_OPEN));
			windStream.getController().onDelete();
			if (owner != null) {
				owner.getController().onDelete();
			}
		}, SWITCH_DELAY_MILLIS);
	}

	private void windStreamAnnounce(Npc npc, WindStreamProfile profile, int state) {
		WindstreamTemplate template = DataManager.WINDSTREAM_DATA.getStreamTemplate(npc.getPosition().getMapId());
		for (Location2D wind : template.getLocations().getLocation()) {
			if (wind.getId() == profile.windId()) {
				wind.setState(state);
				break;
			}
		}
		npc.getPosition().getWorld().doOnAllPlayers(player -> PacketSendUtility.sendPacket(player,
			new SM_WINDSTREAM_ANNOUNCE(WINDSTREAM_TYPE, profile.worldId(), profile.windId(), state)));
	}

	/**
	 * 单座风道控制器的世界、坐标、风道和实体配置。
	 * World, coordinates, windstream and entity configuration for one windstream controller.
	 */
	private record WindStreamProfile(int worldId, float x, float y, float z, int windId, int entityId) {
	}
}
