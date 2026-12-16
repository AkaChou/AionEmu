package com.aionemu.gameserver.ai.instance.shugoEmperorVault;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.Race;

/**
 * 核对术古皇陵三座英灵祭坛的注册别名、阵营和灵魂增益表。
 * Verifies registration aliases, races and soul-buff tables for the three Shugo Emperor Vault altars.
 */
class ShugoVaultSoulAiTest {

	@Test
	void allSoulAltarsKeepTheirRegistrationAndEffects() throws ReflectiveOperationException {
		assertEquals("templarerk, gladiatorerk, sorcererk",
			ShugoVaultSoulAI2.class.getAnnotation(AIName.class).value());
		assertEquals(NpcAI2.class, ShugoVaultSoulAI2.class.getSuperclass());

		Map<?, ?> soulEffects = (Map<?, ?>) constant("SOUL_EFFECTS");
		assertEquals(6, soulEffects.size());
		assertSoul(soulEffects.get(833491), Race.ELYOS, List.of(21830, 21831), 21829);
		assertSoul(soulEffects.get(833492), Race.ELYOS, List.of(21829, 21831), 21830);
		assertSoul(soulEffects.get(833493), Race.ELYOS, List.of(21829, 21830), 21831);
		assertSoul(soulEffects.get(833494), Race.ASMODIANS, List.of(21833, 21834), 21832);
		assertSoul(soulEffects.get(833495), Race.ASMODIANS, List.of(21832, 21834), 21833);
		assertSoul(soulEffects.get(833496), Race.ASMODIANS, List.of(21832, 21833), 21834);
	}

	@Test
	void sharedConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(1011, constant("OPEN_DIALOG_ID"));
		assertEquals(10000, constant("SELECT_DIALOG_ID"));
		assertEquals(0, constant("CLOSE_DIALOG_ID"));
		assertEquals(1_200_000, constant("EFFECT_DURATION_MILLIS"));
	}

	private static void assertSoul(Object soul, Race race, List<Integer> removedEffectIds, int appliedEffectId)
		throws ReflectiveOperationException {
		assertNotNull(soul);
		assertSame(race, property(soul, "race"));
		assertEquals(removedEffectIds, property(soul, "removedEffectIds"));
		assertEquals(appliedEffectId, property(soul, "appliedEffectId"));
	}

	private static Object property(Object value, String name) throws ReflectiveOperationException {
		Method accessor = value.getClass().getDeclaredMethod(name);
		accessor.setAccessible(true);
		return accessor.invoke(value);
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = ShugoVaultSoulAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
