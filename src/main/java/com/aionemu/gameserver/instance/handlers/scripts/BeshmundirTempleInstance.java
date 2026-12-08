package com.aionemu.gameserver.instance.handlers.scripts;


import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.items.storage.Storage;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_ACTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.questEngine.model.QuestState;
import com.aionemu.gameserver.questEngine.model.QuestStatus;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 贝斯蒙迪尔神殿副本事件处理器。
 * Instance event handler for Beshmundir Temple.
 * @author Encom
 */

@InstanceID(300170000)
public class BeshmundirTempleInstance extends GeneralInstanceHandler
{
	private static final int BLOOD_MARK_BOX_ITEM_ID = 188054283;
	private static final int STIGMA_SUPPORT_ITEM_ID = 188053789;
	private static final int TEMPERING_SOLUTION_ITEM_ID = 188053083;
	private static final List<DropChoice> FLARESTORM_BELTS = List.of(
		dropChoice(123001032, 1),
		dropChoice(123001033, 1));
	private static final List<DropChoice> FLARESTORM_WEAPONS = List.of(
		dropChoice(100001081, 1),
		dropChoice(100200954, 1),
		dropChoice(101800869, 1),
		dropChoice(102100758, 1));
	private static final List<DropChoice> VIRHANA_WEAPONS = List.of(
		dropChoice(100001006, 1),
		dropChoice(100200900, 1),
		dropChoice(101800868, 1),
		dropChoice(102100757, 1));
	private static final List<DropChoice> ISBARIYA_ARMOR = List.of(
		dropChoice(188051388, 1),
		dropChoice(188051393, 1));
	private static final List<DropChoice> STORMWING_ARMOR = List.of(
		dropChoice(188051389, 1),
		dropChoice(188051394, 1),
		dropChoice(188051395, 1));
	private static final List<DropChoice> STORMWING_SOUVENIRS = List.of(
		dropChoice(170030043, 1),
		dropChoice(170490002, 1));
	private static final List<DropChoice> STORMWING_EGGS = List.of(
		dropChoice(190000079, 1),
		dropChoice(190020133, 1),
		dropChoice(190020138, 1));
	private static final List<DropChoice> STORMWING_SCROLL_PIECES = List.of(
		dropChoice(188100013, 1),
		dropChoice(188100034, 1),
		dropChoice(188100035, 1),
		dropChoice(188100036, 1));
	/** 门映射 / door map */
	private Map<Integer, StaticDoor> doors;
	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 * @param npc NPC / npc
	 */

	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		int index = dropItems.size() + 1;
		switch (npcId) {
			case 216161: //Vehala The Cursed.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 122001162, 1)); //Vehalla's Ring.
		    break;
			case 216163: //The Plaguebearer.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 120001039, 1)); //Plaguebearer's Earrings.
		    break;
			case 216168: //Flarestorm.
				registerBossDrops(dropItems, npcId, index, 188051387);
				addRandomDrop(dropItems, npcId, FLARESTORM_BELTS);
				addRandomDrop(dropItems, npcId, FLARESTORM_WEAPONS);
			break;
			case 216248: //Taros Lifebane.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000092, 1)); //Temple Of Eternity Key.
		    break;
			case 216170: //Gatekeeper Darfall.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000093, 1)); //Meditation Chamber Key.
		    break;
			case 216171: //Gatekeeper Kutarrun.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000094, 1)); //Contemplation Chamber Key.
		    break;
			case 216172: //Gatekeeper Samarrn.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000095, 1)); //Supplication Chamber Key.
		    break;
			case 216173: //Gatekeeper Rhapsharr.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000096, 1)); //Petition Chamber Key.
		    break;
			case 216238: //Captain Lakhara.
				registerBossDrops(dropItems, npcId, index, 122001163);
			break;
			case 216239: //Ahbana The Wicked.
				registerBossDrops(dropItems, npcId, index, 188051390);
			break;
			case 216241: //The Plaguebearer.
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 120001040, 1)); //Manadar's Earrings.
		    break;
			case 216245: //Macunbello.
				registerBossDrops(dropItems, npcId, index, 188051391);
			break;
			case 216246: //The Great Virhana.
				registerBossDrops(dropItems, npcId, index, 0);
				addRandomDrop(dropItems, npcId, VIRHANA_WEAPONS);
			break;
			case 216250: //Dorakiki The Bold.
				registerBossDrops(dropItems, npcId, index, 188051392);
			break;
			case 216263: //Isbariya The Resolute.
				registerBossDrops(dropItems, npcId, index, 0);
				addRandomDrop(dropItems, npcId, ISBARIYA_ARMOR);
			break;
			case 216264: //Stormwing.
				registerBossDrops(dropItems, npcId, index, 186000099);
				addRandomDrop(dropItems, npcId, STORMWING_ARMOR);
				addRandomDrop(dropItems, npcId, STORMWING_SOUVENIRS);
				addRandomDrop(dropItems, npcId, STORMWING_EGGS);
				addRandomDrop(dropItems, npcId, STORMWING_SCROLL_PIECES);
			break;
		}
	}

	/**
	 * 为每名在线玩家登记血痕箱、烙印支援包、淬炼箱和可选专属物品。
	 * Registers the Blood Mark Box, Stigma Support Bundle, Tempering Chest and optional unique item per online player.
	 *
	 * @param dropItems 掉落集合 / drop set
	 * @param npcId 首领模板 / boss template
	 * @param index 下一个可用索引 / next available index
	 * @param uniqueItemId 专属物品，0 表示没有 / unique item, or 0 when absent
	 */
	private void registerBossDrops(Set<DropItem> dropItems, int npcId, int index, int uniqueItemId) {
		for (Player player : instance.getPlayersInside()) {
			if (player.isOnline()) {
				dropItems.add(DropRegistrationService.getInstance()
					.regDropItem(1, 0, npcId, BLOOD_MARK_BOX_ITEM_ID, 1));
				dropItems.add(DropRegistrationService.getInstance()
					.regDropItem(1, 0, npcId, STIGMA_SUPPORT_ITEM_ID, 1));
				index = addPlayerDrop(dropItems, npcId, index, player.getObjectId(), TEMPERING_SOLUTION_ITEM_ID, 1);
				if (uniqueItemId != 0) {
					addPlayerDrop(dropItems, npcId, index, player.getObjectId(), uniqueItemId, 1);
				}
			}
		}
	}

	/**
	 * 副本创建时初始化逻辑。
	 * Initialize logic when the instance is created.
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
        doors = instance.getDoors();
		// Macunbello（216245）改由 condition-spawns#5013 的条件刷（debufflich >= 1）生成，
		// 创建期的 SLEEP/19046「Soul Starved」处理已移除（原版无该逻辑）。
		// Macunbello (216245) is now spawned by condition-spawns#5013 (debufflich >= 1);
		// the creation-time SLEEP/19046 "Soul Starved" handling was removed (not present retail).
    }

	/**
	 * 玩家对 NPC 使用物品完成时处理。
	 * Handle item-use finish on an NPC.
	 * @param player 玩家 / player
	 * @param npc NPC / npc
	 */
	@Override
    public void handleUseItemFinish(Player player, Npc npc) {
        switch (npc.getNpcId()) {
			case 730274: // Altar Of Soul Invocation.
				if (instance.getNpc(799506) == null
						&& (canSummonRespondent(player, 30208, 182209610)
								|| canSummonRespondent(player, 30308, 182209710))) {
					spawn(799506, 1360, 390, 250, (byte) 183);
				}
				break;
			case 730290: //Entrance Of Blue Flame Incinerator.
				if (player.getInventory().decreaseByItemId(185000091, 1)) { //Incinerator Key.
					despawnNpc(npc);
			    } else {
					// 需要钥匙。 / Key required.
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1403686));
				}
            break;
        }
    }

	private static boolean canSummonRespondent(Player player, int questId, int itemId) {
		return canSummonRespondent(player.getQuestStateList().getQuestState(questId),
				player.getInventory().getItemCountByItemId(itemId));
	}

	static boolean canSummonRespondent(QuestState questState, long itemCount) {
		return questState != null && questState.getStatus() == QuestStatus.START && itemCount > 0;
	}

	private void removeItems(Player player) {
		Storage storage = player.getInventory();
		storage.decreaseByItemId(185000091, storage.getItemCountByItemId(185000091)); //Incinerator Key.
		storage.decreaseByItemId(185000092, storage.getItemCountByItemId(185000092)); //Temple Of Eternity Key.
		storage.decreaseByItemId(185000093, storage.getItemCountByItemId(185000093)); //Meditation Chamber Key.
		storage.decreaseByItemId(185000094, storage.getItemCountByItemId(185000094)); //Contemplation Chamber Key.
		storage.decreaseByItemId(185000095, storage.getItemCountByItemId(185000095)); //Supplication Chamber Key.
		storage.decreaseByItemId(185000096, storage.getItemCountByItemId(185000096)); //Petition Chamber Key.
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
			case 216238: //Captain Lakhara.
			    doors.get(470).setOpen(true);
				//某处沉重的门已打开。 / A heavy door has opened somewhere.
				sendMsgByRace(1401839, Race.PC_ALL, 0);
            break;
			case 216739: //Warrior Monument.
				despawnNpc(npc);
				// 计数器（IDCT_SpecterN_Spawn +1）与消息 1400465 由原版 pattern（IDCT_Quest_Reric_Normal.on_die）承担；
				// Ahbana（216239）由 condition-spawns#5021（IDCT_SpecterN_Spawn >= 10，原版阈值）条件刷生成，
				// 出现消息 1400470 由其 pattern 的 on_wake_up 发出。
				// The counter and message 1400465 are served by the retail pattern's on_die; Ahbana is spawned
				// by condition-spawns#5021 (threshold 10) and announces itself via its on_wake_up pattern.
            break;
			case 216239: //Ahbana The Wicked.
			    doors.get(471).setOpen(true);
				//某处沉重的门已打开。 / A heavy door has opened somewhere.
				sendMsgByRace(1401839, Race.PC_ALL, 0);
            break;

			// 216583-216585（Brutal Soulwatcher / Lichkey1-3）死亡后的摆渡人（799518-799520）
			// 已由 condition-spawns#2093-2095（lichkey1/2/3 == 1）条件刷承担，此处不再重复生成（避免双刷）。
			// The Plegeton Boatmen (799518-799520) spawned on Lichkey1-3 death are served by
			// condition-spawns#2093-2095 (lichkey1/2/3 == 1); the duplicate spawns here were removed.

			// 216206-216213（Elyos / Asmodian 灵魂）的 debufflich 计数由原版 pattern 的 on_die 写入；
			// 「力量减弱 / 已减弱 / 已被削弱」消息与阶段推进由 DebuffLich 触发器与阶段变体条件刷承担
			// （condition-spawns#5010-#5016）。
			// The soul debufflich counter is written by the retail patterns' on_die actions; the weakening
			// messages and stage progression come from the DebuffLich triggers and stage-variant conditions
			// (condition-spawns#5010-#5016).

			case 216586: //Temadaro.
			    sendMovieOnce(player, 445);
				doors.get(467).setOpen(true);
				//某处沉重的门已打开。 / A heavy door has opened somewhere.
				sendMsgByRace(1401839, Race.PC_ALL, 0);
			    PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, 0));
			break;

			case 216246: //The Great Virhana.
				doors.get(473).setOpen(true);
				//某处沉重的门已打开。 / A heavy door has opened somewhere.
				sendMsgByRace(1401839, Race.PC_ALL, 0);
			break;
			case 216250: //Dorakiki The Bold.
				deleteNpc(281647); //Fixit.
				deleteNpc(281648); //Sorcerer Haskin.
				deleteNpc(281649); //Chopper.
			break;

            case 216263: //Isbariya The Resolute.
				sendMovieOnce(player, 439);
				// 封印守护者已倒下。裂隙宝珠发光，封印削弱。 / The Seal Protector has fallen. The Rift Orb shines while the seal weakens.
				sendMsgByRace(1400480, Race.PC_ALL, 0);
				deleteNpc(281645); //Sacrificial Soul.
				sp(216264, 556.59375f, 1367.2274f, 224.79459f, (byte) 75, 3000, 0, null); //Stormwing.
				sp(730275, 1611.1663f, 1604.7267f, 311.04984f, (byte) 0, 426, 3000, 0, null); //Rift Orb.
			break;
			case 216264: //Stormwing.
				deleteNpc(281794);
				deleteNpc(281795);
				deleteNpc(281796);
				deleteNpc(281797);
				deleteNpc(281798);
				sp(730287, 565.25275f, 1376.6252f, 224.79459f, (byte) 74, 3000, 0, null); //Rift Orb.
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
		clearPlayedMovies();
		doors.clear();
    }

	/**
	 * 玩家从该副本登出时处理。
	 * Handle a player logging out from this instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogOut(Player player) {
		removeItems(player);
	}

	/**
	 * 玩家离开副本时处理。
	 * Handle a player leaving the instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onLeaveInstance(Player player) {
		removeItems(player);
	}
}
