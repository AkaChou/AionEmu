package com.aionemu.gameserver.ai;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;
import com.aionemu.gameserver.world.WorldPosition;

import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

/**
 * 周期性召唤首领共用的血量触发、定时任务、增援生成与清理流程。
 * Shared health trigger, periodic task, reinforcement spawning and cleanup for summoning bosses.
 */
public abstract class AbstractPeriodicSummonBossAI2 extends AggressiveNpcAI2 {

	private static final int PHASE_HP_PERCENT = 95;
	private static final int PHASE_INITIAL_DELAY_MILLIS = 20000;
	private static final int PHASE_PERIOD_MILLIS = 40000;
	private static final int MIN_PLAYERS_FOR_RANDOM_SELECTION = 6;
	private static final int HELPER_SPAWN_DELAY_MILLIS = 3000;
	private static final byte SPAWN_HEADING = 0;

	private Future<?> phaseTask;
	private final AtomicBoolean firstAggroHandled = new AtomicBoolean();
	private final AtomicBoolean phaseStarted = new AtomicBoolean();

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (firstAggroHandled.compareAndSet(false, true)) {
			onFirstAggro();
		}
		if (getLifeStats().getHpPercentage() <= PHASE_HP_PERCENT
			&& phaseStarted.compareAndSet(false, true)) {
			startPhaseTask();
		}
	}

	/**
	 * 首次受到攻击时执行一次附加处理。
	 * Runs additional handling once when the boss is first attacked.
	 */
	protected void onFirstAggro() {
	}

	/**
	 * 执行一次周期召唤阶段。
	 * Runs one periodic summon phase.
	 */
	protected abstract void runPhaseTick();

	/**
	 * 删除该首领在当前地图实例生成的增援。
	 * Removes reinforcements spawned by this boss in the given map instance.
	 *
	 * @param instance 地图实例 / map instance
	 */
	protected abstract void deletePhaseHelpers(WorldMapInstance instance);

	private void startPhaseTask() {
		phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			} else {
				runPhaseTick();
			}
		}, PHASE_INITIAL_DELAY_MILLIS, PHASE_PERIOD_MILLIS);
	}

	/**
	 * 在每名存活玩家处生成，或在足够多玩家时随机选取若干玩家。
	 * Spawns at every living player, or at a random subset once enough players are present.
	 *
	 * @param spawner 单个玩家的增援生成器 / reinforcement spawner for one player
	 */
	protected final void spawnPhaseHelpers(Consumer<Player> spawner) {
		List<Player> players = getLifedPlayers();
		if (players.isEmpty()) {
			return;
		}
		if (players.size() < MIN_PLAYERS_FOR_RANDOM_SELECTION) {
			players.forEach(spawner);
			return;
		}
		int count = Rnd.get(MIN_PLAYERS_FOR_RANDOM_SELECTION, players.size());
		for (int i = 0; i < count; i++) {
			spawner.accept(players.get(Rnd.get(players.size())));
		}
	}

	/**
	 * 在玩家坐标延迟生成一个增援 NPC。
	 * Spawns one reinforcement NPC at the player's coordinates after a delay.
	 *
	 * @param player 目标玩家 / target player
	 * @param npcId 增援 NPC ID / reinforcement NPC id
	 */
	protected final void spawnPhaseHelperAtPlayer(Player player, int npcId) {
		schedulePhaseHelper(player, () -> npcId);
	}

	/**
	 * 在玩家坐标延迟随机生成一个增援 NPC。
	 * Spawns one random reinforcement NPC at the player's coordinates after a delay.
	 *
	 * @param player 目标玩家 / target player
	 * @param npcIds 候选增援 NPC ID / candidate reinforcement NPC ids
	 */
	protected final void spawnRandomPhaseHelperAtPlayer(Player player, int... npcIds) {
		schedulePhaseHelper(player, () -> Rnd.get(npcIds));
	}

	private void schedulePhaseHelper(Player player, IntSupplier npcIdSupplier) {
		final float x = player.getX();
		final float y = player.getY();
		final float z = player.getZ();
		if (x > 0 && y > 0 && z > 0) {
			ThreadPoolManager.getInstance().schedule(() -> {
				if (!isAlreadyDead()) {
					spawn(npcIdSupplier.getAsInt(), x, y, z, SPAWN_HEADING);
				}
			}, HELPER_SPAWN_DELAY_MILLIS);
		}
	}

	/**
	 * 允许子类在清理增援后、通知死亡事件前追加处理。
	 * Lets subclasses run extra handling after helper cleanup and before death notification.
	 */
	protected void onPhaseDied() {
	}

	@Override
	protected void handleDied() {
		cancelPhaseTask();
		WorldPosition position = getPosition();
		if (position != null) {
			deletePhaseHelpers(position.getWorldMapInstance());
		}
		onPhaseDied();
		super.handleDied();
	}

	@Override
	protected void handleDespawned() {
		cancelPhaseTask();
		super.handleDespawned();
	}

	@Override
	protected void handleBackHome() {
		cancelPhaseTask();
		WorldMapInstance instance = getPosition().getWorldMapInstance();
		if (instance != null) {
			deletePhaseHelpers(instance);
		}
		phaseStarted.set(false);
		super.handleBackHome();
	}

	private void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isDone()) {
			phaseTask.cancel(true);
		}
	}
}
