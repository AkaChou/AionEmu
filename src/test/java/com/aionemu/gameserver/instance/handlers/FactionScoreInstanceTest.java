package com.aionemu.gameserver.instance.handlers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.objenesis.ObjenesisStd;

import com.aionemu.gameserver.configs.main.GroupConfig;
import com.aionemu.gameserver.model.PlayerClass;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.AionObject;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.VisibleObject;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.instancereward.DredgionReward;
import com.aionemu.gameserver.model.instance.instancereward.BattlefieldReward;
import com.aionemu.gameserver.model.instance.instancereward.EngulfedOphidanBridgeReward;
import com.aionemu.gameserver.model.instance.instancereward.EvergaleCanyonReward;
import com.aionemu.gameserver.model.instance.instancereward.HallOfTenacityReward;
import com.aionemu.gameserver.model.instance.instancereward.IdgelDomeReward;
import com.aionemu.gameserver.model.instance.instancereward.IronWallWarfrontReward;
import com.aionemu.gameserver.model.instance.instancereward.KamarBattlefieldReward;
import com.aionemu.gameserver.model.instance.instancereward.LandMarkReward;
import com.aionemu.gameserver.model.instance.playerreward.KamarBattlefieldPlayerReward;
import com.aionemu.gameserver.model.instance.playerreward.LandMarkPlayerReward;
import com.aionemu.gameserver.model.stats.container.CreatureLifeStats;
import com.aionemu.gameserver.model.stats.container.PlayerLifeStats;
import com.aionemu.gameserver.model.team2.group.PlayerGroup;
import com.aionemu.gameserver.lifecycle.TestServiceProviders;
import com.aionemu.gameserver.questEngine.tablelane.NativeTalkFixture;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMap2DInstance;
import com.aionemu.gameserver.world.WorldPosition;
import com.google.common.base.Predicate;

/** 验证共享计分的分差、收件人和结算顺序。 / Verifies score gaps, group recipients and settlement order. */
class FactionScoreInstanceTest {
	private final RecordingBattlefield field = new RecordingBattlefield();
	private static ThreadPoolManager threadPoolManager;

	@BeforeAll
	static void installThreadPoolProvider() {
		threadPoolManager = new ThreadPoolManager();
		TestServiceProviders.install(ThreadPoolManager.class, threadPoolManager);
	}

	@AfterAll
	static void clearThreadPoolProvider() {
		TestServiceProviders.clear(ThreadPoolManager.class);
		threadPoolManager.shutdown();
	}

	@ParameterizedTest
	@CsvSource({"999,60", "1000,90", "2999,90", "3000,600"})
	void trailingFactionGetsTheMultiplierFromThePreviousScoreUpdate(int gap, int award) throws Exception {
		Player killer = player(Race.ELYOS, 101);
		Player victim = player(Race.ASMODIANS, 102);
		field.updateScore(victim, null, gap, false);
		field.events.clear();
		field.onDie(victim, killer);
		assertEquals(award, field.scoreRecipient(killer).getPoints());
		assertEquals(gap - award, field.scoreRecipient(victim).getPoints());
		assertEquals(1, field.reward.getPvpKillsByRace(Race.ELYOS).intValue());
		assertEquals(List.of("end", "apply", "enemy kill", "11 101", "11 102"), field.events);
	}

	@Test
	void leadingFactionCannotScoreAtTheLargeGapOrAgainstAZeroScoreVictim() throws Exception {
		Player killer = player(Race.ELYOS, 101);
		Player victim = player(Race.ASMODIANS, 102);
		field.updateScore(killer, null, 1, false);
		field.events.clear();
		field.onDie(victim, killer);
		assertEquals(List.of("end", "apply", "enemy kill"), field.events);
		field.updateScore(victim, null, 1, false);
		field.updateScore(killer, null, 3000, false);
		field.events.clear();
		field.onDie(victim, killer);
		assertEquals(List.of("end", "apply", "enemy kill"), field.events);
		assertEquals(1, field.scoreRecipient(victim).getPoints());
		assertEquals(0, field.reward.getPvpKillsByRace(Race.ELYOS).intValue());
	}

	@Test
	void creditsFullFactionPointsAndDividesOnlyBetweenLivingNearbyMembers() throws Exception {
		Player killer = player(Race.ELYOS, 101);
		Player nearby = player(Race.ELYOS, 102);
		Player dead = player(Race.ELYOS, 103);
		Player distant = player(Race.ELYOS, 104);
		Player target = player(Race.ASMODIANS, 105);
		set(CreatureLifeStats.class, dead.getLifeStats(), "alreadyDead", true);
		distant.setXYZH(50f, 0f, 0f, (byte) 0);
		var group = new ObjenesisStd().newInstance(OnlineGroup.class);
		group.online = List.of(killer, nearby, dead, distant);
		killer.setPlayerGroup2(group);
		int previousRange = GroupConfig.GROUP_MAX_DISTANCE;
		try {
			GroupConfig.GROUP_MAX_DISTANCE = 50;
			field.updateScore(killer, target, 11, true);
			assertEquals(3811, field.reward.getPointsByRace(Race.ELYOS).intValue());
			assertEquals(5, field.scoreRecipient(killer).getPoints());
			assertEquals(5, field.scoreRecipient(nearby).getPoints());
			assertEquals(0, field.scoreRecipient(dead).getPoints());
			assertEquals(0, field.scoreRecipient(distant).getPoints());
			assertEquals(1, field.scoreRecipient(killer).getPvPKills());
			assertEquals(0, field.scoreRecipient(nearby).getPvPKills());
			group.online = List.of(dead, distant);
			field.updateScore(killer, target, 7, false);
			assertEquals(3818, field.reward.getPointsByRace(Race.ELYOS).intValue());
			assertEquals(5, field.scoreRecipient(killer).getPoints());
		} finally {
			GroupConfig.GROUP_MAX_DISTANCE = previousRange;
		}
	}

	@Test
	void reachesCapOnIndividualScoreAndSendsTheUpdateBeforeStopping() throws Exception {
		Player player = player(Race.ELYOS, 101);
		field.updateScore(player, null, 29_999, false);
		assertEquals(List.of("11 101"), field.events);
		field.updateScore(player, null, 1, false);
		assertEquals(List.of("11 101", "11 101", "5 null", "stop"), field.events);
	}

	@Test
	void retainsInitialScoresTieBreakAndDredgionNullRaceContract() {
		var dome = new IdgelDomeReward(301310000, 1, null);
		assertEquals(1000, dome.getPointsByRace(Race.ELYOS).intValue());
		assertEquals(Race.ELYOS, dome.getWinnerRaceByScore());
		dome.addPointsByRace(Race.ASMODIANS, -1200);
		assertEquals(0, dome.getPointsByRace(Race.ASMODIANS).intValue());
		assertNull(dome.getPointsByRace(null));
		var dredgion = new DredgionReward(300110000, 1);
		assertEquals(0, dredgion.getPointsByRace(Race.ELYOS).intValue());
		assertThrows(NullPointerException.class, () -> dredgion.getPointsByRace(null));
	}

	@Test
	void battlefieldPointTablesCoverOutcomeAndObjectiveCombinations() {
		List<BattlefieldPoints> battlefields = List.of(
			new BattlefieldPoints(new EngulfedOphidanBridgeReward(301210000, 1, null),
				3163, 150, 10000, 1031, 30, 5000, 1993, 50, 20000),
			new BattlefieldPoints(new EvergaleCanyonReward(302350000, 1, null),
				3163, 150, 10000, 1031, 30, 5000, 1993, 50, 20000),
			new BattlefieldPoints(new IronWallWarfrontReward(301220000, 1, null),
				3163, 300, 10000, 1031, 60, 5000, 1993, 50, 20000),
			new BattlefieldPoints(new KamarBattlefieldReward(301120000, 1, null),
				3163, 150, 10000, 1031, 30, 5000, 1993, 50, 20000),
			new BattlefieldPoints(new IdgelDomeReward(301310000, 1, null),
				3163, 150, 10000, 1031, 30, 5000, 1993, 50, 20000),
			new BattlefieldPoints(new LandMarkReward(301680000, 1, null),
				3163, 150, 9000, 1031, 30, 1000, 1993, 50, 2000));

		for (BattlefieldPoints battlefield : battlefields) {
			assertPayout(battlefield.reward, true, false, battlefield.winAp, battlefield.winGp, battlefield.winExp);
			assertPayout(battlefield.reward, true, true,
				battlefield.winAp + battlefield.objectiveAp, battlefield.winGp + battlefield.objectiveGp,
				battlefield.winExp + battlefield.objectiveExp);
			assertPayout(battlefield.reward, false, false, battlefield.lossAp, battlefield.lossGp, battlefield.lossExp);
			assertPayout(battlefield.reward, false, true,
				battlefield.lossAp + battlefield.objectiveAp, battlefield.lossGp + battlefield.objectiveGp,
				battlefield.lossExp + battlefield.objectiveExp);
		}
	}

	@Test
	void battlefieldSettlementRecordsDisplayFieldsAndActualPayoutsSeparately() {
		var reward = new KamarBattlefieldReward(301120000, 1, null);
		var playerReward = new ObjenesisStd().newInstance(KamarBattlefieldPlayerReward.class);

		BattlefieldReward.PointPayout payout = reward.recordPointRewards(playerReward, true, true);

		assertEquals(3163, playerReward.getRewardAp());
		assertEquals(150, playerReward.getRewardGp());
		assertEquals(10000, playerReward.getRewardExp());
		assertEquals(5156, playerReward.getBonusAp());
		assertEquals(200, playerReward.getBonusGp());
		assertEquals(30000, playerReward.getBonusExp());
		assertEquals(8319, payout.abyssPoints());
		assertEquals(350, payout.gloryPoints());
		assertEquals(40000, payout.experience());

		var landMark = new LandMarkReward(301680000, 1, null);
		var losingReward = new ObjenesisStd().newInstance(LandMarkPlayerReward.class);
		BattlefieldReward.PointPayout losingPayout = landMark.recordPointRewards(losingReward, false, true);

		assertEquals(3024, losingReward.getRewardAp());
		assertEquals(80, losingReward.getRewardGp());
		assertEquals(3000, losingReward.getRewardExp());
		assertEquals(0, losingReward.getBonusAp());
		assertEquals(6187, losingPayout.abyssPoints());
		assertEquals(230, losingPayout.gloryPoints());
		assertEquals(13000, losingPayout.experience());
	}

	@Test
	void legacyPointAccessorsDelegateToTheNamedMethods() {
		var battlefield = new KamarBattlefieldReward(301120000, 1, null);
		for (boolean won : List.of(true, false)) {
			for (boolean objective : List.of(true, false)) {
				assertEquals(battlefield.abyssPointReward(won, objective), battlefield.AbyssReward(won, objective));
				assertEquals(battlefield.gloryPointReward(won, objective), battlefield.GloryReward(won, objective));
				assertEquals(battlefield.experienceReward(won, objective), battlefield.ExpReward(won, objective));
			}
		}
		var hall = new HallOfTenacityReward(302320000, 1, null);
		assertEquals(List.of(3163, 1031), List.of(hall.abyssPointReward(true), hall.abyssPointReward(false)));
		assertEquals(List.of(150, 30), List.of(hall.gloryPointReward(true), hall.gloryPointReward(false)));
		assertEquals(List.of(10000, 5000), List.of(hall.experienceReward(true), hall.experienceReward(false)));
		assertEquals(hall.abyssPointReward(true), hall.AbyssReward(true));
		assertEquals(hall.gloryPointReward(false), hall.GloryReward(false));
		assertEquals(hall.experienceReward(true), hall.ExpReward(true));
	}

	private static void assertPayout(BattlefieldReward<?> reward, boolean won, boolean objective,
			int expectedAp, int expectedGp, int expectedExp) {
		assertEquals(expectedAp, reward.abyssPointReward(won, objective));
		assertEquals(expectedGp, reward.gloryPointReward(won, objective));
		assertEquals(expectedExp, reward.experienceReward(won, objective));
	}

	private record BattlefieldPoints(BattlefieldReward<?> reward, int winAp, int winGp, int winExp,
			int lossAp, int lossGp, int lossExp, int objectiveAp, int objectiveGp, int objectiveExp) {
	}

	private Player player(Race race, int id) throws Exception {
		Player player = NativeTalkFixture.player(race, PlayerClass.WARRIOR, 20);
		set(AionObject.class, player, "objectId", id);
		set(VisibleObject.class, player, "position", new WorldPosition(301120000));
		set(Creature.class, player, "lifeStats", new ObjenesisStd().newInstance(PlayerLifeStats.class));
		var score = new ObjenesisStd().newInstance(PlayerScore.class);
		score.setOwner(id);
		score.events = field.events;
		field.reward.addPlayerReward(score);
		return player;
	}

	private static void set(Class<?> owner, Object target, String name, Object value) throws Exception {
		Field field = owner.getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}

	private static final class OnlineGroup extends PlayerGroup {
		private List<Player> online;

		private OnlineGroup() {
			super(null, null);
		}

		@Override
		public Collection<Player> filterMembers(Predicate<Player> predicate) {
			return online;
		}
	}

	private static final class PlayerScore extends KamarBattlefieldPlayerReward {
		private List<String> events;

		private PlayerScore() {
			super(0, 0, (byte) 0, Race.ELYOS);
		}

		private void setOwner(int id) {
			object = id;
		}

		@Override
		public void endBoostMoraleEffect(Player player) {
			events.add("end");
		}

		@Override
		public void applyBoostMoraleEffect(Player player) {
			events.add("apply");
		}
	}

	private static final class RecordingBattlefield extends FactionBattlefieldInstance {
		private final List<String> events = new ArrayList<>();
		private final KamarBattlefieldReward reward = new KamarBattlefieldReward(301120000, 1, null) {
			@Override
			public void sendPacket(int type, Integer objectId) {
				events.add(type + " " + objectId);
			}
		};

		private RecordingBattlefield() {
			super(Duration.ofMinutes(30));
			instance = new ObjenesisStd().newInstance(EmptyWorld.class);
		}

		@Override
		public KamarBattlefieldReward getInstanceReward() {
			return reward;
		}

		@Override
		protected void beforeEnemyKillScore(Player victim) {
			events.add("enemy kill");
		}

		@Override
		protected void afterBattlefieldStopped() {
			events.add("stop");
		}

		@Override
		protected void createInstanceReward() {}

		@Override
		protected int[] initialDoorIds() {
			return new int[0];
		}

		@Override
		protected void startInstanceTask() {}

		@Override
		protected void awardPlayer(Player player) {}
	}

	private static final class EmptyWorld extends WorldMap2DInstance {
		private EmptyWorld() {
			super(null, 0, 0);
		}

		@Override
		public List<Player> getPlayersInside() {
			return List.of();
		}

		@Override
		public List<Npc> getNpcs() {
			return List.of();
		}
	}
}
