package com.aionemu.gameserver.ai.instance.bastionOfSouls;

import java.util.List;

import com.aionemu.gameserver.ai.GeneralNpcAI2;
import com.aionemu.gameserver.ai2.AIState;
import com.aionemu.gameserver.ai2.AbstractAI;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.NpcType;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 灵魂堡垒两位队长共用的对话、无敌保护、首领生命设置和增援冲锋流程。
 * Shared dialog, invulnerability, captain health setup and reinforcement rush flow for both Bastion of Souls
 * captains.
 */
public abstract class AbstractDetachmentCaptainAI2 extends GeneralNpcAI2 {

	private static final int MINIMUM_DIALOG_LEVEL = 66;
	private static final int OPEN_DIALOG_ID = 1011;
	private static final int BATTLE_DIALOG_ID = 10_000;
	private static final int CLOSE_DIALOG_ID = 0;
	private static final int INVULNERABILITY_RANGE = 50;
	private static final int CAPTAIN_START_HP_PERCENT = 5;
	private static final int WALKING_STATE = 1;
	private static final int FIRST_WAVE_DELAY_MILLIS = 1_000;
	private static final int SECOND_WAVE_DELAY_MILLIS = 30_000;
	private static final float PURSUIT_TARGET_X = 238.8924f;
	private static final float PURSUIT_TARGET_Y = 748.75555f;
	private static final float PURSUIT_TARGET_Z = 421.254f;
	private static final List<WaveSpawn> WAVE_SPAWNS = List.of(
		new WaveSpawn(246520, 260.62317f, 753.64874f, 421.74033f, (byte) 67),
		new WaveSpawn(246521, 229.63022f, 773.9174f, 421.83142f, (byte) 94),
		new WaveSpawn(246522, 220.49199f, 743.5425f, 421.625f, (byte) 14),
		new WaveSpawn(246523, 244.47363f, 733.99384f, 421.38748f, (byte) 33));

	@Override
	protected void handleDialogStart(Player player) {
		if (player.getLevel() >= MINIMUM_DIALOG_LEVEL) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), OPEN_DIALOG_ID));
		}
	}

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		if (dialogId == BATTLE_DIALOG_ID) {
			startInvulnerable();
			startReinforcementWaves();
		}
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), CLOSE_DIALOG_ID));
		return true;
	}

	private void startInvulnerable() {
		WorldMapInstance instance = getPosition().getWorldMapInstance();
		Npc detachmentCaptain = instance.getNpc(invulnerableCaptainNpcId());
		detachmentCaptain.setTarget(getOwner());
		detachmentCaptain.setNpcType(NpcType.INVULNERABLE);
		for (Player player : instance.getPlayersInside()) {
			if (MathUtil.isIn3dRange(player, detachmentCaptain, INVULNERABILITY_RANGE)) {
				player.getEffectController().updatePlayerEffectIcons();
				player.clearKnownlist();
				player.updateKnownlist();
			}
		}
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		getOwner().getLifeStats().setCurrentHpPercent(CAPTAIN_START_HP_PERCENT);
	}

	private void startReinforcementWaves() {
		scheduleReinforcementWave(FIRST_WAVE_DELAY_MILLIS);
		scheduleReinforcementWave(SECOND_WAVE_DELAY_MILLIS);
	}

	private void scheduleReinforcementWave(int delayMillis) {
		ThreadPoolManager.getInstance().schedule(() -> {
			for (WaveSpawn waveSpawn : WAVE_SPAWNS) {
				Npc npc = (Npc) spawn(waveSpawn.npcId(), waveSpawn.x(), waveSpawn.y(),
					waveSpawn.z(), waveSpawn.heading());
				startPursuit(npc);
			}
		}, delayMillis);
	}

	private void startPursuit(Npc npc) {
		((AbstractAI) npc.getAi2()).setStateIfNot(AIState.WALKING);
		npc.setState(WALKING_STATE);
		npc.getMoveController().moveToPoint(PURSUIT_TARGET_X, PURSUIT_TARGET_Y, PURSUIT_TARGET_Z);
		PacketSendUtility.broadcastPacket(npc,
			new SM_EMOTION(npc, EmotionType.START_EMOTE2, 0, npc.getObjectId()));
	}

	/**
	 * 返回开战对话后进入指定距离保护范围的队长 NPC 模板 ID。
	 * Returns the captain NPC template ID made invulnerable after the battle dialog.
	 */
	protected abstract int invulnerableCaptainNpcId();

	private record WaveSpawn(int npcId, float x, float y, float z, byte heading) {
	}
}
