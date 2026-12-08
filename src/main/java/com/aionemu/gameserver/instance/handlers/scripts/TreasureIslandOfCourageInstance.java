package com.aionemu.gameserver.instance.handlers.scripts;



import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.items.storage.Storage;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.services.item.ItemService;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 勇气宝藏岛副本事件处理器。
 * Instance event handler for Treasure Island Of Courage.
 * @author (Encom)
 */

@InstanceID(301700000)
public class TreasureIslandOfCourageInstance extends GeneralInstanceHandler {
	private static final int DOOR_OPEN_DELAY_MS = 60_000;
	private static final int UNICORN_ITEM_ID = 190100295;
	private static final int HERO_MIGHT_ITEM_ID = 169300017;
	private static final int RELIC_EFFECT_DURATION_MS = 4_000;
	private static final List<RelicReward> RELIC_REWARDS = List.of(
		new RelicReward(835544, 835592, 11277),
		new RelicReward(835545, 835593, 11278),
		new RelicReward(835546, 835594, 11279),
		new RelicReward(835547, 835794, 11280));

    /** 门映射 / door map */
    private Map<Integer, StaticDoor> doors;
        /** 副本计时器 / instance timer */
        private Future<?> instanceTimer;

	/**
	 * 副本创建时初始化逻辑。
	 * Initialize logic when the instance is created.
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		doors = instance.getDoors();
	}

	/**
	 * 玩家进入副本时处理。
	 * Handle a player entering the instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(final Player player) {
		super.onInstanceCreate(instance);
		if (instanceTimer == null) {
			instanceTimer = ThreadPoolManager.getInstance().schedule(this::openFirstDoors, DOOR_OPEN_DELAY_MS);
		}
	}
	/**
	 * 处理 openFirstDoors。
	 * Handle openFirstDoors.
	 */

	protected void openFirstDoors() {
		openDoor(8);
		openDoor(93);
	}
	/**
	 * 打开指定门。
	 * Open the given door.
	 * @param doorId 门 ID / doorId
	 */

	protected void openDoor(int doorId) {
		StaticDoor door = doors.get(doorId);
		if (door != null) {
			door.setOpen(true);
		}
	}

	/**
	 * 玩家对 NPC 使用物品完成时处理。
	 * Handle item-use finish on an NPC.
	 * @param player 玩家 / player
	 * @param npc NPC / npc
	 */
	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		int npcId = npc.getNpcId();
		for (RelicReward reward : RELIC_REWARDS) {
			if (reward.matches(npcId)) {
				SkillEngine.getInstance().applyEffectDirectly(reward.effectId(), player, player,
					RELIC_EFFECT_DURATION_MS);
				ItemService.addItem(player, UNICORN_ITEM_ID, 1);
				ItemService.addItem(player, HERO_MIGHT_ITEM_ID, 1);
				return;
			}
		}
	}

	private void removeItems(Player player) {
		Storage storage = player.getInventory();
		storage.decreaseByItemId(UNICORN_ITEM_ID, 1);
		storage.decreaseByItemId(HERO_MIGHT_ITEM_ID, 1);
		for (RelicReward reward : RELIC_REWARDS) {
			player.getEffectController().removeEffect(reward.effectId());
		}
	}

	private void stopInstanceTask() {
		if (instanceTimer != null) {
			instanceTimer.cancel(true);
		}
	}

	/**
	 * 副本销毁时清理资源。
	 * Clean up resources when the instance is destroyed.
	 */
	@Override
	public void onInstanceDestroy() {
		isInstanceDestroyed = true;
		doors.clear();
		stopInstanceTask();
	}

	/**
	 * 玩家请求退出副本时处理。
	 * Handle a player exit request.
	 * @param player 玩家 / player
	 */
	@Override
	public void onExitInstance(Player player) {
		removeItems(player);
		TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
	}

	/**
	 * 玩家从该副本登出时处理。
	 * Handle a player logging out from this instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogOut(Player player) {
		removeItems(player);
		TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 * @param player 玩家 / player
	 * @param lastAttacker 最后攻击者 / last attacker
	 * @return 结果 / result
	 */
	@Override
	public boolean onDie(final Player player, Creature lastAttacker) {
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0, player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);
		PacketSendUtility.sendPacket(player, new SM_DIE(player.haveSelfRezEffect(), player.haveSelfRezItem(), 0, 8));
		return true;
	}

	/**
	 * 古代遗物及其对应的守护效果。
	 * Ancient relic and its matching ward effect.
	 *
	 * @param elyosNpcId 天族遗物模板 / Elyos relic template
	 * @param asmodianNpcId 魔族遗物模板 / Asmodian relic template
	 * @param effectId 守护效果 ID / ward effect id
	 */
	private record RelicReward(int elyosNpcId, int asmodianNpcId, int effectId) {
		private boolean matches(int npcId) {
			return npcId == elyosNpcId || npcId == asmodianNpcId;
		}
	}
}
