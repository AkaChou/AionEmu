package com.aionemu.gameserver.ai.rvr;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.World;

/**
 * RvR 两阵营探索区域旗帜共用的入侵公告、防御据点生成和旗帜删除流程。
 * Shared invasion announcements, redoubt spawning and flag deletion flow for both RvR exploration-area flags.
 */
@AIName("battlefield_trigger_asmodians, battlefield_trigger_elyos")
public class ExplorationAreaFlagAI2 extends ActionItemNpcAI2 {

	private static final int DEFENSE_COUNTDOWN_START_MILLIS = 0;
	private static final int DEFENSE_COUNTDOWN_FIVE_MINUTES_MILLIS = 300_000;
	private static final int DEFENSE_COUNTDOWN_ONE_MINUTE_MILLIS = 540_000;
	private static final int DEFENSE_ESTABLISHED_MILLIS = 600_000;
	private static final int REDOUBT_KEY_GROUP_OFFSET = 10;
	private static final List<Redoubt> REDOUBTS = List.of(
		new Redoubt(1, 1, List.of(
			new Spawn(240579, 1306.3539f, 1028.4309f, 319.90192f, (byte) 73),
			new Spawn(240580, 1303.2139f, 1032.4003f, 320.0f, (byte) 72),
			new Spawn(240582, 1303.6835f, 1029.6238f, 319.875f, (byte) 72))),
		new Redoubt(1, 2, List.of(
			new Spawn(240579, 1256.9261f, 983.4426f, 322.21515f, (byte) 13),
			new Spawn(240580, 1259.6881f, 979.1361f, 322.125f, (byte) 11),
			new Spawn(240582, 1260.0139f, 982.2795f, 322.12415f, (byte) 11))),
		new Redoubt(1, 3, List.of(
			new Spawn(240579, 1267.1093f, 1046.0477f, 323.378f, (byte) 101),
			new Spawn(240580, 1262.8469f, 1042.9991f, 323.375f, (byte) 101),
			new Spawn(240582, 1266.0925f, 1042.848f, 323.375f, (byte) 101))),
		new Redoubt(2, 1, List.of(
			new Spawn(240579, 1709.2223f, 875.2744f, 305.75f, (byte) 104),
			new Spawn(240580, 1705.511f, 871.7817f, 305.75f, (byte) 104),
			new Spawn(240582, 1708.9626f, 871.6489f, 305.75f, (byte) 104))),
		new Redoubt(2, 2, List.of(
			new Spawn(240579, 1734.1124f, 795.29175f, 309.25f, (byte) 33),
			new Spawn(240580, 1739.11f, 796.21246f, 309.25f, (byte) 33),
			new Spawn(240582, 1736.1868f, 797.2706f, 309.25f, (byte) 33))),
		new Redoubt(2, 3, List.of(
			new Spawn(240579, 1755.028f, 870.1109f, 307.125f, (byte) 79),
			new Spawn(240580, 1750.5299f, 873.45874f, 307.125f, (byte) 77),
			new Spawn(240582, 1751.6447f, 870.323f, 307.125f, (byte) 77))),
		new Redoubt(3, 1, List.of(
			new Spawn(240579, 1478.3773f, 1786.3193f, 315.16492f, (byte) 12),
			new Spawn(240580, 1481.5193f, 1781.7296f, 315.125f, (byte) 11),
			new Spawn(240582, 1481.911f, 1785.4368f, 315.125f, (byte) 11))),
		new Redoubt(3, 2, List.of(
			new Spawn(240579, 1530.3748f, 1783.4668f, 313.375f, (byte) 36),
			new Spawn(240580, 1535.2054f, 1785.2559f, 313.375f, (byte) 36),
			new Spawn(240582, 1532.2056f, 1786.3596f, 313.375f, (byte) 36))),
		new Redoubt(3, 3, List.of(
			new Spawn(240579, 1543.5227f, 1832.787f, 316.31534f, (byte) 77),
			new Spawn(240580, 1539.5873f, 1835.9158f, 316.48947f, (byte) 77),
			new Spawn(240582, 1540.3894f, 1833.0126f, 316.25f, (byte) 77))),
		new Redoubt(4, 1, List.of(
			new Spawn(240579, 1890.5361f, 1453.3826f, 291.5f, (byte) 100),
			new Spawn(240580, 1886.4353f, 1450.7627f, 291.5f, (byte) 100),
			new Spawn(240582, 1889.5486f, 1450.518f, 291.5f, (byte) 100))),
		new Redoubt(4, 2, List.of(
			new Spawn(240579, 1934.3427f, 1447.1375f, 291.25f, (byte) 73),
			new Spawn(240580, 1930.9955f, 1450.9803f, 291.375f, (byte) 73),
			new Spawn(240582, 1931.2223f, 1447.8662f, 291.375f, (byte) 73))),
		new Redoubt(4, 3, List.of(
			new Spawn(240579, 1912.2007f, 1386.4188f, 295.875f, (byte) 67),
			new Spawn(240580, 1910.654f, 1390.4042f, 295.875f, (byte) 67),
			new Spawn(240582, 1909.7693f, 1387.8267f, 295.875f, (byte) 67))));
	private static final Map<Integer, FlagAction> ASMODIAN_FLAGS = Map.ofEntries(
		Map.entry(805854, new FlagAction(805855, 1279.7623f, 2054.3877f, 182.72609f, 215, null)),
		Map.entry(805924, new FlagAction(805925, 1265.1541f, 2072.4131f, 184.76331f, 211, null)),
		Map.entry(805932, new FlagAction(805933, 1291.6405f, 2098.4895f, 185.14610f, 131, null)),
		Map.entry(805856, new FlagAction(805857, 1767.1818f, 2499.2625f, 212.46266f, 881, null)),
		Map.entry(805926, new FlagAction(805927, 1789.3649f, 2473.3726f, 213.40018f, 860, null)),
		Map.entry(805934, new FlagAction(805935, 1764.2432f, 2447.4143f, 213.45287f, 874, null)),
		Map.entry(805858, new FlagAction(805859, 1525.2533f, 1594.7480f, 202.64267f, 1143, null)),
		Map.entry(805928, new FlagAction(805929, 1550.8925f, 1570.4790f, 201.36314f, 1145, null)),
		Map.entry(805936, new FlagAction(805937, 1553.7285f, 1615.7953f, 203.65607f, 890, null)),
		Map.entry(805860, new FlagAction(805861, 1971.6879f, 1701.5045f, 224.99850f, 220, null)),
		Map.entry(805930, new FlagAction(805931, 2026.8665f, 1712.7850f, 227.54637f, 107, null)),
		Map.entry(805938, new FlagAction(805939, 1962.8475f, 1737.5066f, 224.86259f, 216, null)));
	private static final Map<Integer, FlagAction> ELYOS_FLAGS = Map.ofEntries(
		Map.entry(805889, new FlagAction(805890, 1308.3436f, 1031.3064f, 320.10107f, 625, 11)),
		Map.entry(805940, new FlagAction(805941, 1256.1188f, 980.66156f, 322.22174f, 500, 12)),
		Map.entry(805948, new FlagAction(805949, 1264.2919f, 1046.5237f, 323.42804f, 579, 13)),
		Map.entry(805891, new FlagAction(805892, 1706.7684f, 875.67474f, 305.81323f, 1846, 21)),
		Map.entry(805942, new FlagAction(805943, 1736.994f, 792.06250f, 309.298130f, 2276, 22)),
		Map.entry(805950, new FlagAction(805951, 1755.5957f, 872.9082f, 307.162750f, 494, 23)),
		Map.entry(805893, new FlagAction(805894, 1477.2379f, 1783.2937f, 315.10504f, 696, 31)),
		Map.entry(805944, new FlagAction(805945, 1533.2758f, 1782.7814f, 313.42178f, 353, 32)),
		Map.entry(805952, new FlagAction(805953, 1542.8401f, 1835.7413f, 316.32877f, 47, 33)),
		Map.entry(805895, new FlagAction(805896, 1887.7408f, 1454.496f, 291.563420f, 425, 41)),
		Map.entry(805946, new FlagAction(805947, 1934.3413f, 1449.7533f, 291.42267f, 427, 42)),
		Map.entry(805954, new FlagAction(805955, 1913.5474f, 1388.1427f, 295.92883f, 466, 43)));
	private static final Map<Integer, List<Spawn>> REDOUBT_SPAWNS = buildRedoubtSpawns();

	@Override
	protected void handleDialogStart(Player player) {
		super.handleDialogStart(player);
	}

	@Override
	protected void handleUseItemFinish(Player player) {
		FlagAction flag = resolveFlag();
		if (flag == null) {
			AI2Actions.deleteOwner(this);
			return;
		}
		announceF6Invasion();
		if (flag.redoubtId() != null) {
			for (Spawn spawn : REDOUBT_SPAWNS.get(flag.redoubtId())) {
				spawn(spawn.npcId(), spawn.x(), spawn.y(), spawn.z(), spawn.heading());
			}
		}
		spawn(flag.spawnedNpcId(), flag.x(), flag.y(), flag.z(), (byte) 0, flag.entityId());
		AI2Actions.deleteOwner(this);
	}

	private FlagAction resolveFlag() {
		FlagAction flag = ASMODIAN_FLAGS.get(getNpcId());
		return flag != null ? flag : ELYOS_FLAGS.get(getNpcId());
	}

	private void announceF6Invasion() {
		World.getInstance().doOnAllPlayers(player -> {
			PacketSendUtility.playerSendPacketTime(player,
				SM_SYSTEM_MESSAGE.STR_MSG_F6_Invasion_3rd_Bonus_01, DEFENSE_COUNTDOWN_START_MILLIS);
			PacketSendUtility.playerSendPacketTime(player,
				SM_SYSTEM_MESSAGE.STR_MSG_F6_Invasion_3rd_Bonus_02, DEFENSE_COUNTDOWN_FIVE_MINUTES_MILLIS);
			PacketSendUtility.playerSendPacketTime(player,
				SM_SYSTEM_MESSAGE.STR_MSG_F6_Invasion_3rd_Bonus_03, DEFENSE_COUNTDOWN_ONE_MINUTE_MILLIS);
			PacketSendUtility.playerSendPacketTime(player,
				SM_SYSTEM_MESSAGE.STR_MSG_F6_Invasion_3rd_Bonus_04, DEFENSE_ESTABLISHED_MILLIS);
		});
	}

	private static Map<Integer, List<Spawn>> buildRedoubtSpawns() {
		return REDOUBTS.stream().collect(Collectors.toMap(
			redoubt -> redoubt.group() * REDOUBT_KEY_GROUP_OFFSET + redoubt.order(), Redoubt::spawns));
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

	/**
	 * 一座防御据点的分组编号和生成物列表。
	 * Group number and spawn list for one defense redoubt.
	 */
	private record Redoubt(int group, int order, List<Spawn> spawns) {
	}

	/**
	 * 单个防御据点 NPC 的模板、坐标和朝向。
	 * Template, coordinates and heading of one defense redoubt NPC.
	 */
	private record Spawn(int npcId, float x, float y, float z, byte heading) {
	}

	/**
	 * 单面旗帜触发后的生成物、据点选择和实体系数配置。
	 * Spawned object, redoubt selection and entity configuration after one flag is used.
	 */
	private record FlagAction(int spawnedNpcId, float x, float y, float z, int entityId, Integer redoubtId) {
	}
}
