package com.aionemu.gameserver.ai.instance.evergaleCanyon;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 常青峡谷 I 天族传送节点。
 * Elyos I teleport node in Evergale Canyon.
 */
@AIName("IDEternity_W_Tele_I_To_OP_L_Up")
public class EvergaleTeleportIElyosAI2 extends AbstractEvergaleTeleportAI2 {

	@Override
	protected NodeState nodeState() {
		return NodeState.ELYOS;
	}

	@Override
	protected TeleportSite teleportSite() {
		return EvergaleTeleportSites.I;
	}
}
