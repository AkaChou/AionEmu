package com.aionemu.gameserver.ai.instance.dragonLordRefuge;

import com.aionemu.gameserver.ai2.AIName;

/**
 * Dragon Lord Refuge 副本 NPC AI：Tiamat Woman Form（@AIName "tiamat_woman_form"）。
 * Dragon Lord Refuge instance NPC AI: Tiamat Woman Form (@AIName "tiamat_woman_form").
 * @author Encom
 */
@AIName("tiamat_woman_form")
public class Tiamat_Woman_FormAI2 extends AbstractTiamatWomanFormAI2 {

	private static final int CALINDI_NPC_ID = 219359;

	public Tiamat_Woman_FormAI2() {
		super(CALINDI_NPC_ID);
	}
}
