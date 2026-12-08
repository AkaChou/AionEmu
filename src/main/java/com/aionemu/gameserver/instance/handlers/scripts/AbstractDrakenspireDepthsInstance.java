package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.VisibleObject;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_ACTION;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.Map;
import java.util.concurrent.Future;

/**
 * 龙脊深渊剧情版与任务版的共享事件处理器。
 * Shared event handler for the story and quest Drakenspire Depths instances.
 * <p>两图共享破壁双生首领、遗物倒计时、封印波次、终点入口、魔影之门与副本销毁保护；
 * 入场流程、种族场景和贝里特拉战斗链仍由具体子类处理。
 * Both maps share the breakwall twins, relic countdown, seal waves, terminal entrance, wave door and
 * teardown guards; entry flow, race scenes and the Beritra fight chain stay in the concrete subclasses.</p>
 */
public abstract class AbstractDrakenspireDepthsInstance extends GeneralInstanceHandler {
	private static final int BREAKWALL_TWIN_EAST_NPC_ID = 702695;
	private static final int BREAKWALL_TWIN_WEST_NPC_ID = 702696;
	private static final int BREAKWALL_TWIN_EAST_ENTITY_ID = 408;
	private static final int BREAKWALL_TWIN_WEST_ENTITY_ID = 409;
	private static final float BREAKWALL_TWIN_X = 558.32593f;
	private static final float BREAKWALL_TWIN_EAST_Y = 152.40855f;
	private static final float BREAKWALL_TWIN_WEST_Y = 212.02460f;
	private static final float BREAKWALL_TWIN_Z = 1683.0303f;
	private static final int RELIC_ENTRANCE_ENTITY_ID = 50;
	private static final float RELIC_ENTRANCE_X = 635.69067f;
	private static final float RELIC_ENTRANCE_Y = 959.46039f;
	private static final float RELIC_ENTRANCE_Z = 1615.0714f;
	private static final int WAVE_DOOR_NPC_ID = 731581;
	private static final int WAVE_DOOR_ENTITY_ID = 548;
	private static final float WAVE_DOOR_X = 635.3889f;
	private static final float WAVE_DOOR_Y = 784.05261f;
	private static final float WAVE_DOOR_Z = 1596.7184f;
	private static final int SIEGE_WEAPON_ELYOS_NPC_ID = 702719;
	private static final int SIEGE_WEAPON_ASMODIAN_NPC_ID = 702720;
	private static final float SIEGE_WEAPON_X = 635.24457f;
	private static final float SIEGE_WEAPON_Y = 890.4639f;
	private static final float SIEGE_WEAPON_Z = 1600.5914f;
	private static final float[][] SIEGE_GUARD_POSITIONS = {
		{631.6413f, 847.15717f, 1599.8486f, 90},
		{639.45526f, 847.40265f, 1599.9614f, 90},
		{635.39325f, 886.9716f, 1600.7146f, 90},
		{635.0717f, 901.48553f, 1600.49f, 89},
		{640.8788f, 891.53687f, 1600.5566f, 94},
		{629.2198f, 891.1963f, 1600.5817f, 92}
	};
	private static final int EXIT_NPC_ID = 731548;
	private static final float EXIT_X = 147.01088f;
	private static final float EXIT_Y = 517.9374f;
	private static final float EXIT_Z = 1749.5007f;
	private static final int OMINOUS_DARKNESS_NPC_ID = 702769;
	private static final float OMINOUS_DARKNESS_X = 152.10716f;
	private static final float OMINOUS_DARKNESS_Y = 518.6436f;
	private static final float OMINOUS_DARKNESS_Z = 1749.5945f;
	private static final int RELIC_CORE_NPC_ID = 731578;
	private static final float RELIC_CORE_X = 152.10033f;
	private static final float RELIC_CORE_Y = 518.63507f;
	private static final float RELIC_CORE_Z = 1749.605f;
	private static final int RELIC_CORE_ENTITY_ID = 211;
	private static final int BERITRA_CLOAK_NPC_ID = 833012;
	private static final float BERITRA_CLOAK_X = 152.30666f;
	private static final float BERITRA_CLOAK_Y = 522.0088f;
	private static final float BERITRA_CLOAK_Z = 1749.5466f;
	private static final int BERITRA_SACRED_BEAST_NPC_ID = 833015;
	private static final float BERITRA_SACRED_BEAST_X = 161.93251f;
	private static final float BERITRA_SACRED_BEAST_Y = 518.47626f;
	private static final float BERITRA_SACRED_BEAST_Z = 1749.4482f;
	private static final long RELIC_COUNTDOWN_MILLIS = 420000L;
	private static final int RELIC_COUNTDOWN_SECONDS = 420;
	private static final int ENDING_THANKS_SHOUT = 1501326;
	private static final int ENDING_FAREWELL_SHOUT = 1501327;
	private static final int ENDING_THANKS_DELAY_MILLIS = 12000;
	private static final int ENDING_FAREWELL_DELAY_MILLIS = 22000;
	private static final int DETACHMENT_SPAWN_DELAY_MILLIS = 15000;
	private static final int RELIC_ENTRANCE_OPEN_DELAY_MILLIS = 30000;
	private static final int WAVE_ONE_DOOR_ID = 271;
	private static final int WAVE_THREE_DOOR_ID = 267;
	private static final int WAVE_FOUR_DOOR_EAST_ID = 7;
	private static final int WAVE_FOUR_DOOR_WEST_ID = 310;
	private static final int WAVE_FIVE_DOOR_EAST_ID = 210;
	private static final int WAVE_FIVE_DOOR_WEST_ID = 312;
	private static final long RAID_WAVE_OPEN_MILLIS = 30000L;
	private static final long RAID_WAVE_SECOND_MILLIS = 65000L;
	private static final long RAID_WAVE_SECOND_BACKUP_MILLIS = 67000L;
	private static final long RAID_WAVE_THIRD_MILLIS = 87000L;
	protected static final long RAID_WAVE_FINAL_MILLIS = 15000L;
	private static final float[][] ADVANCE_SQUAD_POSITIONS = {
		{811.5f, 583.0642f, 1701.0447f, 32},
		{810.85767f, 588.2299f, 1701.0449f, 32}
	};
	private static final float[][] SEAL_WAVE_TARGETS = {
		{632.21173f, 887.62164f, 1600.698f},
		{638.4854f, 889.0385f, 1600.6517f},
		{638.0168f, 896.49756f, 1600.4114f},
		{631.50134f, 895.16174f, 1600.5238f}
	};

	/** 遗物倒计时退出任务 / relic-countdown exit task. */
	protected Future<?> drakenspireTask;
	/** 门映射 / door map. */
	private Map<Integer, StaticDoor> doors;

	/**
	 * 返回本图的遗物入口 NPC 模板。
	 * Return this map's relic-entrance NPC template.
	 * @return 遗物入口 NPC 模板 ID / relic-entrance NPC template id
	 */
	protected abstract int relicEntranceNpcId();

	/** 刷出第一波突袭小队 / spawn the first raid wave. */
	protected abstract void startRaidSeal1();

	/** 刷出第二波突袭小队 / spawn the second raid wave. */
	protected abstract void startRaidSeal2();

	/** 刷出第二波补位小队 / spawn the second-wave backup. */
	protected abstract void startRaidSeal2_1();

	/** 刷出第三波突袭小队 / spawn the third raid wave. */
	protected abstract void startRaidSeal3();

	/** 刷出第四波突袭小队 / spawn the fourth raid wave. */
	protected abstract void startRaidSeal4();

	/** 刷出第四波补位小队 / spawn the fourth-wave backup. */
	protected abstract void startRaidSeal5();

	/** 刷出第五波突袭小队 / spawn the fifth raid wave. */
	protected abstract void startRaidSeal6();

	/**
	 * 副本创建时载入门映射。
	 * Load the door map when the instance is created.
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		doors = instance.getDoors();
	}

	/**
	 * 刷出破壁双生首领。
	 * Spawn the breakwall twin bosses.
	 */
	protected final void spawnBreakwallTwinBosses() {
		spawnWithEntityId(BREAKWALL_TWIN_EAST_NPC_ID, BREAKWALL_TWIN_X, BREAKWALL_TWIN_EAST_Y,
			BREAKWALL_TWIN_Z, BREAKWALL_TWIN_EAST_ENTITY_ID);
		spawnWithEntityId(BREAKWALL_TWIN_WEST_NPC_ID, BREAKWALL_TWIN_X, BREAKWALL_TWIN_WEST_Y,
			BREAKWALL_TWIN_Z, BREAKWALL_TWIN_WEST_ENTITY_ID);
	}

	/**
	 * 刷出遗物入口。
	 * Spawn the relic entrance.
	 */
	protected final void spawnRelicEntrance() {
		spawnWithEntityId(relicEntranceNpcId(), RELIC_ENTRANCE_X, RELIC_ENTRANCE_Y, RELIC_ENTRANCE_Z,
			RELIC_ENTRANCE_ENTITY_ID);
	}

	/**
	 * 刷出主神使者的攻城武器。
	 * Spawn the Empyrean Herald's siege weapon.
	 * @param sceneRace 场景阵营 / scene race
	 */
	protected final void spawnEmpyreanSiegeWeapon(Race sceneRace) {
		int npcId = sceneRace == Race.ASMODIANS ? SIEGE_WEAPON_ASMODIAN_NPC_ID : SIEGE_WEAPON_ELYOS_NPC_ID;
		spawn(npcId, SIEGE_WEAPON_X, SIEGE_WEAPON_Y, SIEGE_WEAPON_Z, (byte) 90);
	}

	/**
	 * 刷出封印波次的四名推进者。
	 * Spawn the four seal-wave advance guards.
	 * @param npcId 推进者 NPC 模板 ID / advance-guard NPC template id
	 */
	protected final void spawnSealWave(int npcId) {
		for (float[] target : SEAL_WAVE_TARGETS) {
			moveSealGuardForward((Npc) spawn(npcId, 636.07764f, 846.96954f, 1599.9142f, (byte) 30),
				target[0], target[1], target[2]);
		}
	}

	/**
	 * 刷出天族封印波次推进者。
	 * Spawn the Elyos seal-wave advance guards.
	 */
	protected final void spawnElyosSealWave() {
		spawnSealWave(209722);
	}

	/**
	 * 刷出魔族封印波次推进者。
	 * Spawn the Asmodian seal-wave advance guards.
	 */
	protected final void spawnAsmodianSealWave() {
		spawnSealWave(209787);
	}

	/**
	 * 刷出封印场景的结束队伍。
	 * Spawn the ending squad of the seal scene.
	 * @param sceneRace 场景阵营 / scene race
	 */
	protected final void spawnSealEndingScene(Race sceneRace) {
		boolean asmodian = sceneRace == Race.ASMODIANS;
		spawn(asmodian ? 209804 : 209739, 156.73125f, 518.6457f, 1749.5138f, (byte) 0);
		int guardNpcId = asmodian ? 209807 : 209742;
		spawn(guardNpcId, 155.51422f, 514.9752f, 1749.5044f, (byte) 106);
		spawn(guardNpcId, 155.3807f, 521.9788f, 1749.5118f, (byte) 15);
		spawn(guardNpcId, 148.80602f, 521.83466f, 1749.516f, (byte) 45);
		spawn(guardNpcId, 148.60063f, 515.0635f, 1749.5034f, (byte) 75);
	}

	/**
	 * 刷出魔影之门。
	 * Spawn the wave door.
	 */
	protected final void spawnWaveDoor() {
		spawnWithEntityId(WAVE_DOOR_NPC_ID, WAVE_DOOR_X, WAVE_DOOR_Y, WAVE_DOOR_Z, WAVE_DOOR_ENTITY_ID);
	}

	/**
	 * 启动遗物倒计时与强制退出。
	 * Start the relic countdown and forced exit.
	 */
	protected final void startDrakenspireTimer() {
		// 贝里特拉变身为龙。 / Beritra transforms into a dragon.
		sendMsgByRace(1402721, Race.PC_ALL, 0);
		// 遗物将在 7 分钟后提取完毕，贝里特拉将消失。 / Beritra will disappear when the relic is completely extracted in 7 minutes.
		sendMsgByRace(1402722, Race.PC_ALL, 10000);
		// 遗物即将提取完毕，贝里特拉将消失。 / Beritra will disappear when the relic is completely extracted in a moment.
		sendMsgByRace(1402726, Race.PC_ALL, 390000);
		// 遗物将在 5 分钟后提取完毕，贝里特拉将消失。 / Beritra will disappear when the relic is completely extracted in 5 minutes.
		sendMessage(1402724, 2 * 60 * 1000);
		// 遗物将在 1 分钟后提取完毕，贝里特拉将消失。 / Beritra will disappear when the relic is completely extracted in 1 minute.
		sendMessage(1402725, 6 * 60 * 1000);
		// 龙主遗物提取完成，贝里特拉已消失。 / The extraction of the Balaur Lord's Relic is complete and Beritra has disappeared.
		sendMessage(1402720, 7 * 60 * 1000);
		instance.doOnAllPlayers(member -> {
			if (!member.isOnline()) {
				return;
			}
			drakenspireTask = ThreadPoolManager.getInstance().schedule(() -> {
				instance.doOnAllPlayers(this::onExitInstance);
				onInstanceDestroy();
			}, RELIC_COUNTDOWN_MILLIS);
		});
	}

	/**
	 * 向指定玩家发送遗物倒计时剩余时间。
	 * Send the remaining relic-countdown time to the given player.
	 * @param player 目标玩家 / target player
	 */
	protected final void sendRelicCountdown(Player player) {
		PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, RELIC_COUNTDOWN_SECONDS));
	}

	/**
	 * 播放击败贝里特拉后的结束场景。
	 * Play the ending scene after Beritra is defeated.
	 * @param sceneRace 场景阵营 / scene race
	 * @param delayMillis 进入场景前的延迟毫秒 / delay in milliseconds before the scene starts
	 * @param sceneNpcId 负责台词的场景 NPC / scene NPC that speaks the closing lines
	 * @param spareRelicObjects 是否刷出额外的遗物装饰物 / whether to spawn the extra relic decorations
	 */
	protected final void playDrakenspireEnding(Race sceneRace, long delayMillis, int sceneNpcId,
		boolean spareRelicObjects) {
		scheduleInstanceTask(() -> {
			spawnSealEndingScene(sceneRace);
			if (drakenspireTask != null) {
				drakenspireTask.cancel(true);
			}
			// 黑暗封印已被摧毁。 / The Seal of Darkness has been destroyed.
			sendMsgByRace(1403008, Race.PC_ALL, 0);
			// 代理人的武器内部正在发生反应。 / A reaction is taking place inside the agent's weapon.
			sendMsgByRace(1403012, Race.PC_ALL, 5000);
			sendMsg("[Congratulation]: you finish <Drakenspire Depths>");
			spawn(EXIT_NPC_ID, EXIT_X, EXIT_Y, EXIT_Z, (byte) 2); //Drakenspire Depths Exit.
			if (spareRelicObjects) {
				spawn(OMINOUS_DARKNESS_NPC_ID, OMINOUS_DARKNESS_X, OMINOUS_DARKNESS_Y, OMINOUS_DARKNESS_Z,
					(byte) 68); //Ominous Darkness.
				spawn(RELIC_CORE_NPC_ID, RELIC_CORE_X, RELIC_CORE_Y, RELIC_CORE_Z, (byte) 0,
					RELIC_CORE_ENTITY_ID);
				spawn(BERITRA_CLOAK_NPC_ID, BERITRA_CLOAK_X, BERITRA_CLOAK_Y, BERITRA_CLOAK_Z,
					(byte) 88); //Cloak Of Balaur Lord Beritra.
				spawn(BERITRA_SACRED_BEAST_NPC_ID, BERITRA_SACRED_BEAST_X, BERITRA_SACRED_BEAST_Y,
					BERITRA_SACRED_BEAST_Z, (byte) 59); //Sacred Beast Of Balaur Lord Beritra.
			}
			Npc sceneNpc = getNpc(sceneNpcId);
			// 贝里特拉或许逃脱了，但我们已拿下龙脊深渊。干得好。 / Beritra may have gotten away, but we've taken Drakenspire Depths. You've done an excellent job.
			NpcShoutsService.getInstance().sendMsg(sceneNpc, ENDING_THANKS_SHOUT, sceneNpc.getObjectId(), 0,
				ENDING_THANKS_DELAY_MILLIS);
			// 贝里特拉逃走了！他或许逃脱，但我们给他留下了深刻印象！ / Beritra has fled! He may have escaped, but we gave him something to remember us by!
			NpcShoutsService.getInstance().sendMsg(sceneNpc, ENDING_FAREWELL_SHOUT, sceneNpc.getObjectId(), 0,
				ENDING_FAREWELL_DELAY_MILLIS);
			instance.doOnAllPlayers(member -> {
				if (member.isOnline()) {
					PacketSendUtility.sendPacket(member, new SM_QUEST_ACTION(0, 0));
				}
			});
		}, delayMillis);
	}

	/**
	 * 刷出并播放奥里萨场景的两名推进小队 NPC。
	 * Spawn and voice the two advance-squad NPCs of the Orissan scene.
	 * @param leadNpcId 先头 NPC 模板 ID / lead NPC template id
	 * @param talkerNpcId 负责喊话的 NPC 模板 ID / NPC template id that speaks
	 */
	protected final void spawnAdvanceSquadWithDialogue(int leadNpcId, int talkerNpcId) {
		spawn(leadNpcId, ADVANCE_SQUAD_POSITIONS[0][0], ADVANCE_SQUAD_POSITIONS[0][1],
			ADVANCE_SQUAD_POSITIONS[0][2], (byte) ADVANCE_SQUAD_POSITIONS[0][3]);
		spawn(talkerNpcId, ADVANCE_SQUAD_POSITIONS[1][0], ADVANCE_SQUAD_POSITIONS[1][1],
			ADVANCE_SQUAD_POSITIONS[1][2], (byte) ADVANCE_SQUAD_POSITIONS[1][3]);
		Npc talker = getNpc(talkerNpcId);
		// 天族/魔族精锐开始推进。 / The Empyrean Elite advance as the detachment moves forward.
		NpcShoutsService.getInstance().sendMsg(talker, 1402727, talker.getObjectId(), 0, 2000);
		NpcShoutsService.getInstance().sendMsg(talker, 1402728, talker.getObjectId(), 0, 6000);
		NpcShoutsService.getInstance().sendMsg(talker, 1402729, talker.getObjectId(), 0, 10000);
		NpcShoutsService.getInstance().sendMsg(talker, 1402730, talker.getObjectId(), 0, 14000);
	}

	/**
	 * 排定分遣队对话与遗物入口开启。
	 * Schedule the detachment dialogue and the relic-entrance opening.
	 * @param detachmentNpcId 分遣队 NPC 模板 ID / detachment NPC template id
	 */
	protected final void scheduleDetachmentRelicScene(int detachmentNpcId) {
		ThreadPoolManager.getInstance().schedule(() -> {
			Npc detachment = getNpc(detachmentNpcId);
			// 多亏你，分遣队毫无损失通过。干得好！ / Thanks to you, the Detachment got through without any losses. Excellent work!
			NpcShoutsService.getInstance().sendMsg(detachment, 1501314, detachment.getObjectId(), 0, 0);
			// 此地受黑暗力量保护，无法摧毁。 / This place is protected by a dark power. It cannot be destroyed.
			NpcShoutsService.getInstance().sendMsg(detachment, 1501312, detachment.getObjectId(), 0, 6000);
			// 黑暗阻挡了道路。是时候使用主神的攻城武器了。 / Darkness blocks our path. It is time to use the Empyrean Lord's siege weapon.
			NpcShoutsService.getInstance().sendMsg(detachment, 1501318, detachment.getObjectId(), 0, 12000);
		}, DETACHMENT_SPAWN_DELAY_MILLIS);
		ThreadPoolManager.getInstance().schedule(() -> {
			spawnRelicEntrance();
			killNpcs(getNpcs(700545));
			Npc detachment = getNpc(detachmentNpcId);
			// 主神的风暴加农已轰开黑暗封印。 / The Empyrean Lord's Stormcannon has blown open the Seal of Darkness.
			sendMsgByRace(1402711, Race.PC_ALL, 0);
			// 充能完成！开火！！ / Charge complete! Fire!!
			NpcShoutsService.getInstance().sendMsg(detachment, 1501320, detachment.getObjectId(), 0, 0);
			// 谢谢。现在，让我们把战斗带给贝里特拉！ / Thank you. Now, let's bring the fight to Beritra!
			NpcShoutsService.getInstance().sendMsg(detachment, 1501321, detachment.getObjectId(), 0, 6000);
		}, RELIC_ENTRANCE_OPEN_DELAY_MILLIS);
	}

	/**
	 * 排定分遣队推进对话。
	 * Schedule the advancing-detachment dialogue.
	 * @param detachmentNpcId 分遣队 NPC 模板 ID / detachment NPC template id
	 */
	protected final void scheduleDetachmentAdvanceDialogue(int detachmentNpcId) {
		ThreadPoolManager.getInstance().schedule(() -> {
			Npc detachment = getNpc(detachmentNpcId);
			// 多亏你，分遣队毫无损失通过。干得好！ / Thanks to you, the Detachment got through without any losses. Excellent work!
			NpcShoutsService.getInstance().sendMsg(detachment, 1501314, detachment.getObjectId(), 0, 0);
			// 此地受黑暗力量保护，无法摧毁。 / This place is protected by a dark power. It cannot be destroyed.
			NpcShoutsService.getInstance().sendMsg(detachment, 1501312, detachment.getObjectId(), 0, 6000);
			// 让我炸开一条路…… / Just let me blast us a path...
			NpcShoutsService.getInstance().sendMsg(detachment, 1501310, detachment.getObjectId(), 0, 12000);
		}, 35000L);
	}

	/**
	 * 排定分遣队完成炸路后的收尾对话。
	 * Schedule the detachment closing dialogue after the path is blasted open.
	 * @param detachmentNpcId 分遣队 NPC 模板 ID / detachment NPC template id
	 * @param race 接收消息的阵营 / race that receives the messages
	 * @param delayMillis 延迟毫秒 / delay in milliseconds
	 */
	protected final void scheduleDetachmentClosingDialogue(int detachmentNpcId, Race race, long delayMillis) {
		ThreadPoolManager.getInstance().schedule(() -> {
			killNpcs(getNpcs(700546));
			Npc detachment = getNpc(detachmentNpcId);
			// 分遣队继续推进。 / The detachment continues to advance.
			sendMsgByRace(1403000, race, 0);
			// 在魂消迷宫滑翔以使用风道。 / Glide at the Soulfade Labyrinth to use the wind road.
			sendMsgByRace(1402941, race, 5000);
			// 现在可以通过了。 / We can get through now.
			NpcShoutsService.getInstance().sendMsg(detachment, 1501311, detachment.getObjectId(), 0, 0);
			// 请多保重。 / Please take care.
			NpcShoutsService.getInstance().sendMsg(detachment, 1501313, detachment.getObjectId(), 0, 6000);
		}, delayMillis);
	}

	/**
	 * 按固定节奏排定前三波突袭与对应开门。
	 * Schedule the first three raid waves and their door openings at the fixed cadence.
	 * @param race 接收消息的阵营 / race that receives the messages
	 */
	protected final void scheduleRaidSealProgression(Race race) {
		ThreadPoolManager.getInstance().schedule(() -> {
			startRaidSeal1();
			openDoor(WAVE_ONE_DOOR_ID);
			// 古赫纳军团指挥官维尔沙已出现。必须击败所有队长与指挥官。 / The Guhena Legion's Commander Virtsha has appeared. You must defeat every captain and commander.
			sendMsgByRace(1402710, race, 0);
		}, RAID_WAVE_OPEN_MILLIS);
		ThreadPoolManager.getInstance().schedule(() -> {
			startRaidSeal2();
			// 古赫纳军团第二波进攻开始。还将有三波。 / The Guhena Legion's second wave of attack has started. There will be three more attack waves.
			sendMsgByRace(1402707, race, 0);
		}, RAID_WAVE_SECOND_MILLIS);
		ThreadPoolManager.getInstance().schedule(this::startRaidSeal2_1, RAID_WAVE_SECOND_BACKUP_MILLIS);
		ThreadPoolManager.getInstance().schedule(() -> {
			startRaidSeal3();
			openDoor(WAVE_THREE_DOOR_ID);
			// 古赫纳军团第三波进攻开始。还将有两波。 / The Guhena Legion's third wave of attack has started. There will be two more attack waves.
			sendMsgByRace(1402708, race, 0);
		}, RAID_WAVE_THIRD_MILLIS);
	}

	/**
	 * 按固定节奏排定攻城护卫的两批刷新。
	 * Schedule the two siege-guard spawn batches at the fixed cadence.
	 * @param firstBatchNpcIds 第一批两个 NPC 模板 ID / two NPC template ids for the first batch
	 * @param secondBatchNpcIds 第二批四个 NPC 模板 ID / four NPC template ids for the second batch
	 * @param firstDelayMillis 第一批的延迟毫秒 / delay in milliseconds for the first batch
	 * @param secondDelayMillis 第二批的延迟毫秒 / delay in milliseconds for the second batch
	 */
	protected final void scheduleSiegeGuardBatches(int[] firstBatchNpcIds, int[] secondBatchNpcIds,
		long firstDelayMillis, long secondDelayMillis) {
		scheduleInstanceTask(() -> {
			spawn(SIEGE_GUARD_POSITIONS[0], firstBatchNpcIds[0]);
			spawn(SIEGE_GUARD_POSITIONS[1], firstBatchNpcIds[1]);
		}, firstDelayMillis);
		scheduleInstanceTask(() -> {
			spawn(SIEGE_GUARD_POSITIONS[2], secondBatchNpcIds[0]);
			spawn(SIEGE_GUARD_POSITIONS[3], secondBatchNpcIds[1]);
			spawn(SIEGE_GUARD_POSITIONS[4], secondBatchNpcIds[2]);
			spawn(SIEGE_GUARD_POSITIONS[5], secondBatchNpcIds[3]);
		}, secondDelayMillis);
	}

	private void spawn(float[] position, int npcId) {
		spawn(npcId, position[0], position[1], position[2], (byte) position[3]);
	}

	/**
	 * 排定第四波突袭与双门开启。
	 * Schedule the fourth raid wave and open both doors.
	 * @param race 接收消息的阵营 / race that receives the messages
	 */
	protected final void scheduleFourthRaidWave(Race race) {
		scheduleInstanceTask(() -> {
			startRaidSeal4();
			startRaidSeal5();
			openDoor(WAVE_FOUR_DOOR_EAST_ID);
			openDoor(WAVE_FOUR_DOOR_WEST_ID);
			// 古赫纳军团第四波进攻开始。还将有一波。 / The Guhena Legion's fourth wave of attack has started. There will be one more attack wave.
			sendMsgByRace(1402709, race, 0);
		}, RAID_WAVE_FINAL_MILLIS);
	}

	/**
	 * 排定第五波突袭与双门开启。
	 * Schedule the fifth raid wave and open both doors.
	 * @param race 接收消息的阵营 / race that receives the messages
	 * @param announcementMessageId 额外的即刻公告，0 表示不发送 / extra immediate announcement, 0 to skip
	 * @param closingMessageDelayMillis 分遣队损失公告的延迟毫秒 / delay in milliseconds for the detachment-loss announcement
	 */
	protected final void scheduleFifthRaidWave(Race race, int announcementMessageId, int closingMessageDelayMillis) {
		scheduleInstanceTask(() -> {
			startRaidSeal6();
			openDoor(WAVE_FIVE_DOOR_EAST_ID);
			openDoor(WAVE_FIVE_DOOR_WEST_ID);
			if (announcementMessageId != 0) {
				sendMsgByRace(announcementMessageId, race, 0);
			}
			// 分遣队损失惨重，无法再提供协助。 / The Detachment has suffered severe losses and will not be able to assist any further.
			sendMsgByRace(1402712, race, closingMessageDelayMillis);
		}, RAID_WAVE_FINAL_MILLIS);
	}

	private void spawnWithEntityId(int npcId, float x, float y, float z, int entityId) {
		if (isInstanceDestroyed) {
			return;
		}
		super.spawn(npcId, x, y, z, (byte) 0, entityId);
	}

	private void moveSealGuardForward(Npc npc, float x, float y, float z) {
		if (npc == null) {
			return;
		}
		moveNpcToPoint(npc, x, y, z);
	}

	/**
	 * 在当前副本刷出一次性 NPC，并在销毁后忽略迟到任务。
	 * Spawn a one-shot NPC in this instance and ignore late tasks after teardown.
	 * @param npcId NPC 模板 ID / NPC template id
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param heading 朝向 / heading
	 * @return 生成的可见对象 / spawned visible object
	 */
	@Override
	protected VisibleObject spawn(int npcId, float x, float y, float z, byte heading) {
		if (isInstanceDestroyed) {
			return null;
		}
		return super.spawn(npcId, x, y, z, heading);
	}

	/**
	 * 按 NPC 模板查询副本内的存活实例。
	 * Look up a live instance NPC by template id.
	 * @param npcId NPC 模板 ID / NPC template id
	 * @return 匹配的 NPC，副本销毁后为 {@code null} / matching NPC, or {@code null} after teardown
	 */
	protected Npc getNpc(int npcId) {
		if (!isInstanceDestroyed) {
			return instance.getNpc(npcId);
		}
		return null;
	}

	/**
	 * 判断 NPC 是否已死亡或缺失。
	 * Check whether an NPC is dead or missing.
	 * @param npc NPC / npc
	 * @return 为 {@code null} 或已死亡时返回 {@code true} / {@code true} when null or already dead
	 */
	protected final boolean isDead(Npc npc) {
		return npc == null || npc.getLifeStats().isAlreadyDead();
	}

	/**
	 * 副本销毁时清理门映射并标记销毁。
	 * Clear the door map and mark the instance destroyed.
	 */
	@Override
	public void onInstanceDestroy() {
		if (doors != null) {
			doors.clear();
		}
		isInstanceDestroyed = true;
	}

	/**
	 * 安全开门；副本销毁或门未加载时忽略延迟任务请求。
	 * Open a door safely; delayed tasks are ignored after teardown or when the door is absent.
	 * @param doorId 门 ID / door id
	 */
	protected final void openDoor(int doorId) {
		if (isInstanceDestroyed || doors == null) {
			return;
		}
		StaticDoor door = doors.get(doorId);
		if (door != null) {
			door.setOpen(true);
		}
	}

	/**
	 * 玩家请求退出副本时处理。
	 * Handle a player exit request.
	 * @param player 玩家 / player
	 */
	public void onExitInstance(Player player) {
		TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
	}
}
