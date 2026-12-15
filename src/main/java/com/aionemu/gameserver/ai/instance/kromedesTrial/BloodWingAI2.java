package com.aionemu.gameserver.ai.instance.kromedesTrial;

import java.util.List;

import com.aionemu.gameserver.ai.AbstractProximityTriggerAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIState;
import com.aionemu.gameserver.ai2.AbstractAI;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 克罗梅德试炼的血翼触发器，玩家接近后延迟刷新七只血翼并飞向目标点。
 * Bloodwing trigger in Kromede's Trial that spawns seven bloodwings after a delay and moves them toward the target
 * point when a player approaches.
 */
@AIName("blood_wing")
public class BloodWingAI2 extends AbstractProximityTriggerAI2 {

	private static final int BLOODWING_NPC_ID = 217109;
	private static final long SPAWN_DELAY_MILLIS = 2500;
	private static final float TARGET_X = 651.39923f;
	private static final float TARGET_Y = 564.0526f;
	private static final float TARGET_Z = 206.85417f;
	private static final List<SpawnPoint> WING_SPAWNS = List.of(
		new SpawnPoint(641.71704f, 573.7239f, 209.03032f, (byte) 96),
		new SpawnPoint(640.8816f, 572.90814f, 209.03218f, (byte) 103),
		new SpawnPoint(639.92664f, 572.13995f, 209.03427f, (byte) 103),
		new SpawnPoint(639.0914f, 571.4476f, 209.0361f, (byte) 103),
		new SpawnPoint(640.8328f, 573.7359f, 209.03212f, (byte) 103),
		new SpawnPoint(639.96747f, 573.10034f, 209.034f, (byte) 103),
		new SpawnPoint(638.9543f, 572.216f, 209.03624f, (byte) 103));

	@Override
	protected float activationRange() {
		return 15;
	}

	@Override
	protected void activate(Player player) {
		AI2Actions.deleteOwner(this);
		ThreadPoolManager.getInstance().schedule(this::spawnBloodwings, SPAWN_DELAY_MILLIS);
	}

	private void spawnBloodwings() {
		for (SpawnPoint point : WING_SPAWNS) {
			Npc bloodwing = (Npc) spawn(BLOODWING_NPC_ID, point.x(), point.y(), point.z(), point.heading());
			moveTowardTarget(bloodwing);
		}
	}

	private void moveTowardTarget(Npc npc) {
		((AbstractAI) npc.getAi2()).setStateIfNot(AIState.WALKING);
		npc.setState(1);
		npc.getMoveController().moveToPoint(TARGET_X, TARGET_Y, TARGET_Z);
		PacketSendUtility.broadcastPacket(npc, new SM_EMOTION(npc, EmotionType.START_EMOTE2, 0, npc.getObjectId()));
	}

	private record SpawnPoint(float x, float y, float z, byte heading) {
	}
}
