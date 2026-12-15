package com.aionemu.gameserver.ai.siege;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.skillengine.SkillEngine;

/**
 * 攻城战相关 NPC AI：Ab1 1011 Outside Tank Li（@AIName "Ab1_1011_Outside_Tank_Li"），继承 NpcAI2。
 * Siege-related NPC AI: Ab1 1011 Outside Tank Li (@AIName "Ab1_1011_Outside_Tank_Li"), extends NpcAI2.
 * @author Encom
 */
@AIName("Ab1_1011_Outside_Tank_Li")
public class Ab1_1011_Outside_Tank_LiAI2 extends NpcAI2
{

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	protected void handleUseItemFinish(Player player) {
		SkillEngine.getInstance().applyEffectDirectly(21592, player, player, 7200000); //Board The Weapon.
		AI2Actions.deleteOwner(this);
		AI2Actions.scheduleRespawn(this);
	}

}
