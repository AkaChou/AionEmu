package com.aionemu.gameserver.ai;


import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.AttackIntention;
import com.aionemu.gameserver.ai2.event.AIEventType;
import com.aionemu.gameserver.ai2.handler.AggroEventHandler;
import com.aionemu.gameserver.ai2.handler.CreatureEventHandler;
import com.aionemu.gameserver.ai2.handler.TargetEventHandler;
import com.aionemu.gameserver.ai2.manager.SkillAttackManager;
import com.aionemu.gameserver.ai2.poll.AIAnswer;
import com.aionemu.gameserver.ai2.poll.AIAnswers;
import com.aionemu.gameserver.ai2.poll.AIQuestion;
import com.aionemu.gameserver.model.actions.PlayerActions;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.VisibleObject;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.skill.NpcSkillEntry;
import com.aionemu.gameserver.skillengine.SkillEngine;

import java.util.ArrayList;
import java.util.List;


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
	 * 选择下一次攻击意图（普攻/技能/换目标/结束）。
	 * Choose the next attack intention (simple/skill/switch/finish).
	 */
    @Override
	public AttackIntention chooseAttackIntention() {
		VisibleObject currentTarget = getTarget();
		Creature mostHated = getAggroList().getMostHated();
		if (mostHated == null || mostHated.getLifeStats().isAlreadyDead()) {
			return AttackIntention.FINISH_ATTACK;
		} if (currentTarget == null || !currentTarget.getObjectId().equals(mostHated.getObjectId())) {
			onCreatureEvent(AIEventType.TARGET_CHANGED, mostHated);
			return AttackIntention.SWITCH_TARGET;
		} if (getOwner().getObjectTemplate().getMaxAttackRange() == 0) {
			NpcSkillEntry skill = getOwner().getSkillList().getRandomSkill();
			if (skill != null) {
				skillId = skill.getSkillId();
				skillLevel = skill.getSkillLevel();
				return AttackIntention.SKILL_ATTACK;
			}
		} else {
			NpcSkillEntry skill = SkillAttackManager.chooseNextSkill(this);
			if (skill != null) {
				skillId = skill.getSkillId();
				skillLevel = skill.getSkillLevel();
				return AttackIntention.SKILL_ATTACK;
			}
		}
		return AttackIntention.SIMPLE_ATTACK;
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
}
