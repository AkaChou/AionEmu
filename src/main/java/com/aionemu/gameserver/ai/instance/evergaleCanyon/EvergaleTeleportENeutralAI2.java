package com.aionemu.gameserver.ai.instance.evergaleCanyon;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 常青峡谷 E 中立传送节点。
 * Neutral E teleport node in Evergale Canyon.
 */
@AIName("IDEternity_W_Tele_E_To_OP_Up")
public class EvergaleTeleportENeutralAI2 extends AbstractEvergaleTeleportAI2 {

	@Override
	protected NodeState nodeState() {
		return NodeState.NEUTRAL;
	}

	@Override
	protected TeleportSite teleportSite() {
		return EvergaleTeleportSites.E;
	}
}
