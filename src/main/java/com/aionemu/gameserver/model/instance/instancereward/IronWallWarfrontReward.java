package com.aionemu.gameserver.model.instance.instancereward;

import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.geometry.Point3D;
import com.aionemu.gameserver.model.instance.playerreward.IronWallWarfrontPlayerReward;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;
import lombok.Getter;

/**
 * IronWallWarfront 奖励，用于副本相关逻辑。
 * Iron Wall Warfront Reward for instance logic.
 */

@Getter
public class IronWallWarfrontReward extends BattlefieldReward<IronWallWarfrontPlayerReward> {
	protected WorldMapInstance instance;
	private long instanceTime;
	private final int bonusTime;
	/** 返回增益 ID / Returns the buff id */
	private final byte buffId;

	public IronWallWarfrontReward(Integer mapId, int instanceId, WorldMapInstance instance) {
		super(mapId, instanceId, 0, 500_000,
			BattlefieldPointRate.IRON_WALL_GLORY_POINTS, BattlefieldPointRate.EXPERIENCE);
		this.instance = instance;
		// 帕希德指挥官给予 200000 点 / Commander Pashid give 200.000 Pts
		bonusTime = 12000;
		buffId = 12;
		setStartPositions();
	}

	private void setStartPositions() {
		asmodiansStartPosition = new Point3D(282.16364f, 390.80576f, 238.60538f);
		elyosStartPosition = new Point3D(711.2616f, 630.29364f, 211.9369f);
	}

	/** Reg 玩家 Reward / Reg Player Reward */
	public void regPlayerReward(Player player) {
		if (!containPlayer(player.getObjectId())) {
			addPlayerReward(
					new IronWallWarfrontPlayerReward(player.getObjectId(), bonusTime, buffId, player.getRace()));
		}
	}

	/** 添加玩家奖励。 / Adds player reward. */
	@Override
	public void addPlayerReward(IronWallWarfrontPlayerReward reward) {
		super.addPlayerReward(reward);
	}

	/** 获取玩家奖励。 / Returns the player reward. */
	@Override
	public IronWallWarfrontPlayerReward getPlayerReward(Integer object) {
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
		} else if (result < 2400000) { // 40-Mins
			return (int) (2400000 - (result - 90000));
		}
		return 0;
	}

	/** 设置 instance start time / Sets the instance start time */
	public void setInstanceStartTime() {
		this.instanceTime = System.currentTimeMillis();
	}

}
