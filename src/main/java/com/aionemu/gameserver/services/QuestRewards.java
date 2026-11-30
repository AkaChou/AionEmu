package com.aionemu.gameserver.services;

import java.sql.Timestamp;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import com.aionemu.gameserver.model.DescriptionId;
import com.aionemu.gameserver.model.PlayerClass;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.gameobjects.player.RewardType;
import com.aionemu.gameserver.model.landing.LandingPointsEnum;
import com.aionemu.gameserver.model.templates.QuestTemplate;
import com.aionemu.gameserver.model.templates.quest.QuestBonuses;
import com.aionemu.gameserver.model.templates.quest.QuestCategory;
import com.aionemu.gameserver.model.templates.quest.QuestItems;
import com.aionemu.gameserver.model.templates.quest.QuestRepeatCycle;
import com.aionemu.gameserver.model.templates.quest.QuestWorkItems;
import com.aionemu.gameserver.model.templates.quest.Rewards;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_ACTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_COMPLETED_LIST;
import com.aionemu.gameserver.network.aion.serverpackets.SM_STATS_INFO;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.questEngine.QuestEngine;
import com.aionemu.gameserver.questEngine.handlers.HandlerResult;
import com.aionemu.gameserver.questEngine.model.QuestEnv;
import com.aionemu.gameserver.questEngine.model.QuestState;
import com.aionemu.gameserver.questEngine.model.QuestStatus;
import com.aionemu.gameserver.services.abyss.AbyssPointsService;
import com.aionemu.gameserver.services.item.ItemPacketService.ItemUpdateType;
import com.aionemu.gameserver.services.item.ItemService;
import com.aionemu.gameserver.services.reward.BonusService;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 任务奖励结算：物品、金币、经验、欧比斯/荣耀点、称号、背包扩展与完成状态写入。
 * Quest reward settlement: item, kinah, exp, Abyss/glory point, title, inventory expansion and
 * completion-state writes; extracted from {@link QuestService} without changing the public facade.
 */
final class QuestRewards {

	private QuestRewards() {
	}

	/**
	 * 用给定模板完成任务并发放指定奖励（native 完成口的共用结算体）。
	 * Finishes the quest with the given template and grants the specified reward; this is the shared
	 * settlement body used by the native completion port as well as the legacy XML lane.
	 *
	 * @param env      任务环境 / quest environment
	 * @param reward   奖励档位（奖励组下标，已在调用方校验范围）/ reward tier (validated group index)
	 * @param template 奖励面模板（原版元数据映射或 XML 模板）/ reward template
	 * @return 是否成功 / whether the settlement succeeded
	 */
	static boolean settle(QuestEnv env, int reward, QuestTemplate template) {
		Player player = env.getPlayer();
		int id = env.getQuestId();
		QuestState qs = player.getQuestStateList().getQuestState(id);
		Rewards rewards = new Rewards();
		Rewards extendedRewards = new Rewards();
		if (qs == null || qs.getStatus() != QuestStatus.REWARD || template == null) {
			return false;
		}
		if (template.getCategory() == QuestCategory.MISSION && qs.getCompleteCount() != 0) {
			return false;
		}
		List<QuestItems> questItems = new ArrayList<>();
		if (!template.getExtendedRewards().isEmpty()) {
			if (template.getRewardRepeatCount() > 0
				&& qs.getCompleteCount() == template.getRewardRepeatCount() - 1) {
				questItems.addAll(getRewardItems(env, template, true, reward));
				extendedRewards = template.getExtendedRewards().getFirst();
			}
		}
		if (!template.getRewards().isEmpty() || !template.getBonus().isEmpty()) {
			questItems.addAll(getRewardItems(env, template, false, reward));
			rewards = template.getRewards().get(reward);
		}
		if (ItemService.addQuestItems(player, questItems)) {
			giveReward(env, rewards);
			giveReward(env, extendedRewards);
			if (template.getCategory() == QuestCategory.CHALLENGE_TASK) {
				ChallengeTaskService.getInstance().onChallengeQuestFinish(player, id);
			}
			return setFinishingState(env, template, reward);
		}
		if (player.getInventory().isFull()) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_WAREHOUSE_FULL_INVENTORY);
			return false;
		}
		return false;
	}

	private static List<QuestItems> getRewardItems(QuestEnv env, QuestTemplate template, boolean extended, int reward) {
		Player player = env.getPlayer();
		int id = env.getQuestId();
		Rewards rewards = extended ? template.getExtendedRewards().getFirst() : template.getRewards().get(reward);
		List<QuestItems> questItems = new ArrayList<>(rewards.getRewardItem());
		int dialogId = env.getDialogId();
		if (!extended) {
			QuestState qs = player.getQuestStateList().getQuestState(id);
			boolean isLastRepeat = qs.getCompleteCount() == template.getMaxRepeatCount() - 1 && template.getMaxRepeatCount() < 255;
			boolean useClassReward = (isLastRepeat && template.isUseSingleClassReward()) || template.isUseRepeatedClassReward();
			if (dialogId != 23 && dialogId != 0) {
				if (useClassReward) {
					QuestItems classRewardItem = getClassRewardItem(template, player.getCommonData().getPlayerClass(), dialogId - 8);
					if (classRewardItem != null) {
						questItems.add(classRewardItem);
					}
				} else {
					int selIndex = dialogId - 8;
					if (selIndex >= 0 && selIndex < rewards.getSelectableRewardItem().size()) {
						questItems.add(rewards.getSelectableRewardItem().get(selIndex));
					}
				}
			} else if (dialogId == 23 && useClassReward) {
				QuestItems classRewardItem = getClassRewardItem(template, player.getCommonData().getPlayerClass(), env.getExtendedRewardIndex() - 8);
				if (classRewardItem != null) {
					questItems.add(classRewardItem);
				}
			}
		} else if (dialogId == 23 && !rewards.getSelectableRewardItem().isEmpty()) {
			QuestItems selectebleRewardItem = null;
			int index = env.getExtendedRewardIndex();
			if (index - 8 >= 0 && index - 8 < rewards.getSelectableRewardItem().size()) {
				selectebleRewardItem = rewards.getSelectableRewardItem().get(index - 8);
			} else if ((index - 1) >= 0 && (index - 1) < rewards.getSelectableRewardItem().size()) {
				selectebleRewardItem = rewards.getSelectableRewardItem().get(index - 1);
			}
			if (selectebleRewardItem != null) {
				questItems.add(selectebleRewardItem);
			}
		}
		if (!template.getBonus().isEmpty()) {
			QuestBonuses bonus = template.getBonus().getFirst();
			// 处理器可在重复时添加额外奖励（活动任务无数据）。 / Handler can add additional bonuses on repeat (for event quests no data)
			HandlerResult result = QuestEngine.getInstance().onBonusApplyEvent(env, bonus.getType());
			if (result != HandlerResult.FAILED) {
				QuestItems additional = BonusService.getInstance().getQuestBonus(player, template);
				if (additional != null) {
					questItems.add(additional);
				}
			}
		}
		return questItems;
	}

	private static QuestItems getClassRewardItem(QuestTemplate template, PlayerClass playerClass, int selRewIndex) {
		List<QuestItems> classRewards = getClassSelectableRewards(template, playerClass);
		if (selRewIndex >= 0 && selRewIndex < classRewards.size()) {
			return classRewards.get(selRewIndex);
		}
		return null;
	}

	private static List<QuestItems> getClassSelectableRewards(QuestTemplate template, PlayerClass playerClass) {
		if (playerClass == null) {
			return List.of();
		}
		return switch (playerClass) {
			case ASSASSIN -> template.getAssassinSelectableReward();
			case CHANTER -> template.getChanterSelectableReward();
			case CLERIC -> template.getPriestSelectableReward();
			case GLADIATOR -> template.getFighterSelectableReward();
			case RANGER -> template.getRangerSelectableReward();
			case SORCERER -> template.getWizardSelectableReward();
			case SPIRIT_MASTER -> template.getElementalistSelectableReward();
			case TEMPLAR -> template.getKnightSelectableReward();
			case GUNSLINGER -> template.getGunslingerSelectableReward();
			case SONGWEAVER -> template.getSongweaverSelectableReward();
			case AETHERTECH -> template.getAethertechSelectableReward();
			default -> List.of();
		};
	}

	private static void giveReward(QuestEnv env, Rewards rewards) {
		Player player = env.getPlayer();
		if (rewards.getGold() != null) {
			long amount = (long) (player.getRates().getQuestKinahRate() * rewards.getGold());
			player.getInventory().increaseKinah(amount, ItemUpdateType.INC_KINAH_QUEST);
		}
		if (rewards.getExp() != null) {
			player.getCommonData().addExp(rewards.getExp(), RewardType.QUEST);
		}
		// 成长光环 / Aura Of Growth
		if (rewards.getExpBoost() != null) {
			long amount = 1060000L * rewards.getExpBoost();
			player.getCommonData().addAuraOfGrowth((int) amount);
		}
		// CP 奖励 5.3 待实现 / CP reward 5.3 is not implemented yet
		// 欧比斯登陆 4.9.1 / Abyss Landing 4.9.1
		if (rewards.getAbyssOp() != null) {
			AbyssLandingService.getInstance().AnnounceToPoints(player, null, null, rewards.getAbyssOp(), LandingPointsEnum.QUEST);
			if (player.getRace() == Race.ASMODIANS) {
				AbyssLandingService.getInstance().updateHarbingerLanding(rewards.getAbyssOp(), LandingPointsEnum.QUEST, true);
			}
			if (player.getRace() == Race.ELYOS) {
				AbyssLandingService.getInstance().updateRedemptionLanding(rewards.getAbyssOp(), LandingPointsEnum.QUEST, true);
			}
		}
		// 玩家完成任务现可获得“DP”。 / Now player can win "Dp" if finish quest.
		if (rewards.getDp() != null) {
			player.getCommonData().addDp(rewards.getDp());
		}
		if (rewards.getTitle() != null) {
			player.getTitleList().addTitle(rewards.getTitle(), true, 0);
		}
		if (rewards.getAp() != null) { // Abyss Points
			long amount = (long) (player.getRates().getQuestApRate() * rewards.getAp());
			AbyssPointsService.addAp(player, (int) amount);
		}
		if (rewards.getGp() != null) { // Glory Points
			long amount = (long) (player.getRates().getQuestGpRate() * rewards.getGp());
			AbyssPointsService.addGp(player, (int) amount);
		}
		if (rewards.getExtendInventory() != null) {
			if (rewards.getExtendInventory() == 1) {
				CubeExpandService.expand(player, false);
			} else if (rewards.getExtendInventory() == 2) {
				WarehouseService.expand(player);
			}
		}
		// 发送：成长光环、伯丁眷顾与欧比斯眷顾 / Send for: "Aura Of Growth & Berdin's Favor & Abyss Favor"
		PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
	}

	private static boolean setFinishingState(QuestEnv env, QuestTemplate template, int reward) {
		Player player = env.getPlayer();
		int id = env.getQuestId();
		QuestState qs = player.getQuestStateList().getQuestState(id);
		QuestWorkItems qwi = template.getQuestWorkItems();
		if (qwi != null) {
			for (QuestItems qi : qwi.getQuestWorkItem()) {
				if (qi != null) {
					long count = player.getInventory().getItemCountByItemId(qi.getItemId());
					if (count > 0 && !player.getInventory().decreaseByItemId(qi.getItemId(), count)) {
						return false;
					}
				}
			}
		}
		qs.setStatus(QuestStatus.COMPLETE);
		qs.setQuestVar(0);
		qs.setReward(reward);
		qs.setCompleteCount(qs.getCompleteCount() + 1);
		if (template.getRepeatCycle() != null && player.getAccessLevel() == 0 || template.getQuestCoolTime() > 0) {
			qs.setNextRepeatTime(countNextRepeatTime(player, template));
		} else if (template.isTimeBased() && player.getAccessLevel() > 0) {
			PacketSendUtility.sendMessage(player, "You're GM! So system won't apply countNextRepeatTime()");
		}
		PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(id, qs.getStatus(), qs.getQuestVars().getQuestVars()));
		// 完成 = action2（UPDATE status=COMPLETE）+ action3（把它从客户端活动列表移入已完成列表）+ 已完成
		// 列表。action3 必须与 SM_QUEST_COMPLETED_LIST 成对（同 PlayerEnterWorldService 登录同步的做法），
		// 二者缺一都会损坏客户端任务列表：只发 action2 ⇒ 完成行留在活动列表，可重复任务下轮接取的 action1
		// 在同一 id 上累积成多行；只发 action3 ⇒ 客户端按被移除处理并弹出「任务失败」（真机 80788）。
		// Completion = action2 (UPDATE COMPLETE) + action3 (move the row into the completed list) + the
		// completed list packet. action3 must be paired with SM_QUEST_COMPLETED_LIST (the same pairing the
		// login sync uses); either half alone corrupts the client list — action2 alone leaves the completed
		// row in the active list (duplicate rows on re-accept), action3 alone pops "quest failed" (live 80788).
		PacketSendUtility.sendPacket(player, SM_QUEST_ACTION.removeQuestFromClientList(id));
		PacketSendUtility.sendPacket(player,
			new SM_QUEST_COMPLETED_LIST(player.getQuestStateList().getAllFinishedQuests()));
		if (player.getController() != null) {
			player.getController().updateZone();
			player.getController().updateNearbyQuests();
		}
		QuestEngine.getInstance().onLvlUp(env);
		if (template.getNpcFactionId() != 0) {
			player.getNpcFactions().completeQuest(template);
		}
		notifyQuestFinished(env);
		return true;
	}

	static void notifyQuestFinished(QuestEnv env) {
		if (env.getVisibleObject() instanceof Npc npc) {
			npc.getAi2().onQuestFinished(env.getPlayer(), env.getQuestId());
		}
	}

	private static Timestamp countNextRepeatTime(Player player, QuestTemplate template) {
		int questCooltime = template.getQuestCoolTime();
		ZonedDateTime now = ZonedDateTime.now();
		ZonedDateTime repeatDate = now.withHour(9).withMinute(0).withSecond(0).withNano(0);

		if (template.isDaily()) {
			if (now.isAfter(repeatDate)) {
				repeatDate = repeatDate.plusHours(24);
			}
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400855, "9"));
		} else if (template.getQuestCoolTime() > 0) {
			repeatDate = repeatDate.plusSeconds(template.getQuestCoolTime());
			// 此任务可在 %DURATIONDAY0s 后重新尝试。 / This quest can be re-attempted in %DURATIONDAY0s.
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402676, questCooltime));
		} else {
			int daysToAdd = 7;
			int startDay = 7;
			for (QuestRepeatCycle weekDay : template.getRepeatCycle()) {
				int dayValue = weekDay.getDay();
				int diff = dayValue - repeatDate.getDayOfWeek().getValue();
				if (diff > 0 && diff < daysToAdd) {
					daysToAdd = diff;
				}
				if (startDay > dayValue) {
					startDay = dayValue;
				}
			}
			if (startDay == daysToAdd) {
				daysToAdd = 7;
			} else if (daysToAdd == 7) {
				daysToAdd = 7 - repeatDate.getDayOfWeek().getValue() + startDay;
			}
			repeatDate = repeatDate.plusDays(daysToAdd);
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400857, new DescriptionId(1800667), "9"));
		}
		return new Timestamp(repeatDate.toInstant().toEpochMilli());
	}
}
