package com.aionemu.gameserver.model.instance.playerreward;

import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.InstanceBuff;
import lombok.Getter;
import lombok.Setter;

/** 阵营战场的个人计分、离场时间和士气。 / Player scoring, time away and morale in faction battlefields. */
@Getter
@Setter
public abstract class BattlefieldPlayerReward extends InstancePlayerReward {
	private static final int TIME_BONUS_WINDOW_MS = 660_000;
	private static final int MORALE_DURATION_SECONDS = 20;

	private int timeBonus;
	private long logoutTime;
	private final float timeBonusModifier;
	/** 获取种族。 / Returns the race. */
	private final Race race;
	/** 获取奖励欧比斯点数。 / Returns the reward ap. */
	private int rewardAp;
	/** 返回 reward gp / Returns the reward gp */
	private int rewardGp;
	/** 获取奖励经验。 / Returns the reward exp. */
	private int rewardExp;
	/** 获取加成欧比斯点数。 / Returns the bonus ap. */
	private int bonusAp;
	/** 返回加成荣耀点 / Returns the bonus gp */
	private int bonusGp;
	/** 获取加成经验。 / Returns the bonus exp. */
	private int bonusExp;
	/** 设置奖励计数。 / Sets the reward count. */
	private float rewardCount;
	private final InstanceBuff boostMorale;

	protected BattlefieldPlayerReward(Integer object, int timeBonus, byte buffId, Race race) {
		super(object);
		this.timeBonus = timeBonus;
		timeBonusModifier = (float) timeBonus / TIME_BONUS_WINDOW_MS;
		this.race = race;
		boostMorale = new InstanceBuff(buffId);
	}

	/** 返回 participation / Returns the participation */
	public float getParticipation() {
		return (float) getTimeBonus() / timeBonus;
	}

	/** 返回 score points / Returns the score points */
	public int getScorePoints() {
		return timeBonus + getPoints();
	}

	/** 返回时间加成 / Returns the time bonus*/
	public int getTimeBonus() {
		return Math.max(0, timeBonus);
	}

	/** 更新 log out time / Update log out time */
	public void updateLogOutTime() {
		logoutTime = System.currentTimeMillis();
	}

	/** 更新加成时间 / Update bonus time*/
	public void updateBonusTime() {
		int offlineTime = (int) (System.currentTimeMillis() - logoutTime);
		timeBonus = (int) (timeBonus - offlineTime * timeBonusModifier);
	}

	/** 获取奖励计数。 / Returns the reward count. */
	public int getRewardCount() {
		return (int) rewardCount;
	}

	/**
	 * @return 是否士气强化中 / whether boost morale
	 */
	public boolean hasBoostMorale() {
		return boostMorale.hasInstanceBuff();
	}

	/** 应用士气强化效果 / Apply boost morale effect */
	public void applyBoostMoraleEffect(Player player) {
		boostMorale.applyEffect(player, MORALE_DURATION_SECONDS * 1000);
	}

	/** 结束士气强化效果 / End Boost Morale Effect */
	public void endBoostMoraleEffect(Player player) {
		boostMorale.endEffect(player);
	}

	/** 返回 remaning time / Returns the remaning time */
	public int getRemaningTime() {
		int elapsedSeconds = boostMorale.getRemaningTime();
		if (elapsedSeconds >= 0 && elapsedSeconds < MORALE_DURATION_SECONDS) {
			return MORALE_DURATION_SECONDS - elapsedSeconds;
		}
		return 0;
	}
}
