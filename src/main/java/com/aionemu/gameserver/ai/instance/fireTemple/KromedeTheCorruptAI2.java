package com.aionemu.gameserver.ai.instance.fireTemple;

import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 火之神殿副本腐化克罗梅德的五阶段有罪判决、痛苦挣扎和粘性陷阱流程。
 * Five-stage Guilty Verdict, Miserable Struggle and Sticky Trap flow for Kromede the Corrupt in Fire Temple.
 */
@AIName("kromedethecorrupt")
public class KromedeTheCorruptAI2 extends AggressiveNpcAI2 {

	private static final int GUILTY_VERDICT_SKILL_ID = 16674;
	private static final int MISERABLE_STRUGGLE_SKILL_ID = 17056;
	private static final int PHASE_SKILL_LEVEL = 1;
	private static final int PHASE_INITIAL_DELAY_MILLIS = 3000;
	private static final int GUILTY_VERDICT_PERIOD_MILLIS = 15000;
	private static final int MISERABLE_STRUGGLE_PERIOD_MILLIS = 10000;
	private static final int STICKY_TRAP_NPC_ID = 281243;
	private static final int STICKY_TRAP_SPAWN_DELAY_MILLIS = 3000;
	private static final int PLAYERS_FOR_RANDOM_TRAP_SELECTION = 4;
	private static final int MINIMUM_RANDOM_TRAP_COUNT = 3;
	private static final List<Stage> STAGES = List.of(
		new Stage(95, StageAction.GUILTY_VERDICT),
		new Stage(75, StageAction.GUILTY_VERDICT_AND_STRUGGLE),
		new Stage(55, StageAction.GUILTY_VERDICT),
		new Stage(25, StageAction.GUILTY_VERDICT_AND_STRUGGLE),
		new Stage(15, StageAction.GUILTY_VERDICT));

	private final AtomicBoolean[] triggeredStages = createTriggerFlags();
	private Future<?> phaseTask;

	@Override
	protected void handleDespawned() {
		cancelPhaseTask();
		super.handleDespawned();
	}

	@Override
	protected void handleDied() {
		cancelPhaseTask();
		super.handleDied();
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		for (int i = 0; i < STAGES.size(); i++) {
			Stage stage = STAGES.get(i);
			if (hpPercentage <= stage.hpPercent() && triggeredStages[i].compareAndSet(false, true)) {
				startPhaseTask();
				if (stage.action() == StageAction.GUILTY_VERDICT_AND_STRUGGLE) {
					startMiserablyStruggle();
				}
			}
		}
	}

	private void startMiserablyStruggle() {
		startRepeatingTask(MISERABLE_STRUGGLE_PERIOD_MILLIS,
			() -> useSkill(MISERABLE_STRUGGLE_SKILL_ID));
	}

	private void startPhaseTask() {
		startRepeatingTask(GUILTY_VERDICT_PERIOD_MILLIS, () -> {
			useSkill(GUILTY_VERDICT_SKILL_ID);
			spawnStickyTraps();
		});
	}

	private void startRepeatingTask(int periodMillis, Runnable action) {
		phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			} else {
				action.run();
			}
		}, PHASE_INITIAL_DELAY_MILLIS, periodMillis);
	}

	private void useSkill(int skillId) {
		SkillEngine.getInstance().getSkill(getOwner(), skillId, PHASE_SKILL_LEVEL, getOwner()).useNoAnimationSkill();
	}

	private void spawnStickyTraps() {
		List<Player> players = getLifedPlayers();
		if (players.isEmpty()) {
			return;
		}
		if (players.size() < PLAYERS_FOR_RANDOM_TRAP_SELECTION) {
			for (Player player : players) {
				spawnStickyTrap(player);
			}
			return;
		}
		int count = Rnd.get(MINIMUM_RANDOM_TRAP_COUNT, players.size());
		for (int i = 0; i < count; i++) {
			spawnStickyTrap(players.get(Rnd.get(players.size())));
		}
	}

	private void spawnStickyTrap(Player player) {
		float x = player.getX();
		float y = player.getY();
		float z = player.getZ();
		if (x > 0 && y > 0 && z > 0) {
			ThreadPoolManager.getInstance().schedule(() -> {
				if (!isAlreadyDead()) {
					spawn(STICKY_TRAP_NPC_ID, x, y, z, (byte) 0);
				}
			}, STICKY_TRAP_SPAWN_DELAY_MILLIS);
		}
	}

	private void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isDone()) {
			phaseTask.cancel(true);
		}
	}

	@Override
	protected void handleBackHome() {
		cancelPhaseTask();
		for (AtomicBoolean triggeredStage : triggeredStages) {
			triggeredStage.set(false);
		}
		super.handleBackHome();
	}

	private static AtomicBoolean[] createTriggerFlags() {
		AtomicBoolean[] flags = new AtomicBoolean[STAGES.size()];
		for (int i = 0; i < flags.length; i++) {
			flags[i] = new AtomicBoolean(false);
		}
		return flags;
	}

	/**
	 * 血量阶段触发的技能组合。
	 * Skill combination triggered by a health stage.
	 */
	private enum StageAction {
		GUILTY_VERDICT,
		GUILTY_VERDICT_AND_STRUGGLE,
	}

	/**
	 * 单个血量阶段及其动作。
	 * One health stage and its action.
	 */
	private record Stage(int hpPercent, StageAction action) {
	}
}
