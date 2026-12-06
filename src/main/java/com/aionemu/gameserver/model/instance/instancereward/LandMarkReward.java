package com.aionemu.gameserver.model.instance.instancereward;

import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.geometry.Point3D;
import com.aionemu.gameserver.model.instance.playerreward.LandMarkPlayerReward;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;
import lombok.Getter;

/**
 * LandMark 奖励，用于副本相关逻辑。
 * Land Mark Reward for instance logic.
 */

@Getter
public class LandMarkReward extends BattlefieldReward<LandMarkPlayerReward> {
	protected WorldMapInstance instance;
	private long instanceTime;
	private final int bonusTime;
	/** 返回增益 ID / Returns the buff id */
	private final byte buffId;

	public LandMarkReward(Integer mapId, int instanceId, WorldMapInstance instance) {
		super(mapId, instanceId, 0, 999_999,
			BattlefieldPointRate.GLORY_POINTS, BattlefieldPointRate.LANDMARK_EXPERIENCE);
		this.instance = instance;
		bonusTime = 12000;
		buffId = 15;
		setStartPositions();
	}

	private void setStartPositions() {
		asmodiansStartPosition = new Point3D(263.45642f, 166.1216f, 79.430855f); // Blood War Room.
		elyosStartPosition = new Point3D(266.275f, 351.1437f, 79.44365f); // Steel War Room.
	}

	/** Reg 玩家 Reward / Reg Player Reward */
	public void regPlayerReward(Player player) {
		if (!containPlayer(player.getObjectId())) {
			addPlayerReward(new LandMarkPlayerReward(player.getObjectId(), bonusTime, buffId, player.getRace()));
		}
	}

	/** 添加玩家奖励。 / Adds player reward. */
	@Override
	public void addPlayerReward(LandMarkPlayerReward reward) {
		super.addPlayerReward(reward);
	}

	/** 获取玩家奖励。 / Returns the player reward. */
	@Override
	public LandMarkPlayerReward getPlayerReward(Integer object) {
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
