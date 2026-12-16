package com.aionemu.gameserver.ai.instance.shugoImperialTomb;

import java.util.List;

import com.aionemu.boot.i18n.I18n;
import com.aionemu.gameserver.ai2.AbstractAI;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIState;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.instance.handlers.scripts.ShugoImperialTombInstance;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 术古皇陵三座纪念碑共用的开战校验、纪念碑守军刷新和波次调度。
 * Shared battle validation, monument guard spawning and wave scheduling for the three Shugo Imperial Tomb
 * monuments.
 */
public abstract class AbstractShugoImperialTombAdmirerAI2 extends NpcAI2 {

	private static final int BATTLE_DIALOG_ID = 10_000;
	private static final int DIALOG_WINDOW_ID = 1011;
	private static final int CLOSE_DIALOG_ID = 0;
	private static final int WALKING_EMOTE_STATE = 1;
	private static final String TRANSFORM_REQUIRED_MESSAGE_KEY = "instance.shugo_tomb.transform_required";

	private boolean tombBattleStarted;

	@Override
	protected void handleDialogStart(Player player) {
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), DIALOG_WINDOW_ID));
	}

	@Override
	public synchronized boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		if (dialogId != BATTLE_DIALOG_ID || getNpcId() != triggerNpcId() || player == null) {
			sendDialogClose(player);
			return true;
		}
		if (!canStartBattle(player)) {
			PacketSendUtility.sendMessage(player, I18n.get(TRANSFORM_REQUIRED_MESSAGE_KEY));
			sendDialogClose(player);
			return true;
		}
		if (!tombBattleStarted) {
			tombBattleStarted = true;
			startTombBattle(player);
		}
		sendDialogClose(player);
		deleteOwner();
		return true;
	}

	private void startTombBattle(Player player) {
		ShugoImperialTombInstance handler =
			(ShugoImperialTombInstance) getPosition().getWorldMapInstance().getInstanceHandler();
		for (TombWave wave : openingWaves()) {
			handler.scheduleTask(() -> {
				for (TombUnit unit : wave.units()) {
					TombRoute route = unit.route();
					sendNpcToAttack((Npc) spawn(unit.npcId(),
						route.spawnX(), route.spawnY(), route.spawnZ(), route.heading()),
						route.moveX(), route.moveY(), route.moveZ());
				}
			}, wave.delayMillis());
		}
		beforeBattleAnnouncement();
		PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(battleMessageId()));
		for (OpeningSpawn spawn : openingSpawns()) {
			spawn(spawn.npcId(), spawn.x(), spawn.y(), spawn.z(), spawn.heading());
		}
	}

	private void sendNpcToAttack(Npc npc, float x, float y, float z) {
		if (npc == null) {
			return;
		}
		((AbstractAI) npc.getAi2()).setStateIfNot(AIState.WALKING);
		npc.setState(WALKING_EMOTE_STATE);
		npc.getMoveController().moveToPoint(x, y, z);
		PacketSendUtility.broadcastPacket(npc,
			new SM_EMOTION(npc, EmotionType.START_EMOTE2, 0, npc.getObjectId()));
	}

	private boolean canStartBattle(Player player) {
		ShugoImperialTombInstance handler =
			(ShugoImperialTombInstance) getPosition().getWorldMapInstance().getInstanceHandler();
		return handler != null && handler.canStartTombBattle(player);
	}

	protected void sendDialogClose(Player player) {
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), CLOSE_DIALOG_ID));
	}

	protected void deleteOwner() {
		AI2Actions.deleteOwner(this);
	}

	/**
	 * 在开战公告前执行额外的现场清理。
	 * Runs any extra encounter cleanup before the battle announcement.
	 */
	protected void beforeBattleAnnouncement() {
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

	/**
	 * 返回可触发本纪念碑开战的 NPC 模板 ID。
	 * Returns the NPC template ID that can start this monument's battle.
	 */
	protected abstract int triggerNpcId();

	/**
	 * 返回开战时发送的系统消息 ID。
	 * Returns the system message ID sent when the battle starts.
	 */
	protected abstract int battleMessageId();

	/**
	 * 返回开战时在纪念碑附近生成的单位。
	 * Returns the units spawned near the monument when the battle starts.
	 */
	protected abstract List<OpeningSpawn> openingSpawns();

	/**
	 * 返回交由副本调度的全部开场波次。
	 * Returns every opening wave scheduled on the instance.
	 */
	protected abstract List<TombWave> openingWaves();

	/**
	 * 生成一条同模板 NPC 组成的波次。
	 * Creates one wave containing units of the same NPC template.
	 */
	protected static TombWave wave(int delayMillis, int npcId, List<TombRoute> routes) {
		return new TombWave(delayMillis,
			routes.stream().map(route -> new TombUnit(npcId, route)).toList());
	}

	/**
	 * 一个波次单位的刷新路线和移动目标。
	 * Spawn route and movement target for one wave unit.
	 */
	protected record TombRoute(float spawnX, float spawnY, float spawnZ, byte heading,
		float moveX, float moveY, float moveZ) {
	}

	/**
	 * 一个波次中的 NPC 及其路线。
	 * One NPC and its route within a wave.
	 */
	protected record TombUnit(int npcId, TombRoute route) {
	}

	/**
	 * 一条延迟执行的开场波次。
	 * One delayed opening wave.
	 */
	protected record TombWave(int delayMillis, List<TombUnit> units) {
	}

	/**
	 * 开战时生成的一个纪念碑守军。
	 * One monument guard spawned when the battle starts.
	 */
	protected record OpeningSpawn(int npcId, float x, float y, float z, byte heading) {
	}
}
