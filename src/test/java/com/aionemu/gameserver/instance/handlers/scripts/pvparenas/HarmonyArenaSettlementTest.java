package com.aionemu.gameserver.instance.handlers.scripts.pvparenas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;
import org.objenesis.ObjenesisStd;

import com.aionemu.gameserver.model.instance.instancereward.HarmonyArenaReward;
import com.aionemu.gameserver.model.instance.playerreward.HarmonyGroupReward;

/**
 * 核对三座协作竞技场共用同一套队伍奖励结算。
 * Verifies the three Harmony arenas share one group-settlement path.
 */
class HarmonyArenaSettlementTest {

	@Test
	void soloHeroArenaAndBothTrainingGroundsUseTheSharedSettlement() {
		assertFindsSharedSettlement(new ArenaOfHarmonyInstance());
		assertFindsSharedSettlement(new HarmonyTrainingGroundInstance());
		assertFindsSharedSettlement(new UnityTrainingGroundInstance());
	}

	@Test
	void topGroupTakesTheFirstPlaceTiers() throws ReflectiveOperationException {
		HarmonyArenaReward reward = new HarmonyArenaReward(300450000, 1, null);
		HarmonyGroupReward first = group(10001, 18000);
		HarmonyGroupReward second = group(10002, 8000);
		reward.addHarmonyGroup(first);
		reward.addHarmonyGroup(second);

		settle(reward);

		assertEquals(100, first.getBasicAP());
		assertEquals(681, first.getRankingAP());
		assertEquals(207, first.getScoreAP());
		assertEquals(10, first.getBasicGP());
		assertEquals(48, first.getRankingGP());
		assertEquals(20, first.getScoreGP());
		assertEquals(49, first.getRankingCourage());
		assertEquals(207, first.getScoreCourage());
		assertEquals(49, first.getRankingInfinity());
		assertEquals(207, first.getScoreInfinity());
		assertEquals(1, first.getGloryTicket());

		assertEquals(100, second.getBasicAP());
		assertEquals(0, second.getGloryTicket());
	}

	private static void assertFindsSharedSettlement(HarmonyArenaInstance arena) {
		assertThrows(NoSuchMethodException.class, () -> arena.getClass().getDeclaredMethod("reward"));
	}

	private static HarmonyGroupReward group(int objectId, int points) throws ReflectiveOperationException {
		HarmonyGroupReward group = new ObjenesisStd().newInstance(HarmonyGroupReward.class);
		Field owner = HarmonyGroupReward.class.getSuperclass().getSuperclass().getSuperclass()
			.getSuperclass().getDeclaredField("object");
		owner.setAccessible(true);
		owner.set(group, objectId);
		group.setTimeBonus(660_000);
		group.addPoints(points);
		return group;
	}

	private static void settle(HarmonyArenaReward reward) throws ReflectiveOperationException {
		HarmonyArenaInstance arena = new HarmonyArenaInstance();
		Method method = HarmonyArenaInstance.class.getDeclaredMethod("settleHarmonyGroups");
		instanceRewardField().set(arena, reward);
		method.setAccessible(true);
		method.invoke(arena);
	}

	private static Field instanceRewardField() throws NoSuchFieldException {
		Field field = AbstractPvPArenaInstance.class.getDeclaredField("instanceReward");
		field.setAccessible(true);
		return field;
	}
}
