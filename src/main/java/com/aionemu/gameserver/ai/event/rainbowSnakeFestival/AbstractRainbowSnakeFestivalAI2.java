package com.aionemu.gameserver.ai.event.rainbowSnakeFestival;

import java.util.List;
import java.util.Set;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.GeneralNpcAI2;
import com.aionemu.gameserver.controllers.effect.PlayerEffectController;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.questEngine.QuestEngine;
import com.aionemu.gameserver.questEngine.model.QuestEnv;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 彩虹蛇节活动 NPC 共用的对话流转和四选一净化增益流程。
 * Shared dialog routing and four-effect purification buff flow for Rainbow Snake Festival NPCs.
 */
public abstract class AbstractRainbowSnakeFestivalAI2 extends GeneralNpcAI2 {

	private static final int DEFAULT_DIALOG_ID = 1011;
	private static final int BUFF_DIALOG_ID = 10000;
	private static final int BUFF_SKILL_LEVEL = 1;
	private static final int NO_SKILL_ID = 0;

	@Override
	protected void handleDialogStart(Player player) {
		if (dialogNpcIds().contains(getNpcId())) {
			super.handleDialogStart(player);
			return;
		}
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), DEFAULT_DIALOG_ID));
	}

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		QuestEnv env = new QuestEnv(getOwner(), player, questId, dialogId);
		env.setExtendedRewardIndex(extendedRewardIndex);
		if (QuestEngine.getInstance().onDialog(env) && dialogId != DEFAULT_DIALOG_ID) {
			return true;
		}
		if (dialogId == BUFF_DIALOG_ID) {
			int skillId = dialogNpcIds().contains(getNpcId()) ? selectRewardSkill() : NO_SKILL_ID;
			applyRewardSkill(player, skillId);
		} else if (dialogId == DEFAULT_DIALOG_ID && questId != 0) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), dialogId, questId));
		}
		return true;
	}

	private int selectRewardSkill() {
		return rewardSkillIds().get(Rnd.get(1, rewardSkillIds().size()) - 1);
	}

	private void applyRewardSkill(Player player, int skillId) {
		PlayerEffectController effectController = player.getEffectController();
		if (skillId != NO_SKILL_ID) {
			for (int managedSkillId : managedSkillIds()) {
				if (managedSkillId != skillId) {
					effectController.removeEffect(managedSkillId);
				}
			}
		}
		SkillEngine.getInstance().getSkill(getOwner(), skillId, BUFF_SKILL_LEVEL, player).useWithoutPropSkill();
	}

	/**
	 * 返回应打开标准活动对话窗口的 NPC ID。
	 * Returns the NPC IDs that open the standard event dialog.
	 */
	protected abstract Set<Integer> dialogNpcIds();

	/**
	 * 返回每次选择增益时需要清除的其他效果 ID，顺序用于保持原有清理顺序。
	 * Returns the effects cleared when selecting a buff, in the original removal order.
	 */
	protected abstract List<Integer> managedSkillIds();

	/**
	 * 返回可随机获得的两个增益效果 ID。
	 * Returns the two buff effect IDs eligible for the random selection.
	 */
	protected abstract List<Integer> rewardSkillIds();
}
