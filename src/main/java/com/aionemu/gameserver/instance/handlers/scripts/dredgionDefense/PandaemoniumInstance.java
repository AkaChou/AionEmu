package com.aionemu.gameserver.instance.handlers.scripts.dredgionDefense;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;

import java.util.List;

/**
 * 伏魔殿防御副本事件处理器。
 * Instance event handler for Pandaemonium.
 * @author Encom
 */

@InstanceID(302300000)
public class PandaemoniumInstance extends AbstractDredgionDefenseInstance
{
	private static final int DESTRUCTION_MOVIE_ID = 950;
	private static final int DEFENSE_TURRET_NPC_ID = 220780;
	private static final int TURRET_GENERATOR_NPC_ID = 220783;
	private static final int FIRST_TURRET_GENERATOR_NPC_ID = 221019;
	private static final int SECOND_TURRET_GENERATOR_NPC_ID = 221020;
	private static final int THIRD_TURRET_GENERATOR_NPC_ID = 221021;
	private static final int FIRST_CHARIOT_NPC_ID = 220826;
	private static final int SECOND_CHARIOT_NPC_ID = 220827;
	private static final int CHARIOT_ENERGY_ITEM_ID = 185000287;
	private static final int DREDGION_FISSURE_NPC_ID = 834267;
	private static final int FISSURE_PASS_ITEM_ID = 185000283;
	private static final int PRISON_CAMP_NPC_ID = 834288;
	private static final int PRISON_CAMP_KEY_ITEM_ID = 185000281;
	private static final int ZALLAD_NPC_ID = 210039;
	private static final int ZALLAD_FLAG_NPC_ID = 703404;
	private static final int COMMANDER_ZEDAS_NPC_ID = 220705;
	private static final int COMMANDER_ZEDAS_FLAG_NPC_ID = 703405;
	private static final int HEZOLF_NPC_ID = 221525;
	private static final int ANGULOF_NPC_ID = 221526;
	private static final int AGEHIA_NPC_ID = 221527;
	private static final int ZALLAD_SPAWN_DELAY_MS = 300_000;
	private static final int ESCORT_SPAWN_DELAY_MS = 900_000;
	private static final int TURRET_CORE_SPAWN_DELAY_MS = 1_200_000;
	private static final int ASSAULT_LEADER_DELAY_MS = 1_800_000;
	private static final int WIND_PATH_DELAY_MS = 2_100_000;
	private static final int OFFICIAL_ASSAULT_MESSAGE_ID = 1403706;
	private static final int ZEDAS_ARRIVAL_MESSAGE_ID = 1403707;
	private static final int ZEDAS_ARRIVAL_DELAY_MS = 52_000;
	private static final int RESOURCES_AVAILABLE_MESSAGE_ID = 1403708;
	private static final int ZEDAS_RETREAT_MESSAGE_ID = 1404024;
	private static final int DREDGION_SIGHTED_MESSAGE_ID = 1403711;
	private static final int AIRSHIP_READY_MESSAGE_ID = 1403712;

	private static final List<RespawnPoint> CAPITOL_RESPAWNS = List.of(
		new RespawnPoint(220935, 1275.4795f, 1169.7278f, 215.21492f, (byte) 29),
		new RespawnPoint(220936, 1279.9949f, 1171.2949f, 215.21492f, (byte) 30),
		new RespawnPoint(220937, 1271.3483f, 1171.6832f, 215.21492f, (byte) 31),
		new RespawnPoint(220938, 1281.2504f, 1176.6766f, 215.09242f, (byte) 35),
		new RespawnPoint(220939, 1270.2383f, 1176.2891f, 215.09242f, (byte) 23),
		new RespawnPoint(220940, 1277.7382f, 1180.3905f, 214.9424f, (byte) 29),
		new RespawnPoint(220941, 1274.3058f, 1180.4589f, 214.92348f, (byte) 30),
		new RespawnPoint(220716, 1275.3842f, 1217.536f, 214.07533f, (byte) 89));

	private static final List<RespawnPoint> GOLD_TEMPLE_RESPAWNS = List.of(
		new RespawnPoint(220942, 1340.5422f, 1524.6824f, 209.80017f, (byte) 83),
		new RespawnPoint(220943, 1341.8986f, 1521.3755f, 209.80017f, (byte) 83),
		new RespawnPoint(220944, 1337.2814f, 1523.199f, 209.80017f, (byte) 83),
		new RespawnPoint(220945, 1333.9862f, 1521.7096f, 209.80017f, (byte) 83),
		new RespawnPoint(220946, 1343.4745f, 1518.0729f, 209.80017f, (byte) 83),
		new RespawnPoint(220947, 1345.1395f, 1523.0059f, 209.80017f, (byte) 83),
		new RespawnPoint(220948, 1335.7626f, 1526.3031f, 209.80017f, (byte) 83),
		new RespawnPoint(220717, 1327.6687f, 1489.3816f, 209.80017f, (byte) 23));

	private static final List<RespawnPoint> GREAT_TEMPLE_RESPAWNS = List.of(
		new RespawnPoint(220949, 1468.1849f, 1342.8291f, 177.16087f, (byte) 30),
		new RespawnPoint(220950, 1480.9142f, 1340.9434f, 176.9295f, (byte) 29),
		new RespawnPoint(220950, 1454.3527f, 1340.7574f, 176.9295f, (byte) 30),
		new RespawnPoint(220951, 1471.2443f, 1344.69f, 176.9295f, (byte) 19),
		new RespawnPoint(220952, 1465.2246f, 1344.8368f, 176.9295f, (byte) 44),
		new RespawnPoint(220953, 1462.4227f, 1346.1808f, 176.9295f, (byte) 45),
		new RespawnPoint(220954, 1473.009f, 1346.1925f, 176.9295f, (byte) 16),
		new RespawnPoint(220718, 1466.8002f, 1375.8978f, 177.06723f, (byte) 90));

	private static final List<OverseerWave> OVERSEER_WAVES = List.of(
		new OverseerWave(220729, List.of(
			new RespawnPoint(220730, 1626.0737f, 1400.7896f, 193.12747f, (byte) 60),
			new RespawnPoint(220730, 1616.4174f, 1416.2407f, 193.12762f, (byte) 83),
			new RespawnPoint(220730, 1616.3749f, 1386.3310f, 193.12780f, (byte) 45),
			new RespawnPoint(220732, 1629.8671f, 1403.6998f, 193.12735f, (byte) 60),
			new RespawnPoint(220732, 1614.0718f, 1420.1050f, 193.12760f, (byte) 83),
			new RespawnPoint(220732, 1621.0334f, 1386.4001f, 193.12756f, (byte) 43),
			new RespawnPoint(220733, 1629.8788f, 1397.4912f, 193.12679f, (byte) 60),
			new RespawnPoint(220733, 1621.1635f, 1417.4882f, 193.12730f, (byte) 83),
			new RespawnPoint(220733, 1615.1737f, 1381.2836f, 193.12766f, (byte) 43),
			new RespawnPoint(220734, 1633.3741f, 1400.7876f, 193.12727f, (byte) 60),
			new RespawnPoint(220734, 1618.3029f, 1421.2528f, 193.12737f, (byte) 83),
			new RespawnPoint(220734, 1620.3314f, 1381.8000f, 193.12741f, (byte) 43),
			new RespawnPoint(220729, 1640.7166f, 1400.8147f, 193.12685f, (byte) 60))),
		new OverseerWave(221015, List.of(
			new RespawnPoint(220730, 1334.5089f, 1403.1086f, 208.00000f, (byte) 60),
			new RespawnPoint(220731, 1322.8188f, 1391.6451f, 208.10526f, (byte) 37),
			new RespawnPoint(220731, 1314.9281f, 1411.0901f, 208.14000f, (byte) 97),
			new RespawnPoint(220732, 1337.1184f, 1406.4703f, 208.00000f, (byte) 60),
			new RespawnPoint(220733, 1337.0092f, 1399.2147f, 208.00000f, (byte) 60),
			new RespawnPoint(220734, 1339.4343f, 1403.0846f, 208.00000f, (byte) 60),
			new RespawnPoint(221015, 1345.4376f, 1402.9100f, 208.00000f, (byte) 60))),
		new OverseerWave(221016, List.of(
			new RespawnPoint(220730, 1346.6378f, 1282.8210f, 208.125f, (byte) 39),
			new RespawnPoint(220732, 1352.2228f, 1281.6069f, 208.125f, (byte) 39),
			new RespawnPoint(220733, 1344.3107f, 1277.1624f, 208.125f, (byte) 39),
			new RespawnPoint(220734, 1350.0455f, 1276.7498f, 208.125f, (byte) 39),
			new RespawnPoint(221016, 1352.4276f, 1272.1276f, 208.125f, (byte) 38))),
		new OverseerWave(221017, List.of(
			new RespawnPoint(220730, 1162.6453f, 1416.4698f, 208.125f, (byte) 108),
			new RespawnPoint(220732, 1157.5188f, 1414.8334f, 208.125f, (byte) 108),
			new RespawnPoint(220733, 1162.1714f, 1421.6080f, 208.125f, (byte) 108),
			new RespawnPoint(220734, 1157.5342f, 1420.0648f, 208.125f, (byte) 107),
			new RespawnPoint(221017, 1153.8054f, 1422.7554f, 208.125f, (byte) 106))),
		new OverseerWave(221018, List.of(
			new RespawnPoint(220730, 978.2123f, 1131.3398f, 201.39049f, (byte) 4),
			new RespawnPoint(220732, 976.2579f, 1127.3010f, 201.38469f, (byte) 4),
			new RespawnPoint(220733, 974.4632f, 1134.0951f, 201.38458f, (byte) 4),
			new RespawnPoint(220734, 973.1564f, 1130.0658f, 201.38007f, (byte) 4),
			new RespawnPoint(221018, 969.5107f, 1129.2478f, 201.38405f, (byte) 4))));

	private static final List<CommanderEscort> COMMANDER_ESCORTS = List.of(
		new CommanderEscort(220716, List.of(
			new TimedSpawn(220935, 1275.4795f, 1169.7278f, 215.21492f, (byte) 29),
			new TimedSpawn(220936, 1279.9949f, 1171.2949f, 215.21492f, (byte) 30),
			new TimedSpawn(220937, 1271.3483f, 1171.6832f, 215.21492f, (byte) 31),
			new TimedSpawn(220938, 1281.2504f, 1176.6766f, 215.09242f, (byte) 35),
			new TimedSpawn(220939, 1270.2383f, 1176.2891f, 215.09242f, (byte) 23),
			new TimedSpawn(220940, 1277.7382f, 1180.3905f, 214.9424f, (byte) 29),
			new TimedSpawn(220941, 1274.3058f, 1180.4589f, 214.92348f, (byte) 30))),
		new CommanderEscort(220717, List.of(
			new TimedSpawn(220942, 1340.5422f, 1524.6824f, 209.80017f, (byte) 83),
			new TimedSpawn(220943, 1341.8986f, 1521.3755f, 209.80017f, (byte) 83),
			new TimedSpawn(220944, 1337.2814f, 1523.199f, 209.80017f, (byte) 83),
			new TimedSpawn(220945, 1333.9862f, 1521.7096f, 209.80017f, (byte) 83),
			new TimedSpawn(220946, 1343.4745f, 1518.0729f, 209.80017f, (byte) 83),
			new TimedSpawn(220947, 1345.1395f, 1523.0059f, 209.80017f, (byte) 83),
			new TimedSpawn(220948, 1335.7626f, 1526.3031f, 209.80017f, (byte) 83))),
		new CommanderEscort(220718, List.of(
			new TimedSpawn(220949, 1468.1849f, 1342.8291f, 177.16087f, (byte) 30, 20_000),
			new TimedSpawn(220950, 1480.9142f, 1340.9434f, 176.9295f, (byte) 29, 20_000),
			new TimedSpawn(220950, 1454.3527f, 1340.7574f, 176.9295f, (byte) 30, 20_000),
			new TimedSpawn(220951, 1471.2443f, 1344.69f, 176.9295f, (byte) 19, 20_000),
			new TimedSpawn(220952, 1465.2246f, 1344.8368f, 176.9295f, (byte) 44, 20_000),
			new TimedSpawn(220953, 1462.4227f, 1346.1808f, 176.9295f, (byte) 45, 20_000),
			new TimedSpawn(220954, 1473.009f, 1346.1925f, 176.9295f, (byte) 16, 20_000))));

	private static final List<TempleCapture> TEMPLE_CAPTURES = List.of(
		new TempleCapture(220935, 1403786, CAPITOL_RESPAWNS),
		new TempleCapture(220942, 1403787, GOLD_TEMPLE_RESPAWNS),
		new TempleCapture(220949, 1403788, GREAT_TEMPLE_RESPAWNS));

	private static final List<TempleAssault> TEMPLE_ASSAULTS = List.of(
		new TempleAssault(1403783, 220716, 1275.3842f, 1217.536f, 214.07533f, (byte) 89, 0),
		new TempleAssault(1403784, 220717, 1327.6687f, 1489.3816f, 209.80017f, (byte) 23, 10_000),
		new TempleAssault(1403785, 220718, 1466.8002f, 1375.8978f, 177.06723f, (byte) 90, 20_000));

	private static final List<TurretGeneratorActivation> TURRET_GENERATORS = List.of(
		new TurretGeneratorActivation(TURRET_GENERATOR_NPC_ID, List.of(
			new TimedSpawn(221022, 2244.9700f, 1277.0400f, 187.97000f, (byte) 0, 239, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 2236.5474f, 1281.7816f, 188.11302f, (byte) 50, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 2245.0496f, 1296.1095f, 188.11317f, (byte) 49, 4_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 2261.9040f, 1323.5513f, 188.11629f, (byte) 49, 6_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 2286.9258f, 1360.3520f, 190.48573f, (byte) 49, 8_000))),
		new TurretGeneratorActivation(FIRST_TURRET_GENERATOR_NPC_ID, List.of(
			new TimedSpawn(221023, 2295.8601f, 1353.0900f, 189.38000f, (byte) 0, 209, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 2293.8800f, 1295.7549f, 188.11633f, (byte) 105, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 2268.2783f, 1273.4409f, 188.11330f, (byte) 105, 4_000))),
		new TurretGeneratorActivation(SECOND_TURRET_GENERATOR_NPC_ID, List.of(
			new TimedSpawn(221024, 2121.4202f, 1358.6936f, 189.91104f, (byte) 0, 299, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 2129.1816f, 1354.0334f, 190.06018f, (byte) 109, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 2142.8557f, 1373.8726f, 190.06052f, (byte) 108, 4_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 2158.6926f, 1396.1501f, 190.06296f, (byte) 110, 6_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 2175.6953f, 1424.6921f, 192.43256f, (byte) 110, 8_000))),
		new TurretGeneratorActivation(THIRD_TURRET_GENERATOR_NPC_ID, List.of(
			new TimedSpawn(221025, 2166.4465f, 1429.7555f, 191.36383f, (byte) 0, 297, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 2131.4832f, 1445.7920f, 192.43256f, (byte) 54, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 2120.0066f, 1414.6906f, 190.06288f, (byte) 54, 4_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 2112.5032f, 1387.6907f, 190.06018f, (byte) 55, 6_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 2106.8875f, 1365.9974f, 190.06032f, (byte) 54, 8_000))));

	private static final List<ChariotActivation> CHARIOTS = List.of(
		new ChariotActivation(FIRST_CHARIOT_NPC_ID, List.of(
			new TimedSpawn(834516, 971.10767f, 1147.5275f, 201.09975f, (byte) 0, 2024, 1_000),
			new TimedSpawn(834517, 978.90906f, 1113.4866f, 201.09975f, (byte) 0, 2110, 1_000),
			new TimedSpawn(834516, 971.10767f, 1147.5275f, 201.09975f, (byte) 0, 2128, 3_000),
			new TimedSpawn(834517, 978.90906f, 1113.4866f, 201.09975f, (byte) 0, 2026, 3_000),
			new TimedSpawn(834516, 971.10767f, 1147.5275f, 201.09975f, (byte) 0, 1474, 5_000),
			new TimedSpawn(834517, 978.90906f, 1113.4866f, 201.09975f, (byte) 0, 1437, 5_000),
			new TimedSpawn(834516, 971.10767f, 1147.5275f, 201.09975f, (byte) 0, 2021, 7_000),
			new TimedSpawn(834517, 978.90906f, 1113.4866f, 201.09975f, (byte) 0, 2031, 7_000),
			new TimedSpawn(834516, 971.10767f, 1147.5275f, 201.09975f, (byte) 0, 1834, 9_000),
			new TimedSpawn(834517, 978.90906f, 1113.4866f, 201.09975f, (byte) 0, 1504, 9_000),
			new TimedSpawn(834516, 933.62787f, 1121.1869f, 208.64488f, (byte) 0, 1699, 11_000),
			new TimedSpawn(834517, 933.62787f, 1121.1869f, 208.64488f, (byte) 0, 2030, 11_000),
			new TimedSpawn(834516, 971.10767f, 1147.5275f, 201.09975f, (byte) 0, 271, 13_000),
			new TimedSpawn(834517, 978.90906f, 1113.4866f, 201.09975f, (byte) 0, 288, 13_000),
			new TimedSpawn(834516, 971.10767f, 1147.5275f, 201.09975f, (byte) 0, 283, 15_000),
			new TimedSpawn(834517, 978.90906f, 1113.4866f, 201.09975f, (byte) 0, 289, 15_000),
			new TimedSpawn(834516, 933.62787f, 1121.1869f, 208.64488f, (byte) 0, 2127, 17_000),
			new TimedSpawn(220818, 933.64545f, 1121.3807f, 207.62890f, (byte) 63, 19_000),
			new TimedSpawn(220966, 909.71606f, 1125.7576f, 228.01802f, (byte) 35, 20_000))),
		new ChariotActivation(SECOND_CHARIOT_NPC_ID, List.of(
			new TimedSpawn(834514, 971.25745f, 1512.7778f, 238.62827f, (byte) 0, 2130, 1_000),
			new TimedSpawn(834515, 1021.9983f, 1563.4001f, 238.72847f, (byte) 0, 1574, 1_000),
			new TimedSpawn(834514, 971.25745f, 1512.7778f, 238.62827f, (byte) 0, 2022, 3_000),
			new TimedSpawn(834515, 1021.9983f, 1563.4001f, 238.72847f, (byte) 0, 2126, 3_000),
			new TimedSpawn(834514, 971.25745f, 1512.7778f, 238.62827f, (byte) 0, 1525, 5_000),
			new TimedSpawn(834515, 1021.9983f, 1563.4001f, 238.72847f, (byte) 0, 1516, 5_000),
			new TimedSpawn(834514, 971.25745f, 1512.7778f, 238.62827f, (byte) 0, 2025, 7_000),
			new TimedSpawn(834515, 1021.9983f, 1563.4001f, 238.72847f, (byte) 0, 1508, 7_000),
			new TimedSpawn(834514, 971.25745f, 1512.7778f, 238.62827f, (byte) 0, 2125, 9_000),
			new TimedSpawn(834515, 1021.9983f, 1563.4001f, 238.72847f, (byte) 0, 1512, 9_000),
			new TimedSpawn(834514, 1001.0653f, 1533.9607f, 242.88528f, (byte) 0, 1485, 11_000),
			new TimedSpawn(834515, 1001.0653f, 1533.9607f, 242.88528f, (byte) 0, 2109, 11_000),
			new TimedSpawn(834514, 971.25745f, 1512.7778f, 238.62827f, (byte) 0, 262, 13_000),
			new TimedSpawn(834515, 1021.9983f, 1563.4001f, 238.72847f, (byte) 0, 264, 13_000),
			new TimedSpawn(834514, 971.25745f, 1512.7778f, 238.62827f, (byte) 0, 268, 15_000),
			new TimedSpawn(834515, 1021.9983f, 1563.4001f, 238.72847f, (byte) 0, 269, 15_000),
			new TimedSpawn(834514, 1001.0653f, 1533.9607f, 242.88528f, (byte) 0, 2035, 17_000),
			new TimedSpawn(221139, 1000.9909f, 1534.0325f, 243.38289f, (byte) 46, 19_000),
			new TimedSpawn(220967, 979.67236f, 1555.3931f, 258.64360f, (byte) 14, 20_000))));

	@Override
	protected int destructionMovieId() {
		return DESTRUCTION_MOVIE_ID;
	}

	@Override
	protected int emergencyExitNpcId() {
		return 834858;
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 * @param npc NPC / npc
	 */
	@Override
	protected void handleMapSpecificDeath(Npc npc) {
		scheduleOverseerReinforcements(npc, OVERSEER_WAVES);
		spawnCommanderEscorts(npc, COMMANDER_ESCORTS);
		handleTempleCapture(npc, TEMPLE_CAPTURES);
	}

	/**
	 * 玩家对 NPC 使用物品完成时处理。
	 * Handle item-use finish on an NPC.
	 * @param player 玩家 / player
	 * @param npc NPC / npc
	 */
	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		int npcId = npc.getNpcId();
		if (npcId == DEFENSE_TURRET_NPC_ID) {
			boardDefenseTurret(player, npc);
		} else if (npcId == DREDGION_FISSURE_NPC_ID) {
			handleDredgionFissure(player, FISSURE_PASS_ITEM_ID, 1496.5532f, 1557.8702f);
		} else if (npcId == PRISON_CAMP_NPC_ID) {
			handlePrisonCamp(player, npc, PRISON_CAMP_KEY_ITEM_ID);
		} else {
			activateTurretGenerator(npc, TURRET_GENERATORS);
			activateDefenseChariot(player, npc, CHARIOT_ENERGY_ITEM_ID, CHARIOTS);
		}
	}

	@Override
	protected void startInstanceTask() {
		scheduleDefenseTask(() -> announceTempleAssaults(TEMPLE_ASSAULTS), 60_000);
		scheduleDefenseTask(this::spawnRandomOverseerWave, 180_000);
		scheduleDefenseTask(() -> {
			spawn(ZALLAD_NPC_ID, 1685.2803f, 1400.4742f, 195.3448f, (byte) 60);
			spawn(ZALLAD_FLAG_NPC_ID, 1685.2803f, 1400.4742f, 195.3448f, (byte) 60);
		}, ZALLAD_SPAWN_DELAY_MS);
		scheduleDefenseTask(() -> {
			spawn(DREDGION_FISSURE_NPC_ID, 831.24658f, 2323.5696f, 96.926010f, (byte) 0, 86);
			spawn(834268, 1360.9570f, 1435.4115f, 209.09084f, (byte) 49); //Terunerk.
			spawn(834269, 830.87830f, 2343.7078f, 93.522740f, (byte) 26); //Harunerk.
			spawn(834270, 1363.3180f, 1439.0773f, 209.09084f, (byte) 50); //Hemerinerk.
			spawn(703402, 1363.3180f, 1439.0773f, 209.09084f, (byte) 50); //Hemerinerk [Flag].
		}, ESCORT_SPAWN_DELAY_MS);
		scheduleDefenseTask(this::spawnTurretCoreWave, TURRET_CORE_SPAWN_DELAY_MS);
		scheduleDefenseTask(this::startAssaultLeaderWave, ASSAULT_LEADER_DELAY_MS);
		scheduleDefenseTask(this::openWindPaths, WIND_PATH_DELAY_MS);
	}

	private void spawnRandomOverseerWave() {
		spawnAll(Rnd.get(OVERSEER_WAVES).reinforcements());
	}

	private void spawnTurretCoreWave() {
		sendMsgByRace(RESOURCES_AVAILABLE_MESSAGE_ID, Race.PC_ALL, 0);
		spawn(834255, 1211.1102f, 1502.938f, 213.83618f, (byte) 6); // 克伊琳 / Koirinerk.
		spawn(834256, 1219.054f, 1505.9453f, 213.83618f, (byte) 67); // 索依隆隆 / Soirunerk.
		spawn(703411, 1219.054f, 1505.9453f, 213.83618f, (byte) 67); //Pandaemonium Tank [Flag].
		spawn(834514, 971.25745f, 1512.7778f, 238.62827f, (byte) 0, 2478); //Turret Core 1.
		spawn(834515, 1021.9983f, 1563.4001f, 238.72847f, (byte) 0, 2479); //Turret Core 2.
		spawn(834516, 971.10767f, 1147.5275f, 201.09975f, (byte) 0, 2476); //Turret Core 3.
		spawn(834517, 978.90906f, 1113.4866f, 201.09975f, (byte) 0, 2477); //Turret Core 4.
	}

	private void startAssaultLeaderWave() {
		deleteNpc(HEZOLF_NPC_ID);
		deleteNpc(ANGULOF_NPC_ID);
		deleteNpc(AGEHIA_NPC_ID);
		// 弗里吉达军团突击队长已出现。 / The Assault Leader of the Frigida Legion has appeared.
		sendMsgByRace(OFFICIAL_ASSAULT_MESSAGE_ID, Race.PC_ALL, 0);
		// 弗里吉达军团指挥官泽达斯已出现。 / Commander Zedas of the Frigida Legion has appeared.
		sendMsgByRace(ZEDAS_ARRIVAL_MESSAGE_ID, Race.PC_ALL, ZEDAS_ARRIVAL_DELAY_MS);
		spawn(COMMANDER_ZEDAS_FLAG_NPC_ID, 1275.5393f, 1357.4648f, 204.47417f, (byte) 30);
		spawnAssaultLeaderGroup();
	}

	private void spawnAssaultLeaderGroup() {
		// 龙族组 中 / Balaur Group Middle
		sp(220706, 1275.6676f, 1339.5999f, 204.42003f, (byte) 90, 0);
		sp(220709, 1278.507f, 1341.325f, 204.42003f, (byte) 90, 2_000);
		sp(220710, 1275.5905f, 1343.0381f, 204.42003f, (byte) 90, 4_000);
		sp(220708, 1273.281f, 1341.2726f, 204.41998f, (byte) 90, 6_000);
		// 龙族组 右 2 / Balaur Group Right 2
		sp(220706, 1291.0901f, 1348.3013f, 203.86296f, (byte) 110, 8_000);
		sp(220708, 1288.228f, 1346.8536f, 204.30399f, (byte) 110, 10_000);
		sp(220710, 1288.1512f, 1349.9318f, 203.86296f, (byte) 110, 12_000);
		sp(220709, 1290.8704f, 1351.6138f, 203.86296f, (byte) 110, 14_000);
		// 龙族组 右 1 / Balaur Group Right 1
		sp(220706, 1291.787f, 1365.9916f, 203.86296f, (byte) 10, 16_000);
		sp(220708, 1291.534f, 1362.9457f, 203.86296f, (byte) 10, 18_000);
		sp(220710, 1288.7963f, 1364.3687f, 203.86296f, (byte) 10, 20_000);
		sp(220709, 1288.6088f, 1367.7217f, 203.86296f, (byte) 10, 22_000);
		// 龙族组 中心 / Balaur Group Center
		sp(220706, 1276.1057f, 1375.533f, 203.86296f, (byte) 30, 24_000);
		sp(220708, 1278.5265f, 1373.7854f, 203.86296f, (byte) 30, 26_000);
		sp(220710, 1275.9517f, 1372.2517f, 203.86296f, (byte) 30, 28_000);
		sp(220709, 1273.2019f, 1373.745f, 203.86296f, (byte) 30, 30_000);
		// 龙族组 左 1 / Balaur Group Left 1
		sp(220706, 1260.6913f, 1366.4132f, 203.86296f, (byte) 50, 32_000);
		sp(220708, 1263.3645f, 1367.785f, 203.86296f, (byte) 50, 34_000);
		sp(220710, 1263.3696f, 1364.8147f, 203.86296f, (byte) 50, 36_000);
		sp(220709, 1260.6237f, 1363.0138f, 203.86296f, (byte) 50, 38_000);
		// 龙族组 左 2 / Balaur Group Left 2
		sp(220706, 1260.0386f, 1348.7373f, 203.86296f, (byte) 70, 40_000);
		sp(220708, 1259.9845f, 1351.9194f, 203.86296f, (byte) 70, 42_000);
		sp(220710, 1262.6718f, 1350.2765f, 203.86296f, (byte) 70, 44_000);
		sp(220709, 1262.7139f, 1347.25f, 203.86296f, (byte) 70, 46_000);
		// 刺客中心。 / Assassin Center.
		sp(220707, 1301.7385f, 1357.1246f, 204.42256f, (byte) 9, 48_000);
		sp(220707, 1249.749f, 1357.608f, 204.4204f, (byte) 65, 50_000);
		sp(COMMANDER_ZEDAS_NPC_ID, 1275.5393f, 1357.4648f, 204.47417f, (byte) 30, 52_000);
	}

	private void openWindPaths() {
		deleteNpc(COMMANDER_ZEDAS_NPC_ID);
		// 楚贝斯达已撤退。使用风道登上飞空艇摧毁战舰！
		// Tsubesda has retreated. Use the wind road to reach the airship.
		sendMsgByRace(ZEDAS_RETREAT_MESSAGE_ID, Race.PC_ALL, 0);
		// 发现战舰！ / Dredgion sighted!
		sendMsgByRace(DREDGION_SIGHTED_MESSAGE_ID, Race.PC_ALL, 5_000);
		// 飞空艇已准备拦截战舰。 / Airship prepared to intercept the Dredgion.
		sendMsgByRace(AIRSHIP_READY_MESSAGE_ID, Race.PC_ALL, 10_000);
		// 通往战舰顶部的风道。 / Windpath To Dredgion Roof.
		spawn(220974, 1275.5642f, 1408.0000f, 208.47737f, (byte) 0);
		spawn(220975, 1328.5240f, 1360.0000f, 208.47737f, (byte) 0);
		spawn(220976, 1306.0000f, 1319.3477f, 204.75140f, (byte) 0);
		spawn(220977, 1223.5588f, 1358.0000f, 208.47737f, (byte) 0);
		spawn(220981, 1245.9900f, 1319.3500f, 204.75000f, (byte) 0);
	}
}
