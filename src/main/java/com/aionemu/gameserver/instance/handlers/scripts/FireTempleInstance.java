package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.List;
import java.util.Set;

/**
 * 火焰神殿副本事件处理器。
 * Instance event handler for Fire Temple.
 * @author Encom
 * @author MATTY (ADev.Team
 */

@InstanceID(320100000)
public class FireTempleInstance extends GeneralInstanceHandler
{
	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 * @param npc NPC / npc
	 */
	@Override
    public void onDie(Npc npc) {
		switch (npc.getObjectTemplate().getTemplateId()) {
            case 212846: //Kromede The Corrupt.
			    spawnKromedeTreasureChest();
            break;
			case 214621: //Vile Judge Kromede.
				spawnKromedeTreasureChest();
            break;
		}
	}

	private void spawnKromedeTreasureChest() {
		switch (Rnd.get(1, 3)) {
		    case 1:
			    announceKromedeOrnate();
				spawn(833523, 418.16385f, 95.81711f, 117.3052f, (byte) 50); //Kromede's Ornate Treasure Chest.
			break;
			case 2:
			    announceKromedeBrilliant();
				spawn(833524, 418.16385f, 95.81711f, 117.3052f, (byte) 50); //Kromede's Brilliant Treasure Chest.
			break;
			case 3:
			    announceKromedeDazzling();
				spawn(833525, 418.16385f, 95.81711f, 117.3052f, (byte) 50); //Kromede's Dazzling Treasure Chest.
			break;
		}
	}

	private void announceKromedeOrnate() {
		// 需要克罗梅德的华丽钥匙才能打开。 / I need a Kromede's Ornate Key to open it.
		announceKromede(1111313);
	}

	private void announceKromedeBrilliant() {
		// 需要克罗梅德的辉煌钥匙才能打开。 / I need a Kromede's Brilliant Key to open it.
		announceKromede(1111314);
	}

	private void announceKromedeDazzling() {
		// 需要克罗梅德的炫目钥匙才能打开。 / I need a Kromede's Dazzling Key to open it.
		announceKromede(1111315);
	}

	private void announceKromede(int messageId) {
		instance.doOnAllPlayers(member -> {
			if (member.isOnline()) {
				PacketSendUtility.sendPacket(member, new SM_SYSTEM_MESSAGE(false, messageId, member.getObjectId(), 2));
			}
		});
	}

	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 * @param npc NPC / npc
	 */
	@Override
    public void onDropRegistered(Npc npc) {
        Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		int index = dropItems.size() + 1;
		for (Player player : instance.getPlayersInside()) {
			if (player.isOnline()) {
				for (int itemId : rewardItemIds(npcId)) {
					dropItems.add(DropRegistrationService.getInstance()
						.regDropItem(index++, player.getObjectId(), npcId, itemId, 1));
				}
			}
		}
    }

	/**
	 * 返回击杀 NPC 时每名在线玩家获得的物品。
	 * Return the items each online player receives for the killed NPC.
	 * @param npcId NPC 模板 ID / NPC template id
	 * @return 物品 ID 列表；没有奖励时为空列表 / item ids, empty when there is no reward
	 */
	private static List<Integer> rewardItemIds(int npcId) {
		return switch (npcId) {
			case 212846 -> List.of(188053994); //Kromede's Key Bundle.
			case 214621 -> List.of(188053787, 188053994); //Stigma Support Bundle, Kromede's Key Bundle.
			case 833523 -> List.of(170030000); //[Souvenir] Kromede's Mirror.
			case 833524, 833525 -> List.of(170030000, 188052826); //Kromede's Mirror, Judge's Fabled Weapon Chest.
			case 212840 -> List.of(188051411); //Gatneri's Fabled Weapon Chest.
			case 212842 -> List.of(188051412); //Asparn's Fabled Weapon Chest.
			default -> List.of();
		};
	}

	/**
	 * 副本创建时初始化逻辑。
	 * Initialize logic when the instance is created.
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
    public void onInstanceCreate(WorldMapInstance instance) {
        super.onInstanceCreate(instance);

        // Boss 随机生成 / Random spawns of bosses
        if (Rnd.get(1, 100) > 25) { // Blue Crystal Molgat
            spawn(212839, 127.1218f, 176.1912f, 99.67548f, (byte) 15);
        } else { // elite mob spawns
            spawn(212790, 127.1218f, 176.1912f, 99.67548f, (byte) 15);
        }

        if (Rnd.get(1, 100) > 25) { // Black Smoke Asparn
            spawn(212842, 322.3193f, 431.2696f, 134.5296f, (byte) 80);
        } else { // elite mob spawns
            spawn(212799, 322.3193f, 431.2696f, 134.5296f, (byte) 80);
        }

        if (Rnd.get(1, 100) > 25) { // Lava Gatneri
            spawn(212840, 153.0038f, 299.7786f, 123.0186f, (byte) 30);
        } else { // elite mob spawns
            spawn(212794, 153.0038f, 299.7786f, 123.0186f, (byte) 30);
        }

        if (Rnd.get(1, 100) > 25) { // Tough Sipus
            spawn(212843, 296.6911f, 201.9092f, 119.3652f, (byte) 30);
        } else { // elite mob spawns
            spawn(212803, 296.6911f, 201.9092f, 119.3652f, (byte) 15);
        }

        if (Rnd.get(1, 100) > 25) { // Flame Branch Flavi
            spawn(212841, 350.9276f, 351.7389f, 146.8498f, (byte) 45);
        } else { // elite mob spawns
            spawn(212799, 350.9276f, 351.7389f, 146.8498f, (byte) 45);
        }

        if (Rnd.get(1, 100) > 25) { // Broken Wing Kutisen
            spawn(212845, 298.7095f, 89.42245f, 128.7143f, (byte) 15);
        } else { // elite mob spawns
            spawn(214094, 298.7095f, 89.42245f, 128.7143f, (byte) 15);
        }

        if (Rnd.get(1, 100) > 90) {// stronger kromede
            spawn(214621, 421.9935f, 93.18915f, 117.3053f, (byte) 46);
        } else { // normal kromede
            spawn(212846, 421.9935f, 93.18915f, 117.3053f, (byte) 46);
        }
    }


}
