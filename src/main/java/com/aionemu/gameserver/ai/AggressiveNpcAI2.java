package com.aionemu.gameserver.ai;

import com.aionemu.commons.utils.Rnd;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.AIState;
import com.aionemu.gameserver.ai2.handler.AggroEventHandler;
import com.aionemu.gameserver.ai2.handler.CreatureEventHandler;
import com.aionemu.gameserver.ai2.handler.TargetEventHandler;
import com.aionemu.gameserver.ai2.poll.AIAnswer;
import com.aionemu.gameserver.ai2.poll.AIAnswers;
import com.aionemu.gameserver.ai2.poll.AIQuestion;
import com.aionemu.gameserver.model.actions.PlayerActions;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.skillengine.SkillEngine;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;


/**
 * 主动攻击型 NPC AI：在通用 AI 基础上增加仇恨/警戒与出生时按 NPC 模板施加的增益类型。
 * Aggressive NPC AI that extends the general AI with aggro/guard handling and spawn-time buff types by NPC template.
 */
@AIName("aggressive")
public class AggressiveNpcAI2 extends GeneralNpcAI2
{

    /**
     * 处理看见生物事件。
     * Handle seeing a creature.
     * @param creature 生物 / creature
     */
	@Override
    protected void handleCreatureSee(Creature creature) {
        CreatureEventHandler.onCreatureSee(this, creature);
    }

    /**
     * 处理生物移动事件。
     * Handle creature-moved.
     * @param creature 生物 / creature
     */
    @Override
    protected void handleCreatureMoved(Creature creature) {
        CreatureEventHandler.onCreatureMoved(this, creature);
    }

	/**
	 * 处理对生物产生仇恨。
	 * Handle aggro toward a creature.
	 * @param creature 生物 / creature
	 */
    @Override
	protected void handleCreatureAggro(Creature creature) {
		AggroEventHandler.onAggro(this, creature);
	}

    /**
     * 处理放弃目标事件。
     * Handle target give-up.
     */
	@Override
    protected void handleTargetGiveup() {
        TargetEventHandler.onTargetGiveup(this);
    }

    /**
     * 处理目标变更事件。
     * Handle target changed.
     * @param creature 新目标 / new target
     */
    @Override
    protected void handleTargetChanged(Creature creature) {
        TargetEventHandler.onTargetChange(this, creature);
    }

	/**
	 * 处理守卫反击攻击者。
	 * Handle guard response against an attacker.
	 * @param attacker 攻击者 / attacker
	 * @return 是否已处理 / whether handled
	 */
	@Override
	protected boolean handleGuardAgainstAttacker(Creature attacker) {
		return attacker != null && AggroEventHandler.onGuardAgainstAttacker(this, attacker);
	}

	/**
	 * 处理生成完成事件。
	 * Handle post-spawn.
	 */
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		AggressiveSpawnSkills.forEachSkill(getNpcId(), skillId ->
				SkillEngine.getInstance().getSkill(getOwner(), skillId, 1, getOwner()).useNoAnimationSkill());
	}

	@Override
	protected AIAnswer pollInstance(AIQuestion question) {
		return switch (question) {
			case CAN_SPAWN_ON_DAYTIME_CHANGE, SHOULD_DECAY, SHOULD_RESPAWN, SHOULD_REWARD, SHOULD_REWARD_AP,
					SHOULD_REWARD_GP, CAN_RESIST_ABNORMAL, CAN_ATTACK_PLAYER -> AIAnswers.POSITIVE;
			default -> null;
		};
	}

	/**
	 * 返回已知范围内仍存活的玩家，顺序与已知列表一致。
	 * Returns living players in known-list order.
	 * @return 存活玩家 / living players
	 */
	protected final List<Player> getLifedPlayers() {
		List<Player> players = new ArrayList<>();
		for (Player player : getKnownList().getKnownPlayers().values()) {
			if (!PlayerActions.isAlreadyDead(player)) {
				players.add(player);
			}
		}
		return players;
	}

	/**
	 * 从存活玩家中按可重复随机抽取的方式执行指定次数的动作。
	 * Runs the action a random number of times against living players, allowing repeated selections.
	 */
	protected final void forEachRandomLivingPlayer(Consumer<Player> action) {
		forEachLivingPlayerOrRandomSubset(0, 1, action);
	}

	/**
	 * 人数低于阈值时处理每名存活玩家，否则按可重复随机抽取处理至少指定数量的玩家。
	 * Processes every living player below the threshold, otherwise a random subset with replacement.
	 *
	 * @param playersForIndividualTargets 低于此值时逐人处理 / process every player below this count
	 * @param minimumRandomSelections 随机抽取的至少玩家数 / minimum random selections
	 * @param action 对选中玩家执行的动作 / action performed for each selected player
	 */
	protected final void forEachLivingPlayerOrRandomSubset(int playersForIndividualTargets,
		int minimumRandomSelections, Consumer<Player> action) {
		List<Player> players = getLifedPlayers();
		if (players.isEmpty()) {
			return;
		}
		if (players.size() < playersForIndividualTargets) {
			players.forEach(action);
			return;
		}
		int count = Rnd.get(minimumRandomSelections, players.size());
		for (int i = 0; i < count; i++) {
			action.accept(players.get(Rnd.get(players.size())));
		}
	}

	/**
	 * 停止移动并恢复对指定目标的标准战斗状态。
	 * Stops movement and restores the standard combat state against the given target.
	 */
	protected final void resumeAttackAgainst(Creature target) {
		getMoveController().abortMove();
		resumeAttackAfterEvent(target);
	}

	/**
	 * 保持当前移动状态，恢复对指定目标的标准战斗状态。
	 * Keeps the current movement state and restores the standard combat state against the given target.
	 */
	protected final void resumeAttackAfterEvent(Creature target) {
		getOwner().setTarget(target);
		getOwner().getGameStats().renewLastAttackTime();
		getOwner().getGameStats().renewLastAttackedTime();
		getOwner().getGameStats().renewLastChangeTargetTime();
		getOwner().getGameStats().renewLastSkillTime();
		setStateIfNot(AIState.FIGHT);
		handleMoveValidate();
	}

	/**
	 * 按生命百分比阈值依次触发一次、并可整体复位的共享流程。
	 * Shared flow that triggers once per HP-percentage threshold and can reset all thresholds together.
	 */
	protected static final class HealthThresholdActions {

		private final int[] thresholds;
		private final AtomicBoolean[] triggered;
		private final Runnable action;

		public HealthThresholdActions(int[] thresholds, Runnable action) {
			this.thresholds = thresholds.clone();
			this.triggered = new AtomicBoolean[thresholds.length];
			for (int i = 0; i < triggered.length; i++) {
				triggered[i] = new AtomicBoolean();
			}
			this.action = action;
		}

		/**
		 * 根据当前生命百分比触发尚未触发的阈值动作。
		 * Triggers each threshold action not yet fired for the current HP percentage.
		 */
		public void check(int hpPercentage) {
			for (int i = 0; i < thresholds.length; i++) {
				if (hpPercentage <= thresholds[i] && triggered[i].compareAndSet(false, true)) {
					action.run();
				}
			}
		}

		/** 重新允许全部阈值动作触发。 / Re-arms all threshold actions. */
		public void reset() {
			for (AtomicBoolean state : triggered) {
				state.set(false);
			}
		}
	}
}
