package com.aionemu.gameserver.model.instance.instancereward;


import com.aionemu.boot.i18n.I18n;
import lombok.extern.slf4j.Slf4j;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.geometry.Point3D;
import com.aionemu.gameserver.model.instance.instanceposition.GenerealInstancePosition;
import com.aionemu.gameserver.model.instance.instanceposition.HallOfTenacityInstancePosition;
import com.aionemu.gameserver.model.instance.playerreward.HallOfTenacityPlayerReward;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;
import lombok.Getter;


/**
 * HallOfTenacity 奖励，用于副本相关逻辑。
 * Hall Of Tenacity Reward for instance logic.
 * @author Ranastic
 */
@Getter
@Slf4j
public class HallOfTenacityReward extends InstanceReward<HallOfTenacityPlayerReward> {

	protected WorldMapInstance instance;
	private long instanceTime;
	/** 返回增益 ID / Returns the buff id */
	private final byte buffId;
	private Point3D myBattlePosition;
	private Point3D opponentBattlePosition;
	private final int bonusTime;
	private final GenerealInstancePosition instancePosition;

	public HallOfTenacityReward(Integer mapId, int instanceId, WorldMapInstance instance) {
		super(mapId, instanceId);
		this.instance = instance;
		bonusTime = 0;
		buffId = 0;
		instancePosition = new HallOfTenacityInstancePosition();
		instancePosition.initsialize(mapId, instanceId);
	}

	/** 欧比斯奖励。 / Abyss Reward. */
	public int abyssPointReward(boolean won) {
		return BattlefieldPointRate.ABYSS_POINTS.amount(won, false);
	}

	/** @deprecated 请使用 / Use {@link #abyssPointReward(boolean)}. */
	@Deprecated
	public int AbyssReward(boolean won) {
		return abyssPointReward(won);
	}

	/** 荣耀奖励 / Glory Reward */
	public int gloryPointReward(boolean won) {
		return BattlefieldPointRate.GLORY_POINTS.amount(won, false);
	}

	/** @deprecated 请使用 / Use {@link #gloryPointReward(boolean)}. */
	@Deprecated
	public int GloryReward(boolean won) {
		return gloryPointReward(won);
	}

	/** 经验奖励。 / Exp Reward. */
	public int experienceReward(boolean won) {
		return BattlefieldPointRate.EXPERIENCE.amount(won, false);
	}

	/** @deprecated 请使用 / Use {@link #experienceReward(boolean)}. */
	@Deprecated
	public int ExpReward(boolean won) {
		return experienceReward(won);
	}

	/** 设置 start positions / Sets the start positions */
	public void setStartPositions() {
		Point3D my = new Point3D(256.12454f, 292.78516f, 74.00548f); // Zone A
		Point3D opponent = new Point3D(256.00023f, 219.35153f, 73.99652f); // Zone B
		myBattlePosition = my;
		opponentBattlePosition = opponent;
	}

	/** 传送至竞技场 / port To Arena. */
	public void portToArena(Player player) {
		if (player.getHOTVSId() == 0) {
			TeleportService2.teleportTo(player, 302310000, instanceId, myBattlePosition.getX(), myBattlePosition.getY(),
					myBattlePosition.getZ());
		} else if (player.getHOTVSId() == 1) {
			TeleportService2.teleportTo(player, 302310000, instanceId, opponentBattlePosition.getX(),
					opponentBattlePosition.getY(), opponentBattlePosition.getZ());
		}
	}

	/** 传送至大厅 / port To Hall. */
	public void portToHall(Player player) {
		regPlayerReward(player.getObjectId());
		HallOfTenacityPlayerReward playerReward = getPlayerReward(player.getObjectId());
		playerReward.setPosition(1);
		if (player.getRace() == Race.ASMODIANS) {
			playerReward.setZone(0);
		} else if (player.getRace() == Race.ELYOS) {
			playerReward.setZone(1);
		}
		instancePosition.port(player, playerReward.getZone(), playerReward.getPosition());
	}

	/** Reg 玩家 Reward / Reg Player Reward */
	public void regPlayerReward(Integer object) {
		if (!containPlayer(object)) {
			addPlayerReward(new HallOfTenacityPlayerReward(object, bonusTime, buffId));
		}
	}

	/** 添加玩家奖励。 / Adds player reward. */
	@Override
	public void addPlayerReward(HallOfTenacityPlayerReward reward) {
		super.addPlayerReward(reward);
	}

	/** 获取玩家奖励。 / Returns the player reward. */
	@Override
	public HallOfTenacityPlayerReward getPlayerReward(Integer object) {
		return (HallOfTenacityPlayerReward) super.getPlayerReward(object);
	}

	/** 返回 players inside / Returns the players inside */
	public List<Player> getPlayersInside() {
		List<Player> players = new ArrayList<>();
		for (Player playerInside : instance.getPlayersInside()) {
			if (containPlayer(playerInside.getObjectId())) {
				players.add(playerInside);
			}
		}
		return players;
	}

	/** 发送数据包。 / Send packet. */
	public void sendPacket(final int type, final Integer object) {
		instance.doOnAllPlayers(member -> PacketSendUtility.sendPacket(member,
				new SM_INSTANCE_SCORE(type, getTime(), getInstanceReward(), object)));
	}

	/** 发送数据包。 / Send packet. */
	public void sendPacket() {
		final List<Player> players = instance.getPlayersInside();
		instance.doOnAllPlayers(member -> PacketSendUtility.sendPacket(member, new SM_INSTANCE_SCORE(getTime(), getInstanceReward(), players)));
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

	/** 设置 couple slot for battle 32 / Sets the couple slot for battle 32 */
	public void setCoupleSlotForBattle32() {
		int size = 15;// 32/2=16 (packet first slot count from 0 to 15)
		ArrayList<Integer> containRandomPlayerCoupleSlots = new ArrayList<>();
		ArrayList<Integer> totalCoupleSlots = new ArrayList<>(size);

		ArrayList<Player> totalPlayer = new ArrayList<>(getPlayersInside());
		ArrayList<Player> matchLeft = new ArrayList<>();
		ArrayList<Player> matchRight = new ArrayList<>();

		// 打乱玩家 / do shuffle players
		Collections.shuffle(totalPlayer);

		// 将所有玩家分到左或右匹配 / sort all players into left or right match
		for (Player entry : totalPlayer) {
			if (matchLeft.size() > matchRight.size())
				matchRight.add(entry);
			else
				matchLeft.add(entry);
		}

		// 排序成对槽位 / sort couple slot
		for (int i = 0; i <= size; i++) {
			totalCoupleSlots.add(i);
		}

		// 随机玩家成对槽位 / do random player couple slot
		Random rand = new Random();
		while (!totalCoupleSlots.isEmpty()) {
			int index = rand.nextInt(totalCoupleSlots.size());
			containRandomPlayerCoupleSlots.add(totalCoupleSlots.remove(index));
		}

		assignOpponents(matchLeft.iterator(), containRandomPlayerCoupleSlots, rand, "log.ddc33948ded3");
		assignOpponents(matchRight.iterator(), containRandomPlayerCoupleSlots, rand, "log.b19f194fecb8");
	}

	private static void assignOpponents(Iterator<Player> players, List<Integer> slots, Random random, String logKey) {
		while (players.hasNext()) {
			Player first = players.next();
			Player second = players.hasNext() ? players.next() : first;
			int slot = slots.remove(random.nextInt(slots.size()));
			first.setHOTCoupleId(slot);
			second.setHOTCoupleId(slot);
			first.setHOTVSId(0);
			second.setHOTVSId(1);
			first.setHOTMyOpponentObjId(second.getObjectId());
			second.setHOTMyOpponentObjId(first.getObjectId());
			log.info(I18n.get(logKey, first.getName(), second.getName()));
		}
	}
}
