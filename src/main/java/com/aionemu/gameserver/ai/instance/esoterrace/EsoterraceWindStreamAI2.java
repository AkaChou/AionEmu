package com.aionemu.gameserver.ai.instance.esoterrace;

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
 * 埃索塔拉克四座风道控制器共用的阶段切换、风道广播和旧实体清理流程。
 * Shared phase switch, windstream announcement and old-entity cleanup flow for the four Esoterrace windstream
 * controllers.
 */
@AIName("Esoterrace_WindStream_1, Esoterrace_WindStream_2, Esoterrace_WindStream_3, Esoterrace_WindStream_4")
public class EsoterraceWindStreamAI2 extends NpcAI2 {

	private static final int WORLD_ID = 300250000;
	private static final float X_COORD = 392.27563f;
	private static final float Y_COORD = 543.89026f;
	private static final float Z_COORD = 318.3265f;
	private static final byte HEADING = (byte) 18;
	private static final int SPAWN_INSTANCE_ID = 1;
	private static final int ANNOUNCE_TYPE = 1;
	private static final int INITIAL_STATE = 0;
	private static final int SWITCH_DELAY_MILLIS = 5_000;

	private static final Map<Integer, WindStreamProfile> PROFILES = Map.of(
		703052, new WindStreamProfile(703053, 160, 1),
		703054, new WindStreamProfile(703055, 159, 0),
		703056, new WindStreamProfile(703057, 161, 1),
		703058, new WindStreamProfile(703059, 160, 0));

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		WindStreamProfile profile = PROFILES.get(getNpcId());
		if (profile == null) {
			return;
		}
		startWindStream(getOwner(), profile);
		windStreamAnnounce(getOwner(), profile.windId(), INITIAL_STATE);
	}

	private void startWindStream(Npc owner, WindStreamProfile profile) {
		ThreadPoolManager.getInstance().schedule(() -> {
			Npc windStream = (Npc) spawn(WORLD_ID, profile.spawnedNpcId(), X_COORD, Y_COORD, Z_COORD, HEADING, 0,
				SPAWN_INSTANCE_ID);
			windStreamAnnounce(windStream, profile.windId(), profile.activeState());
			despawnNpc(getNpcId());
			spawn(profile.spawnedNpcId(), X_COORD, Y_COORD, Z_COORD, HEADING);
			PacketSendUtility.broadcastPacket(windStream, new SM_WINDSTREAM_ANNOUNCE(ANNOUNCE_TYPE, WORLD_ID,
				profile.windId(), profile.activeState()));
			windStream.getController().onDelete();
			if (owner != null) {
				owner.getController().onDelete();
			}
		}, SWITCH_DELAY_MILLIS);
	}

	private void windStreamAnnounce(Npc npc, int windId, int state) {
		WindstreamTemplate template = DataManager.WINDSTREAM_DATA.getStreamTemplate(npc.getPosition().getMapId());
		for (Location2D wind : template.getLocations().getLocation()) {
			if (wind.getId() == windId) {
				wind.setState(state);
				break;
			}
		}
		npc.getPosition().getWorld().doOnAllPlayers(player -> PacketSendUtility.sendPacket(player,
			new SM_WINDSTREAM_ANNOUNCE(ANNOUNCE_TYPE, WORLD_ID, windId, state)));
	}

	/**
	 * 单座埃索塔拉克风道控制器的生成 NPC、风道和激活状态配置。
	 * Spawned NPC, windstream and active-state configuration for one Esoterrace windstream controller.
	 */
	private record WindStreamProfile(int spawnedNpcId, int windId, int activeState) {
	}
}
