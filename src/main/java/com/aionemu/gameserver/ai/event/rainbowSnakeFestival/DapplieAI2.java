package com.aionemu.gameserver.ai.event.rainbowSnakeFestival;

import java.util.List;
import java.util.Set;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 彩虹蛇节中随机给予两种高位净化增益的活动 NPC 达普莉。
 * Dapplie, the Rainbow Snake Festival NPC that randomly grants one of two upper purification buffs.
 */
@AIName("dapplie")
public class DapplieAI2 extends AbstractRainbowSnakeFestivalAI2 {

	private static final Set<Integer> DIALOG_NPC_IDS = Set.of(832964, 832975);
	private static final List<Integer> MANAGED_SKILL_IDS = List.of(10976, 10977, 10978, 10979);
	private static final List<Integer> REWARD_SKILL_IDS = List.of(10978, 10979);

	@Override
	protected Set<Integer> dialogNpcIds() {
		return DIALOG_NPC_IDS;
	}

	@Override
	protected List<Integer> managedSkillIds() {
		return MANAGED_SKILL_IDS;
	}

	@Override
	protected List<Integer> rewardSkillIds() {
		return REWARD_SKILL_IDS;
	}
}
