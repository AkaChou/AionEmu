package com.aionemu.gameserver.ai.kisk;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.state.CreatureVisualState;
import com.aionemu.gameserver.network.aion.serverpackets.SM_PLAYER_STATE;
import com.aionemu.gameserver.skillengine.effect.AbnormalState;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * KISK 复活点 AI：Hidden Kisk（@AIName "hidden_kisk"），继承 AbstractKiskAI2。
 * KISK resurrection-point AI: Hidden Kisk (@AIName "hidden_kisk"), extends AbstractKiskAI2.
 *
 * @author Encom
 */
@AIName("hidden_kisk")
public class HiddenKiskAI2 extends AbstractKiskAI2 {

	private static final int HIDE_DELAY_MILLIS = 180_000;

	@Override
	public void handleSpawned() {
		if (!isAlreadyDead()) {
			ThreadPoolManager.getInstance().schedule(() -> {
				getOwner().getEffectController().setAbnormal(AbnormalState.HIDE.getId());
				getOwner().setVisualState(CreatureVisualState.HIDE1);
				PacketSendUtility.broadcastPacket(getOwner(), new SM_PLAYER_STATE(getOwner()));
			}, HIDE_DELAY_MILLIS);
		}
		super.handleSpawned();
	}
}
