package com.aionemu.gameserver.ai.instance.theobomosLab;

import com.aionemu.gameserver.ai.AbstractIfritAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 狄奥波莫斯实验室副本的堕落伊夫利特 AI，保留其首领 NPC 标识。
 * Corrupted Ifrit AI for Theobomos Lab, preserving its boss NPC identifier.
 * @author Rinzler
 * @author Ranastic (Encom)
 */
@AIName("corrupted_ifrit")
public class CorruptedIfritAI2 extends AbstractIfritAI2 {

	private static final int BOSS_NPC_ID = 237251;

	@Override
	protected int bossNpcId() {
		return BOSS_NPC_ID;
	}
}
