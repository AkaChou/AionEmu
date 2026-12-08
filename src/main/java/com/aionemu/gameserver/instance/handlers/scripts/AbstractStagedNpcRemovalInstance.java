package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_ACTION;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

import java.util.List;
import java.util.concurrent.Future;

/**
 * 按固定间隔逐段删除一组已刷出的 NPC，并刷新副本任务计时。
 * Removes a group of spawned NPCs stage by stage at a fixed interval and refreshes the instance quest timer.
 * <p>每一段先刷新在线玩家的任务计时，再发送“目标消失”提示并删除当前 NPC；最后一段替换为全集消失提示。
 * Each stage refreshes online players' quest timer, announces the target's disappearance and removes the current
 * NPC; the final stage replaces that notice with the all-targets-gone notice.</p>
 */
public abstract class AbstractStagedNpcRemovalInstance extends GeneralInstanceHandler {
	/** 每段间隔 / interval between stages */
	private static final int STAGE_INTERVAL_MS = 300_000;
	/** 任务计时秒数 / quest-timer seconds */
	private static final int QUEST_TIMER_SECONDS = 300;
	/** 单个目标消失提示 / single-target disappearance notice */
	private static final int STAGE_MESSAGE = 1400245;
	/** 全部目标消失提示 / all-targets-gone notice */
	private static final int FINAL_MESSAGE = 1400244;

	/**
	 * 返回按删除顺序排列的 NPC。
	 * Return the NPCs in removal order.
	 *
	 * @return 待删除 NPC / NPCs to remove
	 */
	protected abstract List<Npc> stagedNpcs();

	/**
	 * 记录当前计时任务，供结束事件取消。
	 * Record the current stage task so a completion event can cancel it.
	 *
	 * @param task 当前计时任务 / current stage task
	 */
	protected void onStageTaskScheduled(Future<?> task) {
	}

	/**
	 * 启动逐段删除：首段同样先删除当前 NPC，再按间隔推进。
	 * Start staged removal: the first stage also removes its NPC before the interval advances.
	 */
	protected final void startStagedRemoval() {
		List<Npc> npcs = stagedNpcs();
		refreshQuestTimer();
		sendMsg(STAGE_MESSAGE);
		despawnNpc(npcs.getFirst());
		if (npcs.size() > 1) {
			scheduleStage(1);
		}
	}

	private void scheduleStage(int stage) {
		List<Npc> npcs = stagedNpcs();
		Future<?> task = ThreadPoolManager.getInstance().schedule(() -> {
			if (stage < npcs.size() - 1) {
				refreshQuestTimer();
			} else {
				sendMsg(FINAL_MESSAGE);
			}
			sendMsg(STAGE_MESSAGE);
			despawnNpc(npcs.get(stage));
			if (stage < npcs.size() - 1) {
				scheduleStage(stage + 1);
			}
		}, STAGE_INTERVAL_MS);
		onStageTaskScheduled(task);
	}

	private void refreshQuestTimer() {
		instance.doOnAllPlayers(member -> {
			if (member.isOnline()) {
				PacketSendUtility.sendPacket(member, new SM_QUEST_ACTION(0, QUEST_TIMER_SECONDS));
			}
		});
	}
}
