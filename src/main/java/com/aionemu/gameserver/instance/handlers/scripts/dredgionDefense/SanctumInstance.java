package com.aionemu.gameserver.instance.handlers.scripts.dredgionDefense;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;

import java.util.List;

/**
 * 圣所防御副本事件处理器。
 * Instance event handler for Sanctum.
 * @author Encom
 */

@InstanceID(302200000)
public class SanctumInstance extends AbstractDredgionDefenseInstance
{
	private static final int DESTRUCTION_MOVIE_ID = 949;
	private static final int DEFENSE_TURRET_NPC_ID = 220778;
	private static final int TURRET_GENERATOR_NPC_ID = 220782;
	private static final int FIRST_TURRET_GENERATOR_NPC_ID = 221019;
	private static final int SECOND_TURRET_GENERATOR_NPC_ID = 221020;
	private static final int THIRD_TURRET_GENERATOR_NPC_ID = 221021;
	private static final int FIRST_CHARIOT_NPC_ID = 220822;
	private static final int SECOND_CHARIOT_NPC_ID = 220823;
	private static final int CHARIOT_ENERGY_ITEM_ID = 185000286;
	private static final int DREDGION_FISSURE_NPC_ID = 834317;
	private static final int FISSURE_PASS_ITEM_ID = 185000282;
	private static final int PRISON_CAMP_NPC_ID = 834338;
	private static final int PRISON_CAMP_KEY_ITEM_ID = 185000280;
	private static final int SALD_NPC_ID = 210038;
	private static final int SALD_FLAG_NPC_ID = 703403;
	private static final int COMMANDER_ZEDAS_NPC_ID = 220705;
	private static final int COMMANDER_ZEDAS_FLAG_NPC_ID = 703405;
	private static final int GERION_NPC_ID = 221522;
	private static final int MYSTERIS_NPC_ID = 221523;
	private static final int EREMITIA_NPC_ID = 221524;
	private static final int SALD_SPAWN_DELAY_MS = 300_000;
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

	private static final List<RespawnPoint> LYCEUM_RESPAWNS = List.of(
		new RespawnPoint(220915, 1411.3159f, 1671.2926f, 572.88416f, (byte) 105),
		new RespawnPoint(220916, 1418.0f, 1670.0f, 572.88416f, (byte) 105),
		new RespawnPoint(220917, 1412.0f, 1664.0f, 572.88416f, (byte) 105),
		new RespawnPoint(220918, 1422.0f, 1667.0f, 572.88416f, (byte) 105),
		new RespawnPoint(220919, 1414.8833f, 1661.1019f, 572.88416f, (byte) 105),
		new RespawnPoint(220920, 1427.3644f, 1660.996f, 572.88416f, (byte) 27),
		new RespawnPoint(220921, 1411.9657f, 1652.8064f, 573.23083f, (byte) 3),
		new RespawnPoint(220716, 1432.0885f, 1649.6793f, 573.19714f, (byte) 104));

	private static final List<RespawnPoint> PROSPERITY_HALL_RESPAWNS = List.of(
		new RespawnPoint(220922, 1351.9054f, 1388.6754f, 572.99274f, (byte) 9),
		new RespawnPoint(220923, 1352.814f, 1394.9077f, 573.20856f, (byte) 9),
		new RespawnPoint(220924, 1357.7458f, 1385.9131f, 573.20856f, (byte) 9),
		new RespawnPoint(220925, 1354.6298f, 1400.8014f, 573.38635f, (byte) 8),
		new RespawnPoint(220926, 1362.8323f, 1382.5488f, 573.38635f, (byte) 7),
		new RespawnPoint(220927, 1359.7947f, 1395.4246f, 572.99274f, (byte) 8),
		new RespawnPoint(220928, 1362.214f, 1390.118f, 573.0446f, (byte) 9),
		new RespawnPoint(220717, 1387.8679f, 1405.131f, 573.30664f, (byte) 8));

	private static final List<RespawnPoint> PROTECTORS_HALL_RESPAWNS = List.of(
		new RespawnPoint(220929, 1848.4662f, 1511.1677f, 590.06964f, (byte) 0),
		new RespawnPoint(220930, 1853.6035f, 1519.6f, 590.00854f, (byte) 0),
		new RespawnPoint(220931, 1852.1235f, 1516.9996f, 591.55231f, (byte) 0),
		new RespawnPoint(220931, 1851.8687f, 1506.1539f, 591.55231f, (byte) 0),
		new RespawnPoint(220932, 1853.995f, 1502.2582f, 590.00854f, (byte) 0),
		new RespawnPoint(220933, 1854.9122f, 1513.9397f, 590.0696f, (byte) 117),
		new RespawnPoint(220934, 1854.8523f, 1508.0864f, 590.0696f, (byte) 5),
		new RespawnPoint(220718, 1865.9791f, 1510.8478f, 590.73645f, (byte) 106));

	private static final List<OverseerWave> OVERSEER_WAVES = List.of(
		new OverseerWave(220729, List.of(
			new RespawnPoint(220730, 1865.2926f, 1611.8842f, 590.01190f, (byte) 106),
			new RespawnPoint(220732, 1860.5549f, 1616.6385f, 590.01460f, (byte) 105),
			new RespawnPoint(220733, 1860.5901f, 1611.9545f, 590.01215f, (byte) 105),
			new RespawnPoint(220734, 1865.2938f, 1616.5138f, 590.01440f, (byte) 105),
			new RespawnPoint(220729, 1855.7964f, 1611.9655f, 590.01227f, (byte) 116))),
		new OverseerWave(221015, List.of(
			new RespawnPoint(220730, 1861.3127f, 1410.2605f, 590.0112f, (byte) 75),
			new RespawnPoint(220732, 1866.4400f, 1415.5265f, 590.0084f, (byte) 75),
			new RespawnPoint(220733, 1861.2185f, 1415.2839f, 590.0084f, (byte) 75),
			new RespawnPoint(220734, 1866.4982f, 1410.2660f, 590.0094f, (byte) 75),
			new RespawnPoint(221015, 1866.4473f, 1420.8293f, 590.0084f, (byte) 90))),
		new OverseerWave(221016, List.of(
			new RespawnPoint(220730, 1568.4277f, 1480.0232f, 573.01764f, (byte) 45),
			new RespawnPoint(220732, 1572.3428f, 1476.2856f, 572.87195f, (byte) 45),
			new RespawnPoint(220733, 1572.5776f, 1480.6360f, 573.01373f, (byte) 45),
			new RespawnPoint(220734, 1567.8876f, 1475.9675f, 572.87195f, (byte) 44),
			new RespawnPoint(221016, 1575.2587f, 1473.4773f, 572.87195f, (byte) 44))),
		new OverseerWave(221017, List.of(
			new RespawnPoint(220730, 1572.8469f, 1541.8624f, 573.02800f, (byte) 76),
			new RespawnPoint(220732, 1576.4583f, 1546.0983f, 572.87146f, (byte) 76),
			new RespawnPoint(220733, 1571.3431f, 1546.4694f, 572.87134f, (byte) 76),
			new RespawnPoint(220734, 1577.1816f, 1541.9384f, 572.87250f, (byte) 76),
			new RespawnPoint(221017, 1578.4465f, 1548.3069f, 572.87160f, (byte) 76))),
		new OverseerWave(221018, List.of(
			new RespawnPoint(220730, 1441.1407f, 1511.2439f, 573.16920f, (byte) 0),
			new RespawnPoint(220731, 1444.9304f, 1524.1127f, 573.07190f, (byte) 111),
			new RespawnPoint(220731, 1444.8011f, 1499.0365f, 573.07190f, (byte) 7),
			new RespawnPoint(220732, 1434.5879f, 1511.1715f, 573.33260f, (byte) 0),
			new RespawnPoint(220733, 1436.9176f, 1507.0344f, 573.26605f, (byte) 0),
			new RespawnPoint(220734, 1436.8138f, 1515.1859f, 573.27026f, (byte) 0),
			new RespawnPoint(221018, 1429.9945f, 1511.1842f, 573.33000f, (byte) 1))));

	private static final List<CommanderEscort> COMMANDER_ESCORTS = List.of(
		new CommanderEscort(220716, List.of(
			new TimedSpawn(220915, 1411.3159f, 1671.2926f, 572.88416f, (byte) 105),
			new TimedSpawn(220916, 1418.0f, 1670.0f, 572.88416f, (byte) 105),
			new TimedSpawn(220917, 1412.0f, 1664.0f, 572.88416f, (byte) 105),
			new TimedSpawn(220918, 1422.0f, 1667.0f, 572.88416f, (byte) 105),
			new TimedSpawn(220919, 1414.8833f, 1661.1019f, 572.88416f, (byte) 105),
			new TimedSpawn(220920, 1427.3644f, 1660.996f, 572.88416f, (byte) 27),
			new TimedSpawn(220921, 1411.9657f, 1652.8064f, 573.23083f, (byte) 3))),
		new CommanderEscort(220717, List.of(
			new TimedSpawn(220922, 1351.9054f, 1388.6754f, 572.99274f, (byte) 9),
			new TimedSpawn(220923, 1352.814f, 1394.9077f, 573.20856f, (byte) 9),
			new TimedSpawn(220924, 1357.7458f, 1385.9131f, 573.20856f, (byte) 9),
			new TimedSpawn(220925, 1354.6298f, 1400.8014f, 573.38635f, (byte) 8),
			new TimedSpawn(220926, 1362.8323f, 1382.5488f, 573.38635f, (byte) 7),
			new TimedSpawn(220927, 1359.7947f, 1395.4246f, 572.99274f, (byte) 8),
			new TimedSpawn(220928, 1362.214f, 1390.118f, 573.0446f, (byte) 9))),
		new CommanderEscort(220718, List.of(
			new TimedSpawn(220929, 1848.4662f, 1511.1677f, 590.06964f, (byte) 0),
			new TimedSpawn(220930, 1853.6035f, 1519.6f, 590.00854f, (byte) 0),
			new TimedSpawn(220931, 1852.1235f, 1516.9996f, 591.55231f, (byte) 0),
			new TimedSpawn(220931, 1851.8687f, 1506.1539f, 591.55231f, (byte) 0),
			new TimedSpawn(220932, 1853.995f, 1502.2582f, 590.00854f, (byte) 0),
			new TimedSpawn(220933, 1854.9122f, 1513.9397f, 590.0696f, (byte) 117),
			new TimedSpawn(220934, 1854.8523f, 1508.0864f, 590.0696f, (byte) 5))));

	private static final List<TempleCapture> TEMPLE_CAPTURES = List.of(
		new TempleCapture(220915, 1403780, LYCEUM_RESPAWNS),
		new TempleCapture(220922, 1403781, PROSPERITY_HALL_RESPAWNS),
		new TempleCapture(220929, 1403782, PROTECTORS_HALL_RESPAWNS));

	private static final List<TempleAssault> TEMPLE_ASSAULTS = List.of(
		new TempleAssault(1403777, 220716, 1432.0885f, 1649.6793f, 573.19714f, (byte) 104, 0),
		new TempleAssault(1403778, 220717, 1387.8679f, 1405.131f, 573.30664f, (byte) 8, 10_000),
		new TempleAssault(1403779, 220718, 1865.9791f, 1510.8478f, 590.73645f, (byte) 106, 20_000));

	private static final List<TurretGeneratorActivation> TURRET_GENERATORS = List.of(
		new TurretGeneratorActivation(TURRET_GENERATOR_NPC_ID, List.of(
			new TimedSpawn(221022, 1794.3324f, 2132.3911f, 545.47992f, (byte) 0, 624, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1845.6101f, 2085.2124f, 547.3745f, (byte) 12, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1828.2310f, 2103.7566f, 541.62720f, (byte) 11, 4_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1819.8743f, 2115.7866f, 541.62720f, (byte) 12, 6_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1803.7681f, 2127.4866f, 545.58140f, (byte) 92, 8_000))),
		new TurretGeneratorActivation(FIRST_TURRET_GENERATOR_NPC_ID, List.of(
			new TimedSpawn(221023, 1838.0583f, 2079.9470f, 546.96509f, (byte) 0, 623, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1816.7772f, 2064.3667f, 547.37450f, (byte) 72, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1804.5375f, 2086.6619f, 541.62720f, (byte) 72, 4_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1795.7533f, 2098.5146f, 541.62720f, (byte) 73, 6_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1789.2501f, 2117.1746f, 545.59220f, (byte) 113, 8_000))),
		new TurretGeneratorActivation(SECOND_TURRET_GENERATOR_NPC_ID, List.of(
			new TimedSpawn(221024, 1904.8365f, 2196.9631f, 551.16876f, (byte) 0, 566, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1954.1013f, 2145.0435f, 553.06335f, (byte) 8, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1940.1925f, 2166.4993f, 547.31604f, (byte) 7, 4_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1933.7041f, 2179.7505f, 547.31604f, (byte) 7, 6_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1920.2927f, 2194.3720f, 551.27026f, (byte) 87, 8_000))),
		new TurretGeneratorActivation(THIRD_TURRET_GENERATOR_NPC_ID, List.of(
			new TimedSpawn(221025, 1930.5814f, 2133.6787f, 552.65393f, (byte) 0, 537, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1922.1433f, 2129.7410f, 553.06335f, (byte) 69, 2_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1914.0497f, 2153.7664f, 547.31604f, (byte) 68, 4_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1907.5063f, 2167.0344f, 547.31604f, (byte) 68, 6_000),
			new TimedSpawn(DEFENSE_TURRET_NPC_ID, 1904.2737f, 2186.3542f, 551.28107f, (byte) 110, 8_000))));

	private static final List<ChariotActivation> CHARIOTS = List.of(
		new ChariotActivation(FIRST_CHARIOT_NPC_ID, List.of(
			new TimedSpawn(834506, 1366.2909f, 1544.2992f, 569.03461f, (byte) 0, 459, 1_000),
			new TimedSpawn(834507, 1366.2908f, 1478.9144f, 569.04498f, (byte) 0, 510, 1_000),
			new TimedSpawn(834506, 1366.2909f, 1544.2992f, 569.03461f, (byte) 0, 501, 3_000),
			new TimedSpawn(834507, 1366.2908f, 1478.9144f, 569.04498f, (byte) 0, 514, 3_000),
			new TimedSpawn(834506, 1366.2909f, 1544.2992f, 569.03461f, (byte) 0, 502, 5_000),
			new TimedSpawn(834507, 1366.2908f, 1478.9144f, 569.04498f, (byte) 0, 517, 5_000),
			new TimedSpawn(834506, 1366.2909f, 1544.2992f, 569.03461f, (byte) 0, 503, 7_000),
			new TimedSpawn(834507, 1366.2908f, 1478.9144f, 569.04498f, (byte) 0, 518, 7_000),
			new TimedSpawn(834506, 1366.2909f, 1544.2992f, 569.03461f, (byte) 0, 504, 9_000),
			new TimedSpawn(834507, 1366.2908f, 1478.9144f, 569.04498f, (byte) 0, 531, 9_000),
			new TimedSpawn(834506, 1366.2909f, 1544.2992f, 569.03461f, (byte) 0, 533, 11_000),
			new TimedSpawn(834507, 1366.2908f, 1478.9144f, 569.04498f, (byte) 0, 536, 11_000),
			new TimedSpawn(834506, 1366.2909f, 1544.2992f, 569.03461f, (byte) 0, 622, 13_000),
			new TimedSpawn(834507, 1366.2908f, 1478.9144f, 569.04498f, (byte) 0, 620, 13_000),
			new TimedSpawn(834506, 1366.2909f, 1544.2992f, 569.03461f, (byte) 0, 621, 15_000),
			new TimedSpawn(834507, 1366.2908f, 1478.9144f, 569.04498f, (byte) 0, 619, 15_000),
			new TimedSpawn(834506, 1377.2725f, 1511.7285f, 569.20038f, (byte) 0, 540, 17_000),
			new TimedSpawn(220816, 1377.0789f, 1511.7852f, 569.84143f, (byte) 60, 19_000),
			new TimedSpawn(220966, 1343.6370f, 1511.7704f, 591.88947f, (byte) 29, 20_000))),
		new ChariotActivation(SECOND_CHARIOT_NPC_ID, List.of(
			new TimedSpawn(834504, 1609.6289f, 1383.5377f, 563.48401f, (byte) 0, 444, 1_000),
			new TimedSpawn(834505, 1544.2443f, 1383.5377f, 563.49438f, (byte) 0, 445, 1_000),
			new TimedSpawn(834504, 1609.6289f, 1383.5377f, 563.48401f, (byte) 0, 451, 3_000),
			new TimedSpawn(834505, 1544.2443f, 1383.5377f, 563.49438f, (byte) 0, 456, 3_000),
			new TimedSpawn(834504, 1609.6289f, 1383.5377f, 563.48401f, (byte) 0, 452, 5_000),
			new TimedSpawn(834505, 1544.2443f, 1383.5377f, 563.49438f, (byte) 0, 455, 5_000),
			new TimedSpawn(834504, 1609.6289f, 1383.5377f, 563.48401f, (byte) 0, 453, 7_000),
			new TimedSpawn(834505, 1544.2443f, 1383.5377f, 563.49438f, (byte) 0, 457, 7_000),
			new TimedSpawn(834504, 1609.6289f, 1383.5377f, 563.48401f, (byte) 0, 454, 9_000),
			new TimedSpawn(834505, 1544.2443f, 1383.5377f, 563.49438f, (byte) 0, 458, 9_000),
			new TimedSpawn(834504, 1609.6289f, 1383.5377f, 563.48401f, (byte) 0, 311, 11_000),
			new TimedSpawn(834505, 1544.2443f, 1383.5377f, 563.49438f, (byte) 0, 443, 11_000),
			new TimedSpawn(834504, 1609.6289f, 1383.5377f, 563.48401f, (byte) 0, 585, 13_000),
			new TimedSpawn(834505, 1544.2443f, 1383.5377f, 563.49438f, (byte) 0, 593, 13_000),
			new TimedSpawn(834504, 1609.6289f, 1383.5377f, 563.48401f, (byte) 0, 618, 15_000),
			new TimedSpawn(834505, 1544.2443f, 1383.5377f, 563.49438f, (byte) 0, 589, 15_000),
			new TimedSpawn(834504, 1577.0582f, 1372.5562f, 564.69690f, (byte) 0, 307, 17_000),
			new TimedSpawn(221137, 1576.9885f, 1372.4152f, 565.33795f, (byte) 90, 19_000),
			new TimedSpawn(220967, 1578.1901f, 1354.3147f, 581.95760f, (byte) 58, 20_000))));

	@Override
	protected int destructionMovieId() {
		return DESTRUCTION_MOVIE_ID;
	}

	@Override
	protected int emergencyExitNpcId() {
		return 834857;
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
			handleDredgionFissure(player, FISSURE_PASS_ITEM_ID, 1496.732f, 1557.6948f);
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
			spawn(SALD_NPC_ID, 1680.2438f, 1615.4294f, 566.652f, (byte) 61);
			spawn(SALD_FLAG_NPC_ID, 1680.2438f, 1615.4294f, 566.652f, (byte) 61);
		}, SALD_SPAWN_DELAY_MS);
		scheduleDefenseTask(() -> {
			spawn(DREDGION_FISSURE_NPC_ID, 971.33301f, 756.68567f, 2210.9631f, (byte) 0, 17);
			spawn(834318, 1436.2812f, 1460.8816f, 572.87805f, (byte) 1); //Cayrunerk.
			spawn(834319, 952.05225f, 753.11850f, 2207.4846f, (byte) 53); //Yamirunerk.
			spawn(834320, 1436.4160f, 1458.1833f, 572.87780f, (byte) 1); //Idorunerk.
			spawn(703401, 1436.4160f, 1458.1833f, 572.87780f, (byte) 1); //Idorunerk [Flag].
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
		spawn(834305, 1380.8705f, 1689.9844f, 573.12286f, (byte) 0); // 克伊琳 / Koirinerk.
		spawn(834306, 1382.1947f, 1687.0924f, 573.12286f, (byte) 9); // 索依隆隆 / Soirunerk.
		spawn(703410, 1382.1947f, 1687.0924f, 573.12286f, (byte) 9); //Sanctum Tank [Flag].
		spawn(834504, 1609.6289f, 1383.5377f, 563.48401f, (byte) 0, 542); //Turret Core 1.
		spawn(834505, 1544.2443f, 1383.5377f, 563.49438f, (byte) 0, 541); //Turret Core 2.
		spawn(834506, 1366.2909f, 1544.2992f, 569.03461f, (byte) 0, 236); //Turret Core 3.
		spawn(834507, 1366.2908f, 1478.9144f, 569.04498f, (byte) 0, 234); //Turret Core 4.
	}

	private void startAssaultLeaderWave() {
		deleteNpc(GERION_NPC_ID);
		deleteNpc(MYSTERIS_NPC_ID);
		deleteNpc(EREMITIA_NPC_ID);
		// 弗里吉达军团突击队长已出现。 / The Assault Leader of the Frigida Legion has appeared.
		sendMsgByRace(OFFICIAL_ASSAULT_MESSAGE_ID, Race.PC_ALL, 0);
		// 弗里吉达军团指挥官泽达斯已出现。 / Commander Zedas of the Frigida Legion has appeared.
		sendMsgByRace(ZEDAS_ARRIVAL_MESSAGE_ID, Race.PC_ALL, ZEDAS_ARRIVAL_DELAY_MS);
		spawn(COMMANDER_ZEDAS_FLAG_NPC_ID, 1532.3103f, 1511.6292f, 565.8826f, (byte) 61);
		spawnAssaultLeaderGroup();
	}

	private void spawnAssaultLeaderGroup() {
		// 龙族组 中 / Balaur Group Middle
		sp(220706, 1576.0831f, 1508.3297f, 572.50555f, (byte) 116, 0);
		sp(220709, 1576.1649f, 1514.678f, 572.50555f, (byte) 3, 2_000);
		sp(220710, 1571.3501f, 1508.3702f, 572.50555f, (byte) 119, 4_000);
		sp(220708, 1571.3691f, 1514.5658f, 572.50555f, (byte) 3, 6_000);
		// 龙族组 右 2 / Balaur Group Right 2
		sp(220706, 1542.7588f, 1536.1654f, 565.9535f, (byte) 34, 8_000);
		sp(220708, 1543.8932f, 1531.1261f, 565.93695f, (byte) 34, 10_000);
		sp(220710, 1541.026f, 1533.3767f, 565.93823f, (byte) 34, 12_000);
		sp(220709, 1546.6664f, 1534.1787f, 565.9389f, (byte) 34, 14_000);
		// 龙族组 右 1 / Balaur Group Right 1
		sp(220706, 1518.434f, 1536.2955f, 565.87897f, (byte) 39, 16_000);
		sp(220708, 1520.7388f, 1532.4022f, 565.9386f, (byte) 39, 18_000);
		sp(220710, 1516.8375f, 1532.7157f, 565.8791f, (byte) 39, 20_000);
		sp(220709, 1522.0991f, 1535.7375f, 565.8786f, (byte) 39, 22_000);
		// 龙族组 中心 / Balaur Group Center
		sp(220706, 1506.4653f, 1511.5436f, 565.94354f, (byte) 60, 24_000);
		sp(220708, 1512.14f, 1511.6593f, 565.9349f, (byte) 60, 26_000);
		sp(220710, 1509.4026f, 1508.2102f, 565.93884f, (byte) 60, 28_000);
		sp(220709, 1509.2242f, 1515.0634f, 565.93915f, (byte) 60, 30_000);
		// 龙族组 左 1 / Balaur Group Left 1
		sp(220706, 1518.2384f, 1486.9459f, 565.87897f, (byte) 79, 32_000);
		sp(220708, 1520.4506f, 1490.7148f, 565.8788f, (byte) 79, 34_000);
		sp(220710, 1522.1997f, 1487.0133f, 565.8786f, (byte) 79, 36_000);
		sp(220709, 1516.5223f, 1490.344f, 565.87915f, (byte) 79, 38_000);
		// 龙族组 左 2 / Balaur Group Left 2
		sp(220706, 1542.468f, 1486.7886f, 565.94574f, (byte) 84, 40_000);
		sp(220708, 1543.9023f, 1491.8698f, 565.93726f, (byte) 87, 42_000);
		sp(220710, 1546.442f, 1488.4353f, 565.9389f, (byte) 84, 44_000);
		sp(220709, 1541.1467f, 1489.9169f, 565.938f, (byte) 84, 46_000);
		// 杀星中心。 / Assassin Center.
		sp(220707, 1523.4915f, 1498.7505f, 565.91974f, (byte) 60, 48_000);
		sp(220707, 1519.6729f, 1520.7358f, 565.9195f, (byte) 61, 50_000);
		sp(COMMANDER_ZEDAS_NPC_ID, 1532.3103f, 1511.6292f, 565.8826f, (byte) 61, 52_000);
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
		spawn(220968, 1519.9136f, 1559.5645f, 573.25140f, (byte) 0);
		spawn(220969, 1570.5824f, 1537.7861f, 573.25537f, (byte) 0);
		spawn(220971, 1520.0000f, 1463.0000f, 573.25000f, (byte) 0);
		spawn(220972, 1455.0000f, 1511.5394f, 573.43011f, (byte) 0);
		spawn(220973, 1569.3729f, 1484.9878f, 573.33221f, (byte) 0);
	}
}
