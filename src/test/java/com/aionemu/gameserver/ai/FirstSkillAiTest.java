package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对优先技能 AI 的注册、父类和共享出生技能施放助手。
 * Verifies registrations, parents and shared use-in-spawn skill helper for first-skill AIs.
 */
class FirstSkillAiTest {

	private static final Path AI_ROOT = Path.of("src/main/java/com/aionemu/gameserver/ai");

	@Test
	void firstSkillAisKeepTheirRegistrationsAndParents() throws ReflectiveOperationException {
		assertSame(GeneralNpcAI2.class, GeneralFirstSkillAI2.class.getSuperclass());
		assertEquals("general_first_skill", GeneralFirstSkillAI2.class.getAnnotation(AIName.class).value());
		assertSame(AggressiveNpcAI2.class, AggressiveFirstSkillAI2.class.getSuperclass());
		assertEquals("aggressive_first_skill",
			AggressiveFirstSkillAI2.class.getAnnotation(AIName.class).value());
		Method helper = GeneralNpcAI2.class.getDeclaredMethod("useSpawnedSkill");
		assertTrue(Modifier.isProtected(helper.getModifiers()));
		assertTrue(Modifier.isFinal(helper.getModifiers()));
		assertEquals(void.class, helper.getReturnType());
	}

	@Test
	void bothFirstSkillAisReuseTheHelperInAllThreeLifecycleHooks() throws IOException {
		for (String fileName : new String[] {
			"GeneralFirstSkillAI2.java", "AggressiveFirstSkillAI2.java"}) {
			String source = Files.readString(AI_ROOT.resolve(fileName));
			assertFalse(source.contains("SkillEngine"), fileName);
			assertEquals(3, spawnedSkillCalls(source), fileName);
		}
		String base = Files.readString(AI_ROOT.resolve("GeneralNpcAI2.java"));
		assertTrue(base.contains("getSkillList().getUseInSpawnedSkill()"));
		assertTrue(base.contains("useSkill();"));
	}

	private static int spawnedSkillCalls(String source) {
		String needle = "useSpawnedSkill();";
		int count = 0;
		int index = 0;
		while ((index = source.indexOf(needle, index)) >= 0) {
			count++;
			index += needle.length();
		}
		return count;
	}
}
