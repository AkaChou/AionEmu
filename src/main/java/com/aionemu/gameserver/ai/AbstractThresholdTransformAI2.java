package com.aionemu.gameserver.ai;

import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.model.gameobjects.Creature;

/**
 * 达到生命值阈值或死亡时一次性转换为替代形态的激进 NPC 共用流程。
 * Shared flow for aggressive NPCs that transform into a replacement form once at an HP threshold or on death.
 */
public abstract class AbstractThresholdTransformAI2 extends AggressiveNpcAI2 {

	private final AtomicBoolean transformed = new AtomicBoolean();

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		afterAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	@Override
	protected void handleDied() {
		spawnTransformedOnce();
		super.handleDied();
	}

	/**
	 * 在攻击处理结束后、阈值检查前执行额外逻辑。
	 * Performs extra logic after attack handling and before the threshold check.
	 */
	protected void afterAttack(Creature creature) {
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage <= transformHpThreshold() && spawnTransformedOnce()) {
			AI2Actions.deleteOwner(this);
			if (respawnsOwner()) {
				AI2Actions.scheduleRespawn(this);
			}
		}
	}

	private boolean spawnTransformedOnce() {
		if (!transformed.compareAndSet(false, true)) {
			return false;
		}
		spawn(transformedNpcId(), getOwner().getX(), getOwner().getY(), getOwner().getZ(), getOwner().getHeading());
		return true;
	}

	/**
	 * 返回变身或死亡时生成的目标 NPC 模板 ID。
	 * Returns the target NPC template ID spawned on transformation or death.
	 */
	protected abstract int transformedNpcId();

	/**
	 * 返回触发变身的生命值百分比上限。
	 * Returns the maximum HP percentage at which the transformation triggers.
	 */
	protected abstract int transformHpThreshold();

	/**
	 * 判断变身删除自身后是否安排原 NPC 重生。
	 * Determines whether the original NPC is scheduled to respawn after the transform removes it.
	 */
	protected boolean respawnsOwner() {
		return false;
	}
}
