package com.aionemu.gameserver.ai.instance.dragonLordRefuge;

import com.aionemu.gameserver.ai2.AIName;

/**
 * Dragon Lord Refuge 副本 NPC AI：Calindi Flamelord（@AIName "calindi"）。
 * Dragon Lord Refuge instance NPC AI: Calindi Flamelord (@AIName "calindi").
 * @author Encom
 */
@AIName("calindi")
public class CalindiFlamelordAI2 extends AbstractCalindiAI2 {

	private static final int VICTORY_NPC_ID = 730695;

	public CalindiFlamelordAI2() {
		super(VICTORY_NPC_ID);
	}
}
