package com.aionemu.gameserver.ai.worlds.panesterra;

import java.util.List;
import java.util.OptionalInt;

import com.aionemu.gameserver.ai.worlds.AbstractTreasureChestBossAI2;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.World;

/**
 * Panesterra 守卫将军共用的进阶走廊公告、宝箱与传送门生成流程。
 * Shared Advance Corridor announcement, treasure chest and portal flow for Panesterra guardian generals.
 */
public abstract class AbstractGuardianGeneralAI2 extends AbstractTreasureChestBossAI2 {

	protected static final int ARCADIAN_ADVANCE_CORRIDOR_NPC_ID = 802219;
	protected static final int UMBRAL_ADVANCE_CORRIDOR_NPC_ID = 802221;
	protected static final int ETERNUM_ADVANCE_CORRIDOR_NPC_ID = 802223;
	protected static final int SKYCLASH_ADVANCE_CORRIDOR_NPC_ID = 802225;

	private static final int ADVANCE_CORRIDOR_DELAY_MILLIS = 480_000;
	private static final float ADVANCE_CORRIDOR_X = 1024.12f;
	private static final float ADVANCE_CORRIDOR_Y = 1078.747f;
	private static final float ADVANCE_CORRIDOR_Z = 1530.2688f;
	private static final byte ADVANCE_CORRIDOR_HEADING = 90;
	private static final List<CorridorAnnouncement> CORRIDOR_ANNOUNCEMENTS = List.of(
		new CorridorAnnouncement(0, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_ALARM_01),
		new CorridorAnnouncement(10_000, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_ALARM_02),
		new CorridorAnnouncement(120_000, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_ALARM_03),
		new CorridorAnnouncement(240_000, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_ALARM_04),
		new CorridorAnnouncement(360_000, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_ALARM_05),
		new CorridorAnnouncement(420_000, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_ALARM_06),
		new CorridorAnnouncement(480_000, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_ALARM_08));

	@Override
	protected void handleDied() {
		OptionalInt corridorNpcId = advanceCorridorNpcIdFor(getNpcId());
		if (corridorNpcId.isPresent()) {
			announceAdvanceCorridorOpening();
			scheduleTreasureChestSpawns();
			ThreadPoolManager.getInstance().schedule(() -> spawn(corridorNpcId.getAsInt(),
				ADVANCE_CORRIDOR_X, ADVANCE_CORRIDOR_Y, ADVANCE_CORRIDOR_Z,
				ADVANCE_CORRIDOR_HEADING), ADVANCE_CORRIDOR_DELAY_MILLIS);
		}
		super.handleDied();
	}

	private void announceAdvanceCorridorOpening() {
		World.getInstance().doOnAllPlayers(player -> {
			for (CorridorAnnouncement announcement : CORRIDOR_ANNOUNCEMENTS) {
				PacketSendUtility.playerSendPacketTime(
					player, announcement.message(), announcement.delayMillis());
			}
		});
	}

	/**
	 * 返回指定 NPC 死亡后应生成的进阶走廊传送门模板 ID。
	 * Returns the Advance Corridor portal template ID to spawn after the given NPC dies.
	 *
	 * @param npcId 死亡 NPC 模板 ID / dead NPC template ID
	 */
	protected abstract OptionalInt advanceCorridorNpcIdFor(int npcId);

	/**
	 * 一条带发送延迟的进阶走廊公告。
	 * An Advance Corridor announcement with its send delay.
	 */
	private record CorridorAnnouncement(int delayMillis, SM_SYSTEM_MESSAGE message) {
	}
}
