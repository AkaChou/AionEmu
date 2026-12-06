package com.aionemu.gameserver.model.instance.instancereward;

import org.apache.commons.lang3.mutable.MutableInt;

import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.instance.playerreward.InstancePlayerReward;

/** 天族与魔族各自的副本积分。 / Keeps separate instance scores for the Elyos and Asmodians. */
public abstract class FactionScoreReward<T extends InstancePlayerReward> extends InstanceReward<T> {
	protected final MutableInt elyosPoints;
	protected final MutableInt asmodiansPoints;

	protected FactionScoreReward(Integer mapId, int instanceId, int startingPoints) {
		super(mapId, instanceId);
		elyosPoints = new MutableInt(startingPoints);
		asmodiansPoints = new MutableInt(startingPoints);
	}

	public MutableInt getPointsByRace(Race race) {
		return race == Race.ELYOS ? elyosPoints : race == Race.ASMODIANS ? asmodiansPoints : null;
	}

	public void addPointsByRace(Race race, int points) {
		addWithZeroFloor(getPointsByRace(race), points);
	}

	protected static void addWithZeroFloor(MutableInt counter, int delta) {
		counter.add(delta);
		if (counter.intValue() < 0) {
			counter.setValue(0);
		}
	}

	protected Race leadingFaction() {
		return asmodiansPoints.compareTo(elyosPoints) > 0 ? Race.ASMODIANS : Race.ELYOS;
	}
}
