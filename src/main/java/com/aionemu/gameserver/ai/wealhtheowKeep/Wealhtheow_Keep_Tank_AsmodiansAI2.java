package com.aionemu.gameserver.ai.wealhtheowKeep;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.skillengine.SkillEngine;

/**
 * 维尔索要塞相关 NPC AI：Wealhtheow Keep Tank Asmodians（@AIName "wealhtheow_keep_siege_asmodians"），继承 NpcAI2。
 * Wealhtheow Keep related NPC AI: Wealhtheow Keep Tank Asmodians (@AIName "wealhtheow_keep_siege_asmodians"), extends NpcAI2.
 * @author Encom
 */
@AIName("wealhtheow_keep_siege_asmodians")
public class Wealhtheow_Keep_Tank_AsmodiansAI2 extends NpcAI2
{

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	protected void handleUseItemFinish(Player player) {
		// 登上武器，持续 1 小时后删除并安排重生。 / Board the weapon for 1h, then delete and schedule respawn.
		SkillEngine.getInstance().applyEffectDirectly(21593, player, player, 3600000); //Board The Weapon.
		AI2Actions.deleteOwner(this);
		AI2Actions.scheduleRespawn(this);
	}

}
