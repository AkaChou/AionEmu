package com.aionemu.gameserver.ai.worlds;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 死亡后延迟生成六个随机散布宝箱的野外首领共用流程。
 * Shared flow for field bosses that spawn six randomly scattered treasure chests after death.
 */
public abstract class AbstractTreasureChestBossAI2 extends AggressiveNpcAI2 {

	protected static final int TREASURE_CHEST_NPC_ID = 701481;
	protected static final int MIN_SPAWN_DISTANCE = 1;
	protected static final int MAX_SPAWN_DISTANCE = 4;
	private static final int TREASURE_CHEST_COUNT = 6;
	private static final int TREASURE_CHEST_DELAY_MILLIS = 10_000;

	/**
	 * 在原位置附近公告宝箱出现。
	 * Announces the treasure chest appearance to players in the current map instance.
	 */
	protected final void announceTreasureChestAppearance() {
		getPosition().getWorldMapInstance().doOnAllPlayers(player ->
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_IDAbRe_Core_NmdC_BoxSpawn));
	}

	/**
	 * 安排十秒后在首领原位置附近生成六个宝箱。
	 * Schedules six treasure chests around the boss position after ten seconds.
	 */
	protected final void scheduleTreasureChestSpawns() {
		ThreadPoolManager.getInstance().schedule(this::spawnTreasureChests, TREASURE_CHEST_DELAY_MILLIS);
	}

	private void spawnTreasureChests() {
		for (int i = 0; i < TREASURE_CHEST_COUNT; i++) {
			spawnTreasureChest();
		}
	}

	/**
	 * 在首领附近随机距离和方向处生成一个宝箱。
	 * Spawns one treasure chest at a random distance and direction around the boss.
	 */
	protected void spawnTreasureChest() {
		spawnAtRandomDirection(TREASURE_CHEST_NPC_ID,
			Rnd.get(MIN_SPAWN_DISTANCE, MAX_SPAWN_DISTANCE));
	}
}
