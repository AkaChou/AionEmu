package com.aionemu.gameserver.ai.instance.dredgionDefense;

import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 红鬃防御战四座防御炮塔共用的冷却恢复、自动攻击、过热与状态广播。
 * Shared coolant recovery, automatic attacks, overheating and status broadcasts for the four Dredgion Defense
 * towers.
 */
public abstract class AbstractDredgionDefenseTowerAI2 extends ActionItemNpcAI2 {

	private static final int COOLANT_AMOUNT = 1;
	private static final int ATTACK_INITIAL_DELAY_MILLIS = 4_000;
	private static final int ATTACK_PERIOD_MILLIS = 10_000;
	private static final int OVERHEAT_DELAY_MILLIS = 300_000;
	private static final int TURRET_ATTACK_SKILL_ID = 18311;
	private static final int COOLANT_REQUIRED_MESSAGE_ID = 1403692;
	private static final int TURRET_COOLED_MESSAGE_ID = 1403951;
	private static final int TURRET_ATTACKED_MESSAGE_ID = 1403709;
	private static final int TURRET_DESTROYED_MESSAGE_ID = 1403710;
	private static final int TURRET_OVERHEATED_MESSAGE_ID = 1403947;

	private final AtomicBoolean attackAnnounced = new AtomicBoolean(false);
	private Future<?> attackTask;

	@Override
	protected void handleUseItemFinish(Player player) {
		if (!player.getInventory().decreaseByItemId(coolantItemId(), COOLANT_AMOUNT)) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(COOLANT_REQUIRED_MESSAGE_ID));
			return;
		}
		startAttackTask();
		scheduleOverheat();
		PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(TURRET_COOLED_MESSAGE_ID));
	}

	@Override
	protected void handleSpawned() {
		startAttackTask();
		scheduleOverheat();
		super.handleSpawned();
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (attackAnnounced.compareAndSet(false, true) && getNpcId() == towerNpcId()) {
			broadcastSystemMessage(TURRET_ATTACKED_MESSAGE_ID);
		}
	}

	@Override
	protected void handleDied() {
		broadcastSystemMessage(TURRET_DESTROYED_MESSAGE_ID);
		super.handleDied();
	}

	private void startAttackTask() {
		attackTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			AI2Actions.targetCreature(this, getPosition().getWorldMapInstance().getNpc(targetNpcId()));
			AI2Actions.useSkill(this, TURRET_ATTACK_SKILL_ID);
		}, ATTACK_INITIAL_DELAY_MILLIS, ATTACK_PERIOD_MILLIS);
	}

	private void scheduleOverheat() {
		ThreadPoolManager.getInstance().schedule(() -> {
			cancelAttackTask();
			broadcastSystemMessage(TURRET_OVERHEATED_MESSAGE_ID);
		}, OVERHEAT_DELAY_MILLIS);
	}

	private void cancelAttackTask() {
		if (attackTask != null && !attackTask.isDone()) {
			attackTask.cancel(true);
		}
	}

	private void broadcastSystemMessage(int messageId) {
		getPosition().getWorldMapInstance().doOnAllPlayers(player -> {
			if (player.isOnline()) {
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(messageId));
			}
		});
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

	/**
	 * 返回恢复炮塔运行所需的冷却剂物品 ID。
	 * Returns the coolant item ID required to bring the tower back online.
	 */
	protected abstract int coolantItemId();

	/**
	 * 返回炮塔自动攻击的目标 NPC 模板 ID。
	 * Returns the target NPC template ID of the tower's automatic attack.
	 */
	protected abstract int targetNpcId();

	/**
	 * 返回触发防御广播的炮塔 NPC 模板 ID。
	 * Returns the tower NPC template ID that triggers the defense announcement.
	 */
	protected abstract int towerNpcId();
}
