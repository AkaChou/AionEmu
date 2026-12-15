package com.aionemu.gameserver.ai.worlds.reshanta.worldBoss;

import java.util.Set;

import com.aionemu.gameserver.ai.worlds.AbstractTreasureChestBossAI2;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.World;

/**
 * 雷珊塔解封世界首领共用的出现公告和死亡宝箱流程。
 * Shared spawn announcement and death treasure chest flow for unsealed Reshanta world bosses.
 */
public abstract class AbstractUnsealedWorldBossAI2 extends AbstractTreasureChestBossAI2 {

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		announceUnsealedBoss();
	}

	@Override
	protected void handleDied() {
		if (treasureChestNpcIds().contains(getNpcId())) {
			announceTreasureChestAppearance();
			scheduleTreasureChestSpawns();
		}
		super.handleDied();
	}

	private void announceUnsealedBoss() {
		SM_SYSTEM_MESSAGE spawnMessage = spawnMessage();
		SM_SYSTEM_MESSAGE hideMessage = hideMessage();
		int hideDelayMillis = hideDelayMillis();
		World.getInstance().doOnAllPlayers(player -> {
			PacketSendUtility.sendPacket(player, spawnMessage);
			PacketSendUtility.playerSendPacketTime(player, hideMessage, hideDelayMillis);
		});
	}

	/**
	 * 返回解封首领出现时广播的消息。
	 * Returns the message broadcast when the unsealed boss appears.
	 */
	protected abstract SM_SYSTEM_MESSAGE spawnMessage();

	/**
	 * 返回解封首领延迟显示的提示消息。
	 * Returns the delayed notice for the unsealed boss.
	 */
	protected abstract SM_SYSTEM_MESSAGE hideMessage();

	/**
	 * 返回延迟提示的等待时间。
	 * Returns the delay before the hidden-boss notice is sent.
	 */
	protected abstract int hideDelayMillis();

	/**
	 * 返回死亡时会掉落宝箱的 NPC 模板 ID。
	 * Returns the NPC template IDs that drop treasure chests on death.
	 */
	protected abstract Set<Integer> treasureChestNpcIds();
}
