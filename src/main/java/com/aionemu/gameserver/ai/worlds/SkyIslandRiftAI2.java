package com.aionemu.gameserver.ai.worlds;

import java.util.Map;

import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 伊鲁玛和诺斯沃德共用的天空岛裂隙传送石对话、传送和存活时间流程。
 * Shared Sky Island Rift teleport-stone dialog, teleport and lifetime flow for Iluma and Norsvold.
 */
@AIName("sky_island_rift_E, sky_island_rift_A")
public class SkyIslandRiftAI2 extends NpcAI2 {

	private static final int OPEN_DIALOG_ID = 1011;
	private static final int TELEPORT_DIALOG_ID = 10000;
	private static final int CLOSE_DIALOG_ID = 0;
	private static final long LIFETIME_MILLIS = 3_600_000L;

	private static final Map<Integer, RiftDestination> DESTINATIONS = Map.ofEntries(
		Map.entry(805897, new RiftDestination(210100000, 2317.9f, 2258.29f, 1116.813f, (byte) 108)),
		Map.entry(805898, new RiftDestination(210100000, 2642.66f, 2747.09f, 1117.5881f, (byte) 6)),
		Map.entry(805899, new RiftDestination(210100000, 2581.79f, 1429.55f, 1116.9115f, (byte) 35)),
		Map.entry(805900, new RiftDestination(210100000, 2571.52f, 499.2f, 1116.8452f, (byte) 16)),
		Map.entry(805901, new RiftDestination(210100000, 1539.2189f, 311.21225f, 1067.249f, (byte) 8)),
		Map.entry(805902, new RiftDestination(210100000, 715.2502f, 966.5452f, 1117.2305f, (byte) 67)),
		Map.entry(805903, new RiftDestination(210100000, 305.39f, 435.61f, 1117.0474f, (byte) 4)),
		Map.entry(805904, new RiftDestination(210100000, 500.43f, 1683.58f, 1117.03f, (byte) 1)),
		Map.entry(805905, new RiftDestination(210100000, 677.18f, 2593.64f, 1116.9187f, (byte) 64)),
		Map.entry(805906, new RiftDestination(210100000, 1651.76f, 2645.18f, 1116.8591f, (byte) 117)),
		Map.entry(805862, new RiftDestination(220110000, 1971.852f, 1133.1721f, 876.35187f, (byte) 85)),
		Map.entry(805863, new RiftDestination(220110000, 2540.828f, 238.66917f, 884.73773f, (byte) 19)),
		Map.entry(805864, new RiftDestination(220110000, 2432.7473f, 2032.2451f, 845.83813f, (byte) 107)),
		Map.entry(805865, new RiftDestination(220110000, 2230.0217f, 2939.4053f, 930.6146f, (byte) 34)),
		Map.entry(805866, new RiftDestination(220110000, 1574.717f, 2993.7537f, 786.12787f, (byte) 110)),
		Map.entry(805867, new RiftDestination(220110000, 803.5246f, 2422.3174f, 806.5194f, (byte) 103)),
		Map.entry(805868, new RiftDestination(220110000, 218.0479f, 2862.6848f, 847.5248f, (byte) 2)),
		Map.entry(805869, new RiftDestination(220110000, 398.20267f, 1621.8885f, 920.9332f, (byte) 114)),
		Map.entry(805870, new RiftDestination(220110000, 558.4859f, 557.29987f, 921.48206f, (byte) 50)),
		Map.entry(805871, new RiftDestination(220110000, 1678.5807f, 613.7282f, 955.04645f, (byte) 14)));

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		if (DESTINATIONS.containsKey(getNpcId())) {
			ThreadPoolManager.getInstance().schedule(
				() -> AI2Actions.deleteOwner(SkyIslandRiftAI2.this), LIFETIME_MILLIS);
		}
	}

	@Override
	protected void handleDialogStart(Player player) {
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), OPEN_DIALOG_ID));
	}

	/**
	 * 处理对话选择：把玩家传送到对应天空岛并关闭对话。
	 * Handles dialog selection: teleports the player to the matching sky island and closes the dialog.
	 */
	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		if (dialogId == TELEPORT_DIALOG_ID) {
			RiftDestination destination = DESTINATIONS.get(getNpcId());
			if (destination != null) {
				TeleportService2.teleportTo(player, destination.worldId(), destination.x(), destination.y(),
					destination.z(), destination.heading());
			}
		}
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), CLOSE_DIALOG_ID));
		return true;
	}

	/**
	 * 单个裂隙传送石的传送目的地配置。
	 * Teleport destination configuration for one rift teleport stone.
	 */
	private record RiftDestination(int worldId, float x, float y, float z, byte heading) {
	}
}
