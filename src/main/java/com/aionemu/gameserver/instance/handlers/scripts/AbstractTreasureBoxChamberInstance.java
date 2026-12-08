package com.aionemu.gameserver.instance.handlers.scripts;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_ACTION;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 宝箱房副本基类：统一十二段宝箱消失计时。
 * Base for treasure-box chambers: shares the twelve-stage box removal countdown.
 * <p>两侧翼密室与六角通道的每一段计时都只做三件事：在线玩家收到 300 秒的任务计时、
 * 发送“宝箱不见了”提示、删除对应宝箱并在 5 分钟后进入下一段。
 * 差异只剩宝箱 NPC、死亡触发 NPC 和掉落，因此由子类提供数据。
 * Every stage in both wing chambers and The Hexway only refreshes each online player's 300-second quest timer,
 * announces a missing box, deletes that box and advances five minutes later. Only the box NPC, the kill trigger
 * and the drop table differ, so subclasses supply those values.</p>
 */
public abstract class AbstractTreasureBoxChamberInstance extends GeneralInstanceHandler {
	private static final int BARRICADE_NPC_ID = 219617;
	private static final int STAGE_INTERVAL_MS = 300_000;
	private static final int QUEST_TIMER_SECONDS = 300;
	private static final int BOX_MISSING_MESSAGE = 1400245;
	private static final int ALL_BOXES_MISSING_MESSAGE = 1400244;
	private static final int LAST_STAGE = 11;
	private static final List<TreasureBoxPosition> TREASURE_BOX_POSITIONS = List.of(
		new TreasureBoxPosition(212.09007f, 741.0567f, 366.20367f, (byte) 10),
		new TreasureBoxPosition(239.12955f, 755.24274f, 365.43304f, (byte) 102),
		new TreasureBoxPosition(210.2166f, 697.1134f, 365.69165f, (byte) 99),
		new TreasureBoxPosition(188.26668f, 675.905f, 365.71332f, (byte) 7),
		new TreasureBoxPosition(182.42268f, 631.6112f, 366.24146f, (byte) 111),
		new TreasureBoxPosition(181.081f, 608.83777f, 365.52753f, (byte) 99),
		new TreasureBoxPosition(181.32057f, 561.24915f, 365.01053f, (byte) 113),
		new TreasureBoxPosition(181.63654f, 539.41473f, 365.01053f, (byte) 15),
		new TreasureBoxPosition(191.39304f, 495.07608f, 366.49414f, (byte) 65),
		new TreasureBoxPosition(197.46051f, 471.78418f, 365.32578f, (byte) 82),
		new TreasureBoxPosition(223.41487f, 409.03143f, 365.01053f, (byte) 26),
		new TreasureBoxPosition(213.39343f, 425.5012f, 366.57892f, (byte) 8));

	private final List<Npc> treasureBoxes = new ArrayList<>();
	/** 门映射 / door map */
	private Map<Integer, StaticDoor> doors;
	/** 已播放计时段 / countdown stage already running */
	private int countdownStage = -1;

	/**
	 * 返回本地图的宝箱 NPC。
	 * Returns this map's treasure-box NPC.
	 *
	 * @return 宝箱 NPC 模板 ID / treasure-box NPC template id
	 */
	protected abstract int treasureBoxNpcId();

	/**
	 * 返回启动宝箱倒计时的死亡触发 NPC。
	 * Returns the death-trigger NPC that starts the box countdown.
	 *
	 * @return 触发 NPC 模板 ID / trigger NPC template id
	 */
	protected abstract int countdownTriggerNpcId();

	@Override
	public final void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		doors = instance.getDoors();
	}

	@Override
	public final void onDie(Npc npc) {
		int npcId = npc.getObjectTemplate().getTemplateId();
		if (npcId == BARRICADE_NPC_ID) {
			despawnNpc(npc);
		} else if (npcId == countdownTriggerNpcId()) {
			startTreasureBoxCountdown();
		}
	}

	@Override
	public final void onInstanceDestroy() {
		doors.clear();
	}

	private void startTreasureBoxCountdown() {
		if (countdownStage >= 0) {
			return;
		}
		countdownStage = 0;
		spawnTreasureBoxes();
		refreshQuestTimer();
		scheduleNextStage(0);
	}

	private void spawnTreasureBoxes() {
		int npcId = treasureBoxNpcId();
		for (TreasureBoxPosition position : TREASURE_BOX_POSITIONS) {
			treasureBoxes.add((Npc) spawn(npcId, position.x(), position.y(), position.z(), position.heading()));
		}
	}

	private void scheduleNextStage(int stage) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (stage < LAST_STAGE) {
				refreshQuestTimer();
			} else {
				sendMsg(ALL_BOXES_MISSING_MESSAGE);
			}
			sendMsg(BOX_MISSING_MESSAGE);
			treasureBoxes.get(stage).getController().onDelete();
			if (stage < LAST_STAGE) {
				countdownStage = stage + 1;
				scheduleNextStage(stage + 1);
			}
		}, STAGE_INTERVAL_MS);
	}

	private void refreshQuestTimer() {
		instance.doOnAllPlayers(member -> {
			if (member.isOnline()) {
				PacketSendUtility.sendPacket(member, new SM_QUEST_ACTION(0, QUEST_TIMER_SECONDS));
			}
		});
	}

	/**
	 * 宝箱刷新位置与朝向。
	 * Treasure-box spawn position and heading.
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param heading 朝向 / heading
	 */
	private record TreasureBoxPosition(float x, float y, float z, byte heading) {
	}
}
