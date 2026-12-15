package com.aionemu.gameserver.ai.instance.theobomosTestChamber;

import com.aionemu.gameserver.ai.AbstractIfritAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 狄奥波莫斯试炼场副本的亵渎伊夫利特 AI，保留其首领 NPC 标识。
 * Desecrated Ifrit AI for Theobomos Test Chamber, preserving its boss NPC identifier.
 * @author Rinzler
 * @author Ranastic (Encom)
 */
@AIName("IDF6_Lap_GodElemental_67_Ah")
public class DesecratedIfritAI2 extends AbstractIfritAI2 {

	private static final int BOSS_NPC_ID = 220426;

	@Override
	protected int bossNpcId() {
		return BOSS_NPC_ID;
	}
}
