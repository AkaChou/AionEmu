package com.aionemu.gameserver.ai.instance.secretMunitionsFactory;

import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.world.WorldMapInstance;
import com.aionemu.gameserver.world.WorldPosition;

/**
 * Secret Munitions Factory 副本 NPC AI：Goldenspark Apparatus（@AIName "goldenspark_apparatus"），继承 ActionItemNpcAI2。
 * Secret Munitions Factory instance NPC AI: Goldenspark Apparatus (@AIName "goldenspark_apparatus"), extends ActionItemNpcAI2.
 * @author Encom
 */
@AIName("goldenspark_apparatus")
public class Goldenspark_ApparatusAI2 extends ActionItemNpcAI2
{
	@Override
    protected void handleUseItemFinish(Player player) {
		WorldPosition worldPosition = player.getPosition();
		if (worldPosition.isInstanceMap()) {
			if (worldPosition.getMapId() == 301640000) { //Secret Munitions Factory.
				WorldMapInstance worldMapInstance = worldPosition.getWorldMapInstance();
				killNpcs(worldMapInstance.getNpcs(243662)); //Golden Living Bomb.
			}
		}
	}

}
