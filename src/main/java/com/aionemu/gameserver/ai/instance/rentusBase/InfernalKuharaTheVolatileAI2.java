package com.aionemu.gameserver.ai.instance.rentusBase;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 兰图斯基地副本的炼狱库哈拉 AI，死亡后生成炼狱宝物箱。
 * Infernal Kuhara AI for Rentus Base, spawning the infernal treasure box on death.
 * @author Encom
 */
@AIName("infernal_kuhara_the_volatile")
public class InfernalKuharaTheVolatileAI2 extends AbstractKuharaTheVolatileAI2 {

	private static final int TREASURE_BOX_NPC_ID = 236705;

	@Override
	protected int treasureBoxNpcId() {
		return TREASURE_BOX_NPC_ID;
	}
}
