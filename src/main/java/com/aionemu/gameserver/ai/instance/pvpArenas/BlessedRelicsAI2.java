package com.aionemu.gameserver.ai.instance.pvpArenas;


import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;

/**
 * Pvp Arenas 副本 NPC AI：Blessed Relics（@AIName "blessed_relics"），继承 ActionItemNpcAI2。
 * Pvp Arenas instance NPC AI: Blessed Relics (@AIName "blessed_relics"), extends ActionItemNpcAI2.
 * @author Encom
 */
@AIName("blessed_relics")
public class BlessedRelicsAI2 extends ActionItemNpcAI2
{
	private boolean isRewarded;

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
		if (!isRewarded) {
			isRewarded = true;
			AI2Actions.deleteOwner(this);
			AI2Actions.handleUseItemFinish(this, player);
			// 祝福遗物。 / Blessed Relics.
			switch (getNpcId()) {
			    case 701173:
				case 701187:
				case 701201:
				case 701834:
				    AI2Actions.scheduleRespawn(this);
				break;
			}
		}
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

}
