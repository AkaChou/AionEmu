package com.aionemu.gameserver.model.instance.instancereward;

import java.util.List;

import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.geometry.Point3D;
import com.aionemu.gameserver.model.instance.playerreward.EvergaleCanyonPlayerReward;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;
import lombok.Getter;

/**
 * EvergaleCanyon 奖励，用于副本相关逻辑。
 * Evergale Canyon Reward for instance logic.
 */

@Getter
public class EvergaleCanyonReward extends BattlefieldReward<EvergaleCanyonPlayerReward> {
	protected WorldMapInstance instance;
	private long instanceTime;
	private final int bonusTime;
	/** 返回增益 ID / Returns the buff id */
	private final byte buffId;

	public EvergaleCanyonReward(Integer mapId, int instanceId, WorldMapInstance instance) {
		super(mapId, instanceId, 0, 500_000);
		this.instance = instance;
		bonusTime = 12000;
		buffId = 10;
		setStartPositions();
	}

	/** 排序点。 / Sort points. */
	public List<EvergaleCanyonPlayerReward> sortPoints() {
		return RewardCollections.sortedByScoreDescending(getInstanceRewards(),
				EvergaleCanyonPlayerReward::getScorePoints);
	}

	private void setStartPositions() {
		asmodiansStartPosition = new Point3D(1094.0016f, 752.5455f, 336.30457f);
		elyosStartPosition = new Point3D(402.67786f, 751.9347f, 336.30457f);
	}

	/** 清空。 / Clear. */
	@Override
	public void clear() {
		super.clear();
	}

	/** Reg 玩家 Reward / Reg Player Reward */
	public void regPlayerReward(Player player) {
		if (!containPlayer(player.getObjectId())) {
			addPlayerReward(new EvergaleCanyonPlayerReward(player.getObjectId(), bonusTime, buffId, player.getRace()));
		}
	}

	/** 添加玩家奖励。 / Adds player reward. */
	@Override
	public void addPlayerReward(EvergaleCanyonPlayerReward reward) {
		super.addPlayerReward(reward);
	}

	/** 获取玩家奖励。 / Returns the player reward. */
	@Override
	public EvergaleCanyonPlayerReward getPlayerReward(Integer object) {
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
		} else if (result < 1800000) { // 30-Mins
			return (int) (1800000 - (result - 90000));
		}
		return 0;
	}

	/** 设置 instance start time / Sets the instance start time */
	public void setInstanceStartTime() {
		this.instanceTime = System.currentTimeMillis();
	}

}
