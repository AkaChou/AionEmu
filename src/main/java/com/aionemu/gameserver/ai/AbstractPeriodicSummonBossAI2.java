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
	private static final int MIN_RANDOM_HELPER_COUNT = 1;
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
		if (getLifeStats().getHpPercentage() <= phaseHealthPercent()
			&& phaseStarted.compareAndSet(false, true)) {
			onPhaseStarted();
			startPhaseTask();
		}
	}

	/**
	 * 返回启动周期阶段的血量百分比阈值。
	 * Returns the health-percentage threshold that starts the periodic phase.
	 */
	protected int phaseHealthPercent() {
		return PHASE_HP_PERCENT;
	}

	/**
	 * 返回首次周期阶段前的等待时间。
	 * Returns the delay before the first periodic phase runs.
	 */
	protected int initialPhaseDelayMillis() {
		return PHASE_INITIAL_DELAY_MILLIS;
	}

	/**
	 * 返回周期阶段的运行间隔。
	 * Returns the interval between periodic phase runs.
	 */
	protected int phasePeriodMillis() {
		return PHASE_PERIOD_MILLIS;
	}

	/**
	 * 首次受到攻击时执行一次附加处理。
	 * Runs additional handling once when the boss is first attacked.
	 */
	protected void onFirstAggro() {
	}

	/**
	 * 在首次进入周期阶段时、启动周期任务前执行附加处理。
	 * Runs extra handling when the first periodic phase is entered and before its task starts.
	 */
	protected void onPhaseStarted() {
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

	protected final void startPhaseTask() {
		phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			} else {
				runPhaseTick();
			}
		}, initialPhaseDelayMillis(), phasePeriodMillis());
	}

	/**
	 * 在每名存活玩家处生成，或在足够多玩家时随机选取若干玩家。
	 * Spawns at every living player, or at a random subset once enough players are present.
	 *
	 * @param spawner 单个玩家的增援生成器 / reinforcement spawner for one player
	 */
	protected final void spawnPhaseHelpers(Consumer<Player> spawner) {
		spawnPhaseHelpers(MIN_PLAYERS_FOR_RANDOM_SELECTION, MIN_PLAYERS_FOR_RANDOM_SELECTION, spawner);
	}

	/**
	 * 按指定人数阈值和随机下限，在玩家处生成周期阶段增援。
	 * Spawns periodic-phase reinforcements at players using the given player threshold and random lower bound.
	 */
	protected final void spawnPhaseHelpers(int playersForRandomSelection, int minimumRandomSpawns,
		Consumer<Player> spawner) {
		List<Player> players = getLifedPlayers();
		if (players.isEmpty()) {
			return;
		}
		if (players.size() < playersForRandomSelection) {
			players.forEach(spawner);
			return;
		}
		spawnRandomPhaseHelpers(players, minimumRandomSpawns, spawner);
	}

	/**
	 * 从所有存活玩家中随机选取至少指定数量的目标生成增援。
	 * Spawns reinforcements at a random selection of living players with the given lower bound.
	 */
	protected final void spawnRandomPhaseHelpers(Consumer<Player> spawner) {
		List<Player> players = getLifedPlayers();
		if (!players.isEmpty()) {
			spawnRandomPhaseHelpers(players, MIN_RANDOM_HELPER_COUNT, spawner);
		}
	}

	private void spawnRandomPhaseHelpers(List<Player> players, int minimumRandomSpawns, Consumer<Player> spawner) {
		int count = Rnd.get(minimumRandomSpawns, players.size());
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
		spawnPhaseHelperAtPlayer(player, npcId, HELPER_SPAWN_DELAY_MILLIS);
	}

	/**
	 * 在玩家坐标按指定延迟生成一个增援 NPC。
	 * Spawns one reinforcement NPC at the player's coordinates after the given delay.
	 */
	protected final void spawnPhaseHelperAtPlayer(Player player, int npcId, int delayMillis) {
		schedulePhaseHelper(player, () -> npcId, delayMillis);
	}

	/**
	 * 在玩家坐标延迟随机生成一个增援 NPC。
	 * Spawns one random reinforcement NPC at the player's coordinates after a delay.
	 *
	 * @param player 目标玩家 / target player
	 * @param npcIds 候选增援 NPC ID / candidate reinforcement NPC ids
	 */
	protected final void spawnRandomPhaseHelperAtPlayer(Player player, int... npcIds) {
		schedulePhaseHelper(player, () -> Rnd.get(npcIds), HELPER_SPAWN_DELAY_MILLIS);
	}

	/**
	 * 在玩家坐标按指定延迟随机生成一个候选增援 NPC。
	 * Spawns one random candidate reinforcement NPC at the player's coordinates after the given delay.
	 */
	protected final void spawnRandomPhaseHelperAtPlayerWithDelay(Player player, int delayMillis, int... npcIds) {
		schedulePhaseHelper(player, () -> Rnd.get(npcIds), delayMillis);
	}

	/**
	 * 在玩家坐标按指定延迟生成一组固定增援 NPC。
	 * Spawns a fixed group of reinforcement NPCs at the player's coordinates after a delay.
	 *
	 * @param player 目标玩家 / target player
	 * @param delayMillis 生成延迟 / spawn delay
	 * @param npcIds 按顺序生成的 NPC ID / NPC ids to spawn in order
	 */
	protected final void spawnPhaseHelperGroupAtPlayer(Player player, int delayMillis, int... npcIds) {
		float x = player.getX();
		float y = player.getY();
		float z = player.getZ();
		if (x > 0 && y > 0 && z > 0) {
			ThreadPoolManager.getInstance().schedule(() -> {
				if (!isAlreadyDead()) {
					for (int npcId : npcIds) {
						spawn(npcId, x, y, z, SPAWN_HEADING);
					}
				}
			}, delayMillis);
		}
	}

	private void schedulePhaseHelper(Player player, IntSupplier npcIdSupplier, int delayMillis) {
		final float x = player.getX();
		final float y = player.getY();
		final float z = player.getZ();
		if (x > 0 && y > 0 && z > 0) {
			ThreadPoolManager.getInstance().schedule(() -> {
				if (!isAlreadyDead()) {
					spawn(npcIdSupplier.getAsInt(), x, y, z, SPAWN_HEADING);
				}
			}, delayMillis);
		}
	}

	/**
	 * 允许子类在清理增援后、通知死亡事件前追加处理。
	 * Lets subclasses run extra handling after helper cleanup and before death notification.
	 */
	protected void onPhaseDied() {
	}

	/**
	 * 在死亡流程取消周期任务后、清理增援前执行附加处理。
	 * Runs extra handling after the death flow cancels the periodic task and before helper cleanup.
	 */
	protected void beforePhaseCleanupOnDeath() {
	}

	/**
	 * 判断死亡时是否先取消周期任务，再清理阶段增援。
	 * Determines whether death cancels the periodic task before phase helpers are removed.
	 */
	protected boolean cancelsPhaseTaskBeforeHelperCleanup() {
		return true;
	}

	/**
	 * 在清理阶段增援之后、取消周期任务之前执行附加处理。
	 * Runs extra handling after helper cleanup and before the periodic task is cancelled.
	 */
	protected void onAfterHelperCleanupBeforeTaskCancellation() {
	}

	/**
	 * 判断回到出生点时是否删除阶段增援。
	 * Determines whether phase helpers are removed when the boss returns home.
	 */
	protected boolean cleansUpPhaseHelpersOnBackHome() {
		return true;
	}

	/**
	 * 判断回到出生点时是否重置首次受击状态。
	 * Determines whether returning home resets the first-aggro state.
	 */
	protected boolean resetsFirstAggroOnBackHome() {
		return false;
	}

	/**
	 * 在重置阶段状态后、通知返回出生点前执行附加处理。
	 * Runs extra handling after resetting phase state and before notifying the return home transition.
	 */
	protected void onPhaseBackHome() {
	}

	/**
	 * 在退场时取消周期任务后执行附加清理。
	 * Runs extra cleanup after the periodic task is cancelled during despawn.
	 */
	protected void onPhaseDespawned() {
	}

	@Override
	protected void handleDied() {
		boolean cancelBeforeCleanup = cancelsPhaseTaskBeforeHelperCleanup();
		if (cancelBeforeCleanup) {
			cancelPhaseTask();
			beforePhaseCleanupOnDeath();
		}
		WorldPosition position = getPosition();
		if (position != null) {
			deletePhaseHelpers(position.getWorldMapInstance());
		}
		if (!cancelBeforeCleanup) {
			beforePhaseCleanupOnDeath();
			onAfterHelperCleanupBeforeTaskCancellation();
			cancelPhaseTask();
		}
		onPhaseDied();
		super.handleDied();
	}

	@Override
	protected void handleDespawned() {
		cancelPhaseTask();
		onPhaseDespawned();
		super.handleDespawned();
	}

	@Override
	protected void handleBackHome() {
		cancelPhaseTask();
		if (cleansUpPhaseHelpersOnBackHome()) {
			WorldMapInstance instance = getPosition().getWorldMapInstance();
			if (instance != null) {
				deletePhaseHelpers(instance);
			}
		}
		phaseStarted.set(false);
		if (resetsFirstAggroOnBackHome()) {
			firstAggroHandled.set(false);
		}
		onPhaseBackHome();
		super.handleBackHome();
	}

	protected final void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isDone()) {
			phaseTask.cancel(true);
		}
	}
}
