package com.aionemu.gameserver.ai.siege;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.skillengine.SkillEngine;

/**
 * 攻城战相关 NPC AI：SW Flame Tank Light（@AIName "SWFlameTank_Light"），继承 NpcAI2。
 * Siege-related NPC AI: SW Flame Tank Light (@AIName "SWFlameTank_Light"), extends NpcAI2.
 * @author Encom
 */
@AIName("SWFlameTank_Light")
public class SWFlameTank_LightAI2 extends NpcAI2
{

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	protected void handleUseItemFinish(Player player) {
		SkillEngine.getInstance().applyEffectDirectly(21085, player, player, 3600000);
		AI2Actions.deleteOwner(this);
		AI2Actions.scheduleRespawn(this);
	}

}
