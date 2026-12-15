package com.aionemu.gameserver.ai.instance.pvpArenas;


import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;

/**
 * Pvp Arenas 副本 NPC AI：Cursed Relics（@AIName "cursed_relics"），继承 ActionItemNpcAI2。
 * Pvp Arenas instance NPC AI: Cursed Relics (@AIName "cursed_relics"), extends ActionItemNpcAI2.
 * @author Encom
 */
@AIName("cursed_relics")
public class CursedRelicsAI2 extends ActionItemNpcAI2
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
			// 诅咒遗物。 / Cursed Relics.
			switch (getNpcId()) {
			    case 701174:
				case 701188:
				case 701202:
				case 701835:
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
