package com.aionemu.gameserver.model.instance.instancereward;

import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.geometry.Point3D;
import com.aionemu.gameserver.model.instance.playerreward.KamarBattlefieldPlayerReward;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;
import lombok.Getter;

/**
 * KamarBattlefield 奖励，用于副本相关逻辑。
 * Kamar Battlefield Reward for instance logic.
 */

@Getter
public class KamarBattlefieldReward extends BattlefieldReward<KamarBattlefieldPlayerReward> {
	protected WorldMapInstance instance;
	private long instanceTime;
	private final int bonusTime;
	/** 返回增益 ID / Returns the buff id */
	private final byte buffId;

	public KamarBattlefieldReward(Integer mapId, int instanceId, WorldMapInstance instance) {
		super(mapId, instanceId, 3800, 30_000);
		this.instance = instance;
		bonusTime = 12000;
		buffId = 10;
		setStartPositions();
	}

	private void setStartPositions() {
		asmodiansStartPosition = new Point3D(1535.671f, 1573.9156f, 612.4217f); // Habrok Boarding Site.
		elyosStartPosition = new Point3D(1205.2655f, 1350.9125f, 612.91205f); // Griffoen Boarding Site.
	}

	/** Reg 玩家 Reward / Reg Player Reward */
	public void regPlayerReward(Player player) {
		if (!containPlayer(player.getObjectId())) {
			addPlayerReward(
					new KamarBattlefieldPlayerReward(player.getObjectId(), bonusTime, buffId, player.getRace()));
		}
	}

	/** 添加玩家奖励。 / Adds player reward. */
	@Override
	public void addPlayerReward(KamarBattlefieldPlayerReward reward) {
		super.addPlayerReward(reward);
	}

	/** 获取玩家奖励。 / Returns the player reward. */
	@Override
	public KamarBattlefieldPlayerReward getPlayerReward(Integer object) {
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
