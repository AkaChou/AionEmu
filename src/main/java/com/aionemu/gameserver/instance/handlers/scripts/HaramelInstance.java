package com.aionemu.gameserver.instance.handlers.scripts;


import com.aionemu.gameserver.cache.HTMLCache;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.HTMLService;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.services.item.ItemService;

import java.util.Set;

/**
 * 哈拉梅尔副本事件处理器。
 * Instance event handler for Haramel.
 * @author Encom
 */

@InstanceID(300200000)
public class HaramelInstance extends GeneralInstanceHandler
{
	/** 进入副本时哈梅伦击杀过场动画 ID / Hamerun defeat movie id */
	private static final int HAMERUN_DEFEAT_MOVIE_ID = 457;
	/**
	 * 玩家进入副本时处理。
	 * Handle a player entering the instance.
	 * @param player 玩家 / player
	 */
	@Override
    public void onEnterInstance(Player player) {
		HTMLService.showHTML(player, HTMLCache.getInstance().getHTML("instances/haramel.xhtml"));
    }
	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 * @param npc NPC / npc
	 */

	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		switch (npcId) {
			case 217025: //Keymaster MuMu Dang.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000103, 1)); //Rusty Key.
			break;
			case 217108: //MuMu Mechanic.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000107, 1)); //Lubricating Oil.
			break;
			case 700829: //Ancient Treasure Box.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 188052574, 1)); //Hamerun's Special Box.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 188053787, 1)); //烙印之石支援包。 / Stigma Support Bundle.
				addRandomDrop(dropItems, npcId, MINION_CONTRACT_DROPS_TWO_EACH);
			break;
		}
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 * @param npc NPC / npc
	 */
	@Override
    public void onDie(Npc npc) {
        Player player = npc.getAggroList().getMostPlayerDamage();
		switch (npc.getObjectTemplate().getTemplateId()) {
			case 700855: //Prison Doors.
			    despawnNpc(npc);
			break;
			case 216922: //Hamerun The Bleeder.
                despawnNpc(npc);
				sendMovieOnce(player, HAMERUN_DEFEAT_MOVIE_ID);
				// 哈梅伦掉落了宝箱。 / Hamerun has dropped a treasure chest.
				sendMsgByRace(1400713, Race.PC_ALL, 0);
			    spawn(700829, 224.137f, 268.608f, 144.898f, (byte) 90); //Ancient Treasure Box.
				spawn(700852, 223.93062f, 337.5487f, 142.43079f, (byte) 90); //Opened Dimensional Gate.
				if (player != null) {
					ItemService.addItem(player, 188900008, 1); //Secret Remedy Of Growth II.
				}
			break;
        }
    }

	/**
	 * 副本销毁时清理资源。
	 * Clean up resources when the instance is destroyed.
	 */
	@Override
    public void onInstanceDestroy() {
		clearPlayedMovies();
    }
}
