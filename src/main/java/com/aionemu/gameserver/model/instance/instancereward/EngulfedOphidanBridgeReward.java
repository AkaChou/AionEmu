package com.aionemu.gameserver.model.instance.instancereward;

import java.util.List;

import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.geometry.Point3D;
import com.aionemu.gameserver.model.instance.playerreward.EngulfedOphidanBridgePlayerReward;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;
import lombok.Getter;

/**
 * EngulfedOphidanBridge 奖励，用于副本相关逻辑。
 * Engulfed Ophidan Bridge Reward for instance logic.
 */

@Getter
public class EngulfedOphidanBridgeReward extends BattlefieldReward<EngulfedOphidanBridgePlayerReward> {
	protected WorldMapInstance instance;
	private long instanceTime;
	private final int bonusTime;
	/** 返回增益 ID / Returns the buff id */
	private final byte buffId;

	public EngulfedOphidanBridgeReward(Integer mapId, int instanceId, WorldMapInstance instance) {
		super(mapId, instanceId, 0, 30_000);
		this.instance = instance;
		bonusTime = 12000;
		buffId = 11;
		setStartPositions();
	}

	/** 排序点。 / Sort points. */
	public List<EngulfedOphidanBridgePlayerReward> sortPoints() {
		return RewardCollections.sortedByScoreDescending(getInstanceRewards(),
				EngulfedOphidanBridgePlayerReward::getScorePoints);
	}

	private void setStartPositions() {
		asmodiansStartPosition = new Point3D(758.2061f, 560.8301f, 576.874f);
		elyosStartPosition = new Point3D(322.03433f, 490.0247f, 596.1155f);
	}

	/** Reg 玩家 Reward / Reg Player Reward */
	public void regPlayerReward(Player player) {
		if (!containPlayer(player.getObjectId())) {
			addPlayerReward(
					new EngulfedOphidanBridgePlayerReward(player.getObjectId(), bonusTime, buffId, player.getRace()));
		}
	}

	/** 添加玩家奖励。 / Adds player reward. */
	@Override
	public void addPlayerReward(EngulfedOphidanBridgePlayerReward reward) {
		super.addPlayerReward(reward);
	}

	/** 获取玩家奖励。 / Returns the player reward. */
	@Override
	public EngulfedOphidanBridgePlayerReward getPlayerReward(Integer object) {
		return super.getPlayerReward(object);
	}

	/** 发送数据包。 / Send packet. */
	@Override
	public void sendPacket(final int type, final Integer object) {
		instance.doOnAllPlayers(member -> {
			switch (member.getWorldId()) {
				case 301210000: // Engulfed Ophidan Bridge 4.7
					PacketSendUtility.sendPacket(member,
						new SM_INSTANCE_SCORE(type, getTime(), getInstanceReward(), object));
					break;
				case 301670000: // Ophidan Warpath 5.1
					PacketSendUtility.sendPacket(member,
						new SM_INSTANCE_SCORE(type, getTime2(), getInstanceReward(), object));
					break;
			}
		});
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

	/** 返回时间2 / Returns the time 2*/
	public int getTime2() {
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
