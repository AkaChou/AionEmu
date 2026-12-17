package com.aionemu.gameserver.instance.handlers;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.objenesis.ObjenesisStd;

import com.aionemu.gameserver.instance.handlers.scripts.EngulfedOphidanBridgeInstance;
import com.aionemu.gameserver.instance.handlers.scripts.EvergaleCanyonInstance;
import com.aionemu.gameserver.instance.handlers.scripts.IronWallWarfrontInstance;
import com.aionemu.gameserver.instance.handlers.scripts.KamarBattlefieldInstance;
import com.aionemu.gameserver.instance.handlers.scripts.OphidanWarpathInstance;
import com.aionemu.gameserver.instance.handlers.scripts.idgelDome.IdgelDomeInstance;
import com.aionemu.gameserver.instance.handlers.scripts.idgelDome.IdgelDomeLandmarkInstance;
import com.aionemu.gameserver.lifecycle.TestServiceProviders;
import com.aionemu.gameserver.model.PlayerClass;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.AionObject;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.instancereward.BattlefieldReward;
import com.aionemu.gameserver.model.instance.playerreward.BattlefieldPlayerReward;
import com.aionemu.gameserver.model.instance.playerreward.InstancePlayerReward;
import com.aionemu.gameserver.questEngine.tablelane.NativeTalkFixture;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMap2DInstance;
import com.aionemu.gameserver.world.knownlist.Visitor;

/**
 * 验证七座战场的共享生命周期和奥菲丹战径刷新表。
 * Verifies shared lifecycle and Warpath relic timing.
 */
class FactionBattlefieldSharedLifecycleTest {
	private static final int TEST_PLAYER_ID = 101;
	private static ThreadPoolManager threadPoolManager;
	private static final List<HandlerDoors> BATTLEFIELDS = List.of(
		new HandlerDoors("KamarBattlefieldInstance.java", KamarBattlefieldInstance.class, 4, 5, 8, 10, 11, 144),
		new HandlerDoors("EvergaleCanyonInstance.java", EvergaleCanyonInstance.class, 352, 507),
		new HandlerDoors("IronWallWarfrontInstance.java", IronWallWarfrontInstance.class, 2, 17, 26, 35),
		new HandlerDoors("EngulfedOphidanBridgeInstance.java", EngulfedOphidanBridgeInstance.class, 176, 177),
		new HandlerDoors("OphidanWarpathInstance.java", OphidanWarpathInstance.class, 176, 177),
		new HandlerDoors("idgelDome/IdgelDomeInstance.java", IdgelDomeInstance.class, 1, 99),
		new HandlerDoors("idgelDome/IdgelDomeLandmarkInstance.java", IdgelDomeLandmarkInstance.class, 180, 181));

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

	@Test
	void sharedLifecycleRunsHooksInMapOrderAndCancelsTrackedTasks() throws Exception {
		List<String> events = new ArrayList<>();
		TestWorld world = new ObjenesisStd().newInstance(TestWorld.class);
		world.members = List.of();
		world.npcs = List.of();
		world.doors = new HashMap<>();
		world.doors.put(1, null);
		RecordingBattlefield battlefield = new RecordingBattlefield(events);

		battlefield.onInstanceCreate(world);

		assertEquals(List.of("create", "beforeStart", "start", "afterCreate"), events);
		assertEquals(InstanceScoreType.PREPARING, battlefield.getInstanceReward().getInstanceScoreType());
		assertSame(world.doors, battlefield.doors);
		battlefield.openFirstDoors();

		Player player = player();
		battlefield.onPlayerLogin(player);
		battlefield.onEnterInstance(player);
		assertEquals(1, battlefield.reward.registrationCount);
		assertEquals(List.of("create", "beforeStart", "start", "afterCreate", "packet 10 101"), events);

		battlefield.onLeaveInstance(player);
		assertEquals(List.of("create", "beforeStart", "start", "afterCreate", "packet 10 101", "endBoost",
			"cleanup"), events);

		battlefield.scheduleBattlefieldTask(() -> events.add("late"), 10_000_000L);
		battlefield.stopInstance(Race.ASMODIANS);
		assertEquals(InstanceScoreType.END_PROGRESS, battlefield.getInstanceReward().getInstanceScoreType());
		assertEquals(Race.ASMODIANS, battlefield.getInstanceReward().getWinnerRace());
		assertEquals(List.of("create", "beforeStart", "start", "afterCreate", "packet 10 101", "endBoost",
			"cleanup", "packet 5 null", "afterStop"), events);

		battlefield.onInstanceDestroy();
		assertTrue(world.doors.isEmpty());
		assertEquals(List.of("create", "beforeStart", "start", "afterCreate", "packet 10 101", "endBoost",
			"cleanup", "packet 5 null", "afterStop", "clear", "afterDestroy"), events);
		for (Future<?> task : trackedTasks(battlefield)) {
			assertTrue(task.isCancelled());
		}
	}

	@Test
	void allFactionBattlefieldHandlersUseTheSharedLifecycle() throws Exception {
		for (HandlerDoors battlefield : BATTLEFIELDS) {
			String source = source(battlefield.fileName());
			assertTrue(source.contains("extends FactionBattlefieldInstance"), battlefield.fileName());
			assertEquals(1, occurrences(source, "void createInstanceReward()"), battlefield.fileName());
			assertEquals(1, occurrences(source, "int[] initialDoorIds()"), battlefield.fileName());
			assertEquals(1, occurrences(source, "void startInstanceTask()"), battlefield.fileName());
			assertEquals(1, occurrences(source, "void awardPlayer(Player player)"), battlefield.fileName());
			for (String duplicatedLifecycle : List.of("void stopInstance(", "void onEnterInstance(",
				"void onInstanceCreate(", "void onPlayerLogin(", "void onExitInstance(",
				"void onInstanceDestroy(", "void openFirstDoors(", "void openDoor(", "trackScheduledTask(",
				"cancelScheduledTasks(")) {
				assertFalse(source.contains(duplicatedLifecycle), battlefield.fileName() + ": " + duplicatedLifecycle);
			}
			var constructor = battlefield.type().getDeclaredConstructor();
			var handler = (FactionBattlefieldInstance) constructor.newInstance();
			var doorIds = battlefield.type().getDeclaredMethod("initialDoorIds");
			doorIds.setAccessible(true);
			assertArrayEquals(battlefield.doorIds(), (int[]) doorIds.invoke(handler), battlefield.fileName());
		}
	}

	@Test
	void warpathSchedulesEighteenAlternatingRelicWavesFromOneTable() throws Exception {
		String source = source("OphidanWarpathInstance.java");

		assertTrue(source.contains("RELIC_WAVE_COUNT = 18"));
		assertTrue(source.contains("RELIC_WAVE_START_DELAY_MS = 150_000L"));
		assertTrue(source.contains("RELIC_WAVE_INTERVAL_MS = 60_000L"));
		assertTrue(source.contains("BATTLE_DEADLINE_MS = 1_200_000L"));
		assertEquals(1, occurrences(source, "refreshRelicFor(race)"));
		assertEquals(2, occurrences(source, "refreshRelicFor("));
		assertEquals(1, occurrences(source, "ELYOS_RELIC_MESSAGE_ID = 1403561"));
		assertEquals(1, occurrences(source, "ASMODIAN_RELIC_MESSAGE_ID = 1403560"));
	}

	private static List<Future<?>> trackedTasks(FactionBattlefieldInstance battlefield) throws Exception {
		Field field = FactionBattlefieldInstance.class.getDeclaredField("scheduledTasks");
		field.setAccessible(true);
		@SuppressWarnings("unchecked")
		List<Future<?>> tasks = (List<Future<?>>) field.get(battlefield);
		return tasks;
	}

	private static Player player() throws Exception {
		Player player = NativeTalkFixture.player(Race.ELYOS, PlayerClass.WARRIOR, 20);
		Field objectId = AionObject.class.getDeclaredField("objectId");
		objectId.setAccessible(true);
		objectId.set(player, TEST_PLAYER_ID);
		return player;
	}

	private static String source(String fileName) throws Exception {
		return Files.readString(Path.of("src/main/java/com/aionemu/gameserver/instance/handlers/scripts", fileName));
	}

	private static int occurrences(String source, String text) {
		int count = 0;
		int index = 0;
		while ((index = source.indexOf(text, index)) >= 0) {
			count++;
			index += text.length();
		}
		return count;
	}

	private record HandlerDoors(String fileName, Class<?> type, int... doorIds) {
	}

	private static final class RecordingBattlefield extends FactionBattlefieldInstance {
		private final List<String> events;
		private final TestReward reward;

		private RecordingBattlefield(List<String> events) {
			super(Duration.ofMinutes(20));
			this.events = events;
			reward = new TestReward(events);
		}

		@Override
		public TestReward getInstanceReward() {
			return reward;
		}

		@Override
		protected void createInstanceReward() {
			events.add("create");
		}

		@Override
		protected void beforeStartInstanceTask() {
			events.add("beforeStart");
		}

		@Override
		protected void startInstanceTask() {
			events.add("start");
		}

		@Override
		protected void afterInstanceCreated() {
			events.add("afterCreate");
		}

		@Override
		protected int[] initialDoorIds() {
			return new int[] {1};
		}

		@Override
		protected void cleanupPlayerOnLeave(Player player) {
			events.add("cleanup");
		}

		@Override
		protected void awardPlayer(Player player) {
			events.add("award " + player.getObjectId());
		}

		@Override
		protected void afterBattlefieldStopped() {
			events.add("afterStop");
		}

		@Override
		protected void afterInstanceDestroyed() {
			events.add("afterDestroy");
		}
	}

	private static final class TestReward extends BattlefieldReward<TestPlayerReward> {
		private final List<String> events;
		private int registrationCount;

		private TestReward(List<String> events) {
			super(301120000, 1, 0, 1_000);
			this.events = events;
		}

		@Override
		public void regPlayerReward(Player player) {
			registrationCount++;
			TestPlayerReward reward = new ObjenesisStd().newInstance(TestPlayerReward.class);
			setField(InstancePlayerReward.class, reward, "object", player.getObjectId());
			setField(TestPlayerReward.class, reward, "events", events);
			addPlayerReward(reward);
		}

		@Override
		public void sendPacket(int type, Integer objectId) {
			events.add("packet " + type + " " + objectId);
		}

		@Override
		public void clear() {
			super.clear();
			events.add("clear");
		}
	}

	private static final class TestPlayerReward extends BattlefieldPlayerReward {
		private final List<String> events;

		private TestPlayerReward(int objectId, List<String> events) {
			super(objectId, 0, (byte) 0, Race.ELYOS);
			this.events = events;
		}

		@Override
		public void endBoostMoraleEffect(Player player) {
			events.add("endBoost");
		}
	}

	private static void setField(Class<?> owner, Object target, String name, Object value) {
		try {
			Field field = owner.getDeclaredField(name);
			field.setAccessible(true);
			field.set(target, value);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}

	private static final class TestWorld extends WorldMap2DInstance {
		private List<Player> members;
		private List<Npc> npcs;
		private Map<Integer, StaticDoor> doors;

		private TestWorld() {
			super(null, 0, 0);
		}

		@Override
		public Integer getMapId() {
			return 301120000;
		}

		@Override
		public int getInstanceId() {
			return 1;
		}

		@Override
		public Map<Integer, StaticDoor> getDoors() {
			return doors;
		}

		@Override
		public List<Player> getPlayersInside() {
			return members;
		}

		@Override
		public List<Npc> getNpcs() {
			return npcs;
		}

		@Override
		public void doOnAllPlayers(Visitor<Player> visitor) {
			members.forEach(visitor::visit);
		}
	}
}
