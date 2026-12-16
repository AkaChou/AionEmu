package com.aionemu.gameserver.ai.event.rainbowSnakeFestival;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对彩虹蛇节 NPC 的对话目标、受管效果和随机奖励技能配置。
 * Verifies dialog targets, managed effects and random reward skills for Rainbow Snake Festival NPCs.
 */
class RainbowSnakeFestivalAiTest {

	@Test
	void dapplieKeepsUpperRewardSkillsAndCleanupOrder() throws ReflectiveOperationException {
		assertNpc(DapplieAI2.class, "dapplie", Set.of(832964, 832975),
			List.of(10976, 10977, 10978, 10979), List.of(10978, 10979));
	}

	@Test
	void motlieKeepsLowerRewardSkillsAndCleanupOrder() throws ReflectiveOperationException {
		assertNpc(MotlieAI2.class, "motlie", Set.of(832963, 832974),
			List.of(10976, 10977, 10978, 10979), List.of(10976, 10977));
	}

	private static <T extends AbstractRainbowSnakeFestivalAI2> void assertNpc(Class<T> type,
		String registrationName, Set<Integer> dialogNpcIds, List<Integer> managedSkillIds,
		List<Integer> rewardSkillIds) throws ReflectiveOperationException {
		T ai = type.getDeclaredConstructor().newInstance();
		assertEquals(AbstractRainbowSnakeFestivalAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		assertEquals(dialogNpcIds, ai.dialogNpcIds());
		assertEquals(managedSkillIds, ai.managedSkillIds());
		assertEquals(rewardSkillIds, ai.rewardSkillIds());
	}
}
