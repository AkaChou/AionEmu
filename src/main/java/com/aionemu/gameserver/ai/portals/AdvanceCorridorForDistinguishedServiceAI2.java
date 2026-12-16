package com.aionemu.gameserver.ai.portals;

import java.util.Set;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 战功晋升走廊传送门，低于等级门槛时保持静默。
 * Distinguished-service advancement corridor portal that stays silent below its level gate.
 */
@AIName("advance_corridor_distinguished")
public class AdvanceCorridorForDistinguishedServiceAI2 extends AbstractPanesterraPortalAI2 {

	private static final Set<Integer> DIALOG_NPC_IDS = Set.of(730967, 730968);

	@Override
	protected Set<Integer> dialogNpcIds() {
		return DIALOG_NPC_IDS;
	}

	@Override
	protected SM_SYSTEM_MESSAGE levelDeniedMessage() {
		return null;
	}
}
