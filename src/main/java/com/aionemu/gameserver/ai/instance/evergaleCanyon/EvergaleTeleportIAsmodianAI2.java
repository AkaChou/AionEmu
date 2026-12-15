package com.aionemu.gameserver.ai.instance.evergaleCanyon;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 常青峡谷 I 魔族传送节点。
 * Asmodian I teleport node in Evergale Canyon.
 */
@AIName("IDEternity_W_Tele_I_To_OP_D_Up")
public class EvergaleTeleportIAsmodianAI2 extends AbstractEvergaleTeleportAI2 {

	@Override
	protected NodeState nodeState() {
		return NodeState.ASMODIANS;
	}

	@Override
	protected TeleportSite teleportSite() {
		return EvergaleTeleportSites.I;
	}
}
