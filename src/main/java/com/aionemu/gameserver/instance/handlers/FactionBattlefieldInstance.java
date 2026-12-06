package com.aionemu.gameserver.instance.handlers;

import java.time.Duration;
import java.util.Objects;
import java.util.function.Consumer;

import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.actions.PlayerActions;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.instancereward.BattlefieldReward;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.services.AutoGroupService;
import com.aionemu.gameserver.services.player.PlayerReviveService;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/** 阵营战场的入场计分同步和倒计时。 / Entry score synchronization and countdown for faction battlefields. */
public abstract class FactionBattlefieldInstance extends FactionScoreInstance {
	private static final int REWARD_EXIT_DELAY_MS = 60_000;
	private static final int PREPARATION_MS = 90_000;
	private static final int PLAYER_STATUS = 3;
	private static final int ENTRY_COMPLETE = 4;
	protected static final int ROSTER_AND_SCORES = 6;
	protected static final int TEAM_MEMBERS = 7;
	private static final int TEAM_SCORE = 11;
	private static final int ENTERING_STATUS = 20;

	private final long battleDurationMs;
	private final boolean endsAtScoreCap;
	private final int playerKillPoints;
	private long startedAtMs;

	protected FactionBattlefieldInstance(Duration battleDuration) {
		this(battleDuration, STANDARD_PLAYER_KILL_POINTS, true);
	}

	protected FactionBattlefieldInstance(Duration battleDuration, int playerKillPoints, boolean endsAtScoreCap) {
		battleDurationMs = battleDuration.toMillis();
		this.playerKillPoints = playerKillPoints;
		this.endsAtScoreCap = endsAtScoreCap;
	}

	@Override
	public abstract BattlefieldReward<?> getInstanceReward();

	protected abstract void openFirstDoors();

	protected abstract void stopInstance(Race winner);

	@Override
	public boolean onReviveEvent(Player player) {
		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
		PlayerReviveService.revive(player, 100, 100, false, 0);
		player.getGameStats().updateStatsAndSpeedVisually();
		getInstanceReward().portToPosition(player);
		return true;
	}

	@Override
	public boolean onDie(Player player, Creature lastAttacker) {
		var reward = getInstanceReward().getPlayerReward(player.getObjectId());
		reward.endBoostMoraleEffect(player);
		reward.applyBoostMoraleEffect(player);
		scorePlayerDeath(player, lastAttacker, playerKillPoints);
		return true;
	}

	@Override
	protected void finishScoreUpdate(Player player, Creature target, boolean creditedPvpKill) {
		var reward = getInstanceReward();
		if (creditedPvpKill) {
			reward.addPvpKillsByRace(player.getRace(), 1);
			reward.getPlayerReward(player.getObjectId()).addPvPKillToPlayer();
		}
		reward.sendPacket(TEAM_SCORE, player.getObjectId());
		if (endsAtScoreCap && reward.hasCapPoints()) {
			stopInstance(reward.getWinnerRaceByScore());
		}
	}

	/** 清理 NPC，领奖一分钟后送玩家离场。 / Removes NPCs and sends players out one minute after settlement. */
	protected final void closeAfterRewards() {
		for (Npc npc : instance.getNpcs()) {
			npc.getController().onDelete();
		}
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed) {
				for (Player player : instance.getPlayersInside()) {
					onExitInstance(player);
				}
				AutoGroupService.getInstance().unRegisterInstance(instanceId);
			}
		}, REWARD_EXIT_DELAY_MS);
	}

	protected final void startScoreClock() {
		startedAtMs = System.currentTimeMillis();
		getInstanceReward().setInstanceStartTime();
	}

	/** 在准备期结束后执行战场开场动作。 / Runs the opening actions after the preparation period. */
	protected final void scheduleBattleStart(Runnable openingActions) {
		startScoreClock();
		trackScheduledTask(ThreadPoolManager.getInstance().schedule(() -> {
			if (!getInstanceReward().isRewarded()) {
				openingActions.run();
			}
		}, PREPARATION_MS));
	}

	/** 打开战场入口并提示招募窗口结束。 / Opens the battlefield and announces the end of recruitment. */
	protected final void openBattlefield() {
		openFirstDoors();
		sendMsgByRace(1401181, Race.PC_ALL, 5000);
	}

	/** 将计分切换为进行中并下发开场计分。 / Switches scoring to active and sends the opening score packets. */
	protected final void beginBattle() {
		BattlefieldReward<?> reward = getInstanceReward();
		reward.setInstanceScoreType(InstanceScoreType.START_PROGRESS);
		broadcastBattleStart();
		reward.sendPacket(4, null);
	}

	/** 完成无额外开场动作的战场准备流程。 / Completes preparation for battlefields without extra opening actions. */
	protected final void completePreparation() {
		openBattlefield();
		beginBattle();
	}

	protected final void reviveDefeated(Player player) {
		if (PlayerActions.isAlreadyDead(player)) {
			PlayerReviveService.duelRevive(player);
		}
	}

	/** 复活参战者、发放个人奖励并在结束后关闭副本。 / Revives participants, grants rewards and closes the instance. */
	protected final void settleRewards(Consumer<Player> awards) {
		for (Player player : instance.getPlayersInside()) {
			reviveDefeated(player);
			awards.accept(player);
		}
		closeAfterRewards();
	}

	protected final int remainingScoreTimeMs() {
		return remainingScoreTimeMs(System.currentTimeMillis() - startedAtMs, battleDurationMs);
	}

	static int remainingScoreTimeMs(long elapsedMs, long battleDurationMs) {
		return remainingScoreTimeMs(elapsedMs, PREPARATION_MS, battleDurationMs);
	}

	/** 依次发送入场玩家和双方队员的计分信息。 / Sends entry and team score updates in client order. */
	protected final void sendBattlefieldEntry(Player entrant) {
		instance.doOnAllPlayers(member -> {
			if (entrant.getRace() != member.getRace()) {
				sendPlayerScore(member, TEAM_SCORE, entrant);
				sendPlayerScore(entrant, TEAM_SCORE, member);
				sendPlayerScore(member, PLAYER_STATUS, entrant);
			} else {
				sendPlayerScore(member, TEAM_SCORE, member);
				if (!Objects.equals(entrant.getObjectId(), member.getObjectId())) {
					sendPlayerStatus(member, PLAYER_STATUS, entrant, ENTERING_STATUS);
				}
			}
		});
		broadcastScoreSection(ROSTER_AND_SCORES);
		broadcastScoreSection(TEAM_MEMBERS);
		sendPlayerStatus(entrant, ENTRY_COMPLETE, entrant, ENTERING_STATUS);
	}

	/** 按客户端顺序向每名玩家发送开场计分包。 / Sends each player the score packets in battle-start order. */
	protected final void broadcastBattleStart() {
		instance.doOnAllPlayers(member -> {
			sendRoster(member, TEAM_MEMBERS);
			sendPlayerStatus(member, PLAYER_STATUS, member, 0);
			sendRoster(member, TEAM_MEMBERS);
			sendPlayerScore(member, TEAM_SCORE, member);
		});
	}

	protected final void broadcastScoreSection(int section) {
		instance.doOnAllPlayers(member -> sendRoster(member, section));
	}

	/** 刷新队员名单并发送第四类计分状态。 / Refreshes team members followed by the fourth score-state packet. */
	protected final void refreshScores() {
		broadcastScoreSection(TEAM_MEMBERS);
		getInstanceReward().sendPacket(4, null);
	}

	private void sendRoster(Player member, int section) {
		PacketSendUtility.sendPacket(member, new SM_INSTANCE_SCORE(section, remainingScoreTimeMs(),
			getInstanceReward(), instance.getPlayersInside(), true));
	}

	private void sendPlayerScore(Player recipient, int section, Player subject) {
		PacketSendUtility.sendPacket(recipient,
			new SM_INSTANCE_SCORE(section, remainingScoreTimeMs(), getInstanceReward(), subject.getObjectId()));
	}

	private void sendPlayerStatus(Player recipient, int section, Player subject, int status) {
		PacketSendUtility.sendPacket(recipient, new SM_INSTANCE_SCORE(section, remainingScoreTimeMs(),
			getInstanceReward(), subject.getObjectId(), status, 0));
	}
}
