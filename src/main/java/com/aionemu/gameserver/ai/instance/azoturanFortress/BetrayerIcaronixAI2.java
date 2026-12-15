package com.aionemu.gameserver.ai.instance.azoturanFortress;

import com.aionemu.gameserver.ai.AbstractThresholdTransformAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.event.AIEventType;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.VisibleObject;

/**
 * 阿佐图兰要塞的背叛者伊卡洛尼克斯，75% 生命值或死亡时转换为最终形态，并向附近 NPC 传播仇恨。
 * Betrayer Icaronix in Azoturan Fortress, transforming into its final form at 75% HP or on death and
 * propagating aggro to nearby NPCs.
 */
@AIName("betrayer_icaronix")
public class BetrayerIcaronixAI2 extends AbstractThresholdTransformAI2 {

	@Override
	protected int transformedNpcId() {
		return 214599;
	}

	@Override
	protected int transformHpThreshold() {
		return 75;
	}

	@Override
	protected void afterAttack(Creature creature) {
		checkForSupport(creature);
	}

	private void checkForSupport(Creature creature) {
		for (VisibleObject object : getKnownList().getKnownObjectsSnapshot()) {
			if (object instanceof Npc && isInRange(object, 40)) {
				((Npc) object).getAi2().onCreatureEvent(AIEventType.CREATURE_AGGRO, creature);
			}
		}
	}
}
