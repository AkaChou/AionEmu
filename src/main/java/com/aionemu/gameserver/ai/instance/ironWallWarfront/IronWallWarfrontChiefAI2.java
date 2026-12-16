package com.aionemu.gameserver.ai.instance.ironWallWarfront;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 铁壁战场两阵营战地族长共用的首次受击军官位置公告。
 * Shared first-attack officer-location announcements for both Iron Wall Warfront war chiefs.
 */
@AIName("IDF5TDWar_chief_d, IDF5TDWar_chief_l")
public class IronWallWarfrontChiefAI2 extends AggressiveNpcAI2 {

	private static final Map<Integer, SM_SYSTEM_MESSAGE> OFFICER_ATTACK_MESSAGES = Map.ofEntries(
		Map.entry(233498, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_01),
		Map.entry(233499, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_02),
		Map.entry(233500, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_03),
		Map.entry(233501, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_04),
		Map.entry(233502, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_05),
		Map.entry(233503, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_06),
		Map.entry(233504, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_07),
		Map.entry(233505, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_08),
		Map.entry(233506, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_09),
		Map.entry(233507, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Da_10),
		Map.entry(233518, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_01),
		Map.entry(233519, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_02),
		Map.entry(233520, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_03),
		Map.entry(233521, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_04),
		Map.entry(233522, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_05),
		Map.entry(233523, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_06),
		Map.entry(233524, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_07),
		Map.entry(233525, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_08),
		Map.entry(233526, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_09),
		Map.entry(233527, SM_SYSTEM_MESSAGE.STR_MSG_IDF5_TD_War_Officer_Li_10));

	private final AtomicBoolean attackAnnounced = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (attackAnnounced.compareAndSet(false, true)) {
			announceOfficerAttack(OFFICER_ATTACK_MESSAGES.get(getNpcId()));
		}
	}

	private void announceOfficerAttack(SM_SYSTEM_MESSAGE message) {
		if (message == null) {
			return;
		}
		getPosition().getWorldMapInstance().doOnAllPlayers(player -> {
			if (player.isOnline()) {
				PacketSendUtility.sendPacket(player, message);
			}
		});
	}
}
