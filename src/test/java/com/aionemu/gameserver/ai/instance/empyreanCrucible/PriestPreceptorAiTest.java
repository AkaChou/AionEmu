package com.aionemu.gameserver.ai.instance.empyreanCrucible;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对永恒之塔试炼两位祭司首领的注册、召唤表、阶段常量和共享清理流程。
 * Verifies registrations, summon tables, phase constants and shared cleanup for both Empyrean Crucible
 * priest preceptors.
 */
class PriestPreceptorAiTest {

	private static final Path BASE_PATH = Path.of(
		"src/main/java/com/aionemu/gameserver/ai/instance/empyreanCrucible/AbstractPriestPreceptorAI2.java");

	@Test
	void preceptorsKeepTheirRegistrationsAndSummonTables() throws ReflectiveOperationException {
		assertPreceptor(PriestElyosPreceptorAI2.class, "priest_elyos_preceptor",
			List.of(282366, 282367, 282368));
		assertPreceptor(PriestAsmodianPreceptorAI2.class, "priest_asmodians_preceptor",
			List.of(282369, 282370, 282371));
		for (Class<?> type : List.of(PriestElyosPreceptorAI2.class, PriestAsmodianPreceptorAI2.class)) {
			List<String> methods = Arrays.stream(type.getDeclaredMethods())
				.filter(method -> !method.isSynthetic())
				.map(Method::getName)
				.toList();
			assertEquals(List.of("summonNpcIds"), methods);
		}
	}

	@Test
	void sharedBaseKeepsItsPhaseSkillsAndRanges() throws ReflectiveOperationException {
		assertEquals(19612, staticField("SPAWN_BUFF_SKILL_ID"));
		assertEquals(19611, staticField("SEVENTY_FIVE_SKILL_ID"));
		assertEquals(19610, staticField("TWENTY_FIVE_SKILL_ID"));
		assertEquals(19614, staticField("AREA_SKILL_ID"));
		assertEquals(19594, staticField("SOUL_SICKNESS_SKILL_ID"));
		assertEquals(4, staticField("SOUL_SICKNESS_SKILL_LEVEL"));
		assertEquals(46, staticField("SKILL_LEVEL"));
		assertEquals(75, staticField("FIRST_PHASE_HP_PERCENT"));
		assertEquals(25, staticField("FINAL_PHASE_HP_PERCENT"));
		assertEquals(25, staticField("TARGET_RANGE"));
		assertEquals(1000, staticField("SPAWN_BUFF_DELAY_MILLIS"));
		assertEquals(2000, staticField("SUMMON_DELAY_MILLIS"));
		assertEquals(5000, staticField("AREA_CAST_DELAY_MILLIS"));
		assertEquals(1000, staticField("SOUL_SICKNESS_DELAY_MILLIS"));
		assertEquals(50, staticField("SOUL_SICKNESS_HP_PERCENT"));
	}

	@Test
	void cleanupAndResetKeepTheirOrder() throws IOException {
		String source = Files.readString(BASE_PATH);
		String despawn = methodBody(source, "private void despawnNpcs()");
		assertTrue(despawn.contains("for (int npcId : summonNpcIds())"));
		assertTrue(despawn.indexOf("summonNpcIds()") < despawn.indexOf("despawnNpc("));
		String backHome = methodBody(source, "protected void handleBackHome()");
		assertTrue(backHome.indexOf("seventyFiveEventStarted.set(false)")
			< backHome.indexOf("twentyFiveEventStarted.set(false)"));
		assertTrue(backHome.indexOf("twentyFiveEventStarted.set(false)")
			< backHome.indexOf("super.handleDied()"));
	}

	private static void assertPreceptor(Class<?> type, String registrationName,
		List<Integer> summonNpcIds) throws ReflectiveOperationException {
		assertSame(AbstractPriestPreceptorAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		AbstractPriestPreceptorAI2 preceptor =
			(AbstractPriestPreceptorAI2) type.getDeclaredConstructor().newInstance();
		assertEquals(summonNpcIds, preceptor.summonNpcIds());
	}

	private static Object staticField(String name) throws ReflectiveOperationException {
		Field field = AbstractPriestPreceptorAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private static String methodBody(String source, String signature) {
		int start = source.indexOf(signature);
		assertTrue(start >= 0, signature + " must exist");
		int brace = source.indexOf('{', start);
		int depth = 0;
		for (int i = brace; i < source.length(); i++) {
			char ch = source.charAt(i);
			if (ch == '{') {
				depth++;
			} else if (ch == '}') {
				depth--;
				if (depth == 0) {
					return source.substring(brace + 1, i);
				}
			}
		}
		throw new AssertionError(signature + " was not closed");
	}
}
