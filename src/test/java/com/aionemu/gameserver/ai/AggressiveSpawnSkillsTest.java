package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 主动攻击型 NPC 出生增益表测试：锁定典型模板、Boss 叠加顺序与未知 ID 行为。
 * Spawn buff table tests: lock representative templates, boss buff order and unknown-id behavior.
 */
class AggressiveSpawnSkillsTest {

	@Test
	void ordinaryNpcReceivesItsSingleBuff() {
		assertEquals(List.of(22988), skillsFor(220308));
	}

	@Test
	void bossReceivesAllFourBuffsInTheOriginalSwitchOrder() {
		assertEquals(List.of(22988, 22989, 22990, 22987), skillsFor(244489));
	}

	@Test
	void lateGameFamiliesKeepTheirOriginalBuffs() {
		assertEquals(List.of(17753), skillsFor(246388));
		assertEquals(List.of(22943), skillsFor(857800));
		assertEquals(List.of(22945), skillsFor(857786));
		assertEquals(List.of(22944), skillsFor(857787));
		assertEquals(List.of(22969), skillsFor(857788));
	}

	@Test
	void unknownNpcDoesNotReceiveAnyBuff() {
		assertTrue(skillsFor(1).isEmpty());
	}

	private static List<Integer> skillsFor(int npcId) {
		List<Integer> skills = new ArrayList<>();
		AggressiveSpawnSkills.forEachSkill(npcId, skills::add);
		return skills;
	}
}
