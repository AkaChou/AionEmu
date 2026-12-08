package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_ACTION;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;
import com.aionemu.gameserver.world.zone.ZoneInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Future;

/**
 * 封印达努亚尔秘术馆副本事件处理器。
 * Instance event handler for Sealed Danuar Mysticarium.
 *
 * @author Encom
 */

@InstanceID(300480000)
public class SealedDanuarMysticariumInstance extends GeneralInstanceHandler {
	private static final int ANCIENT_RELIC_NPC_ID = 219979;
	private static final int DOOMTREAD_KURORES_NPC_ID = 219987;
	private static final int ANCIENT_BOX_TIMER_DELAY_MS = 300_000;
	private static final int TEST_SUBJECT_TIMER_DELAY_MS = 300_000;
	private static final int QUEST_TIMER_SECONDS = 300;
	private static final float RAID_X = 494.27405f;
	private static final float RAID_Y = 491.4183f;
	private static final float RAID_Z = 100.36539f;
	private static final byte RAID_HEADING = (byte) 106;
	private static final int REINFORCEMENTS_ANNOUNCEMENT = 1402822;
	private static final int MORE_TROOPS_ANNOUNCEMENT = 1402824;
	private static final int RAID_CLEARED_ANNOUNCEMENT = 1402827;
	private static final int COMMANDER_ANNOUNCEMENT = 1402828;
	private static final int REINFORCEMENTS_DELAY_MS = 3_000;
	private static final int BOSS_DELAY_MS = 410_000;
	private static final int RELIC_DOOR_OPEN_DELAY_MS = 5_000;
	private static final int FIRST_RAID_DELAY_MS = 10_000;
	private static final int RAID_INTERVAL_MS = 20_000;
	private static final int LAST_RAID_INDEX = 19;
	private static final Set<Integer> REINFORCEMENT_RAID_INDICES = Set.of(4, 7, 10, 11, 13, 15, 16, 18);
	private static final int[] PRISON_KEY_ITEM_IDS = {185000224, 185000225, 185000226};
	private static final Set<Integer> ANCIENT_BOX_NPC_IDS = Set.of(702700, 702701, 702702);
	private static final String ANCIENT_BOX_ZONE = "DANUAR_MYSTICARIUM_300480000";
	private static final String TEST_SUBJECT_ZONE = "TEST_SUBJECT_PRISON_300480000";

	/**
	 * 刷怪种族 / spawn race
	 */
	private Race spawnRace;
	/**
	 * raid 任务 / raid task
	 */
	private Future<?> raidTask;
	/** 古代宝箱计时是否已启动 / whether the ancient-box timer has started */
	private boolean ancientBoxTimerStarted;
	/** 试验体监狱计时是否已启动 / whether the test-subject timer has started */
	private boolean testSubjectTimerStarted;
	/**
	 * 门映射 / door map
	 */
	private Map<Integer, StaticDoor> doors;
	/** 小游戏 1 的古代宝箱 / ancient boxes for the first mini-game */
	private final List<Npc> ancientBoxes = new ArrayList<>();
	/** 小游戏 2 的试验体 / test subjects for the second mini-game */
	private final List<Npc> testSubjects = new ArrayList<>();

	/**
	 * NPC 刷新点。
	 * NPC spawn point.
	 *
	 * @param npcId NPC 模板 ID / NPC template id
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param heading 朝向 / heading
	 */
	private record NpcSpawn(int npcId, float x, float y, float z, byte heading) {
	}

	/**
	 * 突袭波次中的 NPC 顺序。
	 * NPC order within one raid wave.
	 *
	 * @param npcIds 按刷新顺序排列的 NPC 模板 ID / NPC template ids in spawn order
	 */
	private record RaidWave(List<Integer> npcIds) {
	}

	private static final List<NpcSpawn> ANCIENT_BOX_SPAWNS = List.of(
		new NpcSpawn(702700, 199.0f, 184.0f, 187.97449f, (byte) 77),
		new NpcSpawn(702700, 154.0f, 186.0f, 187.8586f, (byte) 76),
		new NpcSpawn(702700, 156.35754f, 235.06516f, 233.98196f, (byte) 3),
		new NpcSpawn(702700, 187.53642f, 206.76617f, 239.05104f, (byte) 37),
		new NpcSpawn(702700, 154.0f, 190.0f, 239.38611f, (byte) 37),
		new NpcSpawn(702700, 119.0f, 206.0f, 214.17435f, (byte) 107),
		new NpcSpawn(702700, 209.41882f, 243.28488f, 187.8586f, (byte) 89),
		new NpcSpawn(702700, 216.0f, 238.0f, 239.35832f, (byte) 89),
		new NpcSpawn(702700, 187.40462f, 250.03378f, 220.57263f, (byte) 113),
		new NpcSpawn(702700, 189.15202f, 227.8461f, 188.0184f, (byte) 104),
		new NpcSpawn(702700, 225.0f, 190.0f, 213.7326f, (byte) 88),
		new NpcSpawn(702700, 238.0f, 227.0f, 188.69992f, (byte) 72),
		new NpcSpawn(702700, 177.7483f, 248.3171f, 207.84833f, (byte) 67),
		new NpcSpawn(702700, 220.70958f, 231.82932f, 213.74495f, (byte) 81),
		new NpcSpawn(702700, 239.0f, 189.0f, 188.69992f, (byte) 38),
		new NpcSpawn(702700, 228.31386f, 202.82614f, 239.83826f, (byte) 53),
		new NpcSpawn(702700, 189.0f, 168.0f, 213.73257f, (byte) 77),
		new NpcSpawn(702700, 148.0f, 206.0f, 213.73239f, (byte) 60),
		new NpcSpawn(702700, 148.89395f, 219.80585f, 187.8586f, (byte) 110),
		new NpcSpawn(702700, 256.0f, 206.0f, 214.492f, (byte) 5),
		new NpcSpawn(702702, 179.30707f, 249.94772f, 240.14725f, (byte) 116),
		new NpcSpawn(702702, 168.0f, 246.0f, 189.56546f, (byte) 58),
		new NpcSpawn(702702, 147.0f, 253.0f, 213.97218f, (byte) 62),
		new NpcSpawn(702702, 194.73796f, 168.25473f, 239.70554f, (byte) 45),
		new NpcSpawn(702702, 201.48772f, 207.74902f, 238.82117f, (byte) 78),
		new NpcSpawn(702702, 217.0f, 160.0f, 213.896f, (byte) 78),
		new NpcSpawn(702702, 255.0f, 213.0f, 188.69994f, (byte) 69));

	private static final List<NpcSpawn> TEST_SUBJECT_SPAWNS = List.of(
		new NpcSpawn(219963, 212.50705f, 509.4579f, 153.22841f, (byte) 114),
		new NpcSpawn(219964, 225.22668f, 529.2708f, 153.03906f, (byte) 103),
		new NpcSpawn(219965, 241.73491f, 541.0339f, 152.59001f, (byte) 97),
		new NpcSpawn(219966, 261.88104f, 545.0504f, 150.50136f, (byte) 90),
		new NpcSpawn(219967, 295.09076f, 547.3589f, 148.7211f, (byte) 92),
		new NpcSpawn(219968, 316.75458f, 543.8562f, 148.79962f, (byte) 84),
		new NpcSpawn(219969, 336.1346f, 532.2977f, 148.47159f, (byte) 75),
		new NpcSpawn(219978, 345.93323f, 512.3764f, 148.18051f, (byte) 66));

	private static final List<RaidWave> RAID_WAVES = List.of(
		new RaidWave(List.of(219985, 219983)),
		new RaidWave(List.of(219986)),
		new RaidWave(List.of(219985, 219983)),
		new RaidWave(List.of(219986)),
		new RaidWave(List.of(219980)),
		new RaidWave(List.of(219986)),
		new RaidWave(List.of(219985, 219983, 219983)),
		new RaidWave(List.of(219980)),
		new RaidWave(List.of(219985, 219984, 219984)),
		new RaidWave(List.of(219985, 219985)),
		new RaidWave(List.of(219981, 219982)),
		new RaidWave(List.of(219980)),
		new RaidWave(List.of(219985, 219984, 219984)),
		new RaidWave(List.of(219980)),
		new RaidWave(List.of(219982)),
		new RaidWave(List.of(219981, 219985, 219986)),
		new RaidWave(List.of(219980)),
		new RaidWave(List.of(219984, 219984)),
		new RaidWave(List.of(219981, 219982, 219984)),
		new RaidWave(List.of(219985, 219986)));

	/**
	 * 副本创建时初始化逻辑。
	 * Initialize logic when the instance is created.
	 *
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		doors = instance.getDoors();
	}

	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 *
	 * @param npc NPC / npc
	 */
	@Override
	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		if (ANCIENT_BOX_NPC_IDS.contains(npcId)) {
			int keyItemId = PRISON_KEY_ITEM_IDS[Rnd.get(PRISON_KEY_ITEM_IDS.length)];
			dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, keyItemId, 1));
		} else if (npcId == DOOMTREAD_KURORES_NPC_ID) {
			addRandomDrop(dropItems, npcId, MINION_CONTRACT_DROPS_TWO_EACH);
		}
	}

	private void spawnSealedMysticariumRace() {
		final int soloSet = spawnRace == Race.ASMODIANS ? 731584 : 731583;
		final int soloGuide = spawnRace == Race.ASMODIANS ? 805220 : 805219;
		spawn(soloSet, 167.55927f, 122.991554f, 231.67175f, (byte) 118);
		spawn(soloGuide, 171.01581f, 128.56917f, 231.66145f, (byte) 107);
	}

	/**
	 * 玩家进入副本时处理。
	 * Handle a player entering the instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(Player player) {
		super.onInstanceCreate(instance);
		if (spawnRace == null) {
			spawnRace = player.getRace();
			spawnSealedMysticariumRace();
		}
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 *
	 * @param npc NPC / npc
	 */
	@Override
	public void onDie(Npc npc) {
		switch (npc.getObjectTemplate().getTemplateId()) {
			case 219980: //Sheban Espionage Cavalry.
			case 219981: //Sheban Espionage Combatant.
			case 219982: //Sheban Espionage Assassin.
			case 219983: //Sheban Grunt.
			case 219984: //Sheban Gunner.
			case 219985: //MuMu Test Subject.
			case 219986: //Sprigg Test Subject.
				despawnNpc(npc);
				break;
			case DOOMTREAD_KURORES_NPC_ID: //Doomtread Kurores.
				despawnNpc(npc);
				deleteNpc(ANCIENT_RELIC_NPC_ID); //Ancient Danuar Relic.
				raidTask.cancel(true);
				// 成功逃脱消息（注释掉的调试输出）。 / sendMsg("[SUCCES]: You have finished <Sealed Danuar Mysticarium>");
				spawn(701572, 556.5924f, 416.37885f, 96.81002f, (byte) 43); //Sealed Danuar Mysticarium Exit.
				break;
		}
	}

	private void startAncientBoxTimer() {
		// 找到监狱��匙以击败内部怪物。 / Locate the prison keys to defeat the monsters inside.
		sendMsgByRace(1402801, Race.PC_ALL, 0);
		// 图书馆内所有怪物与钥匙箱已消失。 / All monsters and key boxes in the library have disappeared.
		sendMsgByRace(1402805, Race.PC_ALL, 300000);
		// 图书馆内所有怪物与钥匙箱将在 1 分钟后消失。 / All monsters and key boxes in the library will disappear in 1 minute.
		this.sendMessage(1402802, 4 * 60 * 1000);
		ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				spawn(702715, 172.09422f, 206.95068f, 188.01584f, (byte) 118); //Experimental Prison Teleporter.
				deleteNpcs(ancientBoxes);
			}
		}, ANCIENT_BOX_TIMER_DELAY_MS);
	}

	private void startTestSubjectPrisonTimer() {
		// 抓住藏在欧比斯裂隙中的罪犯。 / Catch the criminals hiding in the Abyss Rift.
		sendMsgByRace(1402811, Race.PC_ALL, 0);
		// 所有怪物将在 30 秒后消失。 / All monsters will disappear in 30 seconds.
		sendMsgByRace(1402814, Race.PC_ALL, 270000);
		// 所有怪物即将消失。 / All monsters will disappear in a moment.
		sendMsgByRace(1402815, Race.PC_ALL, 290000);
		// 所有怪物已消失，通往神器库的门已打开。 / All monsters have disappeared and the door to the Artifact Repository has opened.
		sendMsgByRace(1402816, Race.PC_ALL, 300000);
		// 所有怪物将在 2 分钟后消失。 / All monsters will disappear in 2 minutes.
		this.sendMessage(1402812, 3 * 60 * 1000);
		// 所有怪物将在 1 分钟后消失。 / All monsters will disappear in 1 minute.
		this.sendMessage(1402813, 4 * 60 * 1000);
		ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				deleteNpcs(testSubjects);
				spawn(702717, 331.80203f, 495.63107f, 147.172f, (byte) 44); //Sealed Danuar Mysticarium Exit.
			}
		}, TEST_SUBJECT_TIMER_DELAY_MS);
	}

	/**
	 * 玩家对 NPC 使用物品完成时处理。
	 * Handle item-use finish on an NPC.
	 *
	 * @param player 玩家 / player
	 * @param npc    NPC / npc
	 */
	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		if (npc.getNpcId() == ANCIENT_RELIC_NPC_ID) { //Ancient Danuar Relic.
				// 在增援到达前，保护古代达努阿尔神器免受贝里特拉部队攻击。 / Protect the ancient Danuar artifacts from Beritra's troops until reinforcements arrive.
				sendMsgByRace(1402821, Race.PC_ALL, 0);
				// 怪物即将进攻。 / Monsters will attack in a moment.
				sendMsgByRace(1402830, Race.PC_ALL, 3000);
				ThreadPoolManager.getInstance().schedule(() -> doors.get(4).setOpen(true),
					RELIC_DOOR_OPEN_DELAY_MS);
				for (int raidIndex = 0; raidIndex < RAID_WAVES.size(); raidIndex++) {
					int index = raidIndex;
					raidTask = ThreadPoolManager.getInstance().schedule(() -> startScheduledRaid(index),
						(long) FIRST_RAID_DELAY_MS + (long) raidIndex * RAID_INTERVAL_MS);
				}
				raidTask = ThreadPoolManager.getInstance().schedule(() -> {
					startMysticariumBoss();
					sendMsgByRace(COMMANDER_ANNOUNCEMENT, Race.PC_ALL, 0);
				}, BOSS_DELAY_MS);
		}
	}

	/**
	 * 按波次表刷出突袭怪物并发送对应提示。
	 * Spawns the NPCs of one table-driven raid wave and sends its announcements.
	 *
	 * @param raidIndex 波次下标 / wave index
	 */
	private void startScheduledRaid(int raidIndex) {
		startMysticariumRaid(RAID_WAVES.get(raidIndex));
		if (REINFORCEMENT_RAID_INDICES.contains(raidIndex)) {
			sendMsgByRace(REINFORCEMENTS_ANNOUNCEMENT, Race.PC_ALL, 0);
			sendMsgByRace(MORE_TROOPS_ANNOUNCEMENT, Race.PC_ALL, REINFORCEMENTS_DELAY_MS);
		}
		if (raidIndex == LAST_RAID_INDEX) {
			sendMsgByRace(RAID_CLEARED_ANNOUNCEMENT, Race.PC_ALL, 0);
		}
	}

	/**
	 * 玩家进入区域时处理。
	 * Handle a player entering a zone.
	 *
	 * @param player 玩家 / player
	 * @param zone   区域 / zone
	 */
	@Override
	public void onEnterZone(Player player, ZoneInstance zone) {
		String zoneName = zone.getAreaTemplate().getZoneName().name();
		if (zoneName.equals(ANCIENT_BOX_ZONE)) {
			if (!ancientBoxTimerStarted) {
				ancientBoxTimerStarted = true;
				startAncientBoxTimer();
				sendQuestTimer();
				spawnAll(ANCIENT_BOX_SPAWNS, ancientBoxes);
			}
		} else if (zoneName.equals(TEST_SUBJECT_ZONE)) {
			if (!testSubjectTimerStarted) {
				testSubjectTimerStarted = true;
				startTestSubjectPrisonTimer();
				sendQuestTimer();
				spawnAll(TEST_SUBJECT_SPAWNS, testSubjects);
			}
		}
	}

	private void sendQuestTimer() {
		instance.doOnAllPlayers(member -> {
			if (member.isOnline()) {
				PacketSendUtility.sendPacket(member, new SM_QUEST_ACTION(0, QUEST_TIMER_SECONDS));
			}
		});
	}

	private void spawnAll(List<NpcSpawn> spawns, List<Npc> spawnedNpcs) {
		for (NpcSpawn spawnPoint : spawns) {
			spawnedNpcs.add((Npc) spawn(spawnPoint.npcId(), spawnPoint.x(), spawnPoint.y(),
				spawnPoint.z(), spawnPoint.heading()));
		}
	}

	private void raidMysticarium(final Npc npc) {
		scheduleRushToPlayers(npc);
	}

	/**
	 * 按波次表刷出一组突袭怪物。
	 * Spawns one table-driven raid wave.
	 *
	 * @param wave 波次配置 / wave configuration
	 */
	private void startMysticariumRaid(RaidWave wave) {
		for (int npcId : wave.npcIds()) {
			raidMysticarium((Npc) spawn(npcId, RAID_X, RAID_Y, RAID_Z, RAID_HEADING));
		}
	}

	/**
	 * 处理 startMysticariumBoss。
	 * Handle startMysticariumBoss.
	 */
	public void startMysticariumBoss() {
		raidMysticarium((Npc) spawn(DOOMTREAD_KURORES_NPC_ID, RAID_X, RAID_Y, RAID_Z, RAID_HEADING));
	}
}
