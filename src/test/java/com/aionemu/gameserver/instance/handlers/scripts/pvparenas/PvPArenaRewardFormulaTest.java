package com.aionemu.gameserver.instance.handlers.scripts.pvparenas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.objenesis.ObjenesisStd;

import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.instancereward.PvPArenaReward;
import com.aionemu.gameserver.model.instance.playerreward.PvPArenaPlayerReward;
import com.aionemu.gameserver.world.WorldMap2DInstance;

/**
 * 核对五座 PVP 竞技场的奖励公式、采集开关和混沌训练场飞行环表。
 * Verifies the reward formula, gathering switch and Chaos Training Grounds ring table of the five PVP arenas.
 */
class PvPArenaRewardFormulaTest {

	@Test
	void arenasSelectTheirRewardFormula() throws ReflectiveOperationException {
		assertEquals("RANKED", formula(300350000));
		assertEquals("RANKED", formula(300420000));
		assertEquals("DISCIPLINE", formula(300360000));
		assertEquals("DISCIPLINE", formula(300430000));
		assertEquals("GLORY", formula(300550000));
	}

	@Test
	void gatheringPointsStayLimitedToChaosAndDiscipline() throws ReflectiveOperationException {
		assertTrue(awardsGatheringPoints(new ArenaOfChaosInstance()));
		assertTrue(awardsGatheringPoints(new ChaosTrainingGroundsInstance()));
		assertTrue(awardsGatheringPoints(new ArenaOfDisciplineInstance()));
		assertTrue(awardsGatheringPoints(new DisciplineTrainingGroundsInstance()));
		assertFalse(awardsGatheringPoints(new ArenaOfGloryInstance()));
		assertFalse(awardsGatheringPoints(new PvPArenaInstance()));
	}

	@Test
	void chaosRewardsKeepTheRankedTiers() throws ReflectiveOperationException {
		PvPArenaReward reward = settlement(300350000);
		PvPArenaPlayerReward first = member(10001, 18000);
		PvPArenaPlayerReward second = member(10002, 8000);
		reward.addPlayerReward(first);
		reward.addPlayerReward(second);

		settle(reward);

		assertReward(first, 403, 138, 13, 13, 269, 1, 53, 1, 53, 1, 1);
		assertReward(second, 297, 61, 9, 6, 198, 0, 39, 0, 39, 0, 1);
	}

	@Test
	void disciplineRewardsKeepTheFixedRankTiers() throws ReflectiveOperationException {
		PvPArenaReward reward = settlement(300360000);
		PvPArenaPlayerReward first = member(10001, 21900);
		PvPArenaPlayerReward second = member(10002, 11900);
		reward.addPlayerReward(first);
		reward.addPlayerReward(second);

		settle(reward);

		assertReward(first, 1108, 129, 90, 12, 500, 1, 59, 1, 59, 1, 0);
		assertReward(second, 431, 70, 23, 7, 150, 0, 23, 0, 23, 0, 0);
		assertEquals(4, second.getOpportunity());
	}

	@Test
	void gloryRewardsKeepTheMedalTiers() throws ReflectiveOperationException {
		PvPArenaReward reward = settlement(300550000);
		PvPArenaPlayerReward first = member(10001, 18000);
		PvPArenaPlayerReward second = member(10002, 8000);
		reward.addPlayerReward(first);
		reward.addPlayerReward(second);

		settle(reward);

		assertEquals(100, first.getBasicAP());
		assertEquals(26056, first.getRankingAP());
		assertEquals(138, first.getScoreAP());
		assertEquals(10, first.getBasicGP());
		assertEquals(67, first.getRankingGP());
		assertEquals(13, first.getScoreGP());
		assertEquals(1, first.getGloriousInsignia());
		assertEquals(5, first.getMithrilMedal());

		assertEquals(15790, second.getRankingAP());
		assertEquals(41, second.getRankingGP());
		assertEquals(1, second.getGloriousInsignia());
		assertEquals(3, second.getPlatinumMedal());
	}

	@Test
	void chaosTrainingGroundsKeepsSixRingsWithTheirRewards() throws ReflectiveOperationException {
		Field field = ChaosTrainingGroundsInstance.class.getDeclaredField("ARENA_RINGS");
		field.setAccessible(true);
		List<?> rings = (List<?>) field.get(null);

		assertEquals(6, rings.size());
		assertRing(rings.get(0), "PVP_ARENA_1", 0, 250, 0);
		assertRing(rings.get(1), "PVP_ARENA_2", 250, 250, 0);
		assertRing(rings.get(2), "PVP_ARENA_3", 250, 250, 0);
		assertRing(rings.get(3), "PVP_ARENA_VOID_1", 0, 0, 20059);
		assertRing(rings.get(4), "PVP_ARENA_VOID_2", 0, 0, 20059);
		assertRing(rings.get(5), "PVP_ARENA_VOID_3", 0, 0, 20059);
	}

	private static void assertRing(Object ring, String name, int awardedPoints, int announcedPoints, int skillId)
		throws ReflectiveOperationException {
		assertEquals(name, invoke(ring, "name"));
		assertEquals(awardedPoints, invoke(ring, "awardedPoints"));
		assertEquals(announcedPoints, invoke(ring, "announcedPoints"));
		assertEquals(skillId, invoke(ring, "skillId"));
	}

	private static Object invoke(Object target, String name) throws ReflectiveOperationException {
		Method method = target.getClass().getDeclaredMethod(name);
		method.setAccessible(true);
		return method.invoke(target);
	}

	private static String formula(int mapId) throws ReflectiveOperationException {
		Method method = PvPArenaInstance.class.getDeclaredMethod("rewardFormula");
		method.setAccessible(true);
		SettlingArena arena = new SettlingArena();
		arena.bind(new ObjenesisStd().newInstance(RewardWorld.class), settlement(mapId));
		return ((Enum<?>) method.invoke(arena)).name();
	}

	private static boolean awardsGatheringPoints(PvPArenaInstance arena) throws ReflectiveOperationException {
		Method method = PvPArenaInstance.class.getDeclaredMethod("awardsGatheringPoints");
		method.setAccessible(true);
		return (boolean) method.invoke(arena);
	}

	private static PvPArenaReward settlement(int mapId) {
		return new PvPArenaReward(mapId, 1, null);
	}

	private static PvPArenaPlayerReward member(int objectId, int scorePoints) throws ReflectiveOperationException {
		PvPArenaPlayerReward member = new ObjenesisStd().newInstance(PvPArenaPlayerReward.class);
		Field owner = member.getClass().getSuperclass().getSuperclass().getSuperclass().getDeclaredField("object");
		owner.setAccessible(true);
		owner.set(member, objectId);
		member.setTimeBonus(scorePoints);
		return member;
	}

	private static void settle(PvPArenaReward reward) {
		SettlingArena arena = new SettlingArena();
		arena.bind(new ObjenesisStd().newInstance(RewardWorld.class), reward);
		arena.applyRewards();
	}

	private static void assertReward(PvPArenaPlayerReward reward, int rankingAp, int scoreAp, int rankingGp,
		int scoreGp, int rankingCrucible, int scoreCrucible, int rankingCourage, int scoreCourage,
		int rankingInfinity, int scoreInfinity, int gloryTicket) {
		assertEquals(100, reward.getBasicAP());
		assertEquals(rankingAp, reward.getRankingAP());
		assertEquals(scoreAp, reward.getScoreAP());
		assertEquals(10, reward.getBasicGP());
		assertEquals(rankingGp, reward.getRankingGP());
		assertEquals(scoreGp, reward.getScoreGP());
		assertEquals(0, reward.getBasicCrucible());
		assertEquals(rankingCrucible, reward.getRankingCrucible());
		assertEquals(scoreCrucible, reward.getScoreCrucible());
		assertEquals(0, reward.getBasicCourage());
		assertEquals(rankingCourage, reward.getRankingCourage());
		assertEquals(scoreCourage, reward.getScoreCourage());
		assertEquals(0, reward.getBasicInfinity());
		assertEquals(rankingInfinity, reward.getRankingInfinity());
		assertEquals(scoreInfinity, reward.getScoreInfinity());
		assertEquals(gloryTicket, reward.getGloryTicket());
	}

	private static final class SettlingArena extends PvPArenaInstance {
		private void bind(RewardWorld world, PvPArenaReward reward) {
			instance = world;
			instanceReward = reward;
		}
	}

	private static final class RewardWorld extends WorldMap2DInstance {
		private RewardWorld() {
			super(null, 0, 0);
		}

		@Override
		public Player getPlayer(Integer object) {
			return null;
		}
	}
}
