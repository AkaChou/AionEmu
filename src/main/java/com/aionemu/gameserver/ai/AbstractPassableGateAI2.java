package com.aionemu.gameserver.ai;

import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AI2Request;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.AionObject;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUESTION_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_TARGET_UPDATE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_TRANSFORM;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.World;

/**
 * 可通过对话传送的城门共用的等级校验、确认请求和传送流程。
 * Shared level check, confirmation request and teleport flow for passable gates.
 */
public abstract class AbstractPassableGateAI2 extends NpcAI2 {

	private static final int CONFIRMATION_TIMEOUT_SECONDS = 10;
	private static final int DESTRUCTION_MESSAGE_ID = 1301049;

	/**
	 * 返回可使用城门的最低等级。
	 * Returns the minimum level required to use the gate.
	 */
	protected abstract int requiredLevel();

	/**
	 * 返回穿过城门后的传送距离。
	 * Returns the teleport distance travelled through the gate.
	 */
	protected abstract double travelDistance();

	/**
	 * 判断死亡时是否向玩家广播城门被摧毁。
	 * Determines whether destruction of the gate is broadcast to players on death.
	 */
	protected abstract boolean broadcastsDestruction();

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	@Override
	protected void handleUseItemFinish(Player player) {
		if (player.getLevel() < requiredLevel()) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_CANNOT_USE_DOOR_FAR_FROM_NPC);
			return;
		}
		AI2Actions.addRequest(this, player, SM_QUESTION_WINDOW.STR_ASK_PASS_BY_GATE, getOwner().getObjectId(),
			CONFIRMATION_TIMEOUT_SECONDS, new AI2Request() {
				private boolean decisionTaken;

				@Override
				public void acceptRequest(Creature requester, Player responder) {
					if (!decisionTaken) {
						decisionTaken = true;
						teleportAcross(responder);
					}
				}

				@Override
				public void denyRequest(Creature requester, Player responder) {
					decisionTaken = true;
				}
			});
	}

	private void teleportAcross(Player responder) {
		int worldId = responder.getWorldId();
		double radian = Math.toRadians(MathUtil.convertHeadingToDegree(responder.getHeading()));
		float x = (float) (Math.cos(radian) * travelDistance());
		float y = (float) (Math.sin(radian) * travelDistance());
		responder.getEffectController().updatePlayerEffectIcons();
		PacketSendUtility.sendPacket(responder, new SM_TARGET_UPDATE(responder));
		PacketSendUtility.broadcastPacketAndReceive(responder, new SM_TRANSFORM(responder, true));
		PacketSendUtility.broadcastPacketAndReceive(responder,
			new SM_TRANSFORM(responder, responder.getTransformedModelId(), true, responder.getTransformedItemId()));
		TeleportService2.teleportTo(responder, worldId, responder.getX() + x, responder.getY() + y, responder.getZ(),
			(byte) 0);
	}

	@Override
	protected void handleDied() {
		if (!broadcastsDestruction()) {
			super.handleDied();
			return;
		}
		World.getInstance().doOnAllPlayers(player -> {
			AionObject winner = getAggroList().getMostDamage();
			if (winner instanceof Creature kill) {
				AI2Actions.deleteOwner(this);
				// “种族”的“玩家名”摧毁了城门。 / "Player Name" of the "Race" destroyed the gate.
				PacketSendUtility.sendPacket(player,
					new SM_SYSTEM_MESSAGE(DESTRUCTION_MESSAGE_ID, kill.getRace().getRaceDescriptionId(), kill.getName()));
			}
		});
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
