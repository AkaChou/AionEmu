package com.aionemu.gameserver.ai.instance.idgelDomeLandMark;


import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;

/**
 * Idgel Dome Land Mark 副本 NPC AI：Unsealing Device Elyos（@AIName "Unsealing_Device_Elyos"），继承 ActionItemNpcAI2。
 * Idgel Dome Land Mark instance NPC AI: Unsealing Device Elyos (@AIName "Unsealing_Device_Elyos"), extends ActionItemNpcAI2.
 * @author Encom
 */
@AIName("Unsealing_Device_Elyos")
public class Unsealing_Device_ElyosAI2 extends ActionItemNpcAI2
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
        // 仅首次使用生效：删除解封装置并生成对应阶段的周期装置。
        // Applies only on first use: deletes the device and spawns the corresponding cycle devices.
        if (!isRewarded) {
            isRewarded = true;
			AI2Actions.deleteOwner(this);
			AI2Actions.handleUseItemFinish(this, player);
			switch (getNpcId()) {
				case 806343: //解封装置。 / Unsealing Device.
					spawn(806327, 264.12469f, 273.46167f, 85.796768f, (byte) 0, 77);
					spawn(806279, 264.74783f, 259.22983f, 88.351212f, (byte) 0, 200);
			    break;
				case 806344: //解封装置。 / Unsealing Device.
			        spawn(806279, 264.74783f, 259.22983f, 89.924179f, (byte) 0, 201);
					spawn(806328, 265.26395f, 245.08080f, 85.796768f, (byte) 0, 101);
				break;
				case 806345: //解封装置。 / Unsealing Device.
					spawn(806279, 264.74783f, 259.22983f, 91.488808f, (byte) 0, 202);
					spawn(806329, 250.50882f, 258.67883f, 85.796768f, (byte) 0, 78);
				break;
				case 806346: //解封装置。 / Unsealing Device.
			        spawn(806330, 278.85132f, 259.72498f, 85.796768f, (byte) 0, 103);
				break;
			}
        }
    }

	@Override
	public boolean isMoveSupported() {
		return false;
	}

}
