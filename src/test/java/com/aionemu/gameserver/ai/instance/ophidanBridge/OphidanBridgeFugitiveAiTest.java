package com.aionemu.gameserver.ai.instance.ophidanBridge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.instance.ophidanBridge.AbstractOphidanBridgeFugitiveAI2.FugitiveProfile;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 核对奥菲丹桥三名逃亡者的 NPC 链、路线、阶段消息和脱逃时序。
 * Verifies the NPC chains, routes, stage messages and escape timing of the three Ophidan Bridge fugitives.
 */
class OphidanBridgeFugitiveAiTest {

	@Test
	void fugitivesKeepTheirProfilesAndSharedChaseFlow() throws ReflectiveOperationException {
		assertFugitive(new EscapeeAsachinAI2(), "escapee_asachin", new FugitiveProfile(
			235782, 235764, 235765, 235789, 235766, 235767,
			SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Start,
			SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Point_01,
			SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Point_02,
			SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Point_03));
		assertFugitive(new RunawayHirakikiAI2(), "runaway_hirakiki", new FugitiveProfile(
			235781, 235760, 235761, 235788, 235762, 235763,
			SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Pr_Start,
			SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Pr_Point_01,
			SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Pr_Point_02,
			SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Pr_Point_03));
		assertFugitive(new FugitiveMazikinAI2(), "fugitive_mazikin", new FugitiveProfile(
			235780, 235756, 235757, 235787, 235758, 235759,
			SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Wi_Start,
			SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Wi_Point_01,
			SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Wi_Point_02,
			SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_Wi_Point_03));
	}

	@Test
	void chaseStepsPreserveSpawnsMovementsAndHistoricalMessages() throws ReflectiveOperationException {
		EscapeeAsachinAI2 asachin = new EscapeeAsachinAI2();
		FugitiveProfile profile = profile(asachin);

		assertEquals(List.of(
			new StepView(profile.firstPostNpcId(), 673.1745f, 465.6297f, 599.5734f, (byte) 1,
				754.0731f, 487.0167f, 584.6798f, SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Start)),
			steps(asachin, profile.initialNpcId()));
		assertEquals(List.of(
			new StepView(profile.firstBranchNpcId(), 524.93365f, 437.3637f, 620.2102f, (byte) 114,
				653.04736f, 437.94086f, 603.3876f, SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Point_01),
			new StepView(profile.secondBranchNpcId(), 606.0667f, 556.59625f, 590.5f, (byte) 105,
				673.487f, 510.5843f, 596.98785f, SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Point_01)),
			steps(asachin, profile.firstPostNpcId()));
		assertEquals(List.of(
			new StepView(profile.rendezvousNpcId(), 479.04312f, 528.6785f, 597.375f, (byte) 9,
				537.80994f, 477.11905f, 615.0119f, SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Point_02)),
			steps(asachin, profile.firstBranchNpcId()));
		assertEquals(List.of(
			new StepView(profile.rendezvousNpcId(), 479.04312f, 528.6785f, 597.375f, (byte) 9,
				574.60815f, 565.70074f, 595.37823f, SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Point_02)),
			steps(asachin, profile.secondBranchNpcId()));
		assertEquals(List.of(
			new StepView(profile.leaderNpcId(), 329.5612f, 489.43942f, 607.64343f, (byte) 1,
				462.4221f, 499.83743f, 597.72363f, SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Point_03)),
			steps(asachin, profile.rendezvousNpcId()));

		RunawayHirakikiAI2 hirakiki = new RunawayHirakikiAI2();
		FugitiveProfile hirakikiProfile = profile(hirakiki);
		SM_SYSTEM_MESSAGE sharedRendezvousMessage =
			steps(hirakiki, hirakikiProfile.secondBranchNpcId()).getFirst().message();
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_IDLDF5_U_01_RA_As_Point_02, sharedRendezvousMessage);
	}

	@Test
	void sharedPursuitAndEscapeConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(15, constant("CHASE_TRIGGER_RANGE"));
		assertEquals(6_000, constant("POST_TRIGGER_DESPAWN_DELAY_MILLIS"));
		assertEquals(480_000, constant("ESCAPE_DELAY_MILLIS"));
		assertEquals(0, constant("EIGHT_MINUTE_WARNING_DELAY_MILLIS"));
		assertEquals(240_000, constant("FOUR_MINUTE_WARNING_DELAY_MILLIS"));
		assertEquals(420_000, constant("ONE_MINUTE_WARNING_DELAY_MILLIS"));
		assertEquals(1402860, constant("EIGHT_MINUTE_WARNING_MESSAGE_ID"));
		assertEquals(1402861, constant("FOUR_MINUTE_WARNING_MESSAGE_ID"));
		assertEquals(1402862, constant("ONE_MINUTE_WARNING_MESSAGE_ID"));
	}

	private static void assertFugitive(AbstractOphidanBridgeFugitiveAI2 ai, String registrationName,
		FugitiveProfile expected) throws ReflectiveOperationException {
		assertEquals(AbstractOphidanBridgeFugitiveAI2.class, ai.getClass().getSuperclass());
		assertEquals(registrationName, ai.getClass().getAnnotation(AIName.class).value());
		FugitiveProfile actual = profile(ai);
		assertEquals(expected.initialNpcId(), actual.initialNpcId());
		assertEquals(expected.firstPostNpcId(), actual.firstPostNpcId());
		assertEquals(expected.firstBranchNpcId(), actual.firstBranchNpcId());
		assertEquals(expected.secondBranchNpcId(), actual.secondBranchNpcId());
		assertEquals(expected.rendezvousNpcId(), actual.rendezvousNpcId());
		assertEquals(expected.leaderNpcId(), actual.leaderNpcId());
		assertSame(expected.startMessage(), actual.startMessage());
		assertSame(expected.pointOneMessage(), actual.pointOneMessage());
		assertSame(expected.pointTwoMessage(), actual.pointTwoMessage());
		assertSame(expected.pointThreeMessage(), actual.pointThreeMessage());
	}

	private static FugitiveProfile profile(AbstractOphidanBridgeFugitiveAI2 ai) throws ReflectiveOperationException {
		Field field = AbstractOphidanBridgeFugitiveAI2.class.getDeclaredField("profile");
		field.setAccessible(true);
		return (FugitiveProfile) field.get(ai);
	}

	private static List<StepView> steps(AbstractOphidanBridgeFugitiveAI2 ai, int npcId)
		throws ReflectiveOperationException {
		Field field = AbstractOphidanBridgeFugitiveAI2.class.getDeclaredField("chaseSteps");
		field.setAccessible(true);
		Map<?, ?> chaseSteps = (Map<?, ?>) field.get(ai);
		List<?> entries = (List<?>) chaseSteps.get(npcId);
		List<StepView> views = new ArrayList<>();
		for (Object entry : entries) {
			Object spawn = property(entry, "spawn");
			Object move = property(entry, "move");
			views.add(new StepView((Integer) property(entry, "nextNpcId"),
				(Float) property(spawn, "x"), (Float) property(spawn, "y"),
				(Float) property(spawn, "z"), (Byte) property(spawn, "heading"),
				(Float) property(move, "x"), (Float) property(move, "y"), (Float) property(move, "z"),
				(SM_SYSTEM_MESSAGE) property(entry, "message")));
		}
		return views;
	}

	private static Object property(Object value, String name) throws ReflectiveOperationException {
		Method accessor = value.getClass().getDeclaredMethod(name);
		accessor.setAccessible(true);
		return accessor.invoke(value);
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = AbstractOphidanBridgeFugitiveAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private record StepView(int nextNpcId, float spawnX, float spawnY, float spawnZ, byte heading,
		float moveX, float moveY, float moveZ, SM_SYSTEM_MESSAGE message) {
	}
}
