package com.aionemu.gameserver.network.aion.serverpackets;


import com.aionemu.boot.i18n.I18n;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.instancereward.*;
import com.aionemu.gameserver.model.instance.playerreward.*;
import com.aionemu.gameserver.network.aion.AionConnection;
import com.aionemu.gameserver.network.aion.AionServerPacket;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;

/**
 * 向客户端同步各类副本/战场计分板、奖励与玩家状态的服务端包。
 * Server packet synchronizing instance/battlefield scoreboard, rewards, and player state to the client.
 */
@SuppressWarnings("rawtypes")
@Slf4j
public class SM_INSTANCE_SCORE extends AionServerPacket {

	private static final int BATTLEFIELD_TEAM_SLOTS = 12;
	private static final int BATTLEFIELD_ROSTER_SLOTS = 24;
	private static final int BATTLEFIELD_ROSTER_ROW_BYTES = 3 * Integer.BYTES;
	private static final int BATTLEFIELD_ROW_BYTES = 69;
	private static final int COURAGE_INSIGNIA = 186000137;
	private static final int INFINITY_INSIGNIA = 186000442;
	private static final int GLORY_TICKET = 186000185;

	private static final int CERAMIUM_MEDAL = 186000242;
	private static final int EMPTY_PRIMARY_REWARD_WORDS = 5;
	private static final int EMPTY_SECONDARY_REWARD_WORDS = 3;
	private static final int STATUS_WITH_RACE = 3;
	private static final int STATUS_WITHOUT_RACE = 4;

	private static final Map<Integer, ScoreWriter> MAP_WRITERS = mapWriters();

	private int type;
	private final int mapId;
	private int instanceTime;
	private final InstanceScoreType instanceScoreType;
	private final InstanceReward instanceReward;
	private List<Player> players;
	private Integer object;
	private int playerStatus = 0;
	private int playerRaceId = 0;
	private Player player;
	private Player opponent;

	/**
	 * 按类型同步计分，并附带目标对象、玩家状态与种族。
	 * Syncs score by type with target object, player status, and race.
	 *
	 * @param type           同步类型 / sync type
	 * @param instanceTime   副本剩余/经过时间 / instance time
	 * @param instanceReward 副本奖励上下文 / instance reward context
	 *                       related object id
	 *                       player status
	 *                       player race id
	 */
	public SM_INSTANCE_SCORE(int type, int instanceTime, InstanceReward instanceReward, Integer object,
							 int playerStatus, int playerRaceId) {
		this.mapId = instanceReward.getMapId();
		this.type = type;
		this.instanceTime = instanceTime;
		this.instanceReward = instanceReward;
		this.object = object;
		this.playerStatus = playerStatus;
		this.playerRaceId = playerRaceId;
		instanceScoreType = instanceReward.getInstanceScoreType();
	}

	/**
	 * 按类型同步计分，并附带目标对象。
	 * Syncs score by type with a target object.
	 *
	 * @param type           同步类型 / sync type
	 * @param instanceTime   副本剩余/经过时间 / instance time
	 * @param instanceReward 副本奖励上下文 / instance reward context
	 *                       related object id
	 */
	public SM_INSTANCE_SCORE(int type, int instanceTime, InstanceReward instanceReward, Integer object) {
		this.mapId = instanceReward.getMapId();
		this.type = type;
		this.instanceTime = instanceTime;
		this.instanceReward = instanceReward;
		this.object = object;
		instanceScoreType = instanceReward.getInstanceScoreType();
	}

	/**
	 * 按玩家列表同步整场计分板。
	 * Syncs the full scoreboard for a player list.
	 *
	 * @param instanceTime   副本剩余/经过时间 / instance time
	 * @param instanceReward 副本奖励上下文 / instance reward context
	 *                       player list
	 */
	public SM_INSTANCE_SCORE(int instanceTime, InstanceReward instanceReward, List<Player> players) {
		this.mapId = instanceReward.getMapId();
		this.instanceTime = instanceTime;
		this.instanceReward = instanceReward;
		this.players = players;
		instanceScoreType = instanceReward.getInstanceScoreType();
	}

	/**
	 * 按类型与玩家列表同步计分（兼容重载，{@code tis} 未使用）。
	 * Syncs score by type and player list (compat overload; {@code tis} unused).
	 *
	 * @param type           同步类型 / sync type
	 * @param instanceTime   副本剩余/经过时间 / instance time
	 * @param instanceReward 副本奖励上下文 / instance reward context
	 *                       player list
	 * @param tis            未使用的兼容参数 / unused compatibility flag
	 */
	public SM_INSTANCE_SCORE(int type, int instanceTime, InstanceReward instanceReward, List<Player> players,
							 boolean tis) {
		this.mapId = instanceReward.getMapId();
		this.type = type;
		this.instanceTime = instanceTime;
		this.instanceReward = instanceReward;
		this.players = players;
		instanceScoreType = instanceReward.getInstanceScoreType();
	}

	/**
	 * 使用显式计分类型同步副本奖励。
	 * Syncs instance reward with an explicit score type.
	 *
	 * @param instanceReward 副本奖励上下文 / instance reward context
	 *                       score type
	 */
	public SM_INSTANCE_SCORE(InstanceReward instanceReward, InstanceScoreType instanceScoreType) {
		this.mapId = instanceReward.getMapId();
		this.instanceReward = instanceReward;
		this.instanceScoreType = instanceScoreType;
	}

	/**
	 * 使用奖励自带的计分类型同步。
	 * Syncs using the score type carried by the reward.
	 *
	 * @param instanceReward 副本奖励上下文 / instance reward context
	 */
	public SM_INSTANCE_SCORE(InstanceReward instanceReward) {
		this.mapId = instanceReward.getMapId();
		this.instanceReward = instanceReward;
		this.instanceScoreType = instanceReward.getInstanceScoreType();
	}

	/**
	 * 按类型同步指定玩家的计分信息。
	 * Syncs score info for a specific player by type.
	 *
	 * @param type           同步类型 / sync type
	 *                       target player
	 * @param instanceTime   副本剩余/经过时间 / instance time
	 * @param instanceReward 副本奖励上下文 / instance reward context
	 */
	public SM_INSTANCE_SCORE(int type, Player player, int instanceTime, InstanceReward instanceReward) {
		this.mapId = instanceReward.getMapId();
		this.type = type;
		this.player = player;
		this.instanceTime = instanceTime;
		this.instanceReward = instanceReward;
		instanceScoreType = instanceReward.getInstanceScoreType();
	}

	/**
	 * 按类型同步玩家与对手的计分信息（如 1v1 场景）。
	 * Syncs score info for a player and opponent by type (e.g. 1v1).
	 *
	 * @param type           同步类型 / sync type
	 *                       target player
	 *                       opponent player
	 * @param instanceTime   副本剩余/经过时间 / instance time
	 * @param instanceReward 副本奖励上下文 / instance reward context
	 */
	public SM_INSTANCE_SCORE(int type, Player player, Player opponent, int instanceTime,
							 InstanceReward instanceReward) {
		this.mapId = instanceReward.getMapId();
		this.type = type;
		this.player = player;
		this.opponent = opponent;
		this.instanceTime = instanceTime;
		this.instanceReward = instanceReward;
		instanceScoreType = instanceReward.getInstanceScoreType();
	}

	@Override
	protected void writeImpl(AionConnection con) {
		Integer ownerObject = con.getActivePlayer().getObjectId();
		writeD(mapId);
		writeD(instanceTime);
		writeD(instanceScoreType.getId());
		ScoreWriter writer = MAP_WRITERS.get(mapId);
		if (writer != null) {
			writer.write(this, ownerObject);
		}
	}

	private void useOwnerIfUnspecified(Integer ownerObject) {
		if (object == null) {
			object = ownerObject;
		}
	}

	/** 按地图选择计分包的写入格式。 / Selects the scoreboard layout for a map. */
	@FunctionalInterface
	private interface ScoreWriter {
		void write(SM_INSTANCE_SCORE packet, Integer owner);
	}

	private static Map<Integer, ScoreWriter> mapWriters() {
		Map<Integer, ScoreWriter> writers = new HashMap<>();
		register(writers, (packet, owner) -> packet.new ArenaScoreWriter().writeHarmonyArena(owner),
			300450000, 300570000, 301100000);
		register(writers, (packet, _) -> packet.new DredgionScoreWriter().writeDredgion(),
			300110000, 300210000, 300440000, 301650000);
		register(writers, (packet, owner) -> packet.new BattlefieldScoreWriter().writeKamarBattlefield(owner),
			301120000);
		register(writers, (packet, owner) -> packet.new BattlefieldScoreWriter().writeEngulfedOphidanBridge(owner),
			301210000, 301670000);
		register(writers, (packet, owner) -> packet.new BattlefieldScoreWriter().writeIronWallWarfront(owner),
			301220000);
		register(writers, (packet, owner) -> packet.new BattlefieldScoreWriter().writeIdgelDome(owner),
			301310000);
		register(writers, (packet, owner) -> packet.new BattlefieldScoreWriter().writeLandMark(owner),
			301680000);
		register(writers, (packet, owner) -> packet.new BattlefieldScoreWriter().writeEvergaleCanyon(owner),
			302350000);
		register(writers, (packet, _) -> packet.new InstanceRewardWriter().writeCrucible(),
			300300000, 300320000);
		register(writers, (packet, _) -> packet.new InstanceRewardWriter().writeDarkPoeta(),
			300040000);
		register(writers, (packet, _) -> packet.new InstanceRewardWriter().writeEternalBastion(),
			300540000);
		register(writers, (packet, _) -> packet.new InstanceRewardWriter().writeShugoEmperorVault(),
			301400000, 301590000);
		register(writers, (packet, _) -> packet.new InstanceRewardWriter().writeStonespearReach(),
			301500000);
		register(writers, (packet, _) -> packet.new InstanceRewardWriter().writeSealedArgentManor(),
			301510000);
		register(writers, (packet, _) -> packet.new InstanceRewardWriter().writeContaminatedUnderpath(),
			301630000);
		register(writers, (packet, _) -> packet.new InstanceRewardWriter().writeIDEventDef(),
			301631000, 301632000);
		register(writers, (packet, _) -> packet.new InstanceRewardWriter().writeSecretMunitionsFactory(),
			301640000);
		register(writers, (packet, _) -> packet.new InstanceRewardWriter().writeSmoldering(),
			302000000);
		register(writers, (packet, _) -> packet.new InstanceRewardWriter().writeFissureOfOblivion(),
			302100000, 302110000);
		register(writers, (packet, owner) -> packet.new ArenaScoreWriter().writePvPArena(owner),
			300350000, 300360000, 300420000, 300430000, 300550000);
		register(writers, (packet, _) -> packet.new ArenaScoreWriter().writeArenaOfTenacity(),
			302310000);
		register(writers, (packet, _) -> packet.new ArenaScoreWriter().writeHallOfTenacity(),
			302320000);
		return Map.copyOf(writers);
	}

	private static void register(Map<Integer, ScoreWriter> writers, ScoreWriter writer, int... mapIds) {
		for (int id : mapIds) {
			if (writers.putIfAbsent(id, writer) != null) {
				throw new IllegalStateException("Duplicate scoreboard layout for map " + id);
			}
		}
	}

	/** 竞技场 / Competitive arenas */
	private final class ArenaScoreWriter {
		private void writeHarmonyArena(Integer ownerObject) {
			HarmonyArenaReward harmonyArena = (HarmonyArenaReward) instanceReward;
			useOwnerIfUnspecified(ownerObject);
			HarmonyGroupReward harmonyGroupReward = harmonyArena.getHarmonyGroupReward(object);
			writeC(type);
			switch (type) {
				case 2:
					writeD(0);
					writeD(harmonyArena.getRound());
					break;
				case 3:
					writeD(harmonyGroupReward.getOwner());
					writeS(harmonyGroupReward.getAGPlayer(object).getName(), 52);
					writeD(harmonyGroupReward.getId());
					writeD(object);
					break;
				case 4:
					writeD(harmonyArena.getPlayerReward(object).getRemaningTime());
					writeD(0);
					writeD(0);
					writeD(object);
					break;
				case 5:
					writeD(harmonyGroupReward.getBasicAP());
					writeD(harmonyGroupReward.getBasicGP());
					writeD(harmonyGroupReward.getScoreAP());
					writeD(harmonyGroupReward.getScoreGP());
					writeD(harmonyGroupReward.getRankingAP());
					writeD(harmonyGroupReward.getRankingGP());
					writeD(COURAGE_INSIGNIA);
					writeD(harmonyGroupReward.getBasicCourage());
					writeD(harmonyGroupReward.getScoreCourage());
					writeD(harmonyGroupReward.getRankingCourage());
					writeD(INFINITY_INSIGNIA); // ë¬´í•œì�˜ í…œíŽ˜ë¥´ íœ˜ìž¥.
					writeD(harmonyGroupReward.getBasicInfinity());
					writeD(harmonyGroupReward.getScoreInfinity());
					writeD(harmonyGroupReward.getRankingInfinity());
					if (harmonyGroupReward.getGloryTicket() != 0) {
						writeD(GLORY_TICKET);
						writeD(harmonyGroupReward.getGloryTicket());
					} else {
						writeD(0);
						writeD(0);
					}
					writeD(0);
					writeD(0);
					writeD(0);
					writeD(0);
					writeD(0);
					writeD(0);
					writeD((int) harmonyGroupReward.getParticipation() * 100);
					writeD(harmonyGroupReward.getPoints());
					break;
				case 6:
					writeD(3);
					writeD(harmonyArena.getCapPoints());
					writeD(3);
					writeD(1);
					writeD(harmonyArena.getBuffId());
					writeD(2);
					writeD(0);
					writeD(harmonyArena.getRound());
					List<HarmonyGroupReward> groups = harmonyArena.getHarmonyGroupInside();
					writeC(groups.size());
					for (HarmonyGroupReward group : groups) {
						writeC(harmonyArena.getRank(group.getPoints()));
						writeD(group.getPvPKills());
						writeD(group.getPoints());
						writeD(group.getOwner());
						List<Player> members = harmonyArena.getPlayersInside(group);
						writeC(members.size());
						int i = 0;
						for (Player p : members) {
							PvPArenaPlayerReward rewardedPlayer = harmonyArena.getPlayerReward(p.getObjectId());
							writeD(0);
							writeD(rewardedPlayer.getRemaningTime());
							writeD(0);
							writeC(group.getOwner());
							writeC(i);
							writeH(0);
							writeS(p.getName(), 52);
							writeD(p.getObjectId());
							i++;
						}
					}
					break;
				case 10:
					writeC(harmonyArena.getRank(harmonyGroupReward.getPoints()));
					writeD(harmonyGroupReward.getPvPKills());
					writeD(harmonyGroupReward.getPoints());
					writeD(harmonyGroupReward.getOwner());
					break;
			}
		}

		private void writePvPArena(Integer ownerObject) {
			int playerCount = 0;
			PvPArenaReward arenaReward = (PvPArenaReward) instanceReward;
			PvPArenaPlayerReward rewardedPlayer = arenaReward.getPlayerReward(ownerObject);
			int rank, points;
			boolean isRewarded = arenaReward.isRewarded();
			for (Player player : players) {
				PvPArenaPlayerReward playerReward = arenaReward.getPlayerReward(player.getObjectId());
				points = playerReward.getPoints();
				rank = arenaReward.getRank(playerReward.getScorePoints());
				writeD(playerReward.getOwner());
				writeD(playerReward.getPvPKills());
				writeD(isRewarded ? points + playerReward.getTimeBonus() : points);
				writeD(0);
				writeC(0);
				writeC(player.getPlayerClass().getClassId());
				writeC(1);
				writeC(rank);
				writeD(playerReward.getRemaningTime());
				writeD(isRewarded ? playerReward.getTimeBonus() : 0);
				writeD(0);
				writeD(0);
				writeH(isRewarded ? (short) (playerReward.getParticipation() * 100) : 0);
				writeS(player.getName(), 54);
				playerCount++;
			}
			if (playerCount < 12) {
				writeB(new byte[92 * (12 - playerCount)]);
			}
			if (isRewarded && arenaReward.canRewarded() && rewardedPlayer != null) {
				writeD(rewardedPlayer.getBasicAP());
				writeD(rewardedPlayer.getBasicGP());
				writeD(rewardedPlayer.getRankingAP());
				writeD(rewardedPlayer.getRankingGP());
				writeD(rewardedPlayer.getScoreAP());
				writeD(rewardedPlayer.getScoreGP());
				if (mapId == 300550000) { // 荣耀竞技场 / Arena Of Glory.
					writeB(new byte[32]);
					if (rewardedPlayer.getMithrilMedal() != 0) {
						writeD(186000147); // Mithril Medal.
						writeD(rewardedPlayer.getMithrilMedal());
					} else if (rewardedPlayer.getPlatinumMedal() != 0) {
						writeD(186000096); // Platinum Medal.
						writeD(rewardedPlayer.getPlatinumMedal());
					} else if (rewardedPlayer.getLifeSerum() != 0) {
						writeD(162000077); // Fine Life Serum.
						writeD(rewardedPlayer.getLifeSerum());
					} else {
						writeD(0);
						writeD(0);
					}
					if (rewardedPlayer.getGloriousInsignia() != 0) {
						writeD(182213259); // Glorious Insignia.
						writeD(rewardedPlayer.getGloriousInsignia());
					} else {
						writeD(0);
						writeD(0);
					}
				} else {
					writeD(186000130); // Crucible Insignia.
					writeD(rewardedPlayer.getBasicCrucible());
					writeD(rewardedPlayer.getScoreCrucible());
					writeD(rewardedPlayer.getRankingCrucible());
					writeD(COURAGE_INSIGNIA); // Courage Insignia.
					writeD(rewardedPlayer.getBasicCourage());
					writeD(rewardedPlayer.getScoreCourage());
					writeD(rewardedPlayer.getRankingCourage());
					writeD(INFINITY_INSIGNIA); // ë¬´í•œì�˜ í…œíŽ˜ë¥´ íœ˜ìž¥.
					writeD(rewardedPlayer.getBasicInfinity());
					writeD(rewardedPlayer.getScoreInfinity());
					writeD(rewardedPlayer.getRankingInfinity());
					if (rewardedPlayer.getOpportunity() != 0) {
						writeD(186000165); // Opportunity Token.
						writeD(rewardedPlayer.getOpportunity());
					} else if (rewardedPlayer.getGloryTicket() != 0) {
						writeD(GLORY_TICKET); // Arena Of Glory Ticket.
						writeD(rewardedPlayer.getGloryTicket());
					} else {
						writeD(0);
						writeD(0);
					}
					writeD(0);
					writeD(0);
				}
			} else {
				writeB(new byte[60]);
			}
			writeD(arenaReward.getBuffId());
			writeD(0);
			writeD(arenaReward.getRound());
			writeD(arenaReward.getCapPoints());
			writeD(3);
			writeD(0);
		}

		private void writeArenaOfTenacity() {
			writeD(type);
			switch (type) {
				case 4:
				case 5:
					writeC(player.getHOTVSId()); // match side: 0 or 1
					writeC(0x0E);// unk static
					writeH(0x10);// unk static
					break;
				case 6:
					writeC(player.getHOTVSId()); // match side: 0 or 1
					writeC(0x0E);// unk static
					writeH(0x10);// unk static
					writeD(0);// this player win count

					writeC(opponent.getHOTVSId()); // opponent match side: 0 or 1
					writeC(0x0E);// unk static
					writeH(0x10);// unk static
					writeD(0);// this player win count
					break;
				case 11:
					writeD(1);// 未知 / unk
					writeD(opponent.getHOTMyOpponentObjId());// player objectId
					writeD(player.getObjectId());// opponent objectId
					break;
			}
		}

		private void writeHallOfTenacity() {
			HallOfTenacityReward hot = (HallOfTenacityReward) instanceReward;
			writeD(type);
			switch (type) {
				case 0: // Enter Hall Of Tenacity
					writeD(5); // 未知 / unk
					writeD(players.size());
					for (Player p : players) {
						writeD(p.getObjectId());
						writeS(p.getName() + " - ENCOM", 52);
						writeD(p.getPlayerClass().getClassId());
						writeH(p.getLevel());
						writeC(p.getHOTVSId()); // match side: 0 or 1
						writeC(0x0E);// unk static
						writeH(0x10);// unk static
						writeD(p.getHOTCoupleId()); // match slot: 0 to 15
						writeD(0);// 未知 / unk
						writeD(0);// 未知 / unk
						writeH(0);// 未知 / unk
						writeC(0);// 未知 / unk
						log.info(I18n.get("log.e3b9fa7335db", p.getName(), p.getHOTCoupleId(), p.getHOTVSId()));
					}
					break;
				case 9:// competition points
					for (Player p : players) {
						HallOfTenacityPlayerReward hotRewardedPlayer = hot.getPlayerReward(p.getObjectId());
						writeD(p.getObjectId());
						writeD(hotRewardedPlayer.getCompetitionPoint());
					}
					break;
			}
		}
	}

	/** 阵营战场 / Faction battlefields */
	private final class BattlefieldScoreWriter {
		private void writeKamarBattlefield(Integer ownerObject) {
			KamarBattlefieldReward kbr = (KamarBattlefieldReward) instanceReward;
			useOwnerIfUnspecified(ownerObject);
			KamarBattlefieldPlayerReward kbpr = kbr.getPlayerReward(object);
			writeC(type);
			switch (type) {
				case 2:
					writeD(0);
					writeD(kbr.getTime());
					break;
				case STATUS_WITH_RACE, STATUS_WITHOUT_RACE:
					writeBattlefieldStatus(10);
					break;
				case 5:
					writeD((int) kbpr.getParticipation());
					writeD(kbpr.getRewardExp());
					writeD(kbpr.getBonusExp());
					writeD(kbpr.getRewardAp());
					writeD(kbpr.getBonusAp());
					writeD(kbpr.getRewardGp());
					writeD(kbpr.getBonusGp());
					// 奖励。 / Reward.
					writeD(kbpr.getKamarRewardBox());
					writeQ(kbpr.getRewardCount());
					writeD(kbpr.getBrokenSpinel());
					writeQ(kbpr.getRewardCount());
					writeD(kbpr.getBonusReward());
					writeQ(kbpr.getRewardCount());
					writeD(kbpr.getBonusReward2());
					writeQ(kbpr.getRewardCount());
					writeD(kbpr.getAdditionalReward());
					writeQ(kbpr.getAdditionalRewardCount());
					writeC(1);
					break;
				case 6:
					writeBattlefieldRoster();
					writeC(0);
					writeD(kbr.getPvpKillsByRace(Race.ELYOS).intValue());
					writeD(kbr.getPointsByRace(Race.ELYOS).intValue());
					writeD(0);
					writeD((kbr.getInstanceScoreType() == InstanceScoreType.PREPARING ? 65535 : 1));
					writeC(0);
					writeD(kbr.getPvpKillsByRace(Race.ASMODIANS).intValue());
					writeD(kbr.getPointsByRace(Race.ASMODIANS).intValue());
					writeD(1);
					writeD((kbr.getInstanceScoreType() == InstanceScoreType.PREPARING ? 65535 : 1));
					break;
				case 7:
					writeBattlefieldTable(Race.ELYOS);
					writeBattlefieldTable(Race.ASMODIANS);
					break;
				case 8:
					writeD(object);
					break;
				case 10:
					writeC(0);
					writeD(kbr.getPvpKillsByRace(kbpr.getRace()).intValue());
					writeD(kbr.getPointsByRace(kbpr.getRace()).intValue());
					writeD(kbpr.getRace().getRaceId());
					writeD(object);
					break;
				case 11:
					int TeamScore = kbr.getPointsByRace(kbpr.getRace()).intValue();
					int OppositeTeamScore = kbr.getPointsByRace(kbpr.getRace()).intValue();
					writeC(0);
					writeD(kbr.getPvpKillsByRace(kbpr.getRace()).intValue());
					writeD(TeamScore);
					writeD(kbpr.getRace().getRaceId());
					writeD(TeamScore == OppositeTeamScore ? 65535 : 0);
					break;
			}
		}

		private void writeEngulfedOphidanBridge(Integer ownerObject) {
			EngulfedOphidanBridgeReward eobr = (EngulfedOphidanBridgeReward) instanceReward;
			useOwnerIfUnspecified(ownerObject);
			EngulfedOphidanBridgePlayerReward eobpr = eobr.getPlayerReward(object);
			writeC(type);
			switch (type) {
				case 2:
					writeD(0);
					for (Player player : players) {
						switch (player.getWorldId()) {
							case 301210000: // Engulfed Ophidan Bridge 4.7
								writeD(eobr.getTime());
								break;
							case 301670000: // Ophidan Warpath 5.1
								writeD(eobr.getTime2());
								break;
						}
					}
					break;
				case STATUS_WITH_RACE, STATUS_WITHOUT_RACE:
					writeBattlefieldStatus(11);
					break;
				case 5:
					writeD((int) eobpr.getParticipation());
					writeD(eobpr.getRewardExp());
					writeD(eobpr.getBonusExp());
					writeD(eobpr.getRewardAp());
					writeD(eobpr.getBonusAp());
					writeD(eobpr.getRewardGp());
					writeD(eobpr.getBonusGp());
					// 奖励。 / Reward.
					writeD(eobpr.getOphidanVictoryBox());
					writeQ(eobpr.getRewardCount());
					writeD(eobpr.getBrokenSpinel());
					writeQ(eobpr.getRewardCount());
					writeD(eobpr.getBonusReward());
					writeQ(eobpr.getRewardCount());
					writeD(eobpr.getBonusReward2());
					writeQ(eobpr.getRewardCount());
					writeD(eobpr.getAdditionalReward());
					writeQ(eobpr.getAdditionalRewardCount());
					writeC(1);
					break;
				case 6:
					writeBattlefieldRoster();
					writeC(0);
					writeD(eobr.getPvpKillsByRace(Race.ELYOS).intValue());
					writeD(eobr.getPointsByRace(Race.ELYOS).intValue());
					writeD(0);
					writeD((eobr.getInstanceScoreType() == InstanceScoreType.PREPARING ? 65535 : 1));
					writeC(0);
					writeD(eobr.getPvpKillsByRace(Race.ASMODIANS).intValue());
					writeD(eobr.getPointsByRace(Race.ASMODIANS).intValue());
					writeD(1);
					writeD((eobr.getInstanceScoreType() == InstanceScoreType.PREPARING ? 65535 : 1));
					break;
				case 7:
					writeBattlefieldTable(Race.ELYOS);
					writeBattlefieldTable(Race.ASMODIANS);
					break;
				case 8:
					writeD(object);
					break;
				case 10:
					writeC(0);
					writeD(eobr.getPvpKillsByRace(eobpr.getRace()).intValue());
					writeD(eobr.getPointsByRace(eobpr.getRace()).intValue());
					writeD(eobpr.getRace().getRaceId());
					writeD(object);
					break;
				case 11:
					int TeamScore2 = eobr.getPointsByRace(eobpr.getRace()).intValue();
					int OppositeTeamScore2 = eobr.getPointsByRace(eobpr.getRace()).intValue();
					writeC(0);
					writeD(eobr.getPvpKillsByRace(eobpr.getRace()).intValue());
					writeD(TeamScore2);
					writeD(eobpr.getRace().getRaceId());
					writeD(TeamScore2 == OppositeTeamScore2 ? 65535 : 0);
					break;
			}
		}

		private void writeIronWallWarfront(Integer ownerObject) {
			IronWallWarfrontReward iwwr = (IronWallWarfrontReward) instanceReward;
			useOwnerIfUnspecified(ownerObject);
			IronWallWarfrontPlayerReward iwwpr = iwwr.getPlayerReward(object);
			writeC(type);
			switch (type) {
				case 2:
					writeD(0);
					writeD(iwwr.getTime());
					break;
				case STATUS_WITH_RACE, STATUS_WITHOUT_RACE:
					writeBattlefieldStatus(12);
					break;
				case 5:
					writeD((int) iwwpr.getParticipation());
					writeD(iwwpr.getRewardExp());
					writeD(iwwpr.getBonusExp());
					writeD(iwwpr.getRewardAp());
					writeD(iwwpr.getBonusAp());
					writeD(iwwpr.getRewardGp());
					writeD(iwwpr.getBonusGp());
					// 奖励。 / Reward.
					writeD(iwwpr.getMedalBundle());
					writeQ(iwwpr.getRewardCount());
					writeD(iwwpr.getBrokenSpinel());
					writeQ(iwwpr.getRewardCount());
					writeD(iwwpr.getBonusReward());
					writeQ(iwwpr.getRewardCount());
					writeD(iwwpr.getBonusReward2());
					writeQ(iwwpr.getRewardCount());
					writeD(iwwpr.getAdditionalReward());
					writeQ(iwwpr.getAdditionalRewardCount());
					writeC(1);
					break;
				case 6:
					writeBattlefieldRoster();
					writeC(0);
					writeD(iwwr.getPvpKillsByRace(Race.ELYOS).intValue());
					writeD(iwwr.getPointsByRace(Race.ELYOS).intValue());
					writeD(0);
					writeD((iwwr.getInstanceScoreType() == InstanceScoreType.PREPARING ? 65535 : 1));
					writeC(0);
					writeD(iwwr.getPvpKillsByRace(Race.ASMODIANS).intValue());
					writeD(iwwr.getPointsByRace(Race.ASMODIANS).intValue());
					writeD(1);
					writeD((iwwr.getInstanceScoreType() == InstanceScoreType.PREPARING ? 65535 : 1));
					break;
				case 7:
					writeBattlefieldTable(Race.ELYOS);
					writeBattlefieldTable(Race.ASMODIANS);
					break;
				case 8:
					writeD(object);
					break;
				case 10:
					writeC(0);
					writeD(iwwr.getPvpKillsByRace(iwwpr.getRace()).intValue());
					writeD(iwwr.getPointsByRace(iwwpr.getRace()).intValue());
					writeD(iwwpr.getRace().getRaceId());
					writeD(object);
					break;
				case 11:
					int TeamScore3 = iwwr.getPointsByRace(iwwpr.getRace()).intValue();
					int OppositeTeamScore3 = iwwr.getPointsByRace(iwwpr.getRace()).intValue();
					writeC(0);
					writeD(iwwr.getPvpKillsByRace(iwwpr.getRace()).intValue());
					writeD(TeamScore3);
					writeD(iwwpr.getRace().getRaceId());
					writeD(TeamScore3 == OppositeTeamScore3 ? 65535 : 0);
					break;
			}
		}

		private void writeIdgelDome(Integer ownerObject) {
			IdgelDomeReward idr = (IdgelDomeReward) instanceReward;
			useOwnerIfUnspecified(ownerObject);
			IdgelDomePlayerReward idpr = idr.getPlayerReward(object);
			writeC(type);
			switch (type) {
				case 2:
					writeD(0);
					writeD(idr.getTime());
					break;
				case STATUS_WITH_RACE, STATUS_WITHOUT_RACE:
					writeBattlefieldStatus(15);
					break;
				case 5:
					writeD((int) idpr.getParticipation());
					writeD(idpr.getRewardExp());
					writeD(idpr.getBonusExp());
					writeD(idpr.getRewardAp());
					writeD(idpr.getBonusAp());
					writeD(idpr.getRewardGp());
					writeD(idpr.getBonusGp());
					// 奖励。 / Reward.
					writeD(idpr.getIdgelDomeBox());
					writeQ(idpr.getRewardCount());
					writeD(idpr.getBloodMark());
					writeQ(idpr.getRewardCount());
					writeD(idpr.getBonusReward());
					writeQ(idpr.getRewardCount());
					writeD(idpr.getBonusReward2());
					writeQ(idpr.getRewardCount());
					writeD(idpr.getAdditionalReward());
					writeQ(idpr.getAdditionalRewardCount());
					writeC(1);
					break;
				case 6:
					writeBattlefieldRoster();
					writeC(0);
					writeD(idr.getPvpKillsByRace(Race.ELYOS).intValue());
					writeD(idr.getPointsByRace(Race.ELYOS).intValue());
					writeD(0);
					writeD((idr.getInstanceScoreType() == InstanceScoreType.PREPARING ? 65535 : 1));
					writeC(0);
					writeD(idr.getPvpKillsByRace(Race.ASMODIANS).intValue());
					writeD(idr.getPointsByRace(Race.ASMODIANS).intValue());
					writeD(1);
					writeD((idr.getInstanceScoreType() == InstanceScoreType.PREPARING ? 65535 : 1));
					break;
				case 7:
					writeBattlefieldTable(Race.ELYOS);
					writeBattlefieldTable(Race.ASMODIANS);
					break;
				case 8:
					writeD(object);
					break;
				case 10:
					writeC(0);
					writeD(idr.getPvpKillsByRace(idpr.getRace()).intValue());
					writeD(idr.getPointsByRace(idpr.getRace()).intValue());
					writeD(idpr.getRace().getRaceId());
					writeD(object);
					break;
				case 11:
					int TeamScore4 = idr.getPointsByRace(idpr.getRace()).intValue();
					int OppositeTeamScore4 = idr.getPointsByRace(idpr.getRace()).intValue();
					writeC(0);
					writeD(idr.getPvpKillsByRace(idpr.getRace()).intValue());
					writeD(TeamScore4);
					writeD(idpr.getRace().getRaceId());
					writeD(TeamScore4 == OppositeTeamScore4 ? 65535 : 0);
					break;
			}
		}

		private void writeLandMark(Integer ownerObject) {
			LandMarkReward lmr = (LandMarkReward) instanceReward;
			useOwnerIfUnspecified(ownerObject);
			LandMarkPlayerReward lmpr = lmr.getPlayerReward(object);
			writeC(type);
			switch (type) {
				case 2:
					writeD(0);
					writeD(lmr.getTime());
					break;
				case STATUS_WITH_RACE, STATUS_WITHOUT_RACE:
					writeBattlefieldStatus(15);
					break;
				case 5:
					writeD((int) lmpr.getParticipation());
					writeD(lmpr.getRewardExp());
					writeD(lmpr.getBonusExp());
					writeD(lmpr.getRewardAp());
					writeD(lmpr.getBonusAp());
					writeD(lmpr.getRewardGp());
					writeD(lmpr.getBonusGp());
					// 奖励。 / Reward.
					writeD(lmpr.getLandMarkBox());
					writeQ(lmpr.getRewardCount());
					writeD(lmpr.getBrokenSpinel());
					writeQ(lmpr.getRewardCount());
					writeD(lmpr.getBonusReward());
					writeQ(lmpr.getRewardCount());
					writeD(lmpr.getBonusReward2());
					writeQ(lmpr.getRewardCount());
					writeD(lmpr.getAdditionalReward());
					writeQ(lmpr.getAdditionalRewardCount());
					writeC(1);
					break;
				case 6:
					writeBattlefieldRoster();
					writeC(0);
					writeD(lmr.getPvpKillsByRace(Race.ELYOS).intValue());
					writeD(lmr.getPointsByRace(Race.ELYOS).intValue());
					writeD(0);
					writeD((lmr.getInstanceScoreType() == InstanceScoreType.PREPARING ? 65535 : 1));
					writeC(0);
					writeD(lmr.getPvpKillsByRace(Race.ASMODIANS).intValue());
					writeD(lmr.getPointsByRace(Race.ASMODIANS).intValue());
					writeD(1);
					writeD((lmr.getInstanceScoreType() == InstanceScoreType.PREPARING ? 65535 : 1));
					break;
				case 7:
					writeBattlefieldTable(Race.ELYOS);
					writeBattlefieldTable(Race.ASMODIANS);
					break;
				case 8:
					writeD(object);
					break;
				case 10:
					writeC(0);
					writeD(lmr.getPvpKillsByRace(lmpr.getRace()).intValue());
					writeD(lmr.getPointsByRace(lmpr.getRace()).intValue());
					writeD(lmpr.getRace().getRaceId());
					writeD(object);
					break;
				case 11:
					int TeamScore5 = lmr.getPointsByRace(lmpr.getRace()).intValue();
					int OppositeTeamScore5 = lmr.getPointsByRace(lmpr.getRace()).intValue();
					writeC(0);
					writeD(lmr.getPvpKillsByRace(lmpr.getRace()).intValue());
					writeD(TeamScore5);
					writeD(lmpr.getRace().getRaceId());
					writeD(TeamScore5 == OppositeTeamScore5 ? 65535 : 0);
					break;
			}
		}

		private void writeEvergaleCanyon(Integer ownerObject) {
			EvergaleCanyonReward ecr = (EvergaleCanyonReward) instanceReward;
			useOwnerIfUnspecified(ownerObject);
			EvergaleCanyonPlayerReward ecpr = ecr.getPlayerReward(object);
			writeC(type);
			switch (type) {
				case 2:
					writeD(0);
					writeD(ecr.getTime());
					break;
				case STATUS_WITH_RACE, STATUS_WITHOUT_RACE:
					writeBattlefieldStatus(10);
					break;
				case 5:
					writeD((int) ecpr.getParticipation());
					writeD(ecpr.getRewardExp());
					writeD(ecpr.getBonusExp());
					writeD(ecpr.getRewardAp());
					writeD(ecpr.getBonusAp());
					writeD(ecpr.getRewardGp());
					writeD(ecpr.getBonusGp());
					// 奖励。 / Reward.
					writeD(ecpr.getCoinIdEternityWar01());
					writeQ(ecpr.getRewardCount());
					writeD(ecpr.getBrokenSpinel());
					writeQ(ecpr.getRewardCount());
					writeD(ecpr.getCashMinionContract01());
					writeQ(ecpr.getRewardCount());
					writeD(ecpr.getIDEternityWarStigma());
					writeQ(ecpr.getRewardCount());
					writeC(1);
					break;
				case 6:
					writeBattlefieldRoster();
					writeC(0);
					writeD(ecr.getPvpKillsByRace(Race.ELYOS).intValue());
					writeD(ecr.getPointsByRace(Race.ELYOS).intValue());
					writeD(0);
					writeD((ecr.getInstanceScoreType() == InstanceScoreType.PREPARING ? 65535 : 1));
					writeC(0);
					writeD(ecr.getPvpKillsByRace(Race.ASMODIANS).intValue());
					writeD(ecr.getPointsByRace(Race.ASMODIANS).intValue());
					writeD(1);
					writeD((ecr.getInstanceScoreType() == InstanceScoreType.PREPARING ? 65535 : 1));
					break;
				case 7:
					writeBattlefieldTable(Race.ELYOS);
					writeBattlefieldTable(Race.ASMODIANS);
					break;
				case 8:
					writeD(object);
					break;
				case 10:
					writeC(0);
					writeD(ecr.getPvpKillsByRace(ecpr.getRace()).intValue());
					writeD(ecr.getPointsByRace(ecpr.getRace()).intValue());
					writeD(ecpr.getRace().getRaceId());
					writeD(object);
					break;
				case 11:
					int TeamScore6 = ecr.getPointsByRace(ecpr.getRace()).intValue();
					int OppositeTeamScore6 = ecr.getPointsByRace(ecpr.getRace()).intValue();
					writeC(0);
					writeD(ecr.getPvpKillsByRace(ecpr.getRace()).intValue());
					writeD(TeamScore6);
					writeD(ecpr.getRace().getRaceId());
					writeD(TeamScore6 == OppositeTeamScore6 ? 65535 : 0);
					break;
			}
		}

		private void writeBattlefieldStatus(int battlefieldId) {
			writeD(battlefieldId);
			writeD(playerStatus);
			writeD(object);
			if (type == STATUS_WITH_RACE) {
				writeD(playerRaceId);
			}
		}

		private void writeBattlefieldRoster() {
			writeD(100);
			writeBattlefieldMembers(Race.ELYOS);
			writeBattlefieldMembers(Race.ASMODIANS);
		}

		private void writeBattlefieldMembers(Race race) {
			int count = 0;
			for (Player member : players) {
				if (member.getRace() == race) {
					writeD(15);
					writeD(member.getLifeStats().isAlreadyDead() ? 60 : 0);
					writeD(member.getObjectId());
					count++;
				}
			}
			if (count < BATTLEFIELD_ROSTER_SLOTS) {
				writeB(new byte[BATTLEFIELD_ROSTER_ROW_BYTES * (BATTLEFIELD_ROSTER_SLOTS - count)]);
			}
		}

		private void writeBattlefieldTable(Race race) {
			int count = 0;
			for (Player player : players) {
				if (!race.equals(player.getRace())) {
					continue;
				}
				InstancePlayerReward reward = instanceReward.getPlayerReward(player.getObjectId());
				writeD(player.getObjectId());
				writeC(player.getPlayerClass().getClassId());
				writeC(player.getAbyssRank().getRank().getId());
				writeC(0);
				writeH(0);
				writeD(reward.getPvPKills());
				writeD(reward.getPoints());
				writeS(player.getName(), 52);
				count++;
			}
			if (count < BATTLEFIELD_TEAM_SLOTS) {
				writeB(new byte[BATTLEFIELD_ROW_BYTES * (BATTLEFIELD_TEAM_SLOTS - count)]);
			}
			writeB(new byte[BATTLEFIELD_ROW_BYTES * BATTLEFIELD_TEAM_SLOTS]);
		}
	}

	/** 德雷得奇安 / Dredgion */
	private final class DredgionScoreWriter {
		private void writeDredgion() {
			fillTableWithGroup(Race.ELYOS);
			fillTableWithGroup(Race.ASMODIANS);
			DredgionReward dredgionReward = (DredgionReward) instanceReward;
			int elyosScore = dredgionReward.getPointsByRace(Race.ELYOS).intValue();
			int asmosScore = dredgionReward.getPointsByRace(Race.ASMODIANS).intValue();
			writeD(instanceScoreType.isEndProgress() ? (asmosScore > elyosScore ? 1 : 0) : 255);
			writeD(elyosScore);
			writeD(asmosScore);
			writeH(0);
			for (DredgionReward.DredgionRooms dredgionRoom : dredgionReward.getDredgionRooms()) {
				writeC(dredgionRoom.getState());
			}
		}

		private void fillTableWithGroup(Race race) {
			int count = 0;
			DredgionReward dredgionReward = (DredgionReward) instanceReward;
			for (Player player : players) {
				if (!race.equals(player.getRace())) {
					continue;
				}
				InstancePlayerReward playerReward = dredgionReward.getPlayerReward(player.getObjectId());
				DredgionPlayerReward dpr = (DredgionPlayerReward) playerReward;
				writeD(playerReward.getOwner());
				writeD(player.getAbyssRank().getRank().getId());
				writeD(dpr.getPvPKills());
				writeD(dpr.getMonsterKills());
				writeD(dpr.getZoneCaptured());
				writeD(dpr.getPoints());
				if (instanceScoreType.isEndProgress()) {
					boolean winner = race.equals(dredgionReward.getWinningRace());
					writeD((winner ? dredgionReward.getWinnerPoints() : dredgionReward.getLooserPoints())
						+ (int) (dpr.getPoints() * 1.6f));
					writeD((winner ? dredgionReward.getWinnerPoints() : dredgionReward.getLooserPoints()));
				} else {
					writeB(new byte[8]);
				}
				writeC(player.getPlayerClass().getClassId());
				writeC(0);
				writeS(player.getName(), 54);
				count++;
			}
			if (count < 6) {
				writeB(new byte[88 * (6 - count)]);
			}
		}
	}

	/** 副本积分与个人奖励 / Instance scores and player rewards */
	private final class InstanceRewardWriter {
		@SuppressWarnings("unchecked")
		private void writeCrucible() {
			int playerCount = 0;
			for (CruciblePlayerReward playerReward : (List<CruciblePlayerReward>) instanceReward
				.getInstanceRewards()) {
				writeD(playerReward.getOwner());
				writeD(playerReward.getPoints());
				writeD(instanceScoreType.isEndProgress() ? 3 : 1);
				writeD(playerReward.getInsignia());
				playerCount++;
			}
			if (playerCount < 6) {
				writeB(new byte[16 * (6 - playerCount)]);
			}
		}

		private void writeRankedScore(RankedInstanceReward<?> reward) {
			writeD(reward.getPoints());
			writeD(reward.getNpcKills());
			writeD(0);
			writeD(reward.getRank());
			writeD(0);
		}

		private void writeRankedRewardHeader(RankedInstanceReward<?> reward, AbyssPointPlayerReward playerReward) {
			writeRankedScore(reward);
			writeD(playerReward.getScoreAP());
			writeZeroWords(3);
		}

		private void writeZeroWords(int count) {
			for (int i = 0; i < count; i++) {
				writeD(0);
			}
		}

		private void writeBonusItem(boolean eligible, int itemId, IntSupplier quantity, int emptyWords) {
			if (eligible) {
				writeD(itemId);
				writeD(quantity.getAsInt());
			} else {
				writeZeroWords(emptyWords);
			}
		}

		private void writeDarkPoeta() {
			DarkPoetaReward dpr = (DarkPoetaReward) instanceReward;
			writeD(dpr.getPoints());
			writeD(dpr.getNpcKills());
			writeD(dpr.getGatherCollections());
			writeD(dpr.getRank());
		}

		@SuppressWarnings("unchecked")
		private void writeEternalBastion() {
			for (EternalBastionPlayerReward playerReward : (List<EternalBastionPlayerReward>) instanceReward
				.getInstanceRewards()) {
				EternalBastionReward etr = (EternalBastionReward) instanceReward;
				writeRankedRewardHeader(etr, playerReward);
				if (etr.getPoints() >= EternalBastionReward.RANK_B_POINTS) {
					writeD(188052595); // High Grade Material Box.
					writeD(playerReward.getHighGradeMaterialBox());
					writeD(CERAMIUM_MEDAL);
					writeD(playerReward.getCeramium());
					writeD(188052598); // Low Grade Material Support Bundle.
				} else {
					writeZeroWords(EMPTY_PRIMARY_REWARD_WORDS);
				}
				if (etr.getPoints() >= EternalBastionReward.RANK_S_POINTS) {
					writeD(188052594); // Highest Grade Material Box.
					writeD(playerReward.getHighestGradeMaterialBox());
					writeD(CERAMIUM_MEDAL);
					writeD(playerReward.getCeramium());
					writeD(188052596); // Highest Grade Material Support Bundle.
				} else {
					writeZeroWords(EMPTY_SECONDARY_REWARD_WORDS);
				}
			}
		}

		@SuppressWarnings("unchecked")
		private void writeShugoEmperorVault() {
			for (ShugoEmperorVaultPlayerReward playerReward : (List<ShugoEmperorVaultPlayerReward>) instanceReward
				.getInstanceRewards()) {
				ShugoEmperorVaultReward sevr = (ShugoEmperorVaultReward) instanceReward;
				writeRankedScore(sevr);
				writeD(0);
				writeD(instanceScoreType.isEndProgress() ? playerReward.getRustedVaultKey() : 0);
				writeD(instanceScoreType.isEndProgress() ? playerReward.getRustedVaultKey() : 0);
				writeZeroWords(5);
			}
		}

		@SuppressWarnings("unchecked")
		private void writeStonespearReach() {
			int stoneSpearCount = ((List<StonespearReachPlayerReward>) instanceReward.getInstanceRewards()).size();
			for (int i = 0; i < stoneSpearCount; i++) {
				StonespearReachReward srr = (StonespearReachReward) instanceReward;
				writeD(srr.getPoints());
				writeD(srr.getNpcKills());
				writeD(srr.getRank());
			}
		}

		@SuppressWarnings("unchecked")
		private void writeSealedArgentManor() {
			for (SealedArgentManorPlayerReward playerReward : (List<SealedArgentManorPlayerReward>) instanceReward
				.getInstanceRewards()) {
				SealedArgentManorReward samr = (SealedArgentManorReward) instanceReward;
				writeRankedRewardHeader(samr, playerReward);
				if (samr.getPoints() >= SealedArgentManorReward.RANK_A_POINTS) {
					writeD(188054115); // Argent Manor Box.
					writeD(playerReward.getArgentManorBox());
					writeD(188054116); // Lesser Argent Manor Box.
				} else {
					writeZeroWords(EMPTY_PRIMARY_REWARD_WORDS);
				}
				writeBonusItem(samr.getPoints() >= SealedArgentManorReward.RANK_S_POINTS, 188054114,
					playerReward::getGreaterArgentManorBox, EMPTY_SECONDARY_REWARD_WORDS);
			}
		}

		@SuppressWarnings("unchecked")
		private void writeContaminatedUnderpath() {
			for (ContaminatedUnderpathPlayerReward playerReward : (List<ContaminatedUnderpathPlayerReward>) instanceReward
				.getInstanceRewards()) {
				ContaminatedUnderpathReward cur = (ContaminatedUnderpathReward) instanceReward;
				writeRankedRewardHeader(cur, playerReward);
				if (cur.getPoints() >= ContaminatedUnderpathReward.MIN_REWARD_POINTS) {
					writeD(188057960); // 真端 b_bonus_item1 / Retail b_bonus_item1.
					writeD(playerReward.getContaminatedUnderpathSpecialPouch());
					writeD(188055599); // Contaminated Highest Reward Bundle.
				} else {
					writeZeroWords(EMPTY_PRIMARY_REWARD_WORDS);
				}
				writeBonusItem(cur.getPoints() >= ContaminatedUnderpathReward.RANK_S_POINTS, 188055598,
					playerReward::getContaminatedPremiumRewardBundle, EMPTY_SECONDARY_REWARD_WORDS);
			}
		}

		@SuppressWarnings("unchecked")
		private void writeIDEventDef() {
			for (IDEventDefPlayerReward playerReward : (List<IDEventDefPlayerReward>) instanceReward
				.getInstanceRewards()) {
				IDEventDefReward def = (IDEventDefReward) instanceReward;
				writeRankedRewardHeader(def, playerReward);
				writeBonusItem(def.getPoints() >= IDEventDefReward.RANK_A_POINTS, 188054115,
					playerReward::getWrapCashIDEventDefLiveARank, EMPTY_PRIMARY_REWARD_WORDS);
				writeBonusItem(def.getPoints() >= IDEventDefReward.RANK_S_POINTS, 188058265,
					playerReward::getWrapCashIDEventDefLiveSRank, EMPTY_SECONDARY_REWARD_WORDS);
			}
		}

		@SuppressWarnings("unchecked")
		private void writeSecretMunitionsFactory() {
			for (SecretMunitionsFactoryPlayerReward playerReward : (List<SecretMunitionsFactoryPlayerReward>) instanceReward
				.getInstanceRewards()) {
				SecretMunitionsFactoryReward smfr = (SecretMunitionsFactoryReward) instanceReward;
				writeRankedRewardHeader(smfr, playerReward);
				if (smfr.getPoints() >= SecretMunitionsFactoryReward.MIN_REWARD_POINTS) {
					writeD(188055648); // Mechaturerk's Special Treasure Box.
					writeD(playerReward.getMechaturerkSpecialTreasureBox());
					writeD(188055647); // Mechaturerk's Normal Treasure Chest.
				} else {
					writeZeroWords(EMPTY_PRIMARY_REWARD_WORDS);
				}
				writeBonusItem(smfr.getPoints() >= SecretMunitionsFactoryReward.MIN_REWARD_POINTS, 188055475,
					playerReward::getMechaturerkSecretBox, EMPTY_SECONDARY_REWARD_WORDS);
			}
		}

		@SuppressWarnings("unchecked")
		private void writeSmoldering() {
			for (SmolderingPlayerReward playerReward : (List<SmolderingPlayerReward>) instanceReward
				.getInstanceRewards()) {
				SmolderingReward sr = (SmolderingReward) instanceReward;
				writeRankedScore(sr);
				writeD(0);
				writeD(instanceScoreType.isEndProgress() ? playerReward.getSmolderingKey() : 0);
				writeD(instanceScoreType.isEndProgress() ? playerReward.getSmolderingKey() : 0);
				writeZeroWords(5);
			}
		}

		@SuppressWarnings("unchecked")
		private void writeFissureOfOblivion() {
			for (FissureOfOblivionPlayerReward playerReward : (List<FissureOfOblivionPlayerReward>) instanceReward
				.getInstanceRewards()) {
				FissureOfOblivionReward oblivion = (FissureOfOblivionReward) instanceReward;
				writeRankedScore(oblivion);
				writeD(0);
				writeD(instanceScoreType.isEndProgress() ? 186000448 : 0);
				writeD(instanceScoreType.isEndProgress() ? playerReward.getFrozenMarbleOfMemory() : 0);
				writeZeroWords(5);
			}
		}
	}
}
