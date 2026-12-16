package com.aionemu.gameserver.ai.instance.steelRakeCabin;

import com.aionemu.gameserver.ai.instance.steelRake.AbstractAnikikiAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 钢铁耙号船舱中的阿尼基基，控制巡逻并与随从一起触发事件。
 * Anikiki in the Steel Rake Cabin, controlling the patrol and encounter trigger.
 */
@AIName("anikiki")
public class AnikikiAI2 extends AbstractAnikikiAI2 {

	private static final int PRIMARY_NPC_ID = 219040;
	private static final String WALKER_ID = "3004600001";
	private static final int QUEST_DURATION_SECONDS = 900;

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
}
