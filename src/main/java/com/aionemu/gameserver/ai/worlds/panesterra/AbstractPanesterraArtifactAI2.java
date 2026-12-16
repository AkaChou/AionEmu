package com.aionemu.gameserver.ai.worlds.panesterra;

import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.World;

/**
 * Panesterra 神器共用的激活对话、全场施法公告和自身技能施放流程。
 * Shared activation dialog, server-wide casting announcement and self-skill flow for Panesterra artifacts.
 */
public abstract class AbstractPanesterraArtifactAI2 extends NpcAI2 {

	private static final int OPEN_DIALOG_ID = 1011;
	private static final int ACTIVATE_DIALOG_ID = 10000;
	private static final int CLOSE_DIALOG_ID = 0;
	private static final int SKILL_LEVEL = 1;

	@Override
	protected void handleDialogStart(Player player) {
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), OPEN_DIALOG_ID));
	}

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		if (dialogId == ACTIVATE_DIALOG_ID) {
			handleUseItemStart(player);
		}
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), CLOSE_DIALOG_ID));
		return true;
	}

	protected void handleUseItemFinish(Player player) {
		World.getInstance().doOnAllPlayers(
			viewer -> PacketSendUtility.sendPacket(viewer, SM_SYSTEM_MESSAGE.STR_Gab1_ARTIFACT_CASTING));
		SkillEngine.getInstance().getSkill(getOwner(), skillId(), SKILL_LEVEL, getOwner()).useNoAnimationSkill();
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

	/**
	 * 返回激活后对自身施放的技能 ID。
	 * Returns the skill ID cast on the owner after activation.
	 */
	protected abstract int skillId();
}
