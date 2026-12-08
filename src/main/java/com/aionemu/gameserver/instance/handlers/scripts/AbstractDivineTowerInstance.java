package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.drop.DropRegistrationService;

import java.util.Set;

/**
 * 神性之塔光明版与黑暗版的共享事件处理器。
 * Shared event handler for the light and dark Divine Tower instances.
 * <p>两张地图共享四波突击舱、女巫刷新、首领掉落与出口，只有实例 ID 与首领 NPC 模板不同。
 * Both maps share the four assault-pod waves, witch spawns, boss drops and exit; only the instance id
 * and boss NPC template differ.</p>
 */
public abstract class AbstractDivineTowerInstance extends GeneralInstanceHandler {
	private static final int WITCH_NPC_ID = 248437;
	private static final int ENTRY_TRIGGER_NPC_ID = 248024;
	private static final int FIRST_WAVE_DOOR_NPC_ID = 248440;
	private static final int SECOND_WAVE_DOOR_NPC_ID = 248441;
	private static final int THIRD_WAVE_DOOR_NPC_ID = 248442;
	private static final int FOURTH_WAVE_DOOR_NPC_ID = 248443;
	private static final int BOSS_NPC_ID = 248025;
	private static final int BOSS_BUNDLE_ITEM_ID = 188058413;
	private static final int BOSS_MATERIAL_ITEM_ID = 152012758;
	private static final int BOSS_MATERIAL_COUNT = 3;
	private static final int BOSS_CONDITIONING_LOW_ITEM_ID = 168300002;
	private static final int BOSS_CONDITIONING_HIGH_ITEM_ID = 168300005;
	private static final int BOSS_ARMOR_DROP_START_ITEM_ID = 188058134;
	private static final int BOSS_WEAPON_DROP_START_ITEM_ID = 188058132;
	private static final int FIRST_WAVE_DOOR_COUNT = 1;
	private static final int SECOND_WAVE_DOOR_COUNT = 2;
	private static final int THIRD_WAVE_DOOR_COUNT = 3;
	private static final int FOURTH_WAVE_DOOR_COUNT = 4;
	private int firstWaveDoorTriggers;
	private int secondWaveDoorTriggers;
	private int thirdWaveDoorTriggers;
	private int fourthWaveDoorTriggers;

	/**
	 * 返回本图首领 NPC 模板。
	 * Return this map's boss NPC template.
	 *
	 * @return 首领 NPC 模板 ID / boss NPC template id
	 */
	protected abstract int bossNpcId();

	@Override
	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		if (npcId != BOSS_NPC_ID) {
			return;
		}
		int index = dropItems.size() + 1;
		for (Player player : instance.getPlayersInside()) {
			if (player.isOnline()) {
				index = addPlayerDrop(dropItems, npcId, index, 0, BOSS_BUNDLE_ITEM_ID, 1);
				index = addPlayerDrop(dropItems, npcId, index, player.getObjectId(), BOSS_MATERIAL_ITEM_ID,
					BOSS_MATERIAL_COUNT);
				index = addPlayerDrop(dropItems, npcId, index, player.getObjectId(),
					Rnd.get(1, 2) == 1 ? BOSS_CONDITIONING_LOW_ITEM_ID : BOSS_CONDITIONING_HIGH_ITEM_ID, 1);
				index = addPlayerDrop(dropItems, npcId, index, player.getObjectId(),
					BOSS_ARMOR_DROP_START_ITEM_ID + Rnd.get(1, 4), 1);
				addPlayerDrop(dropItems, npcId, index, player.getObjectId(),
					BOSS_WEAPON_DROP_START_ITEM_ID + Rnd.get(1, 2), 1);
			}
		}
	}

	@Override
	public void onDie(Npc npc) {
		int npcId = npc.getNpcId();
		if (npcId == ENTRY_TRIGGER_NPC_ID) {
			openAssaultPods();
		} else if (npcId == FIRST_WAVE_DOOR_NPC_ID) {
			firstWaveDoorTriggers++;
			if (firstWaveDoorTriggers == FIRST_WAVE_DOOR_COUNT) {
				openFirstWave();
			}
		} else if (npcId == SECOND_WAVE_DOOR_NPC_ID) {
			secondWaveDoorTriggers++;
			if (secondWaveDoorTriggers == SECOND_WAVE_DOOR_COUNT) {
				openSecondWave();
			}
		} else if (npcId == THIRD_WAVE_DOOR_NPC_ID) {
			thirdWaveDoorTriggers++;
			if (thirdWaveDoorTriggers == THIRD_WAVE_DOOR_COUNT) {
				openThirdWave();
			}
		} else if (npcId == FOURTH_WAVE_DOOR_NPC_ID) {
			fourthWaveDoorTriggers++;
			if (fourthWaveDoorTriggers == FOURTH_WAVE_DOOR_COUNT) {
				deleteNpc(248407);
				deleteNpc(WITCH_NPC_ID);
			}
		} else if (npcId == BOSS_NPC_ID) {
			sp(bossNpcId(), 239.40633f, 249.12549f, 404.25793f, (byte) 9, 0, 0, 0, null);
		}
	}

	private void openAssaultPods() {
		sp(ENTRY_TRIGGER_NPC_ID, 274.65070f, 219.50723f, 381.5356f, (byte) 57, 0, 1000, 0, null);
		sp(248015, 272.74588f, 219.99610f, 381.2752f, (byte) 55, 0, 1500, 0, null);
		sp(248017, 273.50082f, 222.32999f, 381.4562f, (byte) 55, 0, 2000, 0, null);
		sp(248018, 272.33270f, 217.57129f, 381.2576f, (byte) 55, 0, 2500, 0, null);
	}

	private void openFirstWave() {
		deleteNpc(248404);
		deleteNpc(WITCH_NPC_ID);
		sp(WITCH_NPC_ID, 291.55310f, 267.65878f, 388.91710f, (byte) 94, 0, 0, 0, null);
		sp(248441, 288.32297f, 237.95130f, 384.26694f, (byte) 75, 0, 2000, 0, null);
		sp(248016, 286.88046f, 236.62110f, 383.94525f, (byte) 75, 0, 2500, 0, null);
		sp(248019, 285.53640f, 238.70550f, 384.02600f, (byte) 75, 0, 3000, 0, null);
		sp(248018, 288.37463f, 235.15918f, 383.98465f, (byte) 73, 0, 3500, 0, null);
		sp(248441, 293.10750f, 253.48555f, 385.60123f, (byte) 85, 0, 4000, 0, null);
		sp(248015, 292.37190f, 251.41414f, 385.37726f, (byte) 82, 0, 4500, 0, null);
		sp(248019, 289.98602f, 252.98904f, 385.61615f, (byte) 85, 0, 5000, 0, null);
		sp(248017, 294.88315f, 251.00540f, 385.32916f, (byte) 85, 0, 5500, 0, null);
	}

	private void openSecondWave() {
		deleteNpc(248405);
		deleteNpc(WITCH_NPC_ID);
		sp(WITCH_NPC_ID, 249.54076f, 293.02783f, 397.47150f, (byte) 1, 0, 0, 0, null);
		sp(248442, 282.97067f, 279.81448f, 391.71695f, (byte) 99, 0, 2000, 0, null);
		sp(248016, 283.84750f, 277.8729f, 391.231900f, (byte) 98, 0, 2500, 0, null);
		sp(248019, 281.27963f, 277.30408f, 391.49887f, (byte) 101, 0, 3000, 0, null);
		sp(248017, 286.04254f, 279.46674f, 391.39523f, (byte) 101, 0, 3500, 0, null);
		sp(248442, 270.33910f, 294.79022f, 394.65875f, (byte) 109, 0, 4000, 0, null);
		sp(248018, 272.03342f, 293.49160f, 394.26907f, (byte) 108, 0, 4500, 0, null);
		sp(248015, 269.88412f, 291.74857f, 394.31802f, (byte) 112, 0, 5000, 0, null);
		sp(248016, 273.07538f, 295.98523f, 394.51290f, (byte) 110, 0, 5500, 0, null);
		sp(248442, 259.76960f, 293.15176f, 396.11285f, (byte) 118, 0, 6000, 0, null);
		sp(248019, 261.67660f, 292.81170f, 395.80280f, (byte) 118, 0, 6500, 0, null);
		sp(248018, 260.57330f, 290.20682f, 395.81760f, (byte) 118, 0, 7000, 0, null);
		sp(248017, 261.79352f, 295.17120f, 395.97670f, (byte) 118, 0, 7500, 0, null);
	}

	private void openThirdWave() {
		deleteNpc(248406);
		deleteNpc(WITCH_NPC_ID);
		sp(WITCH_NPC_ID, 218.84665f, 253.76576f, 402.57077f, (byte) 29, 0, 0, 0, null);
		sp(248443, 229.72566f, 287.20285f, 399.83800f, (byte) 10, 0, 2000, 0, null);
		sp(248015, 231.62456f, 288.11545f, 399.73123f, (byte) 10, 0, 2500, 0, null);
		sp(248017, 230.01387f, 290.13498f, 399.96634f, (byte) 10, 0, 3000, 0, null);
		sp(248018, 232.32887f, 285.37875f, 399.51970f, (byte) 10, 0, 3500, 0, null);
		sp(248443, 228.43282f, 271.93466f, 400.20178f, (byte) 17, 0, 4000, 0, null);
		sp(248019, 229.90218f, 273.55557f, 400.07750f, (byte) 16, 0, 4500, 0, null);
		sp(248017, 227.64496f, 274.86100f, 400.09784f, (byte) 17, 0, 5000, 0, null);
		sp(248016, 231.28198f, 272.02988f, 400.11700f, (byte) 17, 0, 5500, 0, null);
		sp(248443, 217.99918f, 273.38297f, 400.94200f, (byte) 20, 0, 6000, 0, null);
		sp(248018, 219.07759f, 275.07516f, 400.82830f, (byte) 19, 0, 6500, 0, null);
		sp(248015, 217.01062f, 276.02527f, 401.05838f, (byte) 19, 0, 7000, 0, null);
		sp(248019, 221.01494f, 273.08100f, 400.63760f, (byte) 19, 0, 7500, 0, null);
		sp(248443, 219.45404f, 264.54462f, 401.15222f, (byte) 27, 0, 8000, 0, null);
		sp(248015, 219.84862f, 266.51490f, 401.01150f, (byte) 26, 0, 8500, 0, null);
		sp(248016, 222.52934f, 265.02078f, 400.86620f, (byte) 26, 0, 9000, 0, null);
		sp(248017, 216.92758f, 265.95483f, 401.34375f, (byte) 31, 0, 9500, 0, null);
	}

	@Override
	public void onInstanceDestroy() {
		isInstanceDestroyed = true;
	}
}
