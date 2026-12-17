package com.aionemu.gameserver.instance.handlers.scripts.pvparenas;

import java.util.function.BiConsumer;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.model.DescriptionId;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.actions.PlayerActions;
import com.aionemu.gameserver.model.gameobjects.Gatherable;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.instancereward.PvPArenaReward;
import com.aionemu.gameserver.model.instance.playerreward.PvPArenaPlayerReward;
import com.aionemu.gameserver.model.templates.spawns.SpawnTemplate;
import com.aionemu.gameserver.network.aion.serverpackets.SM_ATTACK_STATUS;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.abyss.AbyssPointsService;
import com.aionemu.gameserver.services.item.ItemService;
import com.aionemu.gameserver.services.player.PlayerReviveService;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * PvP 竞技场副本事件处理器。
 * Instance event handler for PvP Arena.
 * @author Encom
 */

public class PvPArenaInstance extends AbstractPvPArenaInstance<PvPArenaReward>
{
	/**
	 * 竞技场使用的奖励结算公式。
	 * Reward-settlement formula used by an arena.
	 */
	protected enum RewardFormula {
		/** 按名次与得分比例结算 / settle by rank and score share */
		RANKED,
		/** 纪律竞技场的固定名次档位 / fixed rank tiers used by Discipline */
		DISCIPLINE,
		/** 荣耀竞技场的名次印章 / rank medals used by Glory */
		GLORY
	}

	private static final int BASE_REWARD_POINTS = 100;
	private static final int OPPORTUNITY_TOKEN_QUANTITY = 4;
	private static final int GLORY_TICKET_RANK_LIMIT = 2;
	private static final int GATHERING_POINTS = 1250;
	private static final int SCORE_MESSAGE_ID = 1400237;
	private static final int RELIC_RESPAWN_DELAY_MS = 30_000;
	private static final float RESOURCE_SCORE_RATIO = 0.01f;
	private static final float PARTICIPANT_RANK_DISCOUNT = 0.077f;
	private static final float RANK_DISCOUNT_BASE = 0.167f;
	private static final RankedArenaFormula RANKED_FORMULA = new RankedArenaFormula(8, 750.0f, 250.0f,
		500.0f, 100.0f, 100.0f, 0.095f);
	private static final RankedArenaFormula GLORY_FORMULA = new RankedArenaFormula(4, 30800.0f, 800.0f,
		0.0f, 0.0f, 0.0f, 0.227f);

	@Override
	protected PvPArenaReward createArenaReward() {
		return new PvPArenaReward(mapId, instanceId, instance);
	}

	@Override
	protected void onArenaRewardPrepared() {
		if (!instanceReward.isSoloArena()) {
			spawnCursedRelics(0);
			spawnBlessedRelics(0);
		}
	}

	@Override
	protected void afterNpcDeath(Npc npc) {
		switch (npc.getNpcId()) {
			case 701173, 701187 -> // Blessed Relics.
				spawnBlessedRelics(RELIC_RESPAWN_DELAY_MS);
			case 701174, 701188 -> // Cursed Relics.
				spawnCursedRelics(RELIC_RESPAWN_DELAY_MS);
			default -> {
			}
		}
	}

	@Override
	protected void sendEntryPacket(Player player) {
		sendPacket();
	}

	@Override
	protected void sendArenaScore() {
		sendPacket();
	}

	@Override
	protected void sendArenaEnd() {
		sendPacket();
	}

	@Override
	protected void changeZoneFor(Player player) {
		instanceReward.portToPosition(player);
	}

	@Override
	protected void afterZoneChange() {
		sendPacket();
	}

	@Override
	protected void afterPlayerArenaDeath(Player player) {
		sendPacket();
	}

	@Override
	protected void recordPvpKill(Player winner) {
		getPlayerReward(winner.getObjectId()).addPvPKillToPlayer();
	}

	@Override
	protected int penalizePlayerVictim(Integer objectId) {
		PvPArenaPlayerReward victimReward = getPlayerReward(objectId);
		victimReward.addPoints(deathFine);
		return instanceReward.getRank(victimReward.getPoints());
	}

	@Override
	protected void awardDamager(Integer objectId, int points) {
		getPlayerReward(objectId).addPoints(points);
	}

	@Override
	protected void finishPointsUpdate() {
		sendPacket();
	}

	@Override
	protected void awardItemUsePoints(Player player, Npc npc, int points) {
		Integer objectId = player.getObjectId();
		getPlayerReward(objectId).addPoints(points);
		sendSystemMsg(player, npc, points);
		sendPacket();
	}

	private void spawnBlessedRelics(int time) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed && !instanceReward.isRewarded()) {
				spawn(Rnd.get(1, 2) == 1 ? 701173 : 701187, 1841.951f, 1733.968f, 300.242f, (byte) 0);
			}
		}, time);
	}

	private void spawnCursedRelics(int time) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed && !instanceReward.isRewarded()) {
				spawn(Rnd.get(1, 2) == 1 ? 701174 : 701188, 674.517f, 1778.428f, 204.693f, (byte) 0);
			}
		}, time);
	}

	@Override
	protected int getNpcBonus(int npcId) {
		return switch (npcId) { //Black Claw Scratcher.
			//Red Sand Brax.
			//Red Sand Tog.
			case 243666, 243675, 243676, 243667 -> //Mutated Drakan Fighter.
				100;
			case 243681 -> //Casus Manor Chief Maid.
				400;
			case 243671 -> //Casus Manor Butler.
				650;
			case 243672 -> //Casus Manor Noble.
				750;
			case 243665 -> //Mumu Rake Gatherer.
				1250; //Pale Carmina.
			case 243673, 243674 -> //Corrupt Casus.
				1500;
			// 祝福遗物/诅咒遗物 / Blessed Relics/Cursed Relics
			case 701173, 701174, 701187, 701188, 701201, 701202, 701834, 701835 -> 1750;
			default -> 0;
		};
	}

	/**
	 * 玩家从该副本登出时处理。
	 * Handle a player logging out from this instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogOut(Player player) {
		getPlayerReward(player.getObjectId()).updateLogOutTime();
	}

	/**
	 * 玩家登录到该副本时处理。
	 * Handle a player logging into this instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogin(Player player) {
		getPlayerReward(player.getObjectId()).updateBonusTime();
	}

	/**
	 * 按采集对象的名称广播奖励点数。
	 * Award gathering points and announce the reward with the gatherable's name.
	 * <p>只有混沌、孤独竞技场和两座训练场允许采集加分，因此默认忽略；
	 * 由竞技场类型的开关决定。</p>
	 * <p>Only Chaos, Discipline and the two training grounds award gathering points, so the default ignores it;
	 * the arena type switch decides whether it applies.</p>
	 *
	 * @param player 采集玩家 / gathering player
	 * @param gatherable 采集对象 / gathered object
	 */
	@Override
	public void onGather(Player player, Gatherable gatherable) {
		if (!awardsGatheringPoints() || !instanceReward.isStartProgress()) {
			return;
		}
		getPlayerReward(player.getObjectId()).addPoints(GATHERING_POINTS);
		sendPacket();
		int nameId = gatherable.getObjectTemplate().getNameId();
		DescriptionId name = new DescriptionId(nameId * 2 + 1);
		PacketSendUtility.sendPacket(player,
			new SM_SYSTEM_MESSAGE(SCORE_MESSAGE_ID, name, GATHERING_POINTS));
	}

	/**
	 * 该竞技场是否对采集给予分数。
	 * Whether this arena awards points for gathering.
	 *
	 * @return 给予分数时为 true / true when gathering awards points
	 */
	protected boolean awardsGatheringPoints() {
		return false;
	}
	/**
	 * 返回玩家奖励记录。
	 * Return the player's reward record.
	 * visible object
	 * result
	 */

	protected PvPArenaPlayerReward getPlayerReward(Integer object) {
		instanceReward.regPlayerReward(object);
		return instanceReward.getPlayerReward(object);
	}

	/**
	 * 返回玩家奖励，需要时自动登记。
	 * Returns the player reward and registers it on demand.
	 *
	 * @param objectId 玩家对象 ID / player object id
	 * @return 玩家奖励 / player reward
	 */
	@Override
	protected PvPArenaPlayerReward playerReward(Integer objectId) {
		return getPlayerReward(objectId);
	}

	/**
	 * 向副本内玩家发送数据包。
	 * Send a packet to players in the instance.
	 */
	protected void sendPacket() {
		sendInstanceRewardPacket();
	}

	/**
	 * 返回该玩家在本竞技场的奖励倍率。
	 * Returns this player's reward multiplier for the arena.
	 *
	 * @param player 玩家 / player
	 * @return 奖励倍率 / reward multiplier
	 */
	protected float rewardRate(Player player) {
		return 1.0f;
	}

	/**
	 * 按奖励对象的地图类型返回结算公式。
	 * Returns the settlement formula from the reward object's map type.
	 *
	 * @return 奖励公式 / reward formula
	 */
	protected RewardFormula rewardFormula() {
		if (instanceReward.isGlory()) {
			return RewardFormula.GLORY;
		}
		return instanceReward.isSoloArena() ? RewardFormula.DISCIPLINE : RewardFormula.RANKED;
	}

	/**
	 * 按本竞技场的公式结算参与奖励。
	 * Settles participation rewards with this arena's formula.
	 */
	protected final void applyRewards() {
		switch (rewardFormula()) {
			case RANKED -> applyRankedRewards();
			case DISCIPLINE -> applyDisciplineRewards();
			case GLORY -> applyGloryRewards();
		}
	}

	/**
	 * 按竞技场排名公式结算每名玩家的欧比斯、荣耀与徽章。
	 * Settles each player's Abyss Points, Glory Points and insignia with the arena ranking formula.
	 */
	private void applyRankedRewards() {
		int totalPoints = instanceReward.getTotalPoints();
		int participants = instanceReward.getInstanceRewards().size();
		ScoreRewardPool scores = ScoreRewardPool.forParticipants(participants);
		forEachUnrewardedReward(totalPoints, (reward, context) -> {
			int rank = context.rank();
			float percent = context.percent();
			float playerRate = context.playerRate();
			float scoreRate = context.scoreRate();
			RankRewardTiers ranking = RANKED_FORMULA.forRank(participants, rank);
			applyProportionalCoreRewards(reward, context, ranking, scores);
			applyCrucibleRewards(reward, scaleFloatingRanking(ranking.cruciblePoints(), percent, playerRate),
				(int) (scores.cruciblePoints() * scoreRate));
			applyCourageRewards(reward, scaleFloatingRanking(ranking.couragePoints(), percent, playerRate),
				(int) (scores.couragePoints() * scoreRate));
			applyInfinityRewards(reward, scaleFloatingRanking(ranking.infinityPoints(), percent, playerRate),
				(int) (scores.infinityPoints() * scoreRate));
			if (instanceReward.canRewardOpportunityToken(reward)) {
				reward.setOpportunity(OPPORTUNITY_TOKEN_QUANTITY);
			}
			if (rank < GLORY_TICKET_RANK_LIMIT) {
				reward.setGloryTicket(1);
			}
		});
	}

	/**
	 * 按固定名次档位结算纪律竞技场奖励。
	 * Settles Discipline arena rewards with fixed rank tiers.
	 */
	private void applyDisciplineRewards() {
		int totalPoints = instanceReward.getTotalPoints();
		int participants = instanceReward.getInstanceRewards().size();
		ScoreRewardPool scores = ScoreRewardPool.forParticipants(participants);
		forEachUnrewardedReward(totalPoints, (reward, context) -> {
			int rank = context.rank();
			float percent = context.percent();
			float playerRate = context.playerRate();
			float scoreRate = context.scoreRate();
			boolean winner = participants > 1 && rank == 0;
			int rankingAP = winner ? 1108 : 431;
			int rankingGP = winner ? 908 : 231;
			int rankingCrucible = winner ? 500 : 150;
			int rankingCourage = winner ? 59 : 23;
			int basicPoints = (int) (BASE_REWARD_POINTS * percent);
			int rankingAp = (int) (rankingAP * percent);
			rankingAp = (int) (rankingAp * playerRate);
			applyCoreRewards(reward, basicPoints, rankingAp, (int) (scores.abyssPoints() * scoreRate));
			int rankingGp = (int) (rankingGP * percent);
			rankingGp = (int) (rankingGp * playerRate);
			applyGloryPointRewards(reward, basicPoints, rankingGp, (int) (scores.gloryPoints() * scoreRate));
			int rankingCr = (int) (rankingCrucible * percent);
			rankingCr = (int) (rankingCr * playerRate);
			applyCrucibleRewards(reward, rankingCr, (int) (scores.cruciblePoints() * scoreRate));
			int rankingCo = (int) (rankingCourage * percent);
			rankingCo = (int) (rankingCo * playerRate);
			applyCourageRewards(reward, rankingCo, (int) (scores.couragePoints() * scoreRate));
			// 无限奖励沿用勇气档位。 / Infinity reuses the courage tier.
			int rankingCi = (int) (rankingCourage * percent);
			rankingCi = (int) (rankingCi * playerRate);
			applyInfinityRewards(reward, rankingCi, (int) (scores.infinityPoints() * scoreRate));
			if (instanceReward.canRewardOpportunityToken(reward)) {
				reward.setOpportunity(OPPORTUNITY_TOKEN_QUANTITY);
			}
		});
	}

	/**
	 * 按荣耀竞技场的名次印章档位结算奖励。
	 * Settles Arena of Glory rewards with its rank-based medal tiers.
	 */
	private void applyGloryRewards() {
		int totalPoints = instanceReward.getTotalPoints();
		int participants = instanceReward.getInstanceRewards().size();
		ScoreRewardPool scores = ScoreRewardPool.forParticipants(participants);
		forEachUnrewardedReward(totalPoints, (reward, context) -> {
			int rank = context.rank();
			RankRewardTiers ranking = GLORY_FORMULA.forRank(participants, rank);
			applyProportionalCoreRewards(reward, context, ranking, scores);
			switch (rank) {
				case 0:
					reward.setGloriousInsignia(1);
					reward.setMithrilMedal(5);
					break;
				case 1:
					reward.setGloriousInsignia(1);
					reward.setPlatinumMedal(3);
					break;
				case 2:
					reward.setPlatinumMedal(3);
					break;
				case 3:
					reward.setLifeSerum(1);
					break;
			}
		});
	}

	/**
	 * 按比例写入竞技场的欧比斯点数与荣耀点数。
	 * Writes the arena's proportional Abyss Points and Glory Points.
	 *
	 * @param reward 玩家奖励 / player reward
	 * @param context 结算输入 / settlement inputs
	 * @param ranking 排名档位 / ranking tiers
	 * @param scores 参与人数收益池 / participant score pool
	 */
	private static void applyProportionalCoreRewards(PvPArenaPlayerReward reward, RewardContext context,
		RankRewardTiers ranking, ScoreRewardPool scores) {
		float percent = context.percent();
		float playerRate = context.playerRate();
		float scoreRate = context.scoreRate();
		int basicPoints = (int) (BASE_REWARD_POINTS * percent);
		float rankingAp = ranking.abyssPoints() * percent;
		rankingAp *= playerRate;
		applyCoreRewards(reward, basicPoints, (int) rankingAp, (int) (scores.abyssPoints() * scoreRate));
		float rankingGp = ranking.gloryPoints() * percent * playerRate;
		applyGloryPointRewards(reward, basicPoints, (int) rankingGp, (int) (scores.gloryPoints() * scoreRate));
	}

	/**
	 * 按参与率和玩家倍率缩放浮点排名奖励。
	 * Scales a floating-point ranking reward by participation and the player multiplier.
	 *
	 * @param rankingPoints 排名奖励 / ranking reward
	 * @param percent 参与率 / participation ratio
	 * @param playerRate 玩家倍率 / player multiplier
	 * @return 缩放后的整数奖励 / scaled integer reward
	 */
	private static int scaleFloatingRanking(float rankingPoints, float percent, float playerRate) {
		rankingPoints *= percent;
		rankingPoints *= playerRate;
		return (int) rankingPoints;
	}

	/**
	 * 按名次折扣计算一项排名奖励，第一名保留全额。
	 * Applies the rank discount to one ranking reward, keeping the full amount for rank zero.
	 *
	 * @param totalRanking 全额排名奖励 / full ranking reward
	 * @param rank 名次 / rank
	 * @param generalRate 名次折扣率 / rank discount rate
	 * @return 折扣后的排名奖励 / discounted ranking reward
	 */
	private static float taperedRanking(float totalRanking, int rank, float generalRate) {
		return rank > 0 ? totalRanking - totalRanking * generalRate : totalRanking;
	}

	/**
	 * 写入欧比斯点数的三段结果。
	 * Writes the three Abyss Point results.
	 *
	 * @param reward 玩家奖励 / player reward
	 * @param basicAp 基础欧比斯点数 / basic Abyss Points
	 * @param rankingAp 名次欧比斯点数 / ranking Abyss Points
	 * @param scoreAp 得分欧比斯点数 / score Abyss Points
	 */
	private static void applyCoreRewards(PvPArenaPlayerReward reward, int basicAp, int rankingAp, int scoreAp) {
		reward.setBasicAP(basicAp);
		reward.setRankingAP(rankingAp);
		reward.setScoreAP(scoreAp);
	}

	/**
	 * 写入荣耀点数的三段结果，荣耀点按十分之一折算。
	 * Writes the three Glory Point results, scaled to one tenth.
	 *
	 * @param reward 玩家奖励 / player reward
	 * @param basicGp 基础荣耀点数 / basic Glory Points
	 * @param rankingGp 名次荣耀点数 / ranking Glory Points
	 * @param scoreGp 得分荣耀点数 / score Glory Points
	 */
	private static void applyGloryPointRewards(PvPArenaPlayerReward reward, int basicGp, int rankingGp, int scoreGp) {
		reward.setBasicGP((int) (basicGp * 0.1f));
		reward.setRankingGP((int) (rankingGp * 0.1f));
		reward.setScoreGP((int) (scoreGp * 0.1f));
	}

	/**
	 * 写入坩埚奖励，基础值恒为零。
	 * Writes the crucible rewards, whose basic value is always zero.
	 *
	 * @param reward 玩家奖励 / player reward
	 * @param rankingCrucible 名次坩埚 / ranking crucible
	 * @param scoreCrucible 得分坩埚 / score crucible
	 */
	private static void applyCrucibleRewards(PvPArenaPlayerReward reward, int rankingCrucible, int scoreCrucible) {
		reward.setBasicCrucible(0);
		reward.setRankingCrucible(rankingCrucible);
		reward.setScoreCrucible(scoreCrucible);
	}

	/**
	 * 写入勇气奖励，基础值恒为零。
	 * Writes the courage rewards, whose basic value is always zero.
	 *
	 * @param reward 玩家奖励 / player reward
	 * @param rankingCourage 名次勇气 / ranking courage
	 * @param scoreCourage 得分勇气 / score courage
	 */
	private static void applyCourageRewards(PvPArenaPlayerReward reward, int rankingCourage, int scoreCourage) {
		reward.setBasicCourage(0);
		reward.setRankingCourage(rankingCourage);
		reward.setScoreCourage(scoreCourage);
	}

	/**
	 * 写入无限奖励，基础值恒为零。
	 * Writes the infinity rewards, whose basic value is always zero.
	 *
	 * @param reward 玩家奖励 / player reward
	 * @param rankingInfinity 名次无限 / ranking infinity
	 * @param scoreInfinity 得分无限 / score infinity
	 */
	private static void applyInfinityRewards(PvPArenaPlayerReward reward, int rankingInfinity, int scoreInfinity) {
		reward.setBasicInfinity(0);
		reward.setRankingInfinity(rankingInfinity);
		reward.setScoreInfinity(scoreInfinity);
	}

	/**
	 * 按得分顺序遍历尚未领取奖励的玩家。
	 * Iterates over players who have not claimed their reward yet.
	 *
	 * @param totalPoints 全场总得分 / total instance score
	 * @param action 对每名玩家的结算动作 / settlement action for each player
	 */
	private void forEachUnrewardedReward(int totalPoints, BiConsumer<PvPArenaPlayerReward, RewardContext> action) {
		for (PvPArenaPlayerReward reward : instanceReward.getInstanceRewards()) {
			if (reward.isRewarded()) {
				continue;
			}
			float playerRate = 1;
			Player player = instance.getPlayer(reward.getOwner());
			if (player != null) {
				playerRate = rewardRate(player);
			}
			int score = reward.getScorePoints();
			float scoreRate = (float) score / (float) totalPoints;
			RewardContext context = new RewardContext(instanceReward.getRank(score), reward.getParticipation(),
				playerRate, scoreRate);
			action.accept(reward, context);
		}
	}

	/**
	 * 一名玩家的结算输入。
	 * Settlement inputs for one player.
	 *
	 * @param rank 名次 / rank
	 * @param percent 参与率 / participation ratio
	 * @param playerRate 玩家奖励倍率 / player reward multiplier
	 * @param scoreRate 得分占比 / score share
	 */
	private record RewardContext(int rank, float percent, float playerRate, float scoreRate) {
	}

	/** 按人数计算的满额积分池。 / Full score pools calculated from the participant count. */
	private record ScoreRewardPool(float abyssPoints, float gloryPoints, float cruciblePoints,
		float couragePoints, float infinityPoints) {

		private static ScoreRewardPool forParticipants(int participants) {
			float pointPool = (1.0f * participants) * BASE_REWARD_POINTS;
			float resourcePool = (RESOURCE_SCORE_RATIO * participants) * BASE_REWARD_POINTS;
			return new ScoreRewardPool(pointPool, pointPool, resourcePool, resourcePool, resourcePool);
		}
	}

	/** 排名竞技场的奖励公式参数。 / Reward formula parameters for a ranked arena. */
	private record RankedArenaFormula(int participantLimit, float abyssPoints, float gloryPoints,
		float cruciblePoints, float couragePoints, float infinityPoints, float generalRateStep) {

		private RankRewardTiers forRank(int participants, int rank) {
			float participantDiscount = participants > 1
				? PARTICIPANT_RANK_DISCOUNT * (participantLimit - participants) : 0;
			float generalRate = RANK_DISCOUNT_BASE + rank * generalRateStep;
			float abyssTotal = abyssPoints - abyssPoints * participantDiscount;
			float gloryTotal = gloryPoints - gloryPoints * participantDiscount;
			float crucibleTotal = cruciblePoints - cruciblePoints * participantDiscount;
			float courageTotal = couragePoints - couragePoints * participantDiscount;
			float infinityTotal = infinityPoints - infinityPoints * participantDiscount;
			return new RankRewardTiers(taperedRanking(abyssTotal, rank, generalRate),
				taperedRanking(gloryTotal, rank, generalRate), taperedRanking(crucibleTotal, rank, generalRate),
				taperedRanking(courageTotal, rank, generalRate), taperedRanking(infinityTotal, rank, generalRate));
		}
	}

	/**
	 * 参与人数折扣和名次折扣后的各项排名奖励。
	 * Ranking rewards after participant-count and rank discounts.
	 */
	private record RankRewardTiers(float abyssPoints, float gloryPoints, float cruciblePoints,
		float couragePoints, float infinityPoints) {
	}

	/**
	 * 处理 reward。
	 * Handle reward.
	 */

	protected void reward() {
		applyRewards();
		for (Player player : instance.getPlayersInside()) {
			if (PlayerActions.isAlreadyDead(player)) {
				PlayerReviveService.duelRevive(player);
			}
			PvPArenaPlayerReward reward = getPlayerReward(player.getObjectId());
			if (!reward.isRewarded()) {
				reward.setRewarded();
				// <欧比斯点数> / <Abyss Points>
				AbyssPointsService.addAp(player, reward.getBasicAP() + reward.getRankingAP() + reward.getScoreAP());
				// <荣耀点数> / <Glory Points>
				AbyssPointsService.addGp(player, reward.getBasicGP() + reward.getRankingGP() + reward.getScoreGP());
				int courage = reward.getBasicCourage() + reward.getRankingCourage() + reward.getScoreCourage();
				if (courage != 0) {
					ItemService.addItem(player, 186000137, courage);
				}
				int crucible = reward.getBasicCrucible() + reward.getRankingCrucible() + reward.getScoreCrucible();
				if (crucible != 0) {
					ItemService.addItem(player, 186000130, crucible);
				}
				int opportunity = reward.getOpportunity();
				if (opportunity != 0) {
					ItemService.addItem(player, 186000165, opportunity);
				}
				int gloryTicket = reward.getGloryTicket();
				if (gloryTicket != 0) {
					ItemService.addItem(player, 186000185, gloryTicket);
				}
				int mithrilMedal = reward.getMithrilMedal();
				if (mithrilMedal != 0) {
					ItemService.addItem(player, 186000147, mithrilMedal);
				}
				int platinumMedal = reward.getPlatinumMedal();
				if (platinumMedal != 0) {
					ItemService.addItem(player, 186000096, platinumMedal);
				}
				int gloriousInsignia = reward.getGloriousInsignia();
				if (gloriousInsignia != 0) {
					ItemService.addItem(player, 182213259, gloriousInsignia);
				}
				int lifeSerum = reward.getLifeSerum();
				if (lifeSerum != 0) {
					ItemService.addItem(player, 162000077, lifeSerum);
				}
				int infinity = reward.getBasicInfinity() + reward.getRankingInfinity() + reward.getScoreInfinity();
				if (infinity != 0) {
					ItemService.addItem(player, 186000442, infinity);
				}
			}
		}
		finishReward(false);
	}
	/**
	 * 返回 npc。
	 * Return the npc.
	 * @param x X 坐标 / X
	 * @param y Y 坐标 / Y
	 * @param z Z 坐标 / Z
	 * result
	 */

	protected Npc getNpc(float x, float y, float z) {
		if (!isInstanceDestroyed) {
			for (Npc npc : instance.getNpcs()) {
				SpawnTemplate st = npc.getSpawn();
				if (st.getX() == x && st.getY() == y && st.getZ() == z) {
					return npc;
				}
			}
		}
		return null;
	}

	/**
	 * 玩家对 NPC 使用物品完成时处理。
	 * Handle item-use finish on an NPC.
	 * 玩家 / player
	 * npc
	 */
	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		switch(npc.getNpcId()) {
			case 701169: //Plaza Flame Thrower.
			    despawnNpc(npc);
				spawn(702405, 1798.8951f, 1727.2413f, 302.81836f, (byte) 62);
				spawn(702405, 1808.9938f, 1703.7997f, 302.73233f, (byte) 74);
			break;
			case 701170: //Plaza Flame Thrower.
			    despawnNpc(npc);
				spawn(702405, 1848.1892f, 1689.1056f, 302.74982f, (byte) 92);
				spawn(702405, 1871.4725f, 1699.5228f, 303.0393f, (byte) 104);
			break;
			case 701171: //Plaza Flame Thrower.
			    despawnNpc(npc);
				spawn(702405, 1886.8333f, 1738.3987f, 302.5374f, (byte) 3);
				spawn(702405, 1876.5596f, 1761.9902f, 302.6582f, (byte) 14);
			break;
			case 701172: //Plaza Flame Thrower.
			    despawnNpc(npc);
				spawn(702405, 1837.242f, 1776.3717f, 302.7615f, (byte) 32);
				spawn(702405, 1814.1249f, 1766.2068f, 302.61606f, (byte) 43);
			break;
			case 207102: //Recovery Relics.
				player.getLifeStats().increaseHp(SM_ATTACK_STATUS.TYPE.HP, 10000);
				player.getLifeStats().increaseMp(SM_ATTACK_STATUS.TYPE.MP, 10000);
			break;
			case 218784:
			case 218785:
			case 218786:
			case 218787:
			case 218788:
			case 218789:
            case 218791:
			case 218792:
			case 218793:
			case 218794:
			case 218795:
				if (player.getInventory().isFull()) {
					sendMsgByRace(1390149, Race.PC_ALL, 0);
				} switch (Rnd.get(1, 11)) {
					case 1:
					    ItemService.addItem(player, 186000030, 1); //Gold Medal.
					break;
					case 2:
					    ItemService.addItem(player, 186000031, 1); //Silver Medal.
					break;
					case 3:
					    ItemService.addItem(player, 186000096, 1); //Platinum Medal.
					break;
					case 4:
					    ItemService.addItem(player, 186000130, 5); //Crucible Insignia.
					break;
					case 5:
					    ItemService.addItem(player, 186000137, 5); //Courage Insignia.
					break;
					case 6:
					    ItemService.addItem(player, 186000147, 1); //Mithril Medal.
					break;
					case 7:
					    ItemService.addItem(player, 186000165, 5); //Opportunity Token.
					break;
					case 8:
					    ItemService.addItem(player, 186000242, 1); //Ceramium Medal.
					break;
					case 9:
					    ItemService.addItem(player, 186000442, 5); //Valor Insignia.
					break;
					case 10:
					    ItemService.addItem(player, 182213259, 5); //Glorious Insignia.
					break;
					case 11:
					    ItemService.addItem(player, 186000454, 5); //Spinel Medal.
					break;
				}
				despawnNpc(npc);
			break;
		}
		applyItemUseReward(player, npc);
	}
}
