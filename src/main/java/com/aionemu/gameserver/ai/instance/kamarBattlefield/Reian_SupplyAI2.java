package com.aionemu.gameserver.ai.instance.kamarBattlefield;


import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;

/**
 * Kamar Battlefield 副本 NPC AI：Reian Supply（@AIName "reian_supply"），继承 ActionItemNpcAI2。
 * Kamar Battlefield instance NPC AI: Reian Supply (@AIName "reian_supply"), extends ActionItemNpcAI2.
 * @author Encom
 */
@AIName("reian_supply")
public class Reian_SupplyAI2 extends ActionItemNpcAI2
{
    private boolean isRewarded; // 是否已发放过奖励 / whether the reward was already granted

    @Override
    protected void handleDialogStart(Player player) {
        handleUseItemStart(player);
		InstanceReward<?> instance = getPosition().getWorldMapInstance().getInstanceHandler().getInstanceReward();
        if (instance != null && !instance.isStartProgress()) {
            return;
        }
        super.handleDialogStart(player);
    }

    @Override
    protected void handleUseItemFinish(Player player) {
		// 仅首次使用生效：触发使用完成并删除补给。
		// Applies only on first use: triggers use finish and deletes the supply.
		if (!isRewarded) {
            isRewarded = true;
            AI2Actions.handleUseItemFinish(this, player);
            AI2Actions.deleteOwner(this);
        }
    }

	@Override
	public boolean isMoveSupported() {
		return false;
	}

}
