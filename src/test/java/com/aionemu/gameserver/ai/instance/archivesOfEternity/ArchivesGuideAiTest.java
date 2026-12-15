package com.aionemu.gameserver.ai.instance.archivesOfEternity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对永恒档案两位向导的注册、对话编号、道路门表和共享流程。
 * Verifies registrations, dialog IDs, road doors and the shared flow for both Archives of Eternity guides.
 */
class ArchivesGuideAiTest {

	private static final Path PACKAGE_DIR = Path.of(
		"src/main/java/com/aionemu/gameserver/ai/instance/archivesOfEternity");

	@Test
	void guidesKeepTheirRegistrationsAndNpcIds() throws ReflectiveOperationException {
		assertGuide(ViolaAI2.class, "weatha", 806148);
		assertGuide(PeregrineAI2.class, "feregran", 806149);
		assertEquals(1011, staticField("FALLBACK_DIALOG_ID"));
		assertEquals(10000, staticField("ROAD_DIALOG_ID"));
		assertEquals(0, staticField("NO_QUEST_ID"));
		assertEquals(0, staticField("IMMEDIATE_DELAY_MILLIS"));
		assertEquals(List.of(349, 352, 359), staticField("ROAD_DOOR_IDS"));
	}

	@Test
	void guidesShareTheDoorFlowAndKeepItPrivateToTheBase() throws IOException {
		for (Class<?> guide : List.of(ViolaAI2.class, PeregrineAI2.class)) {
			assertThrows(NoSuchMethodException.class,
				() -> guide.getDeclaredMethod("openRandomRoadDoor"));
		}
		String base = Files.readString(PACKAGE_DIR.resolve("AbstractArchivesOfEternityGuideAI2.java"));
		assertTrue(base.indexOf("door.setOpen(true)")
			< base.indexOf("PacketSendUtility.npcSendPacketTime("));
		assertTrue(base.indexOf("PacketSendUtility.npcSendPacketTime(")
			< base.indexOf("SM_SYSTEM_MESSAGE.STR_IDEternity_01_Road_Set"));
	}

	private static void assertGuide(Class<?> type, String registrationName, int npcId)
		throws ReflectiveOperationException {
		assertSame(AbstractArchivesOfEternityGuideAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		AbstractArchivesOfEternityGuideAI2 guide =
			(AbstractArchivesOfEternityGuideAI2) type.getDeclaredConstructor().newInstance();
		assertEquals(npcId, guide.guideNpcId());
	}

	private static Object staticField(String name) throws ReflectiveOperationException {
		Field field = AbstractArchivesOfEternityGuideAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
