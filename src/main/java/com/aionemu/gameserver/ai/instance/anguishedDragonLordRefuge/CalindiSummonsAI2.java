package com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge;

import com.aionemu.gameserver.ai.instance.dragonLordRefuge.AbstractCalindiSummonsAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.poll.AIAnswer;
import com.aionemu.gameserver.ai2.poll.AIAnswers;
import com.aionemu.gameserver.ai2.poll.AIQuestion;

/**
 * Anguished Dragon Lord Refuge 副本 NPC AI：Calindi Summons（@AIName "anguished_dragon_lord_refuge_calindisummon"）。
 * Anguished Dragon Lord Refuge instance NPC AI: Calindi Summons
 * (@AIName "anguished_dragon_lord_refuge_calindisummon").
 * @author Encom
 */
@AIName("anguished_dragon_lord_refuge_calindisummon")
public class CalindiSummonsAI2 extends AbstractCalindiSummonsAI2 {

	@Override
	protected AIAnswer pollInstance(AIQuestion question) {
		return switch (question) {
			case SHOULD_DECAY, SHOULD_RESPAWN, SHOULD_REWARD -> AIAnswers.NEGATIVE;
			default -> null;
		};
	}
}
