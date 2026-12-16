package com.aionemu.gameserver.ai.rvr;

import java.util.Map;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.HTMLService;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.World;

/**
 * RvR 战场十二位将军与军官共用的存活计时、死亡指南发送和战况公告流程。
 * Shared lifetime, death guide delivery and battle-status announcements for the twelve RvR generals and officers.
 */
@AIName("rvr_general, rvr_officer")
public class RvrBossAI2 extends AggressiveNpcAI2 {

	private static final int GUIDE_RANGE = 15;
	private static final int LIFETIME_MILLIS = 3_540_000;
	private static final String GUIDE_HTML = "Rvr_Guide";
	private static final Map<Integer, SM_SYSTEM_MESSAGE> DEATH_NOTICES = Map.ofEntries(
		Map.entry(857733, SM_SYSTEM_MESSAGE.STR_MSG_RVR_LF3_BOSS_HEAL_NOTICE_01),
		Map.entry(857734, SM_SYSTEM_MESSAGE.STR_MSG_RVR_LF3_BOSS_HEAL_NOTICE_02),
		Map.entry(857735, SM_SYSTEM_MESSAGE.STR_MSG_RVR_LF3_BOSS_HEAL_NOTICE_03),
		Map.entry(857740, SM_SYSTEM_MESSAGE.STR_MSG_RVR_DF3_BOSS_HEAL_NOTICE_01),
		Map.entry(857741, SM_SYSTEM_MESSAGE.STR_MSG_RVR_DF3_BOSS_HEAL_NOTICE_02),
		Map.entry(857742, SM_SYSTEM_MESSAGE.STR_MSG_RVR_DF3_BOSS_HEAL_NOTICE_03),
		Map.entry(857737, SM_SYSTEM_MESSAGE.STR_MSG_RVR_LF3_BOSS_KILL_NOTICE_01),
		Map.entry(857738, SM_SYSTEM_MESSAGE.STR_MSG_RVR_LF3_BOSS_KILL_NOTICE_02),
		Map.entry(857739, SM_SYSTEM_MESSAGE.STR_MSG_RVR_LF3_BOSS_KILL_NOTICE_03),
		Map.entry(857744, SM_SYSTEM_MESSAGE.STR_MSG_RVR_DF3_BOSS_KILL_NOTICE_01),
		Map.entry(857745, SM_SYSTEM_MESSAGE.STR_MSG_RVR_DF3_BOSS_KILL_NOTICE_02),
		Map.entry(857746, SM_SYSTEM_MESSAGE.STR_MSG_RVR_DF3_BOSS_KILL_NOTICE_03));

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		ThreadPoolManager.getInstance().schedule(() -> AI2Actions.deleteOwner(RvrBossAI2.this), LIFETIME_MILLIS);
	}

	@Override
	protected void handleDied() {
		SM_SYSTEM_MESSAGE notice = DEATH_NOTICES.get(getNpcId());
		if (notice != null) {
			sendRvrGuide();
			World.getInstance().doOnAllPlayers(player -> PacketSendUtility.sendPacket(player, notice));
		}
		super.handleDied();
	}

	private void sendRvrGuide() {
		World.getInstance().doOnAllPlayers(player -> {
			if (MathUtil.isIn3dRange(player, getOwner(), GUIDE_RANGE)) {
				HTMLService.sendGuideHtml(player, GUIDE_HTML);
			}
		});
	}
}
