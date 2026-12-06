package com.aionemu.gameserver.instance.handlers;

import java.util.ArrayList;
import java.util.List;

import com.aionemu.gameserver.configs.main.GroupConfig;
import com.aionemu.gameserver.model.DescriptionId;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.instancereward.FactionScoreReward;
import com.aionemu.gameserver.model.instance.playerreward.InstancePlayerReward;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;

/** 战场和德雷得奇安共用的阵营计分与小队分配。 / Faction scoring and group shares for battlefields and Dredgions. */
public abstract class FactionScoreInstance extends GeneralInstanceHandler {
	protected static final int STANDARD_PLAYER_KILL_POINTS = 60;
	private static final int SCORE_GAIN_MESSAGE = 1400237;
	private static final int MODERATE_SCORE_GAP = 1_000;
	private static final int LARGE_SCORE_GAP = 3_000;
	private static final float MODERATE_GAP_MULTIPLIER = 1.5f;
	private static final float LARGE_GAP_MULTIPLIER = 10;
	private float trailingFactionMultiplier = 1;

	protected static int remainingScoreTimeMs(long elapsedMs, int preparationMs, long battleDurationMs) {
		if (elapsedMs < preparationMs) {
			return (int) (preparationMs - elapsedMs);
		}
		if (elapsedMs < battleDurationMs) {
			return (int) (battleDurationMs - (elapsedMs - preparationMs));
		}
		return 0;
	}

	@Override
	public abstract FactionScoreReward<?> getInstanceReward();

	protected InstancePlayerReward scoreRecipient(Player player) {
		return getInstanceReward().getPlayerReward(player.getObjectId());
	}

	/** 先给敌对击杀者记分，再扣除死亡玩家的分数。 / Credits the enemy killer before debiting the victim. */
	protected final void scorePlayerDeath(Player victim, Creature lastAttacker, int points) {
		if (lastAttacker instanceof Player killer && killer.getRace() != victim.getRace()) {
			InstancePlayerReward victimScore = scoreRecipient(victim);
			var rewards = getInstanceReward();
			if (rewards.getPointsByRace(killer.getRace()).compareTo(rewards.getPointsByRace(victim.getRace())) < 0) {
				points = (int) (points * trailingFactionMultiplier);
			} else if (trailingFactionMultiplier == LARGE_GAP_MULTIPLIER || victimScore.getPoints() == 0) {
				points = 0;
			}
			beforeEnemyKillScore(victim);
			updateScore(killer, victim, points, true);
		}
		updateScore(victim, victim, -points, false);
	}

	protected void beforeEnemyKillScore(Player victim) {}

	/** 按阵营记全分，存活且在范围内的队员平分个人积分。 / Credits the faction, then shares points with eligible members. */
	protected void updateScore(Player player, Creature target, int points, boolean pvpKill) {
		if (points == 0) {
			return;
		}
		getInstanceReward().addPointsByRace(player.getRace(), points);
		List<Player> recipients = scoreRecipients(player, target);
		for (Player recipient : recipients) {
			scoreRecipient(recipient).addPoints(points / recipients.size());
			if (target instanceof Npc npc) {
				var name = new DescriptionId(npc.getObjectTemplate().getNameId() * 2 + 1);
				PacketSendUtility.sendPacket(recipient, new SM_SYSTEM_MESSAGE(SCORE_GAIN_MESSAGE, name, points));
			} else if (target instanceof Player) {
				PacketSendUtility.sendPacket(recipient,
					new SM_SYSTEM_MESSAGE(SCORE_GAIN_MESSAGE, target.getName(), points));
			}
		}
		var rewards = getInstanceReward();
		int gap = Math.abs(rewards.getPointsByRace(Race.ASMODIANS).intValue()
			- rewards.getPointsByRace(Race.ELYOS).intValue());
		trailingFactionMultiplier = multiplierForGap(gap);
		finishScoreUpdate(player, target, pvpKill && points > 0);
	}

	private static List<Player> scoreRecipients(Player player, Creature target) {
		if (target == null || !player.isInGroup2()) {
			return List.of(player);
		}
		List<Player> recipients = new ArrayList<>();
		for (Player member : player.getPlayerGroup2().getOnlineMembers()) {
			if (!member.getLifeStats().isAlreadyDead()
				&& MathUtil.isIn3dRange(member, target, GroupConfig.GROUP_MAX_DISTANCE)) {
				recipients.add(member);
			}
		}
		return recipients;
	}

	private static float multiplierForGap(int gap) {
		if (gap >= LARGE_SCORE_GAP) {
			return LARGE_GAP_MULTIPLIER;
		}
		return gap >= MODERATE_SCORE_GAP ? MODERATE_GAP_MULTIPLIER : 1;
	}

	protected abstract void finishScoreUpdate(Player player, Creature target, boolean creditedPvpKill);
}
