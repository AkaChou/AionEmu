package com.aionemu.gameserver.instance.handlers.scripts.crucible;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;
import org.objenesis.ObjenesisStd;

import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.AionObject;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.StageType;
import com.aionemu.gameserver.model.templates.npc.NpcTemplate;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMap2DInstance;
import com.aionemu.gameserver.world.WorldMapInstance;
import com.aionemu.gameserver.world.knownlist.Visitor;

/**
 * 从死亡入口记录计分、公告和下一波调度的先后顺序。
 * Records scoring, announcements and next-wave scheduling at the NPC death entry point.
 */
class EmpyreanCrucibleDeathTest {
	@Test
	void finalBossScoresBeforePassingStageAndSpawningTheRewardNpc() throws ReflectiveOperationException {
		List<String> events = new ArrayList<>();
		ObjenesisStd objects = new ObjenesisStd();
		RecordingWorld world = objects.newInstance(RecordingWorld.class);
		world.events = events;
		ThreadPoolManager scheduler = objects.newInstance(ThreadPoolManager.class);
		Field scheduledPool = ThreadPoolManager.class.getDeclaredField("scheduledPool");
		scheduledPool.setAccessible(true);
		ScheduledThreadPoolExecutor recordingPool = new ScheduledThreadPoolExecutor(1, runnable -> null) {
			@Override
			public @NonNull ScheduledFuture<?> schedule(@NonNull Runnable task, long delay, @NonNull TimeUnit unit) {
				events.add("schedule " + unit.toMillis(delay));
				return super.schedule(task, delay, unit);
			}
		};
		scheduledPool.set(scheduler, recordingPool);
		RecordingInstance handler = new RecordingInstance(world, events);
		Npc npc = objects.newInstance(Npc.class);
		npc.setObjectTemplate(new NpcTemplate() {
			@Override
			public int getTemplateId() {
				return 217609;
			}
		});
		Field field = ThreadPoolManager.class.getDeclaredField("resolvedInstance");
		field.setAccessible(true);
		Object previous = field.get(null);
		try {
			field.set(null, scheduler);
			handler.onDie(npc);
			assertEquals(StageType.PASS_GROUP_STAGE_10, handler.getStage());
			assertEquals(List.of("score", "despawn", "schedule 0", "message 1400929 PC_ALL 2000",
					"message 1400930 PC_ALL 4000", "spawn 205344"), events);
		} finally {
			field.set(null, previous);
			recordingPool.shutdownNow();
		}
	}

	@Test
	void reviveMessageRecognizesSeparatePlayersWithTheSameObjectId() throws ReflectiveOperationException {
		ObjenesisStd objects = new ObjenesisStd();
		Player revived = objects.newInstance(Player.class);
		Player recipient = objects.newInstance(Player.class);
		Field objectId = AionObject.class.getDeclaredField("objectId");
		objectId.setAccessible(true);
		int id = 1_950_000_123;
		objectId.set(revived, id);
		objectId.set(recipient, id);
		assertNotSame(revived.getObjectId(), recipient.getObjectId());
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_INSTANCE_MOVE_BIRTHAREA_ME_IDARENA,
			EmpyreanCrucibleInstance.readyRoomMessage(revived, recipient));
	}

	@Test
	void pointsIncludeBothFactionsAndDistinguishUnscoredWavesFromBosses() {
		assertEquals(500, EmpyreanCruciblePoints.forNpc(217476));
		assertEquals(500, EmpyreanCruciblePoints.forNpc(217485));
		assertEquals(193000, EmpyreanCruciblePoints.forNpc(217608));
		assertEquals(82000, EmpyreanCruciblePoints.forNpc(217609));
		assertEquals(0, EmpyreanCruciblePoints.forNpc(217651));
		assertEquals(0, EmpyreanCruciblePoints.forNpc(-1));
	}

	private static final class RecordingInstance extends EmpyreanCrucibleInstance {
		private final List<String> events;

		private RecordingInstance(WorldMapInstance world, List<String> events) {
			instance = world;
			this.events = events;
		}

		@Override
		protected Npc spawn(int npcId, float x, float y, float z, byte heading) {
			events.add("spawn " + npcId);
			return null;
		}

		@Override
		protected void despawnNpc(Npc npc) {
			events.add("despawn");
		}

		@Override
		protected Future<?> sendMsgByRace(int message, Race race, int delay) {
			events.add("message " + message + " " + race.name() + " " + delay);
			return null;
		}
	}

	private static final class RecordingWorld extends WorldMap2DInstance {
		private List<String> events;

		private RecordingWorld() {
			super(null, 0, 0);
		}

		@Override
		public void doOnAllPlayers(Visitor<Player> visitor) {
			events.add("score");
		}
	}

}
