package com.aionemu.gameserver.instance.handlers.scripts;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.aionemu.gameserver.dataholders.DataManager;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_ATTACK_STATUS;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.skillengine.model.Effect;
import com.aionemu.gameserver.skillengine.model.SkillTemplate;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 伦图斯基地与占领版共享炮台、补给、桥梁援军和宝箱掉落。
 * Rentus Base and its occupied variant share guns, supplies, bridge reinforcements and box drops.
 * <p>两张地图的 Vasharti、副官、宝箱模板和 Vasharti 奖励不同，其余触发与刷怪坐标相同。</p>
 * <p>The two maps differ in Vasharti, its lieutenants, storage-box templates and Vasharti rewards;
 * the remaining triggers and spawn positions are shared.</p>
 */
public abstract class AbstractRentusBaseInstance extends GeneralInstanceHandler {
	private static final int ABBEY_BOX_NPC_ID = 702658;
	private static final int NOBLE_ABBEY_BOX_NPC_ID = 702659;
	private static final int JEWELRY_BOX_NPC_ID = 218572;
	private static final int SUPPLIES_BOX_ITEM_ID = 188053706;
	private static final int BRIDGE_ENTRANCE_DOOR_ID = 54;
	private static final int BRIDGE_DOOR_ID = 145;
	private static final int UPADI_DOOR_ID = 70;
	private static final int BRIDGE_ITEM_MESSAGE_ONE = 1500417;
	private static final int BRIDGE_ITEM_MESSAGE_TWO = 1500418;
	private static final int BRIDGE_ITEM_MESSAGE_THREE = 1500419;
	private static final int MORALE_SKILL_ID = 19367;
	private static final int OIL_CASK_NPC_ID = 282394;
	private static final int SPILLED_OIL_NPC_ID = 282395;
	private static final int KISS_OF_FIRE_NPC_ID = 283000;
	private static final int KISS_OF_ICE_NPC_ID = 283001;
	private static final int EXHAUSTED_COMBATANT_NPC_ID = 217292;
	private static final int PAGATI_REPLACEMENT_NPC_ID = 217293;
	private static final int OLD_INCENSE_BURNER_NPC_ID = 701100;
	private static final int PAUDAV_NPC_ID = 799543;
	private static final int COLLAPSED_WALL_NPC_ID = 701097;
	private static final int EXIT_NPC_ID = 730520;
	private static final float EXIT_X = 193.6f;
	private static final float EXIT_Y = 436.5f;
	private static final float EXIT_Z = 262f;
	private static final byte EXIT_HEADING = (byte) 86;
	private static final int EXIT_MOVIE_ID = 481;
	private static final int BRIDGE_LOCK_NPC_ID = 701156;
	private static final int ARIANA_NPC_ID = 799670;
	private static final float ARIANA_X = 183.736f;
	private static final float ARIANA_Y = 391.392f;
	private static final float ARIANA_Z = 260.571f;
	private static final byte ARIANA_HEADING = (byte) 26;
	private static final List<GunSpawn> ANTI_AIRCRAFT_GUNS = List.of(
		new GunSpawn(451.17743f, 463.36676f, 151.7269f, 188),
		new GunSpawn(447.17374f, 473.42770f, 151.7212f, 184),
		new GunSpawn(443.77615f, 482.98611f, 151.7285f, 183),
		new GunSpawn(423.54575f, 442.81320f, 149.8756f, 199),
		new GunSpawn(417.98672f, 450.97131f, 149.8397f, 202),
		new GunSpawn(412.86597f, 459.53128f, 149.8614f, 204));
	private static final List<BridgeNpcSpawn> BRIDGE_NPC_SPAWNS = List.of(
		new BridgeNpcSpawn(800227, 192.56216f, 421.5615f, 260.5717f),
		new BridgeNpcSpawn(800227, 189.40356f, 423.41653f, 260.57162f),
		new BridgeNpcSpawn(800228, 195.74078f, 422.42538f, 260.57162f),
		new BridgeNpcSpawn(800228, 188.83278f, 425.67007f, 260.57153f),
		new BridgeNpcSpawn(800229, 194.72948f, 424.4182f, 260.5716f),
		new BridgeNpcSpawn(800229, 190.90623f, 425.9276f, 260.5716f),
		new BridgeNpcSpawn(800230, 193.46213f, 426.45123f, 260.57156f));
	private static final float SUPPLY_BOX_X = 188.27031f;
	private static final float SUPPLY_BOX_Y = 414.384f;
	private static final float SUPPLY_BOX_Z = 260.75488f;
	private static final byte SUPPLY_BOX_HEADING = (byte) 83;
	private static final List<DropChoice> JEWELRY_DROPS = List.of(
		dropChoice(170195109, 1),
		dropChoice(125002896, 1),
		dropChoice(125002897, 1),
		dropChoice(125002898, 1),
		dropChoice(125002899, 1),
		dropChoice(125002900, 1),
		dropChoice(125002901, 1),
		dropChoice(125002902, 1),
		dropChoice(125002903, 1),
		dropChoice(125003320, 1),
		dropChoice(125003321, 1),
		dropChoice(125003902, 1));

	private Race spawnRace;
	private Map<Integer, StaticDoor> doors;

	/**
	 * 返回该地图 Vasharti 的模板。
	 * Returns this map's Vasharti template.
	 *
	 * @return Vasharti NPC 模板 / Vasharti NPC template
	 */
	protected abstract int vashartiNpcId();

	/**
	 * 返回乌玛莎与基里安娜的模板。
	 * Returns the Umatha and Kiriana templates.
	 *
	 * @return 副官组合 / lieutenant pair
	 */
	protected abstract LieutenantPair lieutenants();

	/**
	 * 返回阿帕迪的模板。
	 * Returns the Upadi template.
	 *
	 * @return 阿帕迪 NPC 模板 / Upadi NPC template
	 */
	protected abstract int upadiNpcId();

	/**
	 * 返回本图的补给箱模板。
	 * Returns this map's supplies box template.
	 *
	 * @return 补给箱 NPC 模板 / supplies-box NPC template
	 */
	protected abstract int suppliesBoxNpcId();

	/**
	 * 注册 Vasharti 的专属掉落。
	 * Registers Vasharti's map-specific drops.
	 *
	 * @param dropItems 掉落集合 / drop set
	 * @param npcId Vasharti 模板 / Vasharti template
	 * @param index 下一个可用索引 / next available index
	 */
	protected abstract void registerVashartiDrops(Set<DropItem> dropItems, int npcId, int index);

	/**
	 * 返回疲惫战斗员的模板。
	 * Returns the exhausted combatant template.
	 *
	 * @return 疲惫战斗员 NPC 模板 / exhausted-combatant NPC template
	 */
	protected int exhaustedCombatantNpcId() {
		return EXHAUSTED_COMBATANT_NPC_ID;
	}

	/**
	 * 返回战斗员替换后的模板。
	 * Returns the combatant replacement template.
	 *
	 * @return 替换后战斗员 NPC 模板 / replacement combatant NPC template
	 */
	protected int combatantReplacementNpcId() {
		return PAGATI_REPLACEMENT_NPC_ID;
	}

	@Override
	public final void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		int index = dropItems.size() + 1;
		if (npcId == ABBEY_BOX_NPC_ID) {
			dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 188053579, 1));
		} else if (npcId == NOBLE_ABBEY_BOX_NPC_ID) {
			dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 188053580, 1));
		} else if (npcId == vashartiNpcId()) {
			registerVashartiDrops(dropItems, npcId, index);
		} else if (npcId == JEWELRY_BOX_NPC_ID) {
			for (Player player : instance.getPlayersInside()) {
				if (player.isOnline()) {
					addRandomDrop(dropItems, player.getObjectId(), npcId, JEWELRY_DROPS);
				}
			}
		} else if (npcId == suppliesBoxNpcId()) {
			for (Player player : instance.getPlayersInside()) {
				if (player.isOnline()) {
					addPlayerDrop(dropItems, npcId, index++, player.getObjectId(), SUPPLIES_BOX_ITEM_ID, 1);
				}
			}
		}
	}

	@Override
	public final void onEnterInstance(Player player) {
		if (spawnRace == null) {
			spawnRace = player.getRace();
			spawnAntiAircraftGuns();
		}
	}

	@Override
	public final void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		doors = instance.getDoors();
		doors.get(BRIDGE_ENTRANCE_DOOR_ID).setOpen(true);
	}

	@Override
	public final void onDie(Npc npc) {
		if (isInstanceDestroyed) {
			return;
		}
		int npcId = npc.getObjectTemplate().getTemplateId();
		if (npcId == vashartiNpcId()) {
			handleVashartiDeath(npc);
		} else if (npcId == lieutenants().umathaNpcId() || npcId == lieutenants().kirianaNpcId()) {
			openBridgeWhenBothLieutenantsDie();
		} else if (npcId == upadiNpcId()) {
			doors.get(UPADI_DOOR_ID).setOpen(true);
		} else if (npcId == OIL_CASK_NPC_ID) {
			despawnNpc(npc);
			spawn(SPILLED_OIL_NPC_ID, npc.getX(), npc.getY(), npc.getZ(), npc.getHeading());
		} else if (npcId == KISS_OF_FIRE_NPC_ID || npcId == KISS_OF_ICE_NPC_ID) {
			despawnNpc(npc);
		} else if (npcId == exhaustedCombatantNpcId()) {
			scheduleNpcReplacement(npc, combatantReplacementNpcId());
		}
	}

	private void handleVashartiDeath(Npc npc) {
		boostMorale();
		Player killer = npc.getAggroList().getMostPlayerDamage();
		if (killer == null) {
			return;
		}
		playVashartiExitScene(killer);
		spawn(EXIT_NPC_ID, EXIT_X, EXIT_Y, EXIT_Z, EXIT_HEADING);
	}

	/**
	 * 播放 Vasharti 死亡后的过场与桥梁援军。
	 * Plays the post-Vasharti movie and bridge reinforcements.
	 * <p>普通伦图斯先派出桥梁援军再播放过场，占领版顺序相反。</p>
	 * <p>Standard Rentus reinforces the bridge before the movie, while the occupied map reverses that order.</p>
	 *
	 * @param player 最后一击玩家 / player who landed the final hit
	 */
	protected void playVashartiExitScene(Player player) {
		reianSecureBridge();
		sendMovieOnce(player, EXIT_MOVIE_ID);
	}

	private void openBridgeWhenBothLieutenantsDie() {
		Npc umatha = instance.getNpc(lieutenants().umathaNpcId());
		Npc kiriana = instance.getNpc(lieutenants().kirianaNpcId());
		if (isDead(umatha) && isDead(kiriana)) {
			deleteNpc(BRIDGE_LOCK_NPC_ID);
			doors.get(BRIDGE_DOOR_ID).setOpen(true);
		}
	}

	private void spawnAntiAircraftGuns() {
		int elyosGunId = 702683;
		int asmodianGunId = 702677;
		for (int index = 0; index < ANTI_AIRCRAFT_GUNS.size(); index++) {
			GunSpawn gun = ANTI_AIRCRAFT_GUNS.get(index);
			int npcId = spawnRace == Race.ASMODIANS ? asmodianGunId + index : elyosGunId + index;
			spawn(npcId, gun.x(), gun.y(), gun.z(), (byte) 0, gun.entityId());
		}
	}

	/**
	 * 派出桥梁援军、补给箱与提示。
	 * Spawns the bridge reinforcements, supplies box and messages.
	 */
	protected final void reianSecureBridge() {
		Npc ariana = (Npc) spawn(ARIANA_NPC_ID, ARIANA_X, ARIANA_Y, ARIANA_Z, ARIANA_HEADING);
		NpcShoutsService.getInstance().sendMsg(ariana, BRIDGE_ITEM_MESSAGE_ONE, ariana.getObjectId(), 0, 5_000);
		NpcShoutsService.getInstance().sendMsg(ariana, BRIDGE_ITEM_MESSAGE_TWO, ariana.getObjectId(), 0, 8_000);
		NpcShoutsService.getInstance().sendMsg(ariana, BRIDGE_ITEM_MESSAGE_THREE, ariana.getObjectId(), 0, 11_000);
		for (BridgeNpcSpawn bridgeNpc : BRIDGE_NPC_SPAWNS) {
			spawn(bridgeNpc.npcId(), bridgeNpc.x(), bridgeNpc.y(), bridgeNpc.z(), (byte) 0);
		}
		spawn(suppliesBoxNpcId(), SUPPLY_BOX_X, SUPPLY_BOX_Y, SUPPLY_BOX_Z, SUPPLY_BOX_HEADING);
	}

	@Override
	public final void handleUseItemFinish(Player player, Npc npc) {
		int npcId = npc.getNpcId();
		if (npcId >= 702677 && npcId <= 702682) {
			despawnNpc(npc);
			SkillEngine.getInstance().getSkill(npc, 21806, 60, player).useNoAnimationSkill();
		} else if (npcId >= 702683 && npcId <= 702688) {
			despawnNpc(npc);
			SkillEngine.getInstance().getSkill(npc, 21805, 60, player).useNoAnimationSkill();
		} else if (npcId == 701151 || npcId == 701152) {
			despawnNpc(npc);
			player.getLifeStats().increaseHp(SM_ATTACK_STATUS.TYPE.HP, 5000);
			player.getLifeStats().increaseHp(SM_ATTACK_STATUS.TYPE.MP, 5000);
		} else if (npcId == COLLAPSED_WALL_NPC_ID) {
			despawnNpc(npc);
		} else if (npcId == OLD_INCENSE_BURNER_NPC_ID && instance.getNpc(PAUDAV_NPC_ID) == null) {
			spawn(PAUDAV_NPC_ID, 506.303f, 613.902f, 158.179f, (byte) 0);
		}
	}

	private boolean isDead(Npc npc) {
		return npc == null || npc.getLifeStats().isAlreadyDead();
	}

	private void boostMorale() {
		for (Player player : instance.getPlayersInside()) {
			SkillTemplate template = DataManager.SKILL_DATA.getSkillTemplate(MORALE_SKILL_ID);
			Effect effect = new Effect(player, player, template, 1, template.getEffectsDuration(9));
			effect.initialize();
			effect.applyEffect();
		}
	}

	/**
	 * 炮台位置与实体 ID。
	 * Gun position and entity id.
	 */
	private record GunSpawn(float x, float y, float z, int entityId) {
	}

	/**
	 * 桥梁援军 NPC 与位置。
	 * Bridge reinforcement NPC and position.
	 */
	private record BridgeNpcSpawn(int npcId, float x, float y, float z) {
	}

	/**
	 * 乌玛莎与基里安娜的模板。
	 * Umatha and Kiriana templates.
	 *
	 * @param umathaNpcId 乌玛莎模板 / Umatha template
	 * @param kirianaNpcId 基里安娜模板 / Kiriana template
	 */
	protected record LieutenantPair(int umathaNpcId, int kirianaNpcId) {
	}
}
