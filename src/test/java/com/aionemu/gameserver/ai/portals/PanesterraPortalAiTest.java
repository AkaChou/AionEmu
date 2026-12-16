package com.aionemu.gameserver.ai.portals;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 核对 Panesterra 晋升走廊传送门的注册名、NPC 组、等级门槛和拒绝提示。
 * Verifies registration names, NPC sets, level gates and refusal messages for Panesterra advancement portal NPCs.
 */
class PanesterraPortalAiTest {

	@Test
	void walkOfHonorReportsOfficerRequirement() throws ReflectiveOperationException {
		assertNpc(WalkOfHonorAI2.class, "walk_of_honor", Set.of(731193, 731194),
			SM_SYSTEM_MESSAGE.STR_MSG_Telepoter_GAb1_User07);
	}

	@Test
	void commandersReportCommanderRequirement() throws ReflectiveOperationException {
		assertNpc(PanesterraCommandersAI2.class, "panesterra_commanders", Set.of(730940, 730941),
			SM_SYSTEM_MESSAGE.STR_MSG_Telepoter_GAb1_User05);
	}

	@Test
	void contributorsReportTopHundredRequirement() throws ReflectiveOperationException {
		assertNpc(PanesterraContributorsAI2.class, "panesterra_contributors", Set.of(730942, 730943),
			SM_SYSTEM_MESSAGE.STR_MSG_Telepoter_GAb1_User03);
	}

	@Test
	void distinguishedServiceCorridorRejectsSilently() throws ReflectiveOperationException {
		assertNpc(AdvanceCorridorForDistinguishedServiceAI2.class, "advance_corridor_distinguished",
			Set.of(730967, 730968), null);
	}

	private static <T extends AbstractPanesterraPortalAI2> void assertNpc(Class<T> type, String registrationName,
		Set<Integer> dialogNpcIds, SM_SYSTEM_MESSAGE levelDeniedMessage)
		throws ReflectiveOperationException {
		T ai = type.getDeclaredConstructor().newInstance();
		assertEquals(AbstractPanesterraPortalAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		assertEquals(dialogNpcIds, ai.dialogNpcIds());
		assertEquals(65, ai.requiredLevel());
		assertSame(levelDeniedMessage, ai.levelDeniedMessage());
	}
}
