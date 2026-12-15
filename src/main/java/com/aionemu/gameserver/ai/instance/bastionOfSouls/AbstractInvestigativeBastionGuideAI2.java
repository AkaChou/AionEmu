package com.aionemu.gameserver.ai.instance.bastionOfSouls;

import com.aionemu.gameserver.ai.GeneralNpcAI2;
import com.aionemu.gameserver.ai2.manager.WalkManager;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.questEngine.QuestEngine;
import com.aionemu.gameserver.questEngine.model.QuestEnv;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;
import com.aionemu.gameserver.world.WorldPosition;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 灵魂堡垒两位调查官共用的对话、接近行走和延迟释放监狱门流程。
 * Shared dialog, proximity walking and delayed prison-door release flow for both Bastion of Souls
 * investigators.
 */
public abstract class AbstractInvestigativeBastionGuideAI2 extends GeneralNpcAI2 {

	private static final int TRIGGER_RANGE = 45;
	private static final int FALLBACK_DIALOG_ID = 1011;
	private static final int CLOSE_DIALOG_ID = 1012;
	private static final int NO_QUEST_ID = 0;
	private static final int EMOTE_STATE = 1;
	private static final int PRISON_DOOR_NPC_ID = 731795;
	private static final int BASTION_OF_SOULS_MAP_ID = 302340000;
	private static final int DOOR_RELEASE_DELAY_MILLIS = 80_000;
	private static final String WALKER_ID = "3023400001";

	private boolean canThink = true;
	private final AtomicBoolean startedEvent = new AtomicBoolean();

	@Override
	public boolean canThink() {
		return canThink;
	}

	@Override
	protected void handleDialogStart(Player player) {
		if (getNpcId() == guideNpcId()) {
			super.handleDialogStart(player);
		} else {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), FALLBACK_DIALOG_ID));
		}
	}

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		QuestEnv env = new QuestEnv(getOwner(), player, questId, dialogId);
		env.setExtendedRewardIndex(extendedRewardIndex);
		if (QuestEngine.getInstance().onDialog(env) && dialogId != FALLBACK_DIALOG_ID) {
			return true;
		} else if (dialogId == FALLBACK_DIALOG_ID && questId != NO_QUEST_ID) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), dialogId, questId));
		} else if (dialogId == CLOSE_DIALOG_ID) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), CLOSE_DIALOG_ID));
		}
		return true;
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		if (creature instanceof Player player
			&& MathUtil.getDistance(getOwner(), player) <= TRIGGER_RANGE
			&& startedEvent.compareAndSet(false, true)) {
			canThink = false;
			getSpawnTemplate().setWalkerId(WALKER_ID);
			WalkManager.startWalking(this);
			getOwner().setState(EMOTE_STATE);
			PacketSendUtility.broadcastPacket(getOwner(),
				new SM_EMOTION(getOwner(), EmotionType.START_EMOTE2, 0, getObjectId()));
			ThreadPoolManager.getInstance().schedule(() -> {
				if (!isAlreadyDead()) {
					WorldPosition worldPosition = player.getPosition();
					if (worldPosition.isInstanceMap()
						&& worldPosition.getMapId() == BASTION_OF_SOULS_MAP_ID) {
						WorldMapInstance worldMapInstance = worldPosition.getWorldMapInstance();
						killNpcs(worldMapInstance.getNpcs(PRISON_DOOR_NPC_ID));
					}
				}
			}, DOOR_RELEASE_DELAY_MILLIS);
		}
	}

	/**
	 * 返回使用常规对话并触发调查流程的 NPC 模板 ID。
	 * Returns the NPC template ID that uses normal dialog and starts the investigation.
	 */
	protected abstract int guideNpcId();
}
