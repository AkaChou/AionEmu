package com.aionemu.gameserver.ai;

import com.aionemu.gameserver.ai.classAi.ClassAiSpawnSkills;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.state.CreatureVisualState;
import com.aionemu.gameserver.network.aion.serverpackets.SM_PLAYER_STATE;
import com.aionemu.gameserver.skillengine.effect.AbnormalState;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 隐身 NPC AI：限制思考/可见性相关行为。
 * Invisible NPC AI with restricted think/visibility behavior.
 * @author Rinzler (Encom)
 */
@AIName("invisible_npc")
public class InvisibleNpcAI2 extends AggressiveNpcAI2
{

	/**
	 * 是否允许进入思考逻辑。
	 * Whether this AI is allowed to think.
	 */
	@Override
	public boolean canThink() {
		return true;
	}

	/**
	 * 处理生成完成事件。
	 * Handle post-spawn.
	 */
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		ClassAiSpawnSkills.apply(ClassAiSpawnSkills.Kind.INVISIBLE, getOwner());
		getOwner().getEffectController().setAbnormal(AbnormalState.HIDE.getId());
		getOwner().setVisualState(CreatureVisualState.HIDE1);
		PacketSendUtility.broadcastPacket(getOwner(), new SM_PLAYER_STATE(getOwner()));
	}

	/**
	 * 处理受到攻击事件。
	 * Handle being attacked.
	 * @param creature 攻击者 / attacker
	 */
	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		getOwner().getEffectController().setAbnormal(AbnormalState.HIDE.getId());
		getOwner().unsetVisualState(CreatureVisualState.HIDE1);
		PacketSendUtility.broadcastPacket(getOwner(), new SM_PLAYER_STATE(getOwner()));
	}

	/**
	 * 处理放弃目标事件。
	 * Handle target give-up.
	 */
	@Override
	protected void handleTargetGiveup() {
		super.handleTargetGiveup();
		getOwner().getEffectController().setAbnormal(AbnormalState.HIDE.getId());
		getOwner().setVisualState(CreatureVisualState.HIDE1);
		PacketSendUtility.broadcastPacket(getOwner(), new SM_PLAYER_STATE(getOwner()));
	}
}
