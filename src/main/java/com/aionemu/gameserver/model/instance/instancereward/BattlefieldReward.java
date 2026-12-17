package com.aionemu.gameserver.model.instance.instancereward;

import org.apache.commons.lang3.mutable.MutableInt;

import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.gameobjects.player.RewardType;
import com.aionemu.gameserver.model.geometry.Point3D;
import com.aionemu.gameserver.model.instance.playerreward.BattlefieldPlayerReward;
import com.aionemu.gameserver.services.abyss.AbyssPointsService;
import com.aionemu.gameserver.services.teleport.TeleportService2;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/** 阵营战场的击杀、胜负与积分上限。 / Tracks faction battlefield kills, the winner and the score cap. */
@Getter
public abstract class BattlefieldReward<T extends BattlefieldPlayerReward> extends FactionScoreReward<T> {
	private final MutableInt elyosPvpKills = new MutableInt();
	private final MutableInt asmodiansPvpKills = new MutableInt();
	private final int capPoints;
	@Getter(AccessLevel.NONE)
	private final BattlefieldPointRate gloryRate;
	@Getter(AccessLevel.NONE)
	private final BattlefieldPointRate experienceRate;
	@Setter
	private Race winnerRace;
	protected Point3D elyosStartPosition;
	protected Point3D asmodiansStartPosition;

	protected BattlefieldReward(Integer mapId, int instanceId, int startingPoints, int capPoints) {
		this(mapId, instanceId, startingPoints, capPoints,
			BattlefieldPointRate.GLORY_POINTS, BattlefieldPointRate.EXPERIENCE);
	}

	BattlefieldReward(Integer mapId, int instanceId, int startingPoints, int capPoints,
		BattlefieldPointRate gloryRate, BattlefieldPointRate experienceRate) {
		super(mapId, instanceId, startingPoints);
		this.gloryRate = gloryRate;
		this.experienceRate = experienceRate;
		this.capPoints = capPoints;
	}

	/**
	 * 为玩家登记个人计分和奖励记录。
	 * Registers the player's personal score and reward record.
	 *
	 * @param player 进入战场的玩家 / player entering the battlefield
	 */
	public abstract void regPlayerReward(Player player);

	/** 兼容原计分访问器拼写。 / Preserves the original score accessor spelling. */
	public MutableInt getElyosPoins() {
		return elyosPoints;
	}

	public MutableInt getAsmodiansPoints() {
		return asmodiansPoints;
	}

	public Race getRace() {
		return winnerRace;
	}

	public Race getWinnerRaceByScore() {
		return leadingFaction();
	}

	public MutableInt getPvpKillsByRace(Race race) {
		return race == Race.ELYOS ? elyosPvpKills : race == Race.ASMODIANS ? asmodiansPvpKills : null;
	}

	public void addPvpKillsByRace(Race race, int kills) {
		addWithZeroFloor(getPvpKillsByRace(race), kills);
	}

	public boolean hasCapPoints() {
		return RewardCollections.maxPoints(getInstanceRewards()) >= capPoints;
	}

	public void portToPosition(Player player) {
		Point3D start = player.getRace() == Race.ASMODIANS ? asmodiansStartPosition : elyosStartPosition;
		TeleportService2.teleportTo(player, mapId, instanceId, start.getX(), start.getY(), start.getZ());
	}

	@Override
	@SuppressWarnings("unchecked")
	public T getPlayerReward(Integer objectId) {
		return (T) super.getPlayerReward(objectId);
	}

	/** 记录客户端结算栏，并返回玩家实际获得的点数。 / Records the result fields and returns the totals to grant. */
	public PointPayout recordPointRewards(T playerReward, boolean won, boolean earnedObjectiveBonus) {
		int baseAp = BattlefieldPointRate.ABYSS_POINTS.victoryPoints();
		int baseGp = gloryRate.victoryPoints();
		int baseExp = BattlefieldPointRate.EXPERIENCE.victoryPoints();
		int resultAp = abyssPointReward(won, earnedObjectiveBonus);
		int resultGp = gloryPointReward(won, earnedObjectiveBonus);
		int resultExp = experienceReward(won, earnedObjectiveBonus);
		if (won) {
			playerReward.setRewardAp(baseAp);
			playerReward.setRewardGp(baseGp);
			playerReward.setRewardExp(baseExp);
			playerReward.setBonusAp(resultAp);
			playerReward.setBonusGp(resultGp);
			playerReward.setBonusExp(resultExp);
		} else {
			playerReward.setRewardAp(resultAp);
			playerReward.setRewardGp(resultGp);
			playerReward.setRewardExp(resultExp);
		}
		return new PointPayout(baseAp + resultAp, baseGp + resultGp, baseExp + resultExp);
	}

	public int abyssPointReward(boolean won, boolean earnedObjectiveBonus) {
		return BattlefieldPointRate.ABYSS_POINTS.amount(won, earnedObjectiveBonus);
	}

	public int gloryPointReward(boolean won, boolean earnedObjectiveBonus) {
		return gloryRate.amount(won, earnedObjectiveBonus);
	}

	public int experienceReward(boolean won, boolean earnedObjectiveBonus) {
		return experienceRate.amount(won, earnedObjectiveBonus);
	}

	/** @deprecated 请使用 / Use {@link #abyssPointReward(boolean, boolean)}. */
	@Deprecated
	public int AbyssReward(boolean won, boolean earnedObjectiveBonus) {
		return abyssPointReward(won, earnedObjectiveBonus);
	}

	/** @deprecated 请使用 / Use {@link #gloryPointReward(boolean, boolean)}. */
	@Deprecated
	public int GloryReward(boolean won, boolean earnedObjectiveBonus) {
		return gloryPointReward(won, earnedObjectiveBonus);
	}

	/** @deprecated 请使用 / Use {@link #experienceReward(boolean, boolean)}. */
	@Deprecated
	public int ExpReward(boolean won, boolean earnedObjectiveBonus) {
		return experienceReward(won, earnedObjectiveBonus);
	}

	/** 玩家实际入账的三种战场点数。 / The three battlefield point totals credited to the player. */
	public record PointPayout(int abyssPoints, int gloryPoints, int experience) {
		public void grantTo(Player player) {
			AbyssPointsService.addAp(player, abyssPoints);
			AbyssPointsService.addGp(player, gloryPoints);
			player.getCommonData().addExp(experience, RewardType.HUNTING);
		}
	}

	public abstract void sendPacket(int type, Integer objectId);
}
