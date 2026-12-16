package com.aionemu.gameserver.ai.instance.cradleOfEternity;

import com.aionemu.gameserver.ai.AbstractOneShotSelfSkillAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 永恒摇篮中施放牺牲仪式、发送支援提示并按配置消失的 NPC AI。
 * NPC AI in Cradle of Eternity that casts Sacrificial Rite, announces delayed support and expires on schedule.
 */
@AIName("Jotun_Grunt")
public class JotunGruntAI2 extends AbstractOneShotSelfSkillAI2 {

	private static final int SKILL_ID = 23014;
	private static final int SKILL_LEVEL = 60;
	private static final int CAST_DELAY_MILLIS = 0;
	private static final int LIFETIME_MILLIS = 10_000;
	private static final int SUPPORT_MESSAGE_DELAY_MILLIS = 10_000;
	private static final boolean IMMOBILE = true;
	private static final boolean DELETE_OWNER_ON_DEATH = true;
	private static final OneShotEffect EFFECT = oneShotEffect(SKILL_ID, SKILL_LEVEL, CAST_DELAY_MILLIS,
		LIFETIME_MILLIS, IMMOBILE, DELETE_OWNER_ON_DEATH);

	@Override
	protected OneShotEffect effect() {
		return EFFECT;
	}

	@Override
	protected void deleteAfterLifetime() {
		PacketSendUtility.npcSendPacketTime(getOwner(),
			SM_SYSTEM_MESSAGE.STR_IDEternity_02_Nepilim_Summon_MSG_02, SUPPORT_MESSAGE_DELAY_MILLIS);
		super.deleteAfterLifetime();
	}
}
