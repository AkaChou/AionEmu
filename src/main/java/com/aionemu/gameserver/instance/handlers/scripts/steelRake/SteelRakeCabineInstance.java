package com.aionemu.gameserver.instance.handlers.scripts.steelRake;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.Set;

/**
 * 钢耙号船舱副本事件处理器。
 * Instance event handler for Steel Rake Cabine.
 * @author Encom
 */

@InstanceID(300460000)
public class SteelRakeCabineInstance extends GeneralInstanceHandler {

    /**
	 * 副本创建时初始化逻辑。
	 * Initialize logic when the instance is created.
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		switch (Rnd.get(1, 2)) {
			case 1:
				spawn(219032, 462.71558f, 512.5599f, 952.5455f, (byte) 1); //Madame Bovariki.
			break;
			case 2:
				spawn(219032, 506.1134f, 545.7197f, 952.4226f, (byte) 74); //Madame Bovariki.
			break;
		}
	}

	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 * @param npc 掉落 NPC / dropper NPC
	 */
	@Override
    public void onDropRegistered(Npc npc) {
        Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
        switch (npcId) {
			case 219040: //Tamer Anikiki [Steel Rake Cabin]
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 182209084, 1)); //Taming A Manduri.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 182209099, 1)); //Taming A Manduri.
			break;
			case 219033: //Golden Eye Mantutu.
			    dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 188053787, 1)); //烙印之石支援包。 / Stigma Support Bundle.
				addRandomDrop(dropItems, npcId, MINION_CONTRACT_DROPS_TWO_EACH);
			break;
			case 215489: //Treasure Box.
			case 700553: //Treasure Box.
			case 700554: //Pirate Ship Treasure Box.
				addRandomDrop(dropItems, npcId, BLUE_IDIAN_DROPS);
			break;
        }
    }

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 * @param npc 死亡的 NPC / dying NPC
	 */
	@Override
	public void onDie(Npc npc) {
		switch (npc.getObjectTemplate().getTemplateId()) {
			case 700549: //Air Vent Cover.
			    despawnNpc(npc);
			break;
			case 219033: //Golden Eye Mantutu.
				// 成功逃脱提示（原调试输出已注释）。 / Success-escape notice (debug output commented out).
                spawn(730766, 734.18994f, 484.61578f, 941.70868f, (byte) 0, 61); //Hidden Passage.
			break;
		}
	}


}
