package com.aionemu.gameserver.services;

import com.aionemu.gameserver.configs.main.CustomConfig;
import com.aionemu.gameserver.dataholders.QuestsData;
import com.aionemu.gameserver.model.gameobjects.player.npcFaction.NpcFaction;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.gameobjects.player.QuestStateList;
import com.aionemu.gameserver.model.templates.QuestTemplate;
import com.aionemu.gameserver.model.templates.quest.QuestCategory;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_ACTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.questEngine.QuestEngine;
import com.aionemu.gameserver.questEngine.definition.QuestMetadata;
import com.aionemu.gameserver.questEngine.model.QuestEnv;
import com.aionemu.gameserver.questEngine.model.QuestState;
import com.aionemu.gameserver.questEngine.model.QuestStatus;
import com.aionemu.gameserver.questEngine.tablelane.NativeQuestStartPort;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 任务启动流程，负责普通任务与活动任务的接取判定和初始状态建档。
 * Quest start flow owning acquisition checks and initial-state persistence for normal and event quests.
 */
final class QuestStartFlow {

	private QuestStartFlow() {
	}

	/**
	 * 以指定状态启动任务。
	 * Starts a quest with the given status.
	 *
	 * @param env      任务环境 / quest environment
	 * @param status   初始状态 / initial status
	 * @param warn     是否向玩家提示失败原因 / whether to warn the player on failure
	 * @param questsData 任务静态数据 / quest static data
	 * @return 是否成功 / whether successful
	 */
	static boolean startQuest(QuestEnv env, QuestStatus status, boolean warn, QuestsData questsData) {
		Player player = env.getPlayer();
		int id = env.getQuestId();
		QuestStateList qsl = player.getQuestStateList();
		QuestState qs = qsl.getQuestState(id);
		QuestTemplate template = questsData.getQuestById(env.getQuestId());
		if (template == null) {
			// native（表车道）行无 legacy 模板：起始面按原版接取判定分流并建档；未知 ID 一律拒绝。
			// Native (table-lane) rows carry no legacy template: route the start face through the
			// retail adjudication and commit; unknown ids are refused outright.
			if (id > 0 && QuestEngine.getInstance().isNativeOwner(id)) {
				return NativeQuestStartPort.instance().startTraced(player, id, env.getDialogId()).started();
			}
			return false;
		}
		if (template.getNpcFactionId() != 0) {
			NpcFaction faction = player.getNpcFactions().getNpcFactionById(template.getNpcFactionId());
			if (!faction.isActive() || faction.getQuestId() != env.getQuestId()) {
				return false;
			}
		}
		if (!QuestService.checkStartConditions(env, warn)) {
			return false;
		}
		if (player.getLevel() < template.getMinlevelPermitted() && template.getMinlevelPermitted() != 999) {
			return false;
		}
		if (!template.isNoCount() && !checkQuestListSize(qsl)) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300622, template.getName()));
			return false;
		}
		if (qs != null) {
			if (!qs.canRepeat()) {
				return false;
			}
		}
		if (template.getNpcFactionId() != 0 && !template.isTimeBased()) {
			if (!player.getNpcFactions().canStartQuest(template)) {
				return false;
			}
		}
		if (!LimitedQuestService.tryAcquire(template)) {
			return false;
		}
		if (qs != null) {
			qs.setStatus(status);
		} else {
			player.getQuestStateList().addQuest(id, new QuestState(id, status, 0, 0, null, 0, null));
		}
		if (template.getNpcFactionId() != 0 && !template.isTimeBased()) {
			player.getNpcFactions().startQuest(template);
		}
		PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(id, status.value(), 0));
		player.getController().updateZone();
		player.getController().updateNearbyQuests();
		return true;
	}

	/**
	 * 启动活动类任务。
	 * Starts an event-category quest.
	 *
	 * @param env        任务环境 / quest environment
	 * @param questStatus 初始状态 / initial status
	 * @param questsData 任务静态数据 / quest static data
	 * @return 是否成功 / whether successful
	 */
	static boolean startEventQuest(QuestEnv env, QuestStatus questStatus, QuestsData questsData) {
		int id = env.getQuestId();
		QuestTemplate template = questsData.getQuestById(id);
		if (template != null && template.getCategory() != QuestCategory.EVENT) {
			return false;
		}
		// native 事件行（QuestsData 与目录同为 733 行集合）：回退原版 quest.xml 元数据，以 metadata 轴
		// 等价复现下方模板轴判定。「事件任务」语义来自活动清单（events_config maintainable），
		// 不复用 quest.xml 的 category（客户端 UI 分组；清单内含 mission/seen_marker/public 段行）。
		// Native-lane rows (QuestsData carries the same 733-row set as the catalog) fall back to the
		// retail quest.xml metadata, mirroring the template axes below; the event semantics come from
		// the activity lists, not the quest.xml category (a client UI grouping).
		QuestMetadata metadata = null;
		if (template == null) {
			metadata = QuestEngine.getInstance().nativeMetadata(id).orElse(null);
			if (metadata == null) {
				return false;
			}
		}
		Player player = env.getPlayer();
		QuestStatus effectiveStatus = normalizeEventQuestStatus(questStatus);
		PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(id, effectiveStatus, 0));
		if (template != null) {
			int minLevel = template.getMinlevelPermitted();
			if ((player.getLevel() < minLevel) && (minLevel != 999)) {
				return false;
			}
			if (template.getMaxlevelPermitted() != 0 && player.getLevel() > template.getMaxlevelPermitted()) {
				return false;
			}
			if (!template.isRacePermitted(player.getRace())) {
				return false;
			}
			if (!template.getClassPermitted().isEmpty()) {
				if (!template.getClassPermitted().contains(player.getCommonData().getPlayerClass())) {
					return false;
				}
			}
			if (template.getGenderPermitted() != null) {
				if (template.getGenderPermitted() != player.getGender()) {
					return false;
				}
			}
		} else {
			if ((player.getLevel() < metadata.minLevel()) && (metadata.minLevel() != 999)) {
				return false;
			}
			if (metadata.maxLevel() != Integer.MAX_VALUE && player.getLevel() > metadata.maxLevel()) {
				return false;
			}
			if (!metadata.permitsRace(player.getRace() == null ? null : player.getRace().name())) {
				return false;
			}
			if (!metadata.permittedClasses().isEmpty()
				&& (player.getCommonData() == null || player.getCommonData().getPlayerClass() == null
				|| !metadata.permittedClasses().contains(player.getCommonData().getPlayerClass().name()))) {
				return false;
			}
			if (!metadata.permittedGender().isEmpty()
				&& (player.getGender() == null || !metadata.permittedGender().equals(player.getGender().name()))) {
				return false;
			}
		}
		QuestState qs = player.getQuestStateList().getQuestState(id);
		if (qs == null) {
			qs = new QuestState(id, effectiveStatus, 0, 0, null, 0, null);
			player.getQuestStateList().addQuest(id, qs);
		} else {
			int maxRepeat = template != null ? template.getMaxRepeatCount() : metadata.repeatPolicy().maxRepeatCount();
			if (maxRepeat >= qs.getCompleteCount()) {
				qs.setStatus(effectiveStatus);
				qs.setQuestVar(0);
			}
		}
		player.getController().updateZone();
		player.getController().updateNearbyQuests();
		return true;
	}

	/**
	 * 将旧版活动任务占位状态转换为客户端可用的初始状态。
	 * Normalizes the legacy event-quest placeholder to a client-visible start state.
	 *
	 * @param status 持久化活动任务状态 / persisted event-quest status
	 * @return 客户端与运行时使用的状态 / status used by the client and runtime
	 */
	static QuestStatus normalizeEventQuestStatus(QuestStatus status) {
		return status == QuestStatus.LOCKED ? QuestStatus.START : status;
	}

	private static boolean checkQuestListSize(QuestStateList qsl) {
		return (qsl.getNormalQuestListSize() + 1) <= CustomConfig.BASIC_QUEST_SIZE_LIMIT;
	}
}
