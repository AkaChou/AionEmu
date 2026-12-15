package com.aionemu.gameserver.ai.instance.evergaleCanyon;

import com.aionemu.gameserver.ai.instance.evergaleCanyon.AbstractEvergaleTeleportAI2.TeleportNode;
import com.aionemu.gameserver.ai.instance.evergaleCanyon.AbstractEvergaleTeleportAI2.TeleportSite;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 常青峡谷四处传送节点的固定配置表。
 * Fixed configuration table for the four Evergale Canyon teleport locations.
 */
final class EvergaleTeleportSites {

	static final TeleportSite B3 = new TeleportSite(
		new TeleportNode(835278, 835453, 323),
		new TeleportNode(835290, 835454, 327),
		746.86560f, 850.73126f, 347.88959f, 257,
		SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_09,
		SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_01,
		SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_02);
	static final TeleportSite E = new TeleportSite(
		new TeleportNode(835279, 835453, 302),
		new TeleportNode(835291, 835454, 303),
		451.62146f, 1079.1924f, 347.28760f, 258,
		SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_10,
		SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_03,
		SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_04);
	static final TeleportSite G = new TeleportSite(
		new TeleportNode(835277, 835453, 306),
		new TeleportNode(835289, 835454, 319),
		719.26935f, 396.20844f, 305.75839f, 256,
		SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_12,
		SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_07,
		SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_08);
	static final TeleportSite I = new TeleportSite(
		new TeleportNode(835280, 835453, 300),
		new TeleportNode(835292, 835454, 298),
		1035.4257f, 1065.4717f, 350.2265f, 56,
		SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_11,
		SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_05,
		SM_SYSTEM_MESSAGE.STR_MSG_IDEternity_War_tele_06);

	private EvergaleTeleportSites() {
	}
}
