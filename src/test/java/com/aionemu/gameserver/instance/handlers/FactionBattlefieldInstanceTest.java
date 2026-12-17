package com.aionemu.gameserver.instance.handlers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.objenesis.ObjenesisStd;

import com.aionemu.gameserver.model.PlayerClass;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.AionObject;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.instancereward.KamarBattlefieldReward;
import com.aionemu.gameserver.network.aion.AionConnection;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.questEngine.tablelane.NativeTalkFixture;
import com.aionemu.gameserver.world.WorldMap2DInstance;
import com.aionemu.gameserver.world.knownlist.Visitor;

/** 检查战场计时和每名玩家收到的包序列。 / Checks the battlefield clock and each player's packet sequence. */
class FactionBattlefieldInstanceTest {
	@ParameterizedTest
	@ValueSource(ints = {20, 30, 40})
	void countdownSwitchesAtPreparationAndBattleDeadlines(int minutes) {
		int duration = Math.toIntExact(Duration.ofMinutes(minutes).toMillis());
		assertEquals(90_000, FactionBattlefieldInstance.remainingScoreTimeMs(0, duration));
		assertEquals(1, FactionBattlefieldInstance.remainingScoreTimeMs(89_999, duration));
		assertEquals(duration, FactionBattlefieldInstance.remainingScoreTimeMs(90_000, duration));
		assertEquals(90_001, FactionBattlefieldInstance.remainingScoreTimeMs(duration - 1, duration));
		assertEquals(0, FactionBattlefieldInstance.remainingScoreTimeMs(duration, duration));
		assertEquals(0, FactionBattlefieldInstance.remainingScoreTimeMs(duration + 1, duration));
	}

	@Test
	void entrySendsEachRecipientItsOwnScoreSequence() throws ReflectiveOperationException {
		Player entrant = player(Race.ELYOS, 10001);
		Player sameId = player(Race.ELYOS, 10001);
		Player ally = player(Race.ELYOS, 10002);
		Player enemy = player(Race.ASMODIANS, 10003);
		assertNotSame(entrant.getObjectId(), sameId.getObjectId());

		handler(sameId, ally, enemy).sendBattlefieldEntry(entrant);

		assertEquals(List.of(new Update(11, 10003, 0), new Update(4, 10001, 20)), updates(entrant));
		assertEquals(List.of(new Update(11, 10001, 0), ROSTER, MEMBERS), updates(sameId));
		assertEquals(List.of(new Update(11, 10002, 0), new Update(3, 10001, 20), ROSTER, MEMBERS), updates(ally));
		assertEquals(List.of(new Update(11, 10001, 0), new Update(3, 10001, 0), ROSTER, MEMBERS), updates(enemy));
	}

	@Test
	void battleStartSendsTheMemberListTwiceAroundTheStatus() throws ReflectiveOperationException {
		Player ally = player(Race.ELYOS, 10001);
		Player enemy = player(Race.ASMODIANS, 10002);
		handler(ally, enemy).broadcastBattleStart();
		for (Player player : List.of(ally, enemy)) {
			int id = player.getObjectId();
			assertEquals(List.of(MEMBERS, new Update(3, id, 0), MEMBERS, new Update(11, id, 0)), updates(player));
		}
	}

	@Test
	void scoreRefreshSendsTheMemberListBeforeTheFourthState() throws ReflectiveOperationException {
		Player ally = player(Race.ELYOS, 10001);
		Player enemy = player(Race.ASMODIANS, 10002);
		handler(ally, enemy).refreshScores();
		for (Player player : List.of(ally, enemy)) {
			assertEquals(List.of(MEMBERS, new Update(4, null, 0)), updates(player));
		}
	}

	private record Update(int section, Integer subjectId, int status) {}
	private static final Update ROSTER = new Update(6, null, 0);
	private static final Update MEMBERS = new Update(7, null, 0);

	private static Player player(Race race, int id) throws ReflectiveOperationException {
		Player player = NativeTalkFixture.player(race, PlayerClass.WARRIOR, 20);
		field(AionObject.class, "objectId").set(player, id);
		return player;
	}

	private static List<Update> updates(Player recipient) throws ReflectiveOperationException {
		var packets = (List<?>) field(AionConnection.class, "sendMsgQueue").get(recipient.getClientConnection());
		List<Update> updates = new ArrayList<>();
		for (Object packet : packets) {
			var score = (SM_INSTANCE_SCORE) packet;
			updates.add(new Update(field(SM_INSTANCE_SCORE.class, "type").getInt(score),
				(Integer) field(SM_INSTANCE_SCORE.class, "object").get(score),
				field(SM_INSTANCE_SCORE.class, "playerStatus").getInt(score)));
		}
		return updates;
	}

	private static Field field(Class<?> owner, String name) throws NoSuchFieldException {
		Field field = owner.getDeclaredField(name);
		field.setAccessible(true);
		return field;
	}

	private static FactionBattlefieldInstance handler(Player... members) {
		RosterWorld world = new ObjenesisStd().newInstance(RosterWorld.class);
		world.members = List.of(members);
		return new FactionBattlefieldInstance(Duration.ofMinutes(20)) {
			private final KamarBattlefieldReward reward = new KamarBattlefieldReward(301120000, 1, world);

			{
				instance = world;
			}

			@Override
			public KamarBattlefieldReward getInstanceReward() {
				return reward;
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
		};
	}

	private static final class RosterWorld extends WorldMap2DInstance {
		private List<Player> members;

		private RosterWorld() {
			super(null, 0, 0);
		}

		@Override
		public void doOnAllPlayers(Visitor<Player> visitor) {
			members.forEach(visitor::visit);
		}

		@Override
		public List<Player> getPlayersInside() {
			return members;
		}
	}
}
