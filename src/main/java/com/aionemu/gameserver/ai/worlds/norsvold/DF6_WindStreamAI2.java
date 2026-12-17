package com.aionemu.gameserver.ai.worlds.norsvold;

import com.aionemu.gameserver.ai.worlds.AbstractF6WindStreamAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * Norsvold 区域 NPC AI：DF6 Wind Stream（@AIName "DF6_WindStream"），继承 AbstractF6WindStreamAI2。
 * Norsvold zone NPC AI: DF6 Wind Stream (@AIName "DF6_WindStream"), extends AbstractF6WindStreamAI2.
 * @author Encom
 */
@AIName("DF6_WindStream")
public class DF6_WindStreamAI2 extends AbstractF6WindStreamAI2 {

	private static final WindStreamSetup SETUP = createWindStreamSetup(220110000, 857864, 857865, 1661.18f,
		1956.75f, 197.8f, 1661.0259f, 1956.8621f, 200.32886f, 2449, 301);

	@Override
	protected WindStreamSetup windStreamSetup() {
		return SETUP;
	}
}
