package com.aionemu.gameserver.ai.instance.evergaleCanyon;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 常青峡谷 G 魔族传送节点。
 * Asmodian G teleport node in Evergale Canyon.
 */
@AIName("IDEternity_W_Tele_G_To_OP_D_Up")
public class EvergaleTeleportGAsmodianAI2 extends AbstractEvergaleTeleportAI2 {

	@Override
	protected NodeState nodeState() {
		return NodeState.ASMODIANS;
	}

	@Override
	protected TeleportSite teleportSite() {
		return EvergaleTeleportSites.G;
	}
}
