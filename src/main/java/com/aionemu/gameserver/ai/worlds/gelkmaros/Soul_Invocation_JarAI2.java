package com.aionemu.gameserver.ai.worlds.gelkmaros;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * Gelkmaros 区域 NPC AI：Soul Invocation Jar（@AIName "soulinvocationjar"），继承 NpcAI2。
 * Gelkmaros zone NPC AI: Soul Invocation Jar (@AIName "soulinvocationjar"), extends NpcAI2.
 * @author Encom
 */
@AIName("soulinvocationjar")
public class Soul_Invocation_JarAI2 extends NpcAI2
{

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	protected void handleUseItemFinish(Player player) {
		spawn(216628, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //Vengeful Romludon.
		AI2Actions.deleteOwner(this);
		AI2Actions.scheduleRespawn(this);
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
