package com.aionemu.gameserver.services;

import java.util.List;

import com.aionemu.gameserver.dataholders.QuestsData;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.skill.PlayerSkillEntry;
import com.aionemu.gameserver.model.templates.QuestTemplate;
import com.aionemu.gameserver.model.templates.quest.QuestCategory;
import com.aionemu.gameserver.model.templates.quest.XMLStartCondition;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.questEngine.QuestEngine;
import com.aionemu.gameserver.questEngine.definition.QuestMetadata;
import com.aionemu.gameserver.questEngine.model.QuestEnv;
import com.aionemu.gameserver.questEngine.model.QuestState;
import com.aionemu.gameserver.questEngine.model.QuestStatus;
import com.aionemu.gameserver.services.craft.CraftSkillUpdateService;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.stats.AbyssRankEnum;

/**
 * 任务接取条件判定。
 * Evaluates whether a quest may be acquired from the legacy or native lane.
 */
final class QuestStartConditions {

	private static final List<Integer> ALL_CRAFT_SKILL_IDS = List.of(
		30002, 30003, 40001, 40002, 40003, 40004, 40007, 40008, 40010
	);

	private QuestStartConditions() {
	}

	static boolean check(QuestEnv env, boolean warn, QuestsData questsData) {
		Player player = env.getPlayer();
		QuestEngine engine = QuestEngine.getInstance();
		// 原生行没有 typed 模板：起始条件走原版 quest.xml 轴（owner 分流同 QE-113/QE-119）。
		// warn 面只有 typed 的 startQuest 会用到，而该入口要求 typed 模板 ⇒ native 行不经过它。
		// Native rows carry no typed template: their start conditions come from the retail quest.xml
		// axes (the same owner split as QE-113/QE-119). The warn face exists only on the typed
		// startQuest path, which requires a typed template and therefore never sees a native row.
		if (env.getQuestId() > 0 && engine.isNativeOwner(env.getQuestId())) {
			return engine.nativeAcquireAllowed(player, env.getQuestId());
		}
		QuestTemplate template = questsData.getQuestById(env.getQuestId());
		QuestState qs = player.getQuestStateList().getQuestState(env.getQuestId());
		if (qs != null && qs.getStatus() != QuestStatus.NONE && !qs.canRepeat()) {
			return false;
		}
		if (template == null) {
			return false;
		}
		if (!template.isRacePermitted(player.getRace())) {
			return false;
		}
		int levelDiff = template.getMinlevelPermitted() - player.getLevel();
		if (levelDiff > 0 && template.getMinlevelPermitted() != 999) {
			if (warn) {
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_QUEST_ACQUIRE_ERROR_MIN_LEVEL(Integer.toString(template.getMinlevelPermitted())));
			}
			return false;
		}
		if (template.getMaxlevelPermitted() != 0 && player.getLevel() > template.getMaxlevelPermitted()) {
			if (warn) {
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_QUEST_ACQUIRE_ERROR_MAX_LEVEL(Integer.toString(template.getMaxlevelPermitted())));
			}
			return false;
		}
		if (!template.getClassPermitted().isEmpty() && !template.getClassPermitted().contains(player.getCommonData().getPlayerClass())) {
			if (warn) {
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_QUEST_ACQUIRE_ERROR_CLASS);
			}
			return false;
		}
		if (template.getGenderPermitted() != null && template.getGenderPermitted() != player.getGender()) {
			if (warn) {
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_QUEST_ACQUIRE_ERROR_GENDER);
			}
			return false;
		}
		if (template.getRequiredRank() != 0) {
			if (player.getAbyssRank().getRank().getId() < template.getRequiredRank()) {
				if (warn) {
					PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_QUEST_ACQUIRE_ERROR_MIN_RANK(AbyssRankEnum.getRankById(template.getRequiredRank()).getDescriptionId()));
				}
				return false;
			}
		}
		if (template.getTitleId() != 0) {
			if (!player.getTitleList().contains(template.getTitleId())) {
				if (warn) {
					// 仅在拥有 %0 头衔时才能接取此任务。 / You can only receive this quest when you have the %0 title.
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300588, template.getTitleId()));
				}
				return false;
			}
		}
		if (((template.isMaster()) && (!CraftSkillUpdateService.canLearnMoreMasterCraftingSkill(player))) || ((template.isExpert()) && (!CraftSkillUpdateService.canLearnMoreExpertCraftingSkill(player)))) {
			return false;
		}
		QuestMetadata metadata = QuestEngine.getInstance().questCatalog().findMetadata(env.getQuestId()).orElse(null);
		if (metadata != null && !metadata.prerequisites().isEmpty()) {
			for (int prereqId : metadata.prerequisites()) {
				QuestState state = player.getQuestStateList().getQuestState(prereqId);
				if (state == null || state.getStatus() != QuestStatus.COMPLETE) {
					return false;
				}
			}
		}
		int fulfilledStartConditions = 0;
		if (!template.getXMLStartConditions().isEmpty()) {
			for (XMLStartCondition startCondition : template.getXMLStartConditions()) {
				if (startCondition.check(player, warn)) {
					fulfilledStartConditions++;
				}
			}
			if (fulfilledStartConditions < 1) {
				return false;
			}
		}
		// 接取面不设背包门（与 native 表车道、typed 资格端口同轴）：{@code inventory_item_name} 的背包轴
		// 保留给中段交付门（{@link #collectItemCheck}/{@link #inventoryItemCheck} 的其它调用点与各族
		// handler），不再作为接取资格判定 —— 同一真端行按 owner 分流不得出现"一个车道可接、另一个被
		// 静默关窗"的分歧（2026-10-19 实机 19679）。
		// No inventory gate on the accept face, matching the native table lane and the typed eligibility
		// port. The axis stays with the mid-quest delivery gates; an owner split must never make the same
		// retail row acceptable on one lane and silently refused on another (live 2026-10-19, quest 19679).
		if (!checkCombineSkill(player, template)) {
			return false;
		}
		if (warn && template.getNpcFactionId() != 0 && !template.isTimeBased()) {
			return player.getNpcFactions().canStartQuest(template);
		}
		return true;
	}

	private static boolean checkCombineSkill(Player player, QuestTemplate template) {
		if (template.getCombineSkill() == null) {
			return true;
		}
		List<Integer> skills = template.getCombineSkill() == -1
			? ALL_CRAFT_SKILL_IDS
			: List.of(template.getCombineSkill());
		for (int skillId : skills) {
			PlayerSkillEntry skill = player.getSkillList().getSkillEntry(skillId);
			if (skill != null && skill.getSkillLevel() >= template.getCombineSkillPoint()) {
				if (template.getCategory() == QuestCategory.TASK
					&& skill.getSkillLevel() - 40 > template.getCombineSkillPoint()) {
					continue;
				}
				return true;
			}
		}
		return false;
	}

}
