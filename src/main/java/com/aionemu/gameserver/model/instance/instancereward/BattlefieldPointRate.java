package com.aionemu.gameserver.model.instance.instancereward;

/** 战场胜负对应的点数及目标加成。 / Point awards by battlefield outcome and objective completion. */
enum BattlefieldPointRate {
	ABYSS_POINTS(3_163, 1_031, 1_993),
	GLORY_POINTS(150, 30, 50),
	EXPERIENCE(10_000, 5_000, 20_000),
	IRON_WALL_GLORY_POINTS(300, 60, 50),
	LANDMARK_EXPERIENCE(9_000, 1_000, 2_000);

	private final int victory;
	private final int defeat;
	private final int objectiveBonus;

	BattlefieldPointRate(int victory, int defeat, int objectiveBonus) {
		this.victory = victory;
		this.defeat = defeat;
		this.objectiveBonus = objectiveBonus;
	}

	int amount(boolean won, boolean earnedObjectiveBonus) {
		return (won ? victory : defeat) + (earnedObjectiveBonus ? objectiveBonus : 0);
	}

	int victoryPoints() {
		return victory;
	}
}
