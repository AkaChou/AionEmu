package com.aionemu.gameserver.ai.instance.fissureOfOblivion.shadowOfOblivion;

import com.aionemu.gameserver.ai2.AIName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 核对十种遗忘之影的注册名和变身生成表。
 * Verifies the registration names and transformation tables of all ten Shadow of Oblivion variants.
 */
class ShadowOfOblivionAiTest {

	private static final List<Variant> VARIANTS = List.of(
		new Variant(Shadow_Of_Oblivion_66AI2.class, "Shadow_Of_Oblivion_66", 244491, 244492, 244493, 244494),
		new Variant(Shadow_Of_Oblivion_67AI2.class, "Shadow_Of_Oblivion_67", 244532, 244533, 244534, 244535),
		new Variant(Shadow_Of_Oblivion_68AI2.class, "Shadow_Of_Oblivion_68", 244573, 244574, 244575, 244576),
		new Variant(Shadow_Of_Oblivion_69AI2.class, "Shadow_Of_Oblivion_69", 244614, 244615, 244616, 244617),
		new Variant(Shadow_Of_Oblivion_70AI2.class, "Shadow_Of_Oblivion_70", 244655, 244656, 244657, 244658),
		new Variant(Shadow_Of_Oblivion_71AI2.class, "Shadow_Of_Oblivion_71", 244696, 244697, 244698, 244699),
		new Variant(Shadow_Of_Oblivion_72AI2.class, "Shadow_Of_Oblivion_72", 244737, 244738, 244739, 244740),
		new Variant(Shadow_Of_Oblivion_73AI2.class, "Shadow_Of_Oblivion_73", 244778, 244779, 244780, 244781),
		new Variant(Shadow_Of_Oblivion_74AI2.class, "Shadow_Of_Oblivion_74", 244819, 244820, 244821, 244822),
		new Variant(Shadow_Of_Oblivion_75AI2.class, "Shadow_Of_Oblivion_75", 244860, 244861, 244862, 244863));

	@Test
	void variantsKeepTheirRegistrationAndTransformationNpcs() throws ReflectiveOperationException {
		for (Variant variant : VARIANTS) {
			AbstractShadowOfOblivionAI2 ai = variant.type().getDeclaredConstructor().newInstance();
			assertEquals(variant.registrationName(), ai.getClass().getAnnotation(AIName.class).value());
			Field field = AbstractShadowOfOblivionAI2.class.getDeclaredField("transformationNpcIds");
			field.setAccessible(true);
			assertArrayEquals(variant.npcIds(), (int[]) field.get(ai));
		}
	}

	private record Variant(Class<? extends AbstractShadowOfOblivionAI2> type, String registrationName,
		int... npcIds) {
	}
}
