package com.aionemu.gameserver.ai.instance.rentusBase;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 兰图斯基地副本的库哈拉 AI，死亡后生成普通宝物箱。
 * Kuhara AI for Rentus Base, spawning the standard treasure box on death.
 * @author Encom
 */
@AIName("kuhara_the_volatile")
public class KuharaTheVolatileAI2 extends AbstractKuharaTheVolatileAI2 {

	private static final int TREASURE_BOX_NPC_ID = 219215;

	@Override
	protected int treasureBoxNpcId() {
		return TREASURE_BOX_NPC_ID;
	}
}
