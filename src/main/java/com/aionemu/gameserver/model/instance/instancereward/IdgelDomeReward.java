package com.aionemu.gameserver.model.instance.instancereward;

import java.util.List;

import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.geometry.Point3D;
import com.aionemu.gameserver.model.instance.playerreward.IdgelDomePlayerReward;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;
import lombok.Getter;

/**
 * IdgelDome 奖励，用于副本相关逻辑。
 * Idgel Dome Reward for instance logic.
 */

@Getter
public class IdgelDomeReward extends BattlefieldReward<IdgelDomePlayerReward> {
	protected WorldMapInstance instance;
	private long instanceTime;
	private final int bonusTime;
	/** 返回增益 ID / Returns the buff id */
	private final byte buffId;

	public IdgelDomeReward(Integer mapId, int instanceId, WorldMapInstance instance) {
		super(mapId, instanceId, 1000, 30_000);
		this.instance = instance;
		bonusTime = 12000;
		buffId = 15;
		setStartPositions();
	}

	/** 排序点。 / Sort points. */
	public List<IdgelDomePlayerReward> sortPoints() {
		return RewardCollections.sortedByScoreDescending(getInstanceRewards(), IdgelDomePlayerReward::getScorePoints);
	}

	private void setStartPositions() {
		asmodiansStartPosition = new Point3D(263.45642f, 166.1216f, 79.430855f); // War Room.
		elyosStartPosition = new Point3D(266.275f, 351.1437f, 79.44365f); // The Kiln.
	}

	/** Reg 玩家 Reward / Reg Player Reward */
	public void regPlayerReward(Player player) {
		if (!containPlayer(player.getObjectId())) {
			addPlayerReward(new IdgelDomePlayerReward(player.getObjectId(), bonusTime, buffId, player.getRace()));
		}
	}

	/** 添加玩家奖励。 / Adds player reward. */
	@Override
	public void addPlayerReward(IdgelDomePlayerReward reward) {
		super.addPlayerReward(reward);
	}

	/** 获取玩家奖励。 / Returns the player reward. */
	@Override
	public IdgelDomePlayerReward getPlayerReward(Integer object) {
		return super.getPlayerReward(object);
	}

	/** 发送数据包。 / Send packet. */
	@Override
	public void sendPacket(final int type, final Integer object) {
		instance.doOnAllPlayers(member -> PacketSendUtility.sendPacket(member,
			new SM_INSTANCE_SCORE(type, getTime(), getInstanceReward(), object)));
	}

	/** 返回时间 / Returns the time*/
	public int getTime() {
		long result = System.currentTimeMillis() - instanceTime;
		if (result < 90000) {
			return (int) (90000 - result);
		} else if (result < 1200000) { // 20-Mins
			return (int) (1200000 - (result - 90000));
		}
		return 0;
	}

	/** 设置 instance start time / Sets the instance start time */
	public void setInstanceStartTime() {
		this.instanceTime = System.currentTimeMillis();
	}

}
