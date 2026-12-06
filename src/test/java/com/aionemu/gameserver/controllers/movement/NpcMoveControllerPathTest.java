package com.aionemu.gameserver.controllers.movement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import com.aionemu.gameserver.lifecycle.TestServiceProviders;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.objenesis.ObjenesisStd;
import org.junit.jupiter.api.Test;

import com.aionemu.commons.network.AConnection;
import com.aionemu.commons.network.ConnectionTransport;
import com.aionemu.gameserver.ai2.AISubState;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.configs.main.GeoDataConfig;
import com.aionemu.gameserver.configs.network.NetworkConfig;
import com.aionemu.gameserver.lifecycle.MovementLoopServiceBindings;
import com.aionemu.gameserver.lifecycle.ThreadPoolServiceBindings;
import com.aionemu.gameserver.lifecycle.WorldBootstrapServiceBindings;
import com.aionemu.gameserver.model.gameobjects.AionObject;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.VisibleObject;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.geometry.Point3D;
import com.aionemu.gameserver.model.stats.container.NpcGameStats;
import com.aionemu.gameserver.model.templates.npc.NpcTemplate;
import com.aionemu.gameserver.model.templates.spawns.SpawnGroup2;
import com.aionemu.gameserver.model.templates.spawns.SpawnTemplate;
import com.aionemu.gameserver.model.templates.stats.NpcStatsTemplate;
import com.aionemu.gameserver.model.templates.walker.RouteStep;
import com.aionemu.gameserver.network.aion.AionConnection;
import com.aionemu.gameserver.network.aion.AionServerPacket;
import com.aionemu.gameserver.network.aion.serverpackets.SM_MOVE;
import com.aionemu.gameserver.taskmanager.tasks.MoveTaskManager;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.World;
import com.aionemu.gameserver.world.WorldPosition;
import com.aionemu.gameserver.world.geo.GeoService;
import com.aionemu.gameserver.world.knownlist.KnownList;
import com.aionemu.gameserver.world.knownlist.Visitor;
import com.aionemu.testutil.ConfigSnapshot;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 覆盖 NPC 的路径跟随、移动状态和观察者收到的移动包。
 * Covers NPC path following, movement state, and the movement packets sent to observers.
 */
class NpcMoveControllerPathTest {

	/**
	 * MovementLoopServiceBindings 已解析移动任务管理器缓存字段。
	 * Resolved move-task-manager cache field of MovementLoopServiceBindings.
	 */
	private Field resolvedMoveTaskManagerField;

	/**
	 * ThreadPoolServiceBindings 已解析线程池缓存字段。
	 * Resolved thread-pool cache field of ThreadPoolServiceBindings.
	 */
	private Field resolvedThreadPoolManagerField;

	/**
	 * 测试专用线程池管理器（构造即起池，清理时关闭）。
	 * Test-scoped thread-pool manager (pools start on construction, shut down on cleanup).
	 */
	private ThreadPoolManager threadPoolManager;

	@BeforeEach
	void installRetiredServiceProvider() throws ReflectiveOperationException {
		MoveTaskManager moveTaskManager = new MoveTaskManager();
		TestServiceProviders.install(MoveTaskManager.class, moveTaskManager);
		// D1a 后 holder 定位器不再回退到单例：预置已解析缓存，离线路径不再 fail-fast。
		// After D1a the holder locator no longer falls back to the singleton: preset the
		// resolved cache so offline paths do not fail fast.
		resolvedMoveTaskManagerField = MoveTaskManager.class.getDeclaredField("resolvedInstance");
		resolvedMoveTaskManagerField.setAccessible(true);
		resolvedMoveTaskManagerField.set(null, moveTaskManager);
		threadPoolManager = new ThreadPoolManager();
		resolvedThreadPoolManagerField = ThreadPoolManager.class.getDeclaredField("resolvedInstance");
		resolvedThreadPoolManagerField.setAccessible(true);
		resolvedThreadPoolManagerField.set(null, threadPoolManager);
	}

	@AfterEach
	void clearRetiredServiceProvider() throws ReflectiveOperationException {
		resolvedMoveTaskManagerField.set(null, null);
		TestServiceProviders.clear(MoveTaskManager.class);
		resolvedThreadPoolManagerField.set(null, null);
		threadPoolManager.shutdown();
	}

	@BeforeAll
	static void configurePacketProcessor() {
		NetworkConfig.PACKET_PROCESSOR_MIN_THREADS = 1;
		NetworkConfig.PACKET_PROCESSOR_MAX_THREADS = 1;
		NetworkConfig.PACKET_PROCESSOR_THREAD_SPAWN_THRESHOLD = 1;
		NetworkConfig.PACKET_PROCESSOR_THREAD_KILL_THRESHOLD = 1;
	}

	@Test
	void followTrailPreservesWaypointsThroughLineOfSight() {
		Player target = new ObjenesisStd().newInstance(Player.class);
		WorldPosition targetPos = new WorldPosition(210010000);
		targetPos.setXYZH(10f, 0f, 0f, (byte) 0);
		target.setPosition(targetPos);

		Npc owner = new ObjenesisStd().newInstance(Npc.class);
		WorldPosition ownerPos = new WorldPosition(210010000);
		ownerPos.setXYZH(0f, 0f, 0f, (byte) 0);
		owner.setPosition(ownerPos);

		NpcMoveController controller = new NpcMoveController(owner);
		targetPos.setXYZH(2.5f, 0f, 0f, (byte) 0);
		controller.updateFollowTrail(target, 0);
		targetPos.setXYZH(5.0f, 0f, 0f, (byte) 0);
		controller.updateFollowTrail(target, 0);
		targetPos.setXYZH(7.5f, 0f, 0f, (byte) 0);
		controller.updateFollowTrail(target, 0);
		assertEquals(3, controller.followTrailSize());

		Point3D waypoint = controller.selectFollowWaypoint(target, 0);
		assertEquals(2.5f, waypoint.getX());
		assertEquals(3, controller.followTrailSize());
	}

	@Test
	void tryFollowCatchupTeleportTriggersAtConfiguredThresholds() throws ReflectiveOperationException {
		Player target = new ObjenesisStd().newInstance(Player.class);
		WorldPosition targetPos = new WorldPosition(210010000);
		targetPos.setXYZH(40f, 0f, 0f, (byte) 0);
		target.setPosition(targetPos);

		Npc owner = new ObjenesisStd().newInstance(Npc.class);
		setField(AionObject.class, owner, "objectId", 210667);
		owner.setKnownlist(new KnownList(owner));
		WorldPosition ownerPos = new WorldPosition(210010000);
		ownerPos.setXYZH(0f, 0f, 0f, (byte) 0);
		owner.setPosition(ownerPos);

		World oldWorld = setWorld(new ObjenesisStd().newInstance(PositionUpdatingWorld.class));
		try {
			NpcMoveController controller = new NpcMoveController(owner);
			assertTrue(controller.tryFollowCatchupTeleport(target));
		} finally {
			setWorld(oldWorld);
		}
	}

	@Test
	void isMovingToTargetReflectsDestinationAndStarted() {
		Npc owner = new ObjenesisStd().newInstance(Npc.class);
		NpcMoveController controller = new NpcMoveController(owner);
		assertFalse(controller.isMovingToTarget());
		assertFalse(controller.isStarted());
	}

	@Test
	void followTrailRecordsStepsWhenTargetMovesFarEnough() {
		Player target = new ObjenesisStd().newInstance(Player.class);
		WorldPosition targetPos = new WorldPosition(210010000);
		targetPos.setXYZH(0f, 0f, 0f, (byte) 0);
		target.setPosition(targetPos);

		Npc owner = new ObjenesisStd().newInstance(Npc.class);
		WorldPosition ownerPos = new WorldPosition(210010000);
		ownerPos.setXYZH(0f, 0f, 0f, (byte) 0);
		owner.setPosition(ownerPos);

		NpcMoveController controller = new NpcMoveController(owner);
		assertEquals(0, controller.followTrailSize());

		targetPos.setXYZH(1f, 0f, 0f, (byte) 0);
		controller.updateFollowTrail(target, 0);
		assertEquals(0, controller.followTrailSize());

		targetPos.setXYZH(2.5f, 0f, 0f, (byte) 0);
		controller.updateFollowTrail(target, 0);
		assertEquals(1, controller.followTrailSize());

		targetPos.setXYZH(3.0f, 0f, 0f, (byte) 0);
		controller.updateFollowTrail(target, 0);
		assertEquals(1, controller.followTrailSize());

		targetPos.setXYZH(5.0f, 0f, 0f, (byte) 0);
		controller.updateFollowTrail(target, 0);
		assertEquals(2, controller.followTrailSize());
	}

	@Test
	void followTrailAdvancesAndPopsReachedWaypoints() {
		Player target = new ObjenesisStd().newInstance(Player.class);
		WorldPosition targetPos = new WorldPosition(210010000);
		targetPos.setXYZH(6f, 0f, 0f, (byte) 0);
		target.setPosition(targetPos);

		Npc owner = new ObjenesisStd().newInstance(Npc.class);
		WorldPosition ownerPos = new WorldPosition(210010000);
		ownerPos.setXYZH(0f, 0f, 0f, (byte) 0);
		owner.setPosition(ownerPos);

		NpcMoveController controller = new NpcMoveController(owner);
		targetPos.setXYZH(2.5f, 0f, 0f, (byte) 0);
		controller.updateFollowTrail(target, 0);
		targetPos.setXYZH(5.0f, 0f, 0f, (byte) 0);
		controller.updateFollowTrail(target, 0);
		assertEquals(2, controller.followTrailSize());

		ownerPos.setXYZH(2.0f, 0f, 0f, (byte) 0);
		boolean advanced = controller.advanceFollowTrail(target, 0);
		assertTrue(advanced);
		assertEquals(1, controller.followTrailSize());
	}

	@Test
	void homeReturnReplacesAnAlreadyStartedPointMove() throws ReflectiveOperationException {
		Npc owner = new ObjenesisStd().newInstance(Npc.class);
		Field objectId = AionObject.class.getDeclaredField("objectId");
		objectId.setAccessible(true);
		objectId.set(owner, 210667);
		owner.setAi2(new NpcAI2());
		SpawnTemplate spawn = new SpawnTemplate(new SpawnGroup2(210010000, 210667),
				1038.970f, 1127.112f, 118.437f, (byte) 0, 2, null, 0, 0);
		spawn.setResolvedZ(112.25f);
		owner.setSpawn(spawn);
		NpcMoveController controller = new NpcMoveController(owner);
		Field destination = NpcMoveController.class.getDeclaredField("destination");
		destination.setAccessible(true);
		destination.set(controller, Enum.valueOf(destination.getType().asSubclass(Enum.class), "POINT"));
		Field cachedPath = NpcMoveController.class.getDeclaredField("cachedPath");
		cachedPath.setAccessible(true);
		cachedPath.set(controller, new float[][] {{1019.832f, 1140.955f, 118.042f}});
		Field cachedPathValid = NpcMoveController.class.getDeclaredField("cachedPathValid");
		cachedPathValid.setAccessible(true);
		cachedPathValid.set(controller, true);
		Field pointX = NpcMoveController.class.getDeclaredField("pointX");
		Field pointY = NpcMoveController.class.getDeclaredField("pointY");
		Field pointZ = NpcMoveController.class.getDeclaredField("pointZ");
		pointX.setAccessible(true);
		pointY.setAccessible(true);
		pointZ.setAccessible(true);
		controller.started.set(true);
		MoveTaskManager moveTaskManager = MoveTaskManager.getInstance();
		moveTaskManager.removeCreature(owner);

		try {
			controller.moveToHome();

			assertEquals("HOME", destination.get(controller).toString());
			assertEquals(spawn.getX(), pointX.getFloat(controller));
			assertEquals(spawn.getY(), pointY.getFloat(controller));
			assertEquals(spawn.getEffectiveZ(), pointZ.getFloat(controller));
			assertTrue(controller.started.get());
			assertFalse(cachedPathValid.getBoolean(controller));
			assertNull(cachedPath.get(controller));
		} finally {
			moveTaskManager.removeCreature(owner);
		}
	}

	@Test
	void chaseReplacesAnActivePointMoveAndRestoresMoveRegistration() throws ReflectiveOperationException {
		Npc owner = new ObjenesisStd().newInstance(Npc.class);
		Field objectId = AionObject.class.getDeclaredField("objectId");
		objectId.setAccessible(true);
		objectId.set(owner, 1);
		NpcMoveController controller = new NpcMoveController(owner);
		Field destination = NpcMoveController.class.getDeclaredField("destination");
		destination.setAccessible(true);
		destination.set(controller, Enum.valueOf(destination.getType().asSubclass(Enum.class), "POINT"));
		controller.started.set(true);
		MoveTaskManager moveTaskManager = MoveTaskManager.getInstance();
		moveTaskManager.removeCreature(owner);

		controller.moveToTargetObject();

		assertTrue(controller.isFollowingTarget());
		Field movingCreatures = MoveTaskManager.class.getDeclaredField("movingCreatures");
		movingCreatures.setAccessible(true);
		assertTrue(((Map<?, ?>) movingCreatures.get(moveTaskManager)).containsKey(owner.getObjectId()));
		moveTaskManager.removeCreature(owner);
	}

	@Test
	void pathWithIntermediateWaypointRemainsValidWhileTargetMovesSlightly() {
		float[][] path = {{1, 1, 1}, {2, 2, 2}};

		assertTrue(NpcMoveController.hasIntermediateWaypoint(path));
		assertFalse(NpcMoveController.shouldInvalidatePath(path, false, 0.5f));
	}

	@Test
	void intermediatePathRepathsWhenTargetDriftsFar() {
		float[][] path = {{1, 1, 1}, {2, 2, 2}};

		assertTrue(NpcMoveController.shouldInvalidatePath(path, false,
				NpcMoveController.CHASE_REPATH_DISTANCE + 0.1f));
	}

	@Test
	void chaseRepathCooldownScalesWithTargetDistance() {
		assertEquals(500, NpcMoveController.chaseRepathInterval(30));
		assertEquals(750, NpcMoveController.chaseRepathInterval(31));
		assertEquals(1_000, NpcMoveController.chaseRepathInterval(61));
		assertTrue(NpcMoveController.shouldRepathChase(false, 1_000, 1_001, 61));
		assertFalse(NpcMoveController.shouldRepathChase(true, 1_000, 1_999, 61));
		assertTrue(NpcMoveController.shouldRepathChase(true, 1_000, 2_000, 61));
	}

	@Test
	void finalOrMissingPathRequiresRecalculation() {
		assertFalse(NpcMoveController.hasIntermediateWaypoint(null));
		assertFalse(NpcMoveController.hasIntermediateWaypoint(new float[0][]));
		assertFalse(NpcMoveController.hasIntermediateWaypoint(new float[][] {{1, 1, 1}}));
		assertTrue(NpcMoveController.shouldInvalidatePath(null, false, 0f));
		assertTrue(NpcMoveController.shouldInvalidatePath(new float[][] {{1, 1, 1}}, false, 0f));
	}

	@Test
	void emptyAsyncPathResultIsRetried() {
		assertFalse(NpcMoveController.isEmptyPathResult(null));
		assertTrue(NpcMoveController.isEmptyPathResult(new float[0][]));
		assertFalse(NpcMoveController.isEmptyPathResult(new float[][] {{1, 1, 1}}));
	}

	@Test
	void confirmedNoPathIsKeptUntilTheDestinationChanges() {
		assertTrue(NpcMoveController.shouldKeepPathResult(null, false));
		assertTrue(NpcMoveController.shouldKeepPathResult(new float[][] {{1, 1, 1}}, false));
		assertFalse(NpcMoveController.shouldKeepPathResult(new float[][] {{1, 1, 1}}, true));
	}

	@Test
	void failedPointMoveEndsOnlyAfterTheReactionDelayAndPendingRequest() {
		assertFalse(NpcMoveController.shouldFinishFailedPointMove(1_000, false, false, 11_000));
		assertTrue(NpcMoveController.shouldFinishFailedPointMove(1_000, false, false, 11_001));
		assertFalse(NpcMoveController.shouldFinishFailedPointMove(1_000, true, false, 12_000));
		assertFalse(NpcMoveController.shouldFinishFailedPointMove(1_000, false, true, 12_000));
	}

	@Test
	void pointDestinationUsesTheSelectedPathLayer() {
		float[][] path = {{1, 1, 10}, {2, 2, 25}};

		assertEquals(25, NpcMoveController.resolvedPointZ(100, path));
		assertEquals(100, NpcMoveController.resolvedPointZ(100, null));
	}

	@Test
	void groundChaseUsesTheSurfaceAtTheTargetsNewPosition() {
		assertEquals(27, NpcMoveController.resolvedTargetZ(false, 30, 27));
		assertEquals(27, NpcMoveController.resolvedTargetZ(false, 35, 27));
	}

	@Test
	void spatialChaseStillTracksTheTargetsHeight() {
		assertEquals(30, NpcMoveController.resolvedTargetZ(true, 30, 27));
	}

	@Test
	void reachableMovingTargetKeepsItsDirectPath() {
		float[][] path = {{1, 1, 1}};

		assertTrue(NpcMoveController.shouldRetargetPath(path, true));
		assertFalse(NpcMoveController.shouldRetargetPath(path, false));
	}

	@Test
	void movingTargetKeepsAnInFlightPathRequestUntilItDrifts() {
		assertFalse(NpcMoveController.shouldInvalidatePath(null, true, 0.5f));
		assertTrue(NpcMoveController.shouldInvalidatePath(null, true,
				NpcMoveController.CHASE_REPATH_DISTANCE + 0.1f));
		assertTrue(NpcMoveController.shouldInvalidatePath(null, false, 0f));
	}

	@Test
	void pathDestinationDriftUsesTheLastWaypoint() {
		float[][] path = {{0, 0, 0}, {10, 0, 0}};

		assertEquals(0f, NpcMoveController.pathDestinationDrift(path, 10, 0, 0), 0.001f);
		assertEquals(5f, NpcMoveController.pathDestinationDrift(path, 15, 0, 0), 0.001f);
		assertTrue(Float.isInfinite(NpcMoveController.pathDestinationDrift(null, 1, 1, 1)));
	}

	@Test
	void changingTargetRejectsCachedAndInFlightRoutesForTheOldObject() {
		assertTrue(NpcMoveController.targetsAnotherObject(true, 10, false, 0, 20));
		assertTrue(NpcMoveController.targetsAnotherObject(false, 0, true, 10, 20));
		assertFalse(NpcMoveController.targetsAnotherObject(true, 20, true, 20, 20));
	}

	@Test
	void changedDestinationRequiresMovePacketEvenWhenMaskStaysTheSame() {
		assertTrue(NpcMoveController.shouldBroadcastMovement((byte) -32, (byte) -32, true));
		assertFalse(NpcMoveController.shouldBroadcastMovement((byte) -32, (byte) -32, false));
	}

	@Test
	void movingChaseTargetDoesNotRestartTheMoveAnimation() {
		assertTrue(NpcMoveController.shouldRestartMovement(false, true, false, MovementMask.IMMEDIATE));
		assertFalse(NpcMoveController.shouldRestartMovement(false, true, false, MovementMask.NPC_STARTMOVE));
		assertFalse(NpcMoveController.shouldRestartMovement(false, true, false, MovementMask.NPC_RUN_SLOW));
		assertTrue(NpcMoveController.shouldRestartMovement(false, false, false, MovementMask.NPC_RUN_SLOW));
		assertFalse(NpcMoveController.shouldRestartMovement(true, false, false, MovementMask.NPC_RUN_SLOW));
	}

	@Test
	void walkerRouteKeepsItsMoveAnimationAndUsesItsAuthoritativeSteps() {
		assertFalse(NpcMoveController.shouldRestartMovement(false, false, true, MovementMask.NPC_WALK_SLOW));
		assertTrue(NpcMoveController.shouldRestartMovement(false, false, true, MovementMask.IMMEDIATE));
		assertFalse(NpcMoveController.shouldUsePath(true, true));
		assertTrue(NpcMoveController.shouldUsePath(true, false));
		assertFalse(NpcMoveController.shouldUsePath(false, false));
	}

	@Test
	void walkerKeepsTurningOnSuccessiveStepsTowardTheSameWaypoint() throws ReflectiveOperationException {
		Player observer = new ObjenesisStd().newInstance(Player.class);
		observer.setClientConnection(packetConnection());
		Npc owner = movingNpc(10, 20, 30, observer);
		((NpcAI2) owner.getAi2()).setSubStateIfNot(AISubState.WALK_PATH);
		NpcMoveController controller = new NpcMoveController(owner);
		ConfigSnapshot snapshot = ConfigSnapshot.of(GeoDataConfig.class, "GEO_ENABLE");
		World oldWorld = setWorld(new ObjenesisStd().newInstance(PositionUpdatingWorld.class));

		try {
			GeoDataConfig.GEO_ENABLE = false;
			controller.lastMoveUpdate = System.currentTimeMillis();
			controller.moveToLocation(10, 120, 30, 0);
			assertEquals(4, owner.getHeading());

			controller.lastMoveUpdate = System.currentTimeMillis();
			controller.moveToLocation(10, 120, 30, 0);
			assertEquals(8, owner.getHeading());
			List<AionServerPacket> packets = packetQueue(observer.getClientConnection());
			assertEquals(2, packets.size());
			SM_MOVE secondStep = assertInstanceOf(SM_MOVE.class, packets.getLast());
			assertEquals(owner.getY(), floatField(secondStep, "_sY"));
			assertTrue(floatField(secondStep, "_tY") > owner.getY());
		} finally {
			snapshot.restore();
			setWorld(oldWorld);
		}
	}

	@Test
	void formationWaypointPauseDoesNotSendStopOrResetTheMoveMask() throws Exception {
		Player observer = new ObjenesisStd().newInstance(Player.class);
		observer.setClientConnection(packetConnection());
		Npc owner = movingNpc(10, 20, 30, observer);
		NpcMoveController controller = new NpcMoveController(owner);
		controller.started.set(true);
		controller.movementMask = MovementMask.NPC_WALK_SLOW;

		// 从未下发过移动包（原版运动截止为 0）：没有要停的客户端行走，暂停只保留掩码。
		assertEquals(0L, controller.movePacketDeadlineMs);
		controller.pauseAtRoutePoint();

		assertFalse(controller.started.get());
		assertEquals(MovementMask.NPC_WALK_SLOW, controller.getMovementMask());
		assertTrue(packetQueue(observer.getClientConnection()).isEmpty());
	}

	@Test
	void delayedPauseStopOnlyFiresWhileStillWaiting() {
		assertTrue(NpcMoveController.shouldSendPauseStop(true, false, true),
				"移动包截止已过且仍在等队伍（未被恢复/重置作废）：广播停，避免长等待期间客户端原地踏步");
		assertFalse(NpcMoveController.shouldSendPauseStop(false, false, true),
				"代数不符（期间暂停/恢复/重置）：早先排定的停包作废");
		assertFalse(NpcMoveController.shouldSendPauseStop(true, true, true), "已重新开始移动：不发停");
		assertFalse(NpcMoveController.shouldSendPauseStop(true, false, false), "已不在等队伍：不发停");
	}

	@Test
	void pauseStopIsAnchoredToTheMovePacketDeadline() {
		assertEquals(6_000L, NpcMoveController.movePacketDeadline(1_000, 0, 0, 0, 10, 0, 0, 2f),
				"10m / 2m每秒：移动包再过 5s 走完（原版 stop 于截止时刻）");
		assertEquals(1_000L, NpcMoveController.movePacketDeadline(1_000, 0, 0, 0, 10, 0, 0, 0f),
				"速度非正：视为即刻走完");
		assertEquals(5_100L, NpcMoveController.pauseStopDelayMs(6_000, 1_000),
				"停包延迟 = 移动包截止 + 余量 − 当前时刻");
		assertEquals(0L, NpcMoveController.pauseStopDelayMs(900, 1_000),
				"截止已过：立即（原版 deadline<=now 即发停包）");
	}

	@Test
	void pauseWhileClientStillWalksTheLastSegmentSendsNoStop() throws Exception {
		Player observer = new ObjenesisStd().newInstance(Player.class);
		observer.setClientConnection(packetConnection());
		Npc owner = movingNpc(10, 20, 30, observer);
		NpcMoveController controller = new NpcMoveController(owner);
		controller.lastMoveUpdate = System.currentTimeMillis() - 1_000;
		ConfigSnapshot snapshot = ConfigSnapshot.of(GeoDataConfig.class, "GEO_ENABLE");
		World oldWorld = setWorld(new ObjenesisStd().newInstance(PositionUpdatingWorld.class));

		try {
			GeoDataConfig.GEO_ENABLE = false;
			controller.moveToLocation(20, 20, 30, 0);
			assertEquals(1, packetQueue(observer.getClientConnection()).size());
			assertTrue(controller.movePacketDeadlineMs > System.currentTimeMillis(),
					"移动包刚下发：客户端走完时刻在未来");

			controller.pauseAtRoutePoint();

			assertEquals(1, packetQueue(observer.getClientConnection()).size(),
					"客户端仍在走最后一段：暂停瞬间不发停包（原版要等移动包截止）");
			assertFalse(controller.started.get());
		} finally {
			snapshot.restore();
			setWorld(oldWorld);
		}
	}

	@Test
	void movingChaseTargetPacketsAreThrottled() {
		assertFalse(NpcMoveController.shouldBroadcastDestination(true, false, true, 1_199, 1_000));
		assertTrue(NpcMoveController.shouldBroadcastDestination(true, false, true, 1_200, 1_000));
		assertTrue(NpcMoveController.shouldBroadcastDestination(false, false, true, 1_001, 1_000));
		assertFalse(NpcMoveController.shouldBroadcastDestination(true, false, false, 2_000, 1_000));
	}

	@Test
	void intermediateChaseWaypointsAreBroadcastImmediately() {
		assertTrue(NpcMoveController.shouldBroadcastDestination(true, true, true, 1_001, 1_000));
	}

	@Test
	void localAvoidanceProjectionKeepsTheCurrentSegmentHeightAndRejectsLayerJumps() {
		float[] projected = {1, 2, 3.2f};

		assertSame(projected, NpcMoveController.stableAvoidanceProjection(3, projected));
		assertEquals(3, projected[2]);
		assertNull(NpcMoveController.stableAvoidanceProjection(3, new float[]{1, 2, 3.3f}));
	}

	@Test
	void pathMovePacketStartsAtThePreviousServerStep() throws Exception {
		float startX = 10;
		float startY = 20;
		float startZ = 30;
		Player observer = new ObjenesisStd().newInstance(Player.class);
		observer.setClientConnection(packetConnection());
		Npc owner = movingNpc(startX, startY, startZ, observer);
		NpcMoveController controller = new NpcMoveController(owner);
		controller.lastMoveUpdate = System.currentTimeMillis() - 1_000;
		ConfigSnapshot snapshot = ConfigSnapshot.of(GeoDataConfig.class, "GEO_ENABLE");
		World oldWorld = setWorld(new ObjenesisStd().newInstance(PositionUpdatingWorld.class));

		try {
			GeoDataConfig.GEO_ENABLE = false;
			controller.moveToLocation(20, startY, startZ, 0);

			assertTrue(owner.getX() > startX);
			List<AionServerPacket> packets = packetQueue(observer.getClientConnection());
			assertEquals(1, packets.size());
			SM_MOVE packet = assertInstanceOf(SM_MOVE.class, packets.getFirst());
			assertEquals(startX, floatField(packet, "_sX"));
			assertEquals(startY, floatField(packet, "_sY"));
			assertEquals(startZ, floatField(packet, "_sZ"));
			assertEquals(20, floatField(packet, "_tX"));
		} finally {
			snapshot.restore();
			setWorld(oldWorld);
		}
	}

	@Test
	void pathMovementKeepsItsPathHeight() {
		assertTrue(NpcMoveController.shouldApplyGeoHeightCorrection(true, true, true, false));
		assertFalse(NpcMoveController.shouldApplyGeoHeightCorrection(true, true, true, true));
		assertTrue(NpcMoveController.shouldAdjustGeoHeight(true, true, true));
		assertFalse(NpcMoveController.shouldAdjustGeoHeight(false, true, true));
		assertTrue(NpcMoveController.shouldAdjustGeoHeight(false, false, false));
		assertFalse(NpcMoveController.shouldAdjustGeoHeight(false, false, true));
	}

	@Test
	void groundHeightCorrectionLimitsEachStepInBothDirections() {
		assertEquals(10.5f, NpcMoveController.stepTowardGroundHeight(10f, 20f, 1f, 100));
		assertEquals(9.5f, NpcMoveController.stepTowardGroundHeight(10f, 0f, 1f, 100));
		assertEquals(11.5f, NpcMoveController.stepTowardGroundHeight(10f, 20f, 4f, 250));
		assertEquals(8.5f, NpcMoveController.stepTowardGroundHeight(10f, 0f, 4f, 250));
		assertEquals(10.25f, NpcMoveController.stepTowardGroundHeight(10f, 10.25f, 4f, 250));
	}

	@Test
	void randomWalkAtDestinationContinuesUntilHeightConverges() {
		assertFalse(NpcMoveController.shouldSkipStationaryRandomWalkStep(
				10, 20, 105, 10, 20, 100.4f, 6));
		assertTrue(NpcMoveController.shouldSkipStationaryRandomWalkStep(
				10, 20, 100.4f, 10, 20, 100.4f, 6));
		assertFalse(NpcMoveController.shouldSkipStationaryRandomWalkStep(
				10, 20, 100.4f, 10, 20, 100.4f, 0));
	}

	@Test
	void resolvedHeightDefinesTheActualSpawnLocation() {
		Npc owner = new ObjenesisStd().newInstance(Npc.class);
		WorldPosition position = new WorldPosition(210030000);
		position.setXYZH(1532.7224f, 1301.1207f, 101.81964f, (byte) 0);
		owner.setPosition(position);
		SpawnTemplate spawn = new SpawnTemplate(new SpawnGroup2(210030000, 210268),
				1532.7224f, 1301.1207f, 110, (byte) 0, 6, null, 0, 0);
		spawn.setResolvedZ(101.81964f);
		owner.setSpawn(spawn);

		assertEquals(0, owner.getDistanceToSpawnLocation());
		assertTrue(owner.isAtSpawnLocation());
	}

	@Test
	void waitingForPathOnlySendsOneStopPerWait() {
		assertTrue(NpcMoveController.shouldSendPathStop(false));
		assertFalse(NpcMoveController.shouldSendPathStop(true));
	}

	@Test
	void consumesWaypointOnlyAfterTheFinalPositionReachesIt() {
		float[][] path = {{1, 1, 1}, {2, 2, 2}};

		assertSame(path, NpcMoveController.remainingPath(path, false));
		assertArrayEquals(new float[][] {{2, 2, 2}}, NpcMoveController.remainingPath(path, true));
		assertTrue(NpcMoveController.reachedWaypoint(false, 1, 1, 1, 1, 1, 1));
		assertFalse(NpcMoveController.reachedWaypoint(false, 1, 1, 1, 1.1f, 1, 1));
	}

	@Test
	void groundWaypointAcceptsGeoAndPathHeightQuantizationDifference() {
		assertTrue(NpcMoveController.reachedWaypoint(false,
				1464, 1502, 102.078125f, 1464, 1502, 102));
		assertFalse(NpcMoveController.reachedWaypoint(false,
				1464, 1502, 102.26f, 1464, 1502, 102));
		assertFalse(NpcMoveController.reachedWaypoint(false,
				1464, 1502, 102, 1464.06f, 1502, 102));
		assertFalse(NpcMoveController.reachedWaypoint(true,
				1464, 1502, 102.078125f, 1464, 1502, 102));
	}

	@Test
	void oldMovementSnapshotCannotConsumeANewerPath() {
		float[][] oldPath = {{1, 1, 1}};
		float[][] newPath = {{2, 2, 2}};

		assertSame(newPath, NpcMoveController.consumePath(newPath, oldPath));
	}

	@Test
	void oldRequestOrObstacleVersionCannotInstallAPath() {
		assertTrue(NpcMoveController.shouldAcceptPathResult(7, 7, 3, 3));
		assertFalse(NpcMoveController.shouldAcceptPathResult(6, 7, 3, 3));
		assertFalse(NpcMoveController.shouldAcceptPathResult(7, 7, 2, 3));
	}

	@Test
	void stuckProgressUsesRouteDirectionAndRemainingDistance() {
		assertTrue(NpcMoveController.hasMeaningfulProgress(0, 0, 0.2f, 0, 0, 10, 0, 0, 10, 2, 500));
		assertFalse(NpcMoveController.hasMeaningfulProgress(0, 0, 0, 0.2f, 0, 10, 0, 0, 10, 2, 500));
		assertTrue(NpcMoveController.hasMeaningfulProgress(0, 0, 0, 0, 0.2f, 0, 0, 1, 1, 2, 500));
	}

	@Test
	void stuckShadowOnlyCountsAndCanSelfRecover() {
		NpcMoveController controller = new NpcMoveController(null);
		float[][] path = {{10, 0, 0}, {20, 0, 0}};
		NpcMoveController.RecoveryMetrics before = NpcMoveController.recoveryMetrics();

		controller.sampleStuckShadow(0, 0, 0, 10, 0, 0, 1, 1_000, path, 10, 0);
		controller.sampleStuckShadow(0, 0, 0, 10, 0, 0, 1, 1_500, path, 10, 0);
		controller.sampleStuckShadow(0, 0, 0, 10, 0, 0, 1, 2_000, path, 10, 0);
		controller.sampleStuckShadow(0, 0, 0, 10, 0, 0, 1, 2_500, path, 10, 0);
		controller.sampleStuckShadow(1, 0, 0, 10, 0, 0, 1, 3_000, path, 9, 0);

		NpcMoveController.RecoveryMetrics after = NpcMoveController.recoveryMetrics();
		assertEquals(before.stuckSuspected() + 1, after.stuckSuspected());
		assertEquals(before.stuckConfirmed() + 1, after.stuckConfirmed());
		assertEquals(before.stuckSelfRecovered() + 1, after.stuckSelfRecovered());
	}

	@Test
	void stuckRecoveryIsBoundedAndKeepsTheOldPathOnFailure() {
		assertTrue(NpcMoveController.shouldRequestStuckRecovery(true, false, 0, 0, 1_000));
		assertFalse(NpcMoveController.shouldRequestStuckRecovery(true, true, 0, 0, 1_000));
		assertFalse(NpcMoveController.shouldRequestStuckRecovery(true, false, 1, 1_000, 1_749));
		assertTrue(NpcMoveController.shouldRequestStuckRecovery(true, false, 1, 1_000, 1_750));
		assertFalse(NpcMoveController.shouldRequestStuckRecovery(true, false, 2, 0, 2_000));
		assertEquals(0.35f, NpcMoveController.blockedSegmentRadius(0));
		assertEquals(0.75f, NpcMoveController.blockedSegmentRadius(1));

		float[][] oldPath = {{1, 1, 1}};
		assertSame(oldPath, NpcMoveController.installPathResult(oldPath, null, true));
		assertSame(oldPath, NpcMoveController.installPathResult(oldPath, new float[0][], true));
	}

	@Test
	void plannedRecoveryKeepsItsAttemptBudgetUntilMovementProgresses() throws ReflectiveOperationException {
		NpcMoveController controller = new NpcMoveController(null);
		Field attempts = NpcMoveController.class.getDeclaredField("stuckReplanAttemptCount");
		attempts.setAccessible(true);
		attempts.setInt(controller, 1);
		var clearFailure = NpcMoveController.class.getDeclaredMethod("clearPathFailureContext", boolean.class);
		clearFailure.setAccessible(true);

		clearFailure.invoke(controller, false);
		assertEquals(1, attempts.getInt(controller));

		controller.clearPathFailureContext();
		assertEquals(0, attempts.getInt(controller));
	}

	@Test
	void waypointSkipIsBoundedByItsCooldownAndKeepsTheSelectedCandidate() {
		float[][] path = {{1, 0, 0}, {2, 0, 0}, {3, 0, 0}, {4, 0, 0}};

		assertTrue(NpcMoveController.shouldTryWaypointSkip(path, 3, 0, 1_000));
		assertFalse(NpcMoveController.shouldTryWaypointSkip(path, 3, 1_000, 1_249));
		assertTrue(NpcMoveController.shouldTryWaypointSkip(path, 3, 1_000, 1_250));
		assertFalse(NpcMoveController.shouldTryWaypointSkip(path, 0, 0, 1_000));
		assertArrayEquals(new float[][] {{3, 0, 0}, {4, 0, 0}}, NpcMoveController.remainingPath(path, 2));
	}

	@Test
	void groundMeleeTargetsUseStableDistributedAttackSlots() {
		assertTrue(NpcMoveController.shouldUseAttackSlot(false, 2));
		assertFalse(NpcMoveController.shouldUseAttackSlot(true, 2));
		assertFalse(NpcMoveController.shouldUseAttackSlot(false, 8));
		assertFalse(NpcMoveController.shouldUseAttackSlot(false, 2, true));
		assertTrue(NpcMoveController.shouldUseAttackSlot(false, 2, false));
		assertFalse(NpcMoveController.shouldUseAttackSlot(false, 2, false, 1.5f),
				"目标已到攻击面内：不再绕行寻找站位");
		assertFalse(NpcMoveController.shouldUseAttackSlot(false, 2, false, 0f),
				"AI 同点刷怪：目标距离为零时不得生成环绕站位");
		assertTrue(NpcMoveController.shouldUseAttackSlot(false, 2, false, 2.01f),
				"目标尚未进入攻击面：保留追击站位");
		assertNotEquals(NpcMoveController.attackSlotOffsetDegrees(10, 20), NpcMoveController.attackSlotOffsetDegrees(11, 20));

		float[] slot = NpcMoveController.attackSlotCandidate(0, 0, 5, 1.5f, 0);
		assertEquals(1.5f, slot[0], 0.001f);
		assertEquals(0f, slot[1], 0.001f);
		assertEquals(5, slot[2]);
		float[] rotated = NpcMoveController.attackSlotCandidate(0, 0, 5, 1.5f, 20);
		assertEquals(1.5f * Math.cos(Math.toRadians(20)), rotated[0], 0.001f);
		assertEquals(1.5f * Math.sin(Math.toRadians(20)), rotated[1], 0.001f);
	}

	@Test
	void attackSlotRecoveryDoesNotRotateAnInRangeTarget() throws Exception {
		String source = Files.readString(Path.of(
				"src/main/java/com/aionemu/gameserver/controllers/movement/NpcMoveController.java"));
		String method = source.substring(source.indexOf("private void refreshAttackSlotForRecovery"),
				source.indexOf("private void tryNearestPathRecovery"));

		assertTrue(method.contains("shouldUseAttackSlot(false, attackDistance, false, owner.getDistanceToTarget())"),
				"卡死恢复必须先确认目标仍在攻击面外，否则贴身怪会被恢复逻辑重新推向环绕站位");
		assertTrue(method.indexOf("shouldUseAttackSlot") < method.indexOf("chaseSlotAdjustment"),
				"攻击面判定必须在轮换站位角之前执行");
	}

	@Test
	void overlappingTargetDoesNotReceiveAnOrbitingDestination() throws Exception {
		Npc owner = new ObjenesisStd().newInstance(Npc.class);
		WorldPosition ownerPosition = new WorldPosition(210010000);
		ownerPosition.setXYZH(10f, 20f, 30f, (byte) 0);
		owner.setPosition(ownerPosition);
		Npc target = new ObjenesisStd().newInstance(Npc.class);
		WorldPosition targetPosition = new WorldPosition(210010000);
		targetPosition.setXYZH(10f, 20f, 30f, (byte) 0);
		target.setPosition(targetPosition);
		NpcTemplate template = new NpcTemplate();
		owner.setObjectTemplate(template);
		target.setObjectTemplate(template);
		owner.setAi2(new NpcAI2());

		NpcMoveController controller = new NpcMoveController(owner);
		var update = NpcMoveController.class.getDeclaredMethod("updateTargetDestination", Creature.class,
				boolean.class, float.class, float.class);
		update.setAccessible(true);
		update.invoke(controller, target, false, 30f, 2f);

		assertEquals(target.getX(), floatField(controller, "pointX"), 0.001f,
				"同点目标不得被分配环绕站位");
		assertEquals(target.getY(), floatField(controller, "pointY"), 0.001f,
				"同点目标不得被分配环绕站位");
	}

	@Test
	void retriesAConfirmedFailureOnlyAfterTheTargetMovesFarEnough() {
		assertFalse(NpcMoveController.shouldRetryFailedPath(1, 1, 1, 2.5f, 1, 1, 3, 3));
		assertTrue(NpcMoveController.shouldRetryFailedPath(1, 1, 1, 2.51f, 1, 1, 3, 3));
		assertTrue(NpcMoveController.shouldRetryFailedPath(Float.NaN, 0, 0, 1, 1, 1, 3, 3));
		assertTrue(NpcMoveController.shouldRetryFailedPath(1, 1, 1, 1, 1, 1, 3, 4));
	}

	@Test
	void reactsOnceOnlyAfterTenSecondsOfContinuousFailure() {
		assertFalse(NpcMoveController.shouldReactToPathFailure(1_000, false, 11_000));
		assertTrue(NpcMoveController.shouldReactToPathFailure(1_000, false, 11_001));
		assertFalse(NpcMoveController.shouldReactToPathFailure(1_000, true, 12_000));
		long definitive = NpcMoveController.pathFailureStartedAt(0, 6_000);
		assertFalse(NpcMoveController.shouldReactToPathFailure(definitive, false, 16_000));
		assertTrue(NpcMoveController.shouldReactToPathFailure(definitive, false, 16_001));
	}

	@Test
	void failedPathTriesLocalAvoidanceOncePerSecond() {
		assertFalse(NpcMoveController.shouldTryPathAvoidance(1_000, 0, 0, 1_999));
		assertTrue(NpcMoveController.shouldTryPathAvoidance(1_000, 0, 0, 2_000));
		assertFalse(NpcMoveController.shouldTryPathAvoidance(1_000, 1_500, 1, 2_000));
		assertFalse(NpcMoveController.shouldTryPathAvoidance(1_000, 0, 4, 5_000));
	}

	@Test
	void localAvoidanceStepKeepsTheTargetSlope() {
		assertArrayEquals(new float[] {0.9f, 1.2f, 3},
				NpcMoveController.localAvoidanceTarget(0, 0, 0, 3, 4, 10, 1.5f), 0.001f);
		assertNull(NpcMoveController.localAvoidanceTarget(1, 1, 1, 1, 1, 3, 1.5f));
	}

	@Test
	void localAvoidanceRequiresStraightMovement() throws Exception {
		String source = Files.readString(Path.of(
				"src/main/java/com/aionemu/gameserver/controllers/movement/NpcMoveController.java"));
		String method = source.substring(source.indexOf("private boolean tryPathAvoidance"),
				source.indexOf("void blockedPathStep"));

		assertEquals(1, method.split("canMoveStraight", -1).length - 1);
		assertFalse(method.contains("canReachWaypoint"));
		assertFalse(method.contains("NpcCrowdManager"));
	}

	@Test
	void blockedChaseStepInvalidatesThePathAndStartsRecovery() throws ReflectiveOperationException {
		NpcMoveController controller = new NpcMoveController(null);
		Field cachedPathValid = NpcMoveController.class.getDeclaredField("cachedPathValid");
		cachedPathValid.setAccessible(true);
		cachedPathValid.set(controller, true);
		Field firstPathFailureAt = NpcMoveController.class.getDeclaredField("firstPathFailureAt");
		firstPathFailureAt.setAccessible(true);

		controller.blockedPathStep();

		assertFalse(cachedPathValid.getBoolean(controller));
		assertTrue(firstPathFailureAt.getLong(controller) > 0);
	}

	@Test
	void homeReturnUsesElapsedStateTime() {
		assertFalse(NpcMoveController.hasHomeReturnTimedOut(1_000, 30_000, 30_999));
		assertTrue(NpcMoveController.hasHomeReturnTimedOut(1_000, 30_000, 31_000));
		assertFalse(NpcMoveController.hasHomeReturnTimedOut(0, 30_000, 60_000));
		assertFalse(NpcMoveController.shouldTeleportFailedHomeReturn(false, 1_000, 61_000));
		assertFalse(NpcMoveController.shouldTeleportFailedHomeReturn(true, 1_000, 30_999));
		assertTrue(NpcMoveController.shouldTeleportFailedHomeReturn(true, 1_000, 31_000));
	}

	@Test
	void partialPathEndpointDoesNotCompleteHomeReturn() {
		assertFalse(NpcMoveController.shouldCompleteHomeReturn(true, false));
		assertFalse(NpcMoveController.shouldCompleteHomeReturn(false, true));
		assertTrue(NpcMoveController.shouldCompleteHomeReturn(true, true));
	}

	@Test
	void homeReturnKeepsItsInFlightPathRequest() {
		assertFalse(NpcMoveController.shouldRequestHomePath(false, true, true, 1_000, 500));
		assertTrue(NpcMoveController.shouldRequestHomePath(false, true, false, 1_000, 500));
		assertFalse(NpcMoveController.shouldRequestHomePath(true, false, false, 1_000, 500));
	}

	@Test
	void enhancedHomeReturnWaitsForTheTimeoutAfterPathFailure() {
		assertTrue(NpcMoveController.shouldFinishFailedHomeReturn(false, 1_000, false, false));
		assertFalse(NpcMoveController.shouldFinishFailedHomeReturn(true, 1_000, false, false));
		assertFalse(NpcMoveController.shouldFinishFailedHomeReturn(false, 0, false, false));
		assertFalse(NpcMoveController.shouldFinishFailedHomeReturn(false, 1_000, true, false));
		assertFalse(NpcMoveController.shouldFinishFailedHomeReturn(false, 1_000, false, true));
	}

	@Test
	void geodataHeightCorrectionStillCompletesSpawnReturn() {
		assertTrue(NpcMoveController.isReturnDestinationReached(false, 0.01, 1));
		assertFalse(NpcMoveController.isReturnDestinationReached(false, 1, 0));
		assertFalse(NpcMoveController.isReturnDestinationReached(true, 0.01, 1));
		assertTrue(NpcMoveController.isReturnDestinationReached(true, 1, 0.01));
	}

	@Test
	void waypointReturnKeepsPatrolSpeedAndSpawnReturnAppliesPercentage() {
		assertEquals(2f, NpcMoveController.returnSpeed(2f, 150, true));
		assertEquals(3f, NpcMoveController.returnSpeed(2f, 150, false));
		assertEquals(12f, NpcMoveController.returnSpeed(6f, 200, false));
	}

	@Test
	void failureReturnConsumesItsFullHealOnlyOnce() {
		NpcMoveController controller = new NpcMoveController(null);

		assertFalse(controller.consumeFullHealOnHomeReturn());
		controller.requestFullHealOnHomeReturn();
		assertTrue(controller.consumeFullHealOnHomeReturn());
		assertFalse(controller.consumeFullHealOnHomeReturn());
	}

	@Test
	void cancelledHomeReturnDoesNotLeakItsFullHealIntoTheNextReturn() {
		NpcMoveController controller = new NpcMoveController(null);

		controller.requestFullHealOnHomeReturn();
		controller.clearHomeReturn();

		assertFalse(controller.consumeFullHealOnHomeReturn());
	}

	@Test
	void pullTargetFallsBackAfterFiveAttemptsAndResetsForAnotherTarget() {
		NpcMoveController controller = new NpcMoveController(null);

		for (int i = 0; i < 5; i++) {
			assertTrue(controller.tryPathPull(10));
		}
		assertFalse(controller.tryPathPull(10));
		assertTrue(controller.tryPathPull(20));
		controller.clearPathPullAttempts();
		assertTrue(controller.tryPathPull(20));
	}

	@Test
	void numericChaseTimeoutReturnsToCurrentWaypointWhenAvailable() {
		NpcMoveController controller = new NpcMoveController(null);
		controller.currentRoute = List.of(new RouteStep(1, 2, 3, 0), new RouteStep(4, 5, 6, 0));
		controller.currentPoint = 1;

		controller.requestReturnToCurrentWaypoint();
		Point3D target = controller.getHomeReturnDestination();

		assertTrue(controller.isReturningToWaypoint());
		assertEquals(4, target.getX());
		assertEquals(5, target.getY());
		assertEquals(6, target.getZ());
		controller.clearHomeReturn();
		assertFalse(controller.isReturningToWaypoint());
	}

	@Test
	void waypointReturnUsesTheSameGroundHeightCorrectionAsPatrol() throws ReflectiveOperationException {
		ConfigSnapshot snapshot = ConfigSnapshot.of(GeoDataConfig.class, "GEO_ENABLE", "GEO_NPC_MOVE");
		Field resolvedInstance = GeoService.class.getDeclaredField("resolvedInstance");
		resolvedInstance.setAccessible(true);
		Object oldGeoService = resolvedInstance.get(null);
		Npc owner = new ObjenesisStd().newInstance(Npc.class);
		owner.setPosition(new WorldPosition(210030000));
		NpcMoveController controller = new NpcMoveController(owner);
		controller.currentRoute = List.of(new RouteStep(1540, 1442, 125, 0));

		try {
			GeoDataConfig.GEO_ENABLE = true;
			GeoDataConfig.GEO_NPC_MOVE = true;
			resolvedInstance.set(null, new GeoService() {
				@Override
				public float getZ(int worldId, float x, float y, float z, float defaultUp, int instanceId) {
					assertEquals(210030000, worldId);
					assertEquals(124, z);
					return 102.5f;
				}
			});

			controller.requestReturnToCurrentWaypoint();

			assertEquals(102.5f, controller.getHomeReturnDestination().getZ());
		} finally {
			snapshot.restore();
			resolvedInstance.set(null, oldGeoService);
		}
	}

	@Test
	void numericChaseWithoutARouteFallsBackToSpawn() {
		NpcMoveController controller = new NpcMoveController(null);

		controller.requestReturnToCurrentWaypoint();

		assertFalse(controller.isReturningToWaypoint());
	}


	@Test
	void reusesReachChecksForTheSameEndpoints() {
		assertTrue(NpcMoveController.canReuseReachCheck(1_100, 1_000, 1, 2, 3, 1, 2, 3, 4, 5, 6, 4, 5, 6));
		assertFalse(NpcMoveController.canReuseReachCheck(1_101, 1_000, 1, 2, 3, 1, 2, 3, 4, 5, 6, 4, 5, 6));
		assertFalse(NpcMoveController.canReuseReachCheck(1_050, 1_000, 1.2f, 2, 3, 1, 2, 3, 4, 5, 6, 4, 5, 6));
		assertFalse(NpcMoveController.canReuseReachCheck(1_050, 1_000, 1, 2, 3, 1, 2, 3, 4.2f, 5, 6, 4, 5, 6));
	}

	private static Npc movingNpc(float x, float y, float z, Player observer) throws ReflectiveOperationException {
		Npc owner = new ObjenesisStd().newInstance(Npc.class);
		setField(AionObject.class, owner, "objectId", 210667);
		WorldPosition position = new WorldPosition(210010000);
		position.setXYZH(x, y, z, (byte) 0);
		owner.setPosition(position);
		owner.setSpawn(new SpawnTemplate(new SpawnGroup2(210010000, 210667), x, y, z, (byte) 0, 2, null, 0, 0));
		NpcStatsTemplate stats = new NpcStatsTemplate();
		stats.setRunSpeed(5);
		NpcTemplate template = new NpcTemplate();
		template.setStatsTemplate(stats);
		owner.setObjectTemplate(template);
		owner.setAi2(new NpcAI2());
		owner.setGameStats(new NpcGameStats(owner));
		owner.setKnownlist(new SinglePlayerKnownList(owner, observer));
		return owner;
	}

	private static AionConnection packetConnection() throws ReflectiveOperationException {
		AionConnection connection = new ObjenesisStd().newInstance(AionConnection.class);
		setField(AConnection.class, connection, "transport", new RecordingTransport());
		setField(AConnection.class, connection, "guard", new Object());
		setField(AionConnection.class, connection, "sendMsgQueue", new ArrayList<AionServerPacket>());
		return connection;
	}

	@SuppressWarnings("unchecked")
	private static List<AionServerPacket> packetQueue(AionConnection connection) throws ReflectiveOperationException {
		Field field = AionConnection.class.getDeclaredField("sendMsgQueue");
		field.setAccessible(true);
		return (List<AionServerPacket>) field.get(connection);
	}

	private static float floatField(Object target, String name) throws ReflectiveOperationException {
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		return field.getFloat(target);
	}

	private static World setWorld(World world) throws ReflectiveOperationException {
		Field field = World.class.getDeclaredField("resolvedInstance");
		field.setAccessible(true);
		World oldWorld = (World) field.get(null);
		field.set(null, world);
		return oldWorld;
	}

	private static void setField(Class<?> declaringClass, Object target, String name, Object value)
			throws ReflectiveOperationException {
		Field field = declaringClass.getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}

	private static final class SinglePlayerKnownList extends KnownList {
		private final Player player;

		private SinglePlayerKnownList(Npc owner, Player player) {
			super(owner);
			this.player = player;
		}

		@Override
		public void doOnAllPlayers(Visitor<Player> visitor) {
			visitor.visit(player);
		}
	}

	private static final class PositionUpdatingWorld extends World {
		@Override
		public void updatePosition(VisibleObject object, float newX, float newY, float newZ, byte newHeading,
				boolean updateKnownList) {
			object.setXYZH(newX, newY, newZ, newHeading);
		}
	}

	private static final class RecordingTransport implements ConnectionTransport {
		@Override
		public String getIP() {
			return "127.0.0.1";
		}

		@Override
		public void enableWriteInterest() {
		}

		@Override
		public void close(boolean forced) {
		}

		@Override
		public boolean onlyClose() {
			return true;
		}
	}

}
