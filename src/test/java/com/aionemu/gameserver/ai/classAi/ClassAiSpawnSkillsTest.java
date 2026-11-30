package com.aionemu.gameserver.ai.classAi;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * 职业 AI 生成技能表测试：锁定典型模板、特例顺序与未知 ID 行为。
 * Class-AI spawn skill table tests: lock representative templates, special-case order and unknown-id behavior.
 */
class ClassAiSpawnSkillsTest {

	@Test
	void invisibleNpcKeepsItsOriginalSkillGroups() {
		assertArrayEquals(new int[] {18168}, skillsFor(ClassAiSpawnSkills.Kind.INVISIBLE, 214833));
		assertArrayEquals(new int[] {20665}, skillsFor(ClassAiSpawnSkills.Kind.INVISIBLE, 219878));
		assertArrayEquals(new int[] {20962}, skillsFor(ClassAiSpawnSkills.Kind.INVISIBLE, 235565));
	}

	@Test
	void mageSpecialsStayInTheirOriginalOrder() {
		assertArrayEquals(new int[] {16980}, skillsFor(ClassAiSpawnSkills.Kind.MAGE, 211596));
		assertArrayEquals(new int[] {16980}, skillsFor(ClassAiSpawnSkills.Kind.MAGE, 212734));
		assertArrayEquals(new int[] {18168}, skillsFor(ClassAiSpawnSkills.Kind.MAGE, 214867));
		assertArrayEquals(new int[] {20656}, skillsFor(ClassAiSpawnSkills.Kind.MAGE, 233912));
	}

	@Test
	void rangerAndPriestSpecialsArePreserved() {
		assertArrayEquals(new int[] {18168}, skillsFor(ClassAiSpawnSkills.Kind.RANGER, 214846));
		assertArrayEquals(new int[] {20656}, skillsFor(ClassAiSpawnSkills.Kind.PRIEST, 233915));
		assertArrayEquals(new int[] {20700}, skillsFor(ClassAiSpawnSkills.Kind.PRIEST, 230804));
		assertArrayEquals(new int[] {20700}, skillsFor(ClassAiSpawnSkills.Kind.PRIEST, 230805));
	}

	@Test
	void unknownNpcDoesNotReceiveAnySkill() {
		assertTrue(skillsFor(ClassAiSpawnSkills.Kind.INVISIBLE, 1).length == 0);
		assertTrue(skillsFor(ClassAiSpawnSkills.Kind.MAGE, 1).length == 0);
		assertTrue(skillsFor(ClassAiSpawnSkills.Kind.RANGER, 1).length == 0);
		assertTrue(skillsFor(ClassAiSpawnSkills.Kind.PRIEST, 1).length == 0);
	}

	private static int[] skillsFor(ClassAiSpawnSkills.Kind kind, int npcId) {
		return ClassAiSpawnSkills.skillsFor(kind, npcId);
	}
}
