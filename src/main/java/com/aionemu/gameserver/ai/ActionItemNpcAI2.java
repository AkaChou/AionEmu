package com.aionemu.gameserver.ai;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * 可交互道具型 NPC AI：处理使用进度条、观察者中断与使用完成回调。
 * Use-item style NPC AI that handles the progress bar, abort observer, and use-finish callback.
 */
@AIName("useitem")
public class ActionItemNpcAI2 extends NpcAI2
{
	/**
	 * 判断该 AI 是否应按交互道具处理任务对话框。
	 * Determines whether quest dialogs should treat this AI as an action item.
	 */
	public boolean usesActionItemDialog() {
		return true;
	}

	/**
	 * 玩家开始与本 NPC 对话/交互。
	 * Player starts dialog/interaction with this NPC.
	 * @param player 玩家 / player
	 */
	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	/**
	 * 使用交互物完成时的逻辑。
	 * Logic when action-item use finishes.
	 * @param player 玩家 / player
	 */
	protected void handleUseItemFinish(Player player) {
		if (getOwner().isInInstance()) {
			AI2Actions.handleUseItemFinish(this, player);
		}
	}
}
