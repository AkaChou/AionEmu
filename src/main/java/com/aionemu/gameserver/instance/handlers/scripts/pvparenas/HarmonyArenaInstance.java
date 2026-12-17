package com.aionemu.gameserver.instance.handlers.scripts.pvparenas;

import java.util.Objects;

import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.instancereward.HarmonyArenaReward;
import com.aionemu.gameserver.model.instance.playerreward.HarmonyGroupReward;
import com.aionemu.gameserver.model.instance.playerreward.PvPArenaPlayerReward;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.services.abyss.AbyssPointsService;
import com.aionemu.gameserver.services.item.ItemService;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 合作竞技场副本事件处理器。
 * Instance event handler for Harmony Arena.
 *
 * @author Encom
 */
public class HarmonyArenaInstance extends AbstractPvPArenaInstance<HarmonyArenaReward> {
	private static final int KILL_BONUS = 1000;
	private static final int DEATH_FINE = -150;
	private static final int GROUP_SCORE_SECTION = 10;
	private static final int ENEMY_GROUP_SECTION = 3;
	private static final int GROUP_SUMMARY_SECTION = 6;
	private static final int GROUP_STATE_SECTION = 4;
	private static final int END_SCORE_SECTION = 5;
	private static final int ROUND_SCORE_SECTION = 2;
	private static final int BASE_REWARD_POINTS = 100;
	private static final float SCORE_POOL = 300;
	private static final float GLORY_POINT_SCALE = 0.1f;
	private static final int COURAGE_INSIGNIA_ITEM_ID = 186000137;
	private static final int GLORY_TICKET_ITEM_ID = 186000185;
	private static final int INFINITY_INSIGNIA_ITEM_ID = 186000442;

	public HarmonyArenaInstance() {
		killBonus = KILL_BONUS;
		deathFine = DEATH_FINE;
	}

	@Override
	protected HarmonyArenaReward createArenaReward() {
		return new HarmonyArenaReward(mapId, instanceId, instance);
	}

	@Override
	protected void sendEntryPacket(Player player) {
		Integer object = player.getObjectId();
		HarmonyGroupReward group = instanceReward.getHarmonyGroupReward(object);
		if (group == null) {
			return;
		}
		instance.doOnAllPlayers(opponent -> {
			if (!group.containPlayer(opponent.getObjectId())) {
				PacketSendUtility.sendPacket(opponent,
					new SM_INSTANCE_SCORE(GROUP_SCORE_SECTION, getTime(), getInstanceReward(), object));
				PacketSendUtility.sendPacket(player, new SM_INSTANCE_SCORE(GROUP_SCORE_SECTION, getTime(),
					getInstanceReward(), opponent.getObjectId()));
				PacketSendUtility.sendPacket(opponent,
					new SM_INSTANCE_SCORE(ENEMY_GROUP_SECTION, getTime(), getInstanceReward(), object));
			} else {
				PacketSendUtility.sendPacket(opponent,
					new SM_INSTANCE_SCORE(GROUP_SCORE_SECTION, getTime(), getInstanceReward(), opponent.getObjectId()));
				if (!Objects.equals(object, opponent.getObjectId())) {
					PacketSendUtility.sendPacket(opponent,
						new SM_INSTANCE_SCORE(ENEMY_GROUP_SECTION, getTime(), getInstanceReward(), object));
				}
			}
		});
		PacketSendUtility.sendPacket(player,
			new SM_INSTANCE_SCORE(GROUP_SUMMARY_SECTION, getTime(), getInstanceReward(), null));
		sendScorePacket(GROUP_STATE_SECTION, object);
	}

	@Override
	protected void sendArenaScore() {
		sendScorePacket(GROUP_SCORE_SECTION, null);
		sendScorePacket(ROUND_SCORE_SECTION, null);
	}

	@Override
	protected void sendArenaEnd() {
		sendScorePacket(END_SCORE_SECTION, null);
	}

	@Override
	protected void changeZoneFor(Player player) {
		instanceReward.portToPosition(player);
		sendScorePacket(GROUP_STATE_SECTION, player.getObjectId());
	}

	@Override
	protected void afterPlayerArenaDeath(Player player) {
		sendScorePacket(GROUP_STATE_SECTION, player.getObjectId());
	}

	@Override
	protected void recordPvpKill(Player winner) {
		instanceReward.getHarmonyGroupReward(winner.getObjectId()).addPvPKillToPlayer();
	}

	@Override
	protected int penalizePlayerVictim(Integer objectId) {
		HarmonyGroupReward victimGroup = instanceReward.getHarmonyGroupReward(objectId);
		victimGroup.addPoints(deathFine);
		int rank = instanceReward.getRank(victimGroup.getPoints());
		sendScorePacket(GROUP_SCORE_SECTION, objectId);
		return rank;
	}

	@Override
	protected void awardDamager(Integer objectId, int points) {
		instanceReward.getHarmonyGroupReward(objectId).addPoints(points);
		sendScorePacket(GROUP_SCORE_SECTION, objectId);
	}

	@Override
	protected boolean canAwardItemUse(Player player) {
		return super.canAwardItemUse(player)
			&& instanceReward.getHarmonyGroupReward(player.getObjectId()) != null;
	}

	@Override
	protected void awardItemUsePoints(Player player, Npc npc, int points) {
		Integer object = player.getObjectId();
		instanceReward.getHarmonyGroupReward(object).addPoints(points);
		sendSystemMsg(player, npc, points);
		sendScorePacket(GROUP_SCORE_SECTION, object);
	}

	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		applyItemUseReward(player, npc);
	}

	@Override
	protected PvPArenaPlayerReward playerReward(Integer objectId) {
		return instanceReward.getPlayerReward(objectId);
	}

	@Override
	protected int getNpcBonus(int npcId) {
		return switch (npcId) {
			case 207102, 207116, 243678 -> // Roaming Volcanic Petrahulk.
				400;
			case 207099 -> 200;
			case 243679 -> // Heated Negotiator Grangvolkan.
				100;
			case 219328, 243680 -> // Lurking Fangwing.
				50;
			default -> 0;
		};
	}

	private int getTime() {
		return instanceReward.getTime();
	}

	private void sendScorePacket(int section, Integer objectId) {
		instanceReward.sendPacket(section, objectId);
	}

	/**
	 * 玩家登录到该副本时处理。
	 * Handle a player logging into this instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogin(Player player) {
		sendEntryPacket(player);
	}

	/**
	 * 结算队伍排名并发放奖励，随后清理 NPC 并安排离场。
	 * Settles group rankings, grants rewards, removes NPCs and schedules departure.
	 */
	@Override
	protected void reward() {
		settleHarmonyGroups();
		if (instanceReward.canRewarded()) {
			for (Player player : instance.getPlayersInside()) {
				HarmonyGroupReward group = instanceReward.getHarmonyGroupReward(player.getObjectId());
				float playerRate = player.getRates().getGloryRewardRate();
				// <欧比斯点数> / <Abyss Points>
				AbyssPointsService.addAp(player,
					group.getBasicAP() + group.getRankingAP() + (int) (group.getScoreAP() * playerRate));
				// <荣耀点数> / <Glory Points>
				AbyssPointsService.addGp(player,
					group.getBasicGP() + group.getRankingGP() + (int) (group.getScoreGP() * playerRate));
				int courage = group.getBasicCourage() + group.getRankingCourage()
					+ (int) (group.getScoreCourage() * playerRate);
				if (courage != 0) {
					ItemService.addItem(player, COURAGE_INSIGNIA_ITEM_ID, courage);
				}
				int gloryTicket = group.getGloryTicket();
				if (gloryTicket != 0) {
					ItemService.addItem(player, GLORY_TICKET_ITEM_ID, gloryTicket);
				}
				int infinity = group.getBasicInfinity() + group.getRankingInfinity()
					+ (int) (group.getScoreInfinity() * playerRate);
				if (infinity != 0) {
					ItemService.addItem(player, INFINITY_INSIGNIA_ITEM_ID, infinity);
				}
			}
		}
		finishReward(true);
	}

	/**
	 * 按队伍名次结算三座协作竞技场的协作点数。
	 * Settles the cooperation points of all three Harmony arenas by group rank.
	 */
	private void settleHarmonyGroups() {
		int totalPoints = instanceReward.getTotalPoints();
		for (HarmonyGroupReward group : instanceReward.getGroups()) {
			int score = group.getPoints();
			int rank = instanceReward.getRank(score);
			float percent = group.getParticipation();
			float scoreRate = (float) score / (float) totalPoints;
			int rankingAP = 0;
			int rankingGP = 0;
			int rankingCourage = 0;
			int rankingInfinity = 0;
			switch (rank) {
				case 0:
					rankingAP = 681;
					rankingGP = 481;
					rankingCourage = 49;
					rankingInfinity = 49;
					group.setGloryTicket(1);
					break;
				case 1:
					rankingAP = 487;
					rankingGP = 287;
					rankingCourage = 20;
					rankingInfinity = 20;
					break;
				case 2:
					rankingAP = 251;
					rankingGP = 151;
					rankingCourage = 1;
					rankingInfinity = 1;
					break;
			}
			int basicAP = (int) (BASE_REWARD_POINTS * percent);
			int adjustedRankingAP = (int) (rankingAP * percent);
			int scoreAP = (int) (SCORE_POOL * scoreRate);
			int basicGP = (int) (BASE_REWARD_POINTS * percent);
			int adjustedRankingGP = (int) (rankingGP * percent);
			int scoreGP = (int) (SCORE_POOL * scoreRate);
			group.setBasicAP(basicAP);
			group.setRankingAP(adjustedRankingAP);
			group.setScoreAP(scoreAP);
			group.setBasicGP((int) (basicGP * GLORY_POINT_SCALE));
			group.setRankingGP((int) (adjustedRankingGP * GLORY_POINT_SCALE));
			group.setScoreGP((int) (scoreGP * GLORY_POINT_SCALE));
			group.setBasicCourage(0);
			group.setRankingCourage((int) (rankingCourage * percent));
			group.setScoreCourage((int) (SCORE_POOL * scoreRate));
			group.setBasicInfinity(0);
			group.setRankingInfinity((int) (rankingInfinity * percent));
			group.setScoreInfinity((int) (SCORE_POOL * scoreRate));
		}
	}
}
