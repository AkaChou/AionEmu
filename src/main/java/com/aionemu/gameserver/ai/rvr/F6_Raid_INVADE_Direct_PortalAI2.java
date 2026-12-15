package com.aionemu.gameserver.ai.rvr;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AI2Request;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUESTION_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * RvR 相关 NPC AI：F6 Raid INVADE Direct Portal（@AIName "F6_Raid_INVADE_Direct_Portal"），继承 NpcAI2。
 * RvR-related NPC AI: F6 Raid INVADE Direct Portal (@AIName "F6_Raid_INVADE_Direct_Portal"), extends NpcAI2.
 *
 * @author Encom
 */
@AIName("F6_Raid_INVADE_Direct_Portal")
public class F6_Raid_INVADE_Direct_PortalAI2 extends NpcAI2 {

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	protected void handleUseItemFinish(Player player) {
		if (player.getLevel() >= 66) {
			// 是否要通过军团裂隙旅行？ / Do you want to travel through the Legion Rift ?
			AI2Actions.addRequest(this, player, SM_QUESTION_WINDOW.STR_ASK_PASS_BY_RVR_DIRECT_PORTAL, getOwner().getObjectId(), 10, new AI2Request() {
				private boolean decisionTaken = false;

				@Override
				public void acceptRequest(Creature requester, Player responder) {
					if (!decisionTaken) {
						switch (getNpcId()) {
							case 835522: //F6_Raid_INVADE_DirectPortal_Start_D.
								if (responder.getCommonData().getRace() == Race.ASMODIANS) {
									transferInvasion2(responder);
								}
								break;
							case 835523: //F6_Raid_INVADE_DirectPortal_Start_L.
								if (responder.getCommonData().getRace() == Race.ELYOS) {
									transferInvasion1(responder);
								}
								break;
						}
						decisionTaken = true;
					}
				}

				@Override
				public void denyRequest(Creature requester, Player responder) {
					decisionTaken = true;
				}
			});
		} else {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_CANNOT_USE_INVADE_DIRECT_PORTAL_LEVEL_LIMIT);
		}
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

	/**
	 * @param responder 天族 / Elyos
	 */
	private void transferInvasion1(Player responder) {
		TeleportService2.teleportTo(responder, 220110000, 2406.4836f, 1819.9683f, 226.93954f, (byte) 116);
	}

	/**
	 * @param responder 魔族 / Asmodians
	 */
	private void transferInvasion2(Player responder) {
		TeleportService2.teleportTo(responder, 210100000, 2672.5808f, 1438.1235f, 226.1613f, (byte) 118);
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		if (getNpcId() == 835522 || getNpcId() == 835523) {
			//F6_Raid_INVADE_DirectPortal_Start_D.
			//F6_Raid_INVADE_DirectPortal_Start_L.
			startLifeTask();
		}
	}

	private void startLifeTask() {
		ThreadPoolManager.getInstance().schedule(() -> AI2Actions.deleteOwner(F6_Raid_INVADE_Direct_PortalAI2.this), 3540000);
	}
}
