package com.aionemu.gameserver.ai.instance.steelRake;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 钢铁耙号主甲板上的驯兽师阿尼基基，控制巡逻并与随从一起触发事件。
 * Tamer Anikiki on the Steel Rake main deck, controlling the patrol and encounter trigger.
 */
@AIName("tamer_anikiki")
public class TamerAnikikiAI2 extends AbstractAnikikiAI2 {

	private static final int PRIMARY_NPC_ID = 215412;
	private static final String WALKER_ID = "3001000001";
	private static final int QUEST_DURATION_SECONDS = 300;

	@Override
	protected int primaryNpcId() {
		return PRIMARY_NPC_ID;
	}

	@Override
	protected String walkerId() {
		return WALKER_ID;
	}

	@Override
	protected int questDurationSeconds() {
		return QUEST_DURATION_SECONDS;
	}

	@Override
	public int modifyOwnerDamage(int damage) {
		return 1;
	}

	@Override
	public int modifyDamage(int damage) {
		return 1;
	}
}
