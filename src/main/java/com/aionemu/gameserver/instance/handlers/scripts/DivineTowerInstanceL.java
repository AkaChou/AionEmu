package com.aionemu.gameserver.instance.handlers.scripts;


import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.Set;

/**
 * 神性之塔（光明）副本事件处理器。
 * Instance event handler for Divine Tower Instance L.
 * @author Encom
 */

@InstanceID(310160000)
public class DivineTowerInstanceL extends GeneralInstanceHandler
{
	/** 第一波门已触发的次数 / number of first-wave door triggers */
	private int firstWaveDoorTriggers;
	/** 第二波门已触发的次数 / number of second-wave door triggers */
	private int secondWaveDoorTriggers;
	/** 第三波门已触发的次数 / number of third-wave door triggers */
	private int thirdWaveDoorTriggers;
	/** 第四波门已触发的次数 / number of fourth-wave door triggers */
	private int fourthWaveDoorTriggers;

	/**
	 * 副本创建时初始化逻辑。
	 * Initialize logic when the instance is created.
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
    public void onInstanceCreate(WorldMapInstance instance) {
        super.onInstanceCreate(instance);
    }

	/**
	 * 玩家进入副本时处理。
	 * Handle a player entering the instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(final Player player) {
		super.onInstanceCreate(instance);
	}
	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 * @param npc NPC / npc
	 */

	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		int index = dropItems.size() + 1;
		if (npcId == 248025) { //IDAb1_Heroes_Boss_73_Ah.
			registerBossDrops(dropItems, npcId, index);
		}
	}

	/**
	 * 为每名在线玩家登记本次总部首领战的掉落。
	 * Register the drops for the current headquarters boss fight for every online player.
	 * @param dropItems 当前掉落集合 / current drop set
	 * @param npcId NPC 模板 ID / NPC template id
	 * @param index 起始掉落序号 / starting drop index
	 */
	private void registerBossDrops(Set<DropItem> dropItems, int npcId, int index) {
		int dropIndex = index;
		for (Player player : instance.getPlayersInside()) {
			if (player.isOnline()) {
				dropIndex = addPlayerDrop(dropItems, npcId, dropIndex, player.getObjectId(), 188058413, 1);
				dropIndex = addPlayerDrop(dropItems, npcId, dropIndex, player.getObjectId(),
					152012758, 3);
				dropIndex = addPlayerDrop(dropItems, npcId, dropIndex, player.getObjectId(),
					Rnd.get(1, 2) == 1 ? 168300002 : 168300005, 1);
				dropIndex = addPlayerDrop(dropItems, npcId, dropIndex, player.getObjectId(),
					188058134 + Rnd.get(1, 4), 1);
				dropIndex = addPlayerDrop(dropItems, npcId, dropIndex, player.getObjectId(),
					188058132 + Rnd.get(1, 2), 1);
			}
		}
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 * @param npc NPC / npc
	 */
	@Override
    public void onDie(Npc npc) {
		switch (npc.getObjectTemplate().getTemplateId()) {
			case 248024: //IDAb1_Heroes_Drakan_High_Wi_73_Ae.
				// 突击舱 1 / Asault Pod 1
				sp(248440, 274.65070f, 219.50723f, 381.5356f, (byte) 57, 0, 1000, 0, null);
				sp(248015, 272.74588f, 219.99610f, 381.2752f, (byte) 55, 0, 1500, 0, null);
				sp(248017, 273.50082f, 222.32999f, 381.4562f, (byte) 55, 0, 2000, 0, null);
				sp(248018, 272.33270f, 217.57129f, 381.2576f, (byte) 55, 0, 2500, 0, null);
			break;
			case 248440: //IDAb1_Heroes_1st_Wave_Door.
			    firstWaveDoorTriggers++;
				if (firstWaveDoorTriggers == 1) {
					deleteNpc(248404); //IDAb1_Heroes_Raid_Wall_1
				    deleteNpc(248437); //IDAb1_Heroes_Witch_73_An.
					sp(248437, 291.55310f, 267.65878f, 388.91710f, (byte) 94, 0, 0, 0, null);
					// 突击舱 1 / Asault Pod 1
					sp(248441, 288.32297f, 237.95130f, 384.26694f, (byte) 75, 0, 2000, 0, null);
					sp(248016, 286.88046f, 236.62110f, 383.94525f, (byte) 75, 0, 2500, 0, null);
					sp(248019, 285.53640f, 238.70550f, 384.02600f, (byte) 75, 0, 3000, 0, null);
					sp(248018, 288.37463f, 235.15918f, 383.98465f, (byte) 73, 0, 3500, 0, null);
					// 突击舱 2 / Asault Pod 2
					sp(248441, 293.10750f, 253.48555f, 385.60123f, (byte) 85, 0, 4000, 0, null);
					sp(248015, 292.37190f, 251.41414f, 385.37726f, (byte) 82, 0, 4500, 0, null);
					sp(248019, 289.98602f, 252.98904f, 385.61615f, (byte) 85, 0, 5000, 0, null);
					sp(248017, 294.88315f, 251.00540f, 385.32916f, (byte) 85, 0, 5500, 0, null);
				}
			break;
			case 248441: //IDAb1_Heroes_2nd_Wave_Door.
			    secondWaveDoorTriggers++;
				if (secondWaveDoorTriggers == 2) {
					deleteNpc(248405); //IDAb1_Heroes_Raid_Wall_2
				    deleteNpc(248437); //IDAb1_Heroes_Witch_73_An.
					sp(248437, 249.54076f, 293.02783f, 397.47150f, (byte) 1, 0, 0, 0, null);
					// 突击舱 1 / Asault Pod 1
					sp(248442, 282.97067f, 279.81448f, 391.71695f, (byte) 99, 0, 2000, 0, null);
					sp(248016, 283.84750f, 277.8729f, 391.231900f, (byte) 98, 0, 2500, 0, null);
					sp(248019, 281.27963f, 277.30408f, 391.49887f, (byte) 101, 0, 3000, 0, null);
					sp(248017, 286.04254f, 279.46674f, 391.39523f, (byte) 101, 0, 3500, 0, null);
					// 突击舱 2 / Asault Pod 2
					sp(248442, 270.33910f, 294.79022f, 394.65875f, (byte) 109, 0, 4000, 0, null);
					sp(248018, 272.03342f, 293.49160f, 394.26907f, (byte) 108, 0, 4500, 0, null);
					sp(248015, 269.88412f, 291.74857f, 394.31802f, (byte) 112, 0, 5000, 0, null);
					sp(248016, 273.07538f, 295.98523f, 394.51290f, (byte) 110, 0, 5500, 0, null);
					// 突击舱 3 / Asault Pod 3
					sp(248442, 259.76960f, 293.15176f, 396.11285f, (byte) 118, 0, 6000, 0, null);
					sp(248019, 261.67660f, 292.81170f, 395.80280f, (byte) 118, 0, 6500, 0, null);
					sp(248018, 260.57330f, 290.20682f, 395.81760f, (byte) 118, 0, 7000, 0, null);
					sp(248017, 261.79352f, 295.17120f, 395.97670f, (byte) 118, 0, 7500, 0, null);
				}
			break;
			case 248442: //IDAb1_Heroes_3rd_Wave_Door.
			    thirdWaveDoorTriggers++;
				if (thirdWaveDoorTriggers == 3) {
					deleteNpc(248406); //IDAb1_Heroes_Raid_Wall_3
				    deleteNpc(248437); //IDAb1_Heroes_Witch_73_An.
					sp(248437, 218.84665f, 253.76576f, 402.57077f, (byte) 29, 0, 0, 0, null);
					// 舱 1 / Pod 1
					sp(248443, 229.72566f, 287.20285f, 399.83800f, (byte) 10, 0, 2000, 0, null);
					sp(248015, 231.62456f, 288.11545f, 399.73123f, (byte) 10, 0, 2500, 0, null);
					sp(248017, 230.01387f, 290.13498f, 399.96634f, (byte) 10, 0, 3000, 0, null);
					sp(248018, 232.32887f, 285.37875f, 399.51970f, (byte) 10, 0, 3500, 0, null);
					// 舱 2 / Pod 2
					sp(248443, 228.43282f, 271.93466f, 400.20178f, (byte) 17, 0, 4000, 0, null);
					sp(248019, 229.90218f, 273.55557f, 400.07750f, (byte) 16, 0, 4500, 0, null);
					sp(248017, 227.64496f, 274.86100f, 400.09784f, (byte) 17, 0, 5000, 0, null);
					sp(248016, 231.28198f, 272.02988f, 400.11700f, (byte) 17, 0, 5500, 0, null);
					// 舱 3 / Pod 3
					sp(248443, 217.99918f, 273.38297f, 400.94200f, (byte) 20, 0, 6000, 0, null);
					sp(248018, 219.07759f, 275.07516f, 400.82830f, (byte) 19, 0, 6500, 0, null);
					sp(248015, 217.01062f, 276.02527f, 401.05838f, (byte) 19, 0, 7000, 0, null);
					sp(248019, 221.01494f, 273.08100f, 400.63760f, (byte) 19, 0, 7500, 0, null);
					// 舱 4 / Pod 4
					sp(248443, 219.45404f, 264.54462f, 401.15222f, (byte) 27, 0, 8000, 0, null);
					sp(248015, 219.84862f, 266.51490f, 401.01150f, (byte) 26, 0, 8500, 0, null);
					sp(248016, 222.52934f, 265.02078f, 400.86620f, (byte) 26, 0, 9000, 0, null);
					sp(248017, 216.92758f, 265.95483f, 401.34375f, (byte) 31, 0, 9500, 0, null);
				}
			break;
			case 248443: //IDAb1_Heroes_4th_Wave_Door.
			    fourthWaveDoorTriggers++;
				if (fourthWaveDoorTriggers == 4) {
					deleteNpc(248407); //IDAb1_Heroes_Raid_Wall_4
					deleteNpc(248437); //IDAb1_Heroes_Witch_73_An.
				}
			break;
			case 248025: //IDAb1_Heroes_Boss_73_Ah.
				sp(806731, 239.40633f, 249.12549f, 404.25793f, (byte) 9, 0, 0, 0, null); //Vokes.
			break;
		}
    }

	/**
	 * 副本销毁时清理资源。
	 * Clean up resources when the instance is destroyed.
	 */
	@Override
    public void onInstanceDestroy() {
		isInstanceDestroyed = true;
    }

}
