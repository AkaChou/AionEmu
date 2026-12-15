package com.aionemu.gameserver.ai.siege;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.skillengine.SkillEngine;

/**
 * 攻城战相关 NPC AI：SWAA Gun Ride Light（@AIName "SWAAGun_Ride_Light"），继承 NpcAI2。
 * Siege-related NPC AI: SWAA Gun Ride Light (@AIName "SWAAGun_Ride_Light"), extends NpcAI2.
 * @author Encom
 */
@AIName("SWAAGun_Ride_Light")
public class SWAAGun_Ride_LightAI2 extends NpcAI2
{

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	protected void handleUseItemFinish(Player player) {
		SkillEngine.getInstance().applyEffectDirectly(21517, player, player, 7200000);
		AI2Actions.deleteOwner(this);
		AI2Actions.scheduleRespawn(this);
	}

}
