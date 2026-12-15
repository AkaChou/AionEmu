package com.aionemu.gameserver.ai.wealhtheowKeep;

import java.util.List;

import com.aionemu.gameserver.ai.AbstractShortCycleSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.World;

/**
 * 维尔索要塞首领的周期牺牲品生成、死亡宝箱和全服公告流程。
 * Periodic sacrifice spawning, death chests and world announcements for the Wealhtheow Keep boss.
 */
@AIName("wealhtheow_keep_boss")
public class WealhtheowKeepBossAI2 extends AbstractShortCycleSummonBossAI2 {

	private static final int EXPLOSIVE_SACRIFICE_NPC_ID = 855262;
	private static final int TREASURE_CHEST_NPC_ID = 701481;
	private static final int TREASURE_CHEST_DELAY_MILLIS = 10000;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		World.getInstance().doOnAllPlayers(player ->
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_LDF5_Fortress_RuneElite));
	}

	@Override
	protected void runPhaseTick() {
		spawnPhaseHelpers(this::spawnExplosiveSacrifice);
	}

	private void spawnExplosiveSacrifice(Player player) {
		spawnPhaseHelperAtPlayer(player, EXPLOSIVE_SACRIFICE_NPC_ID);
	}

	@Override
	protected List<Integer> phaseHelperNpcIds() {
		return List.of(EXPLOSIVE_SACRIFICE_NPC_ID);
	}

	@Override
	protected boolean cancelsPhaseTaskBeforeHelperCleanup() {
		return false;
	}

	@Override
	protected void onAfterHelperCleanupBeforeTaskCancellation() {
		ThreadPoolManager.getInstance().schedule(this::spawnTreasureChests, TREASURE_CHEST_DELAY_MILLIS);
		announceTreasureChest();
	}

	private void spawnTreasureChests() {
		spawn(TREASURE_CHEST_NPC_ID, 780.46515f, 288.62924f, 143.18782f, (byte) 45);
		spawn(TREASURE_CHEST_NPC_ID, 787.1314f, 288.72644f, 143.20233f, (byte) 30);
		spawn(TREASURE_CHEST_NPC_ID, 793.9525f, 289.05054f, 143.18248f, (byte) 15);
	}

	private void announceTreasureChest() {
		getPosition().getWorldMapInstance().doOnAllPlayers(player ->
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_IDAbRe_Core_NmdC_BoxSpawn));
	}
}
