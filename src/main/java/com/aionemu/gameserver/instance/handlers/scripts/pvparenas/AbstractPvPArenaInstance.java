package com.aionemu.gameserver.instance.handlers.scripts.pvparenas;

import com.aionemu.gameserver.controllers.attack.AggroInfo;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.DescriptionId;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.actions.PlayerActions;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;
import com.aionemu.gameserver.model.instance.instancereward.PvPArenaReward;
import com.aionemu.gameserver.model.instance.playerreward.PvPArenaPlayerReward;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.questEngine.QuestEngine;
import com.aionemu.gameserver.questEngine.model.QuestEnv;
import com.aionemu.gameserver.services.AutoGroupService;
import com.aionemu.gameserver.services.player.PlayerReviveService;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * PvP 与和谐竞技场共用的开赛、换区、复活和离场流程。
 * Shared round, zone-change, revive and departure flow for PvP and Harmony arenas.
 *
 * @param <R> 当前竞技场的奖励类型 / reward type for this arena
 */
public abstract class AbstractPvPArenaInstance<R extends PvPArenaReward> extends GeneralInstanceHandler {
	private static final int PREPARATION_DELAY_MS = 120_000;
	private static final int ROUND_DURATION_MS = 180_000;
	private static final int ZONE_CHANGE_DELAY_MS = 1_000;
	private static final int REWARD_EXIT_DELAY_MS = 10_000;
	private static final int MINIMUM_PLAYERS = 2;
	private static final int RECRUITMENT_CLOSED_MESSAGE_ID = 1401181;
	private static final int HIGHER_RANK_BONUS_MESSAGE_ID = 1401491;
	private static final int SOLO_UNAVAILABLE_MESSAGE_ID = 1403045;
	private static final int SCORE_GAIN_MESSAGE_ID = 1400237;

	/** 击杀奖励分 / kill bonus points. */
	protected int killBonus;
	/** 死亡扣分 / death fine. */
	protected int deathFine;
	/** 副本奖励对象 / instance reward object. */
	protected R instanceReward;

	@Override
	public final InstanceReward<?> getInstanceReward() {
		return instanceReward;
	}

	/** 创建当前竞技场的奖励对象。 / Creates the reward object for this arena. */
	protected abstract R createArenaReward();

	/** 在奖励创建后刷新竞技场专属生成物。 / Spawns arena-specific objects after reward creation. */
	protected void onArenaRewardPrepared() {
	}

	/** 生成本竞技场的飞行环。 / Spawns the flying rings for this arena. */
	protected void spawnRings() {
	}

	/** 发送当前轮次的计分同步。 / Sends the current round score synchronization. */
	protected abstract void sendArenaScore();

	/** 发送竞技场结束状态。 / Sends the arena end state. */
	protected abstract void sendArenaEnd();

	/** 发送一名玩家入场后的计分。 / Sends the entry score for one player. */
	protected abstract void sendEntryPacket(Player player);

	/** 将一名玩家传送到当前轮次位置。 / Moves one player to the current round position. */
	protected abstract void changeZoneFor(Player player);

	/** 完成一次换区后的补充通知。 / Sends any additional notices after a zone change. */
	protected void afterZoneChange() {
	}

	/** 返回 NPC 对应的奖励分。 / Returns the reward points for an NPC. */
	protected abstract int getNpcBonus(int npcId);

	/** 处理 NPC 死亡后的地图触发。 / Handles map triggers after an NPC dies. */
	@SuppressWarnings("unused")
	protected void afterNpcDeath(Npc npc) {
	}

	/** 处理玩家死亡后的竞技场通知。 / Handles arena notifications after a player dies. */
	protected abstract void afterPlayerArenaDeath(Player player);

	/** 记录击杀者所属队伍的 PvP 击杀。 / Records a PvP kill for the winner's team. */
	protected abstract void recordPvpKill(Player winner);

	/** 扣除被击败玩家的分数并返回其名次。 / Deducts the victim's points and returns the rank. */
	protected abstract int penalizePlayerVictim(Integer objectId);

	/** 向伤害贡献者发放积分。 / Awards points to a damage contributor. */
	protected abstract void awardDamager(Integer objectId, int points);

	/** 在没有达到积分上限时同步本次计分。 / Synchronizes scores when the cap is not reached. */
	protected void finishPointsUpdate() {
	}

	/** 判断本次使用物品能否计分。 / Checks whether this item use can award points. */
	protected boolean canAwardItemUse(Player player) {
		return instanceReward.isStartProgress();
	}

	/** 将使用物品得到的分数记到当前比赛对象。 / Records item-use points on the current match entry. */
	protected abstract void awardItemUsePoints(Player player, Npc npc, int points);

	/**
	 * 返回玩家奖励；部分竞技场允许在这里补登记。
	 * Returns the player reward, which some arenas register on demand.
	 */
	protected abstract PvPArenaPlayerReward playerReward(Integer objectId);

	/** 按当前竞技场规则发放奖励。 / Grants rewards according to this arena's rules. */
	protected abstract void reward();

	/**
	 * 删除竞技场 NPC，并在延时后让玩家离场、注销自动编组实例。
	 * Removes arena NPCs, then moves players out and unregisters the auto-group instance after a delay.
	 *
	 * @param reviveDeadPlayersOnExit 离场前是否复活死亡玩家 / whether to revive dead players before departure
	 */
	protected final void finishReward(boolean reviveDeadPlayersOnExit) {
		for (Npc npc : instance.getNpcs()) {
			npc.getController().onDelete();
		}
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed) {
				for (Player player : instance.getPlayersInside()) {
					if (reviveDeadPlayersOnExit && PlayerActions.isAlreadyDead(player)) {
						PlayerReviveService.duelRevive(player);
					}
					onExitInstance(player);
				}
				AutoGroupService.getInstance().unRegisterInstance(instanceId);
			}
		}, REWARD_EXIT_DELAY_MS);
	}

	/**
	 * 初始化竞技场并按准备期、三轮战斗、结算顺序调度。
	 * Initializes the arena and schedules preparation, three rounds and settlement.
	 *
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		instanceReward = createArenaReward();
		instanceReward.setInstanceScoreType(InstanceScoreType.PREPARING);
		spawnRings();
		onArenaRewardPrepared();
		instanceReward.setInstanceStartTime();
		scheduleArenaAction(this::startArenaIfReady, PREPARATION_DELAY_MS);
	}

	private void scheduleArenaAction(Runnable action, long delayMs) {
		ThreadPoolManager.getInstance().schedule(action, delayMs);
	}

	private void startArenaIfReady() {
		if (isInstanceDestroyed || instanceReward.isRewarded() || !canStart()) {
			return;
		}
		openDoors();
		// 成员招募窗口已过，无法再招募成员。
		// The member recruitment window has passed. You cannot recruit any more members.
		sendMsgByRace(RECRUITMENT_CLOSED_MESSAGE_ID, Race.PC_ALL, 0);
		instanceReward.setInstanceScoreType(InstanceScoreType.START_PROGRESS);
		sendArenaScore();
		scheduleArenaAction(this::startSecondRound, ROUND_DURATION_MS);
	}

	private void startSecondRound() {
		if (isInstanceDestroyed || instanceReward.isRewarded()) {
			return;
		}
		instanceReward.setRound(2);
		instanceReward.setRndZone();
		sendArenaScore();
		changeZone();
		sendHigherRankBonusMessage();
		scheduleArenaAction(this::startThirdRound, ROUND_DURATION_MS);
	}

	private void startThirdRound() {
		if (isInstanceDestroyed || instanceReward.isRewarded()) {
			return;
		}
		instanceReward.setRound(3);
		instanceReward.setRndZone();
		sendArenaScore();
		changeZone();
		sendHigherRankBonusMessage();
		scheduleArenaAction(this::finishArena, ROUND_DURATION_MS);
	}

	private void sendHigherRankBonusMessage() {
		// 本轮击败更高军阶队伍可获得额外点数。
		// If you defeat a higher rank group in this round, you can earn additional points.
		sendMsgByRace(HIGHER_RANK_BONUS_MESSAGE_ID, Race.PC_ALL, 2000);
	}

	private void finishArena() {
		if (isInstanceDestroyed || instanceReward.isRewarded()) {
			return;
		}
		instanceReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
		reward();
		sendArenaEnd();
	}

	private boolean canStart() {
		if (instance.getPlayersInside().size() < MINIMUM_PLAYERS) {
			onInstanceDestroy();
			// 独自一人时无法使用。 / Unavailable to use when you're alone.
			sendMsgByRace(SOLO_UNAVAILABLE_MESSAGE_ID, Race.PC_ALL, 0);
			instanceReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
			reward();
			sendArenaEnd();
			return false;
		}
		return true;
	}

	private void openDoors() {
		for (StaticDoor door : instance.getDoors().values()) {
			if (door != null) {
				door.setOpen(true);
			}
		}
	}

	private void changeZone() {
		scheduleArenaAction(() -> {
			for (Player player : instance.getPlayersInside()) {
				changeZoneFor(player);
			}
			afterZoneChange();
		}, ZONE_CHANGE_DELAY_MS);
	}

	@Override
	public final void onEnterInstance(Player player) {
		Integer object = player.getObjectId();
		if (!instanceReward.containPlayer(object)) {
			instanceReward.regPlayerReward(object);
			instanceReward.getPlayerReward(object).applyBoostMoraleEffect(player);
			instanceReward.setRndPosition(object);
		} else {
			instanceReward.portToPosition(player);
		}
		sendEntryPacket(player);
	}

	@Override
	public final void onLeaveInstance(Player player) {
		PvPArenaPlayerReward playerReward = playerReward(player.getObjectId());
		if (playerReward != null) {
			playerReward.endBoostMoraleEffect(player);
			instanceReward.clearPosition(playerReward.getPosition(), Boolean.FALSE);
			instanceReward.removePlayerReward(playerReward);
		}
	}

	@Override
	public final void onExitInstance(Player player) {
		TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
	}

	@Override
	public final boolean onReviveEvent(Player player) {
		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
		PlayerReviveService.revive(player, 100, 100, false, 0);
		player.getGameStats().updateStatsAndSpeedVisually();
		if (!isInstanceDestroyed) {
			instanceReward.portToPosition(player);
		}
		return true;
	}

	@Override
	public final void onInstanceDestroy() {
		isInstanceDestroyed = true;
		instanceReward.clear();
	}

	@Override
	public final void onDie(Npc npc) {
		if (npc.getAggroList().getMostPlayerDamage() == null) {
			return;
		}
		updatePoints(npc);
		afterNpcDeath(npc);
	}

	@Override
	public final boolean onDie(Player player, Creature lastAttacker) {
		PvPArenaPlayerReward ownerReward = playerReward(player.getObjectId());
		ownerReward.endBoostMoraleEffect(player);
		ownerReward.applyBoostMoraleEffect(player);
		afterPlayerArenaDeath(player);
		if (lastAttacker != player && lastAttacker instanceof Player winner) {
			recordPvpKill(winner);
			QuestEngine.getInstance().onKillInWorld(new QuestEnv(player, winner, 0, 0), winner.getWorldId());
		}
		updatePoints(player);
		return true;
	}

	private void updatePoints(Creature victim) {
		if (!instanceReward.isStartProgress()) {
			return;
		}
		int bonus;
		int rank = 0;
		if (victim instanceof Player) {
			rank = penalizePlayerVictim(victim.getObjectId());
			bonus = killBonus;
		} else {
			bonus = getNpcBonus(((Npc) victim).getNpcId());
		}
		if (bonus == 0) {
			return;
		}
		for (AggroInfo damager : victim.getAggroList().getList()) {
			if (!(damager.getAttacker() instanceof Creature attacker)) {
				continue;
			}
			Creature master = attacker.getMaster();
			if (master == null) {
				continue;
			}
			if (master instanceof Player player) {
				int rewardPoints = (victim instanceof Player && instanceReward.getRound() == 3 && rank == 0
					? bonus * 3 : bonus) * damager.getDamage() / victim.getAggroList().getTotalDamage();
				awardDamager(player.getObjectId(), rewardPoints);
				sendSystemMsg(player, victim, rewardPoints);
			}
		}
		if (instanceReward.hasCapPoints()) {
			instanceReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
			reward();
			sendArenaEnd();
		} else {
			finishPointsUpdate();
		}
	}

	/**
	 * 完成一次 NPC 使用物品后的共同计分。
	 * Finishes the shared scoring after using an item on an NPC.
	 *
	 * @param player 玩家 / player
	 * @param npc NPC / npc
	 */
	protected final void applyItemUseReward(Player player, Npc npc) {
		if (canAwardItemUse(player)) {
			int points = getNpcBonus(npc.getNpcId());
			int skill = instanceReward.getNpcBonusSkill(npc.getNpcId());
			if (skill != 0) {
				useSkill(npc, player, skill >> 8, skill & 0xFF);
			}
			awardItemUsePoints(player, npc, points);
		}
	}

	/**
	 * 向玩家发送一条计分提示。
	 * Sends a score message to a player.
	 *
	 * @param player 玩家 / player
	 * @param creature 计分对象 / scored creature
	 * @param rewardPoints 分数 / points
	 */
	protected final void sendSystemMsg(Player player, Creature creature, int rewardPoints) {
		int nameId = creature.getObjectTemplate().getNameId();
		DescriptionId name = new DescriptionId(nameId * 2 + 1);
		PacketSendUtility.sendPacket(player,
			new SM_SYSTEM_MESSAGE(SCORE_GAIN_MESSAGE_ID, nameId == 0 ? creature.getName() : name, rewardPoints));
	}

	/**
	 * 对 NPC 施放无动画技能。
	 * Casts a non-animation skill on an NPC.
	 *
	 * @param npc NPC / npc
	 * @param player 玩家 / player
	 * @param skillId 技能 ID / skill id
	 * @param level 技能等级 / skill level
	 */
	protected final void useSkill(Npc npc, Player player, int skillId, int level) {
		SkillEngine.getInstance().getSkill(npc, skillId, level, player).useNoAnimationSkill();
	}

	/** 向副本玩家发送通用奖励包。 / Sends the common reward packet to players in the instance. */
	protected final void sendInstanceRewardPacket() {
		instanceReward.sendPacket();
	}

}
