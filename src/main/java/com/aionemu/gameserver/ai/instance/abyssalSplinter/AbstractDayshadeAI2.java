package com.aionemu.gameserver.ai.instance.abyssalSplinter;

import com.aionemu.gameserver.ai.AbstractProximityTriggerAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 深渊碎片 Dayshade 家族共用的接近检测、公告和双首领刷新流程。
 * Shared proximity detection, notices and two-boss spawning flow for the Dayshade family in Abyssal Splinter.
 */
abstract class AbstractDayshadeAI2 extends AbstractProximityTriggerAI2 {

	private static final float ACTIVATION_RANGE = 30;
	private static final float FIRST_SPAWN_X = 457.50043f;
	private static final float FIRST_SPAWN_Y = 686.10956f;
	private static final float FIRST_SPAWN_Z = 432.39290f;
	private static final float SECOND_SPAWN_X = 460.42260f;
	private static final float SECOND_SPAWN_Y = 695.25037f;
	private static final float SECOND_SPAWN_Z = 432.44205f;
	private static final byte SPAWN_HEADING = 114;

	@Override
	protected float activationRange() {
		return ACTIVATION_RANGE;
	}

	@Override
	protected void activate(Player player) {
		announceSpawn();
		AI2Actions.deleteOwner(this);
		spawn(firstSpawnNpcId(), FIRST_SPAWN_X, FIRST_SPAWN_Y, FIRST_SPAWN_Z, SPAWN_HEADING);
		spawn(secondSpawnNpcId(), SECOND_SPAWN_X, SECOND_SPAWN_Y, SECOND_SPAWN_Z, SPAWN_HEADING);
	}

	/**
	 * 返回第一个需要刷新的首领模板 ID。
	 * Returns the template ID of the first boss to spawn.
	 */
	protected abstract int firstSpawnNpcId();

	/**
	 * 返回第二个需要刷新的首领模板 ID。
	 * Returns the template ID of the second boss to spawn.
	 */
	protected abstract int secondSpawnNpcId();

	private void announceSpawn() {
		getPosition().getWorldMapInstance().doOnAllPlayers(player -> {
			if (player.isOnline()) {
				// 在 1 分钟内消灭掉暗黑之阿特拉，宝物箱子就会出现。 / A treasure chest will appear if you
				// defeat Ebonsoul within one minute.
				PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDAbRe_Core_NmdC_Light_Die,
					0);
				// 在 1 分钟内消灭掉光辉之卢克利尔，宝物箱子就会出现。 / A treasure chest will appear if you
				// defeat Rukril within one minute.
				PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDAbRe_Core_NmdC_Dark_Die,
					5000);
			}
		});
	}
}
