package com.aionemu.gameserver.ai.instance.dragonLordRefuge;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge.IDTiamatDrakanNamed65AlAI2;
import com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge.IDTiamatKalrindyNamed65AlAI2;
import com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge.IDTiamatT1CrackKeyNamed65AlAI2;
import com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge.IDTiamatT1CrystalKeyNamed65AlAI2;
import com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge.IDTiamatT1GravityKeyNamed65AlAI2;
import com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge.IDTiamatT1RageKeyNamed65AlAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对龙主避难所 AI 共用基类后保留的注册名、技能和召唤物配置。
 * Verifies registration names, skills and helper configuration retained by shared Dragon Lord Refuge AI bases.
 */
class DragonLordRefugeAiRegistrationTest {

	@Test
	void attackMinionsKeepTheirSkillsAndHelperOrder() throws ReflectiveOperationException {
		assertAttackMinion(new GraviwingAI2(), "graviwing", 20155, 282729);
		assertAttackMinion(new FissurefangAI2(), "fissurefang", 20172, 282735, 282737);
		assertAttackMinion(new PetriscaleAI2(), "petriscale", 20159, 282731);
		assertAttackMinion(new WrathclawAI2(), "wrathclaw", 20167, 282733);
		assertAttackMinion(new IDTiamatT1GravityKeyNamed65AlAI2(), "graviwing2", 20155, 282729);
		assertAttackMinion(new IDTiamatT1CrackKeyNamed65AlAI2(), "fissurefang2", 20172, 282735, 282737);
		assertAttackMinion(new IDTiamatT1CrystalKeyNamed65AlAI2(), "petriscale2", 20159, 282731);
		assertAttackMinion(new IDTiamatT1RageKeyNamed65AlAI2(), "wrathclaw2", 20167, 282733);
	}

	@Test
	void calindiVariantsKeepTheirRegistrationAndVictoryNpc() throws ReflectiveOperationException {
		assertCalindi(new CalindiFlamelordAI2(), "calindi", 730695);
		assertCalindi(new IDTiamatKalrindyNamed65AlAI2(), "calindi2", 730696);
	}

	@Test
	void womanFormsKeepTheirRegistrationAndRevealedBoss() throws ReflectiveOperationException {
		assertWomanForm(new Tiamat_Woman_FormAI2(), "tiamat_woman_form", 219359);
		assertWomanForm(new IDTiamatDrakanNamed65AlAI2(), "tiamat_woman_form2", 236274);
	}

	@Test
	void calindiSummonsKeepTheirRegistrationNames() {
		assertEquals("calindisummon", registrationName(new CalindiSummonsAI2()));
		assertEquals("anguished_dragon_lord_refuge_calindisummon",
			registrationName(new com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge.CalindiSummonsAI2()));
	}

	private static void assertAttackMinion(AbstractDragonLordAttackAI2 minion, String registrationName,
		int skillId, int... helperNpcIds) throws ReflectiveOperationException {
		assertEquals(registrationName, registrationName(minion));
		assertEquals(skillId, field(minion, AbstractDragonLordAttackAI2.class, "attackSkillId"));
		assertArrayEquals(helperNpcIds,
			(int[]) field(minion, AbstractDragonLordAttackAI2.class, "helperNpcIds"));
	}

	private static void assertCalindi(AbstractCalindiAI2 calindi, String registrationName,
		int victoryNpcId) throws ReflectiveOperationException {
		assertEquals(registrationName, registrationName(calindi));
		assertEquals(victoryNpcId, field(calindi, AbstractCalindiAI2.class, "victoryNpcId"));
	}

	private static void assertWomanForm(AbstractTiamatWomanFormAI2 form, String registrationName,
		int revealedBossNpcId) throws ReflectiveOperationException {
		assertEquals(registrationName, registrationName(form));
		assertEquals(revealedBossNpcId,
			field(form, AbstractTiamatWomanFormAI2.class, "revealedBossNpcId"));
	}

	private static String registrationName(Object ai) {
		return ai.getClass().getAnnotation(AIName.class).value();
	}

	private static Object field(Object target, Class<?> declaringClass, String name)
		throws ReflectiveOperationException {
		Field field = declaringClass.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(target);
	}
}
