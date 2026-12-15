package com.aionemu.gameserver.ai.instance.evergaleCanyon;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 常青峡谷 B3 天族传送节点。
 * Elyos B3 teleport node in Evergale Canyon.
 */
@AIName("IDEternity_W_Tele_B3_To_OP_L_Up")
public class EvergaleTeleportB3ElyosAI2 extends AbstractEvergaleTeleportAI2 {

	@Override
	protected NodeState nodeState() {
		return NodeState.ELYOS;
	}

	@Override
	protected TeleportSite teleportSite() {
		return EvergaleTeleportSites.B3;
	}
}
