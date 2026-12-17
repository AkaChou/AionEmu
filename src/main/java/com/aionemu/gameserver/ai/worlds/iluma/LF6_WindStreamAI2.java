package com.aionemu.gameserver.ai.worlds.iluma;

import com.aionemu.gameserver.ai.worlds.AbstractF6WindStreamAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.World;

/**
 * Iluma 区域 NPC AI：LF6 Wind Stream（@AIName "LF6_WindStream"），继承 AbstractF6WindStreamAI2。
 * Iluma zone NPC AI: LF6 Wind Stream (@AIName "LF6_WindStream"), extends AbstractF6WindStreamAI2.
 * @author Encom
 */
@AIName("LF6_WindStream")
public class LF6_WindStreamAI2 extends AbstractF6WindStreamAI2 {

	private static final WindStreamSetup SETUP = createWindStreamSetup(210100000, 857862, 857863, 1494.05f,
		1411.85f, 335.94f, 1494.4084f, 1411.7194f, 331.51108f, 1281, 302);

	@Override
	protected WindStreamSetup windStreamSetup() {
		return SETUP;
	}

	@Override
	protected void afterStartScheduled() {
		announceWindPathInvasion();
	}

	private void announceWindPathInvasion() {
		World.getInstance().doOnAllPlayers(player -> {
			// 风道将在 1 分钟后消失。你需要离开风道。
			// The wind road will disappear in 1 minute. You need to exit the wind road.
			PacketSendUtility.playerSendPacketTime(player, SM_SYSTEM_MESSAGE.STR_MSG_Windpath_NOTICE_01, 3540000);
			// 通往防御护卫舰的风道将在 30 秒后消失。
			// The wind road to the defense frigate will vanish in 30 seconds.
			PacketSendUtility.playerSendPacketTime(player, SM_SYSTEM_MESSAGE.STR_MSG_LF6_G1_Windpath_Off_01, 3570000);
			// 风道将在 10 秒后消失。你需要离开风道。
			// The wind road will disappear in 10 seconds. You need to exit the wind road.
			PacketSendUtility.playerSendPacketTime(player, SM_SYSTEM_MESSAGE.STR_MSG_Windpath_NOTICE_02, 3590000);
		});
	}
}
