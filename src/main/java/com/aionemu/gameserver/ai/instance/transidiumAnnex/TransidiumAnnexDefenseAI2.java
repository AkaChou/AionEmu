package com.aionemu.gameserver.ai.instance.transidiumAnnex;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * Transidium Annex 进阶走廊护盾与机库控制器共用的首次受击广播。
 * Shared first-attack announcement for Transidium Annex corridor shields and hangar controllers.
 */
@AIName("advance_corridor_shield, hangar_controller")
public class TransidiumAnnexDefenseAI2 extends NpcAI2 {

	private static final Map<Integer, SM_SYSTEM_MESSAGE> ATTACK_MESSAGES = Map.of(
		297306, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_PORTAL_DEST_69_ATTACKED,
		297307, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_PORTAL_DEST_70_ATTACKED,
		297308, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_PORTAL_DEST_71_ATTACKED,
		297309, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_PORTAL_DEST_72_ATTACKED,
		297310, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_TANK_A_ATTACKED,
		297311, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_TANK_B_ATTACKED,
		297312, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_TANK_C_ATTACKED,
		297313, SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_TANK_D_ATTACKED);

	private final AtomicBoolean attackAnnounced = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (attackAnnounced.compareAndSet(false, true)) {
			announceAttack(ATTACK_MESSAGES.get(getNpcId()));
		}
	}

	private void announceAttack(SM_SYSTEM_MESSAGE message) {
		if (message == null) {
			return;
		}
		getPosition().getWorldMapInstance().doOnAllPlayers(player -> {
			if (player.isOnline()) {
				PacketSendUtility.sendPacket(player, message);
			}
		});
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
