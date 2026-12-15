package com.aionemu.gameserver.ai.worlds.panesterra;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AI2Request;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUESTION_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_TARGET_UPDATE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_TRANSFORM;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * Panesterra 区域 NPC AI：Temple Gate（@AIName "Temple_Gate"），继承 NpcAI2。
 * Panesterra zone NPC AI: Temple Gate (@AIName "Temple_Gate"), extends NpcAI2.
 *
 * @author Encom
 */
@AIName("Temple_Gate")
public class Temple_GateAI2 extends NpcAI2 {

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	protected void handleUseItemFinish(Player player) {
		if (player.getLevel() >= 65) {
			// 是否要通过城门？ / Do you want to pass through the castle gate ?
			AI2Actions.addRequest(this, player, SM_QUESTION_WINDOW.STR_ASK_PASS_BY_GATE, getOwner().getObjectId(), 10, new AI2Request() {
				private boolean decisionTaken = false;

				@Override
				public void acceptRequest(Creature requester, Player responder) {
					if (!decisionTaken) {
						decisionTaken = true;
						moveToAcrossTempleGate(responder);
					}
				}

				@Override
				public void denyRequest(Creature requester, Player responder) {
					decisionTaken = true;
				}
			});
		} else {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_CANNOT_USE_DOOR_FAR_FROM_NPC);
		}
	}

	private void moveToAcrossTempleGate(Player responder) {
		int worldId = responder.getWorldId();
		double radian = Math.toRadians(MathUtil.convertHeadingToDegree(responder.getHeading()));
		float x = (float) (Math.cos(radian) * 18.0D); //Move Forward 18M.
		float y = (float) (Math.sin(radian) * 18.0D); //Move Forward 18M.
		responder.getEffectController().updatePlayerEffectIcons();
		PacketSendUtility.sendPacket(responder, new SM_TARGET_UPDATE(responder));
		PacketSendUtility.broadcastPacketAndReceive(responder, new SM_TRANSFORM(responder, true));
		PacketSendUtility.broadcastPacketAndReceive(responder, new SM_TRANSFORM(responder, responder.getTransformedModelId(), true, responder.getTransformedItemId()));
		TeleportService2.teleportTo(responder, worldId, responder.getX() + x, responder.getY() + y, responder.getZ(), (byte) 0);
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
