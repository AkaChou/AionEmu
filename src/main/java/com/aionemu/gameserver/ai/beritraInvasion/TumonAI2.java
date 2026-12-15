package com.aionemu.gameserver.ai.beritraInvasion;

import com.aionemu.gameserver.ai.AbstractPeriodicSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.AbyssLandingService;
import com.aionemu.gameserver.services.abyss.AbyssPointsService;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.World;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 贝里特拉入侵相关 NPC AI：Tumon（@AIName "tumon"），继承 AbstractPeriodicSummonBossAI2。
 * Beritra-invasion related NPC AI: Tumon (@AIName "tumon"), extends AbstractPeriodicSummonBossAI2.
 * @author Encom
 */
@AIName("tumon")
public class TumonAI2 extends AbstractPeriodicSummonBossAI2 {
	private static final int CANNON_BALL_NPC_ID = 287261;
	private static final int GP_REWARD = 500;
	private static final float GP_REWARD_RANGE = 15;
	private static final float MONUMENT_REWARD_RANGE = 20;

	@Override
	protected void runPhaseTick() {
		spawnPhaseHelpers(this::spawnCannonBall);
	}

	private void spawnCannonBall(Player player) {
		spawnPhaseHelperAtPlayer(player, CANNON_BALL_NPC_ID);
	}

	@Override
	protected void deletePhaseHelpers(WorldMapInstance instance) {
		deleteNpcs(instance.getNpcs(CANNON_BALL_NPC_ID));
	}

	@Override
	protected void onPhaseDied() {
		switch (getNpcId()) {
			// 图蒙与主图蒙与精英图蒙。 / Tumon & Prime Tumon & Elite Tumon.
			case 236722, 236726 -> announceTumonDie();
			// 雷登与主雷登。 / Radeon & Prime Radeon.
			case 234589, 234594 -> announceRadeonDie();
			case 234590 -> {
				addGpPlayer();
				announceRadeonDie();
				rewardLandingMonuments(21, 9);
			}
			case 234609 -> {
				addGpPlayer();
				announceRadeonDie();
			}
			case 234591 -> {
				addGpPlayer();
				announceTumonDie();
				rewardLandingMonuments(22, 10);
			}
			case 234592, 234615 -> {
				addGpPlayer();
				announceTumonDie();
			}
			default -> {
			}
		}
	}

	private void addGpPlayer() {
		World.getInstance().doOnAllPlayers(player -> {
			if (MathUtil.isIn3dRange(player, getOwner(), GP_REWARD_RANGE)) {
				AbyssPointsService.addGp(player, GP_REWARD);
			}
		});
	}

	private void rewardLandingMonuments(int asmodianMonument, int elyosMonument) {
		final Creature mostHated = getOwner().getAggroList().getMostHated();
		World.getInstance().doOnAllPlayers(_ -> {
			if (mostHated == null || !MathUtil.isIn3dRange(mostHated, getOwner(), MONUMENT_REWARD_RANGE)) {
				return;
			}
			Race winnerRace = getOwner().getAggroList().getPlayerWinnerRace();
			if (winnerRace == Race.ASMODIANS) {
				AbyssLandingService.getInstance().onRewardMonuments(Race.ASMODIANS, asmodianMonument, 0);
			} else if (winnerRace == Race.ELYOS) {
				AbyssLandingService.getInstance().onRewardMonuments(Race.ELYOS, elyosMonument, 0);
			}
		});
	}

	private void announceTumonDie() {
		World.getInstance().doOnAllPlayers(player -> {
			// 恶魔部队的图蒙已被摧毁。 / The Devil Unit's Tumon has been destroyed.
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_WORLDRAID_MESSAGE_DIE_04);
		});
	}

	private void announceRadeonDie() {
		World.getInstance().doOnAllPlayers(player -> {
			// 恶魔部队的雷登贝塔已被摧毁。 / The Devil Unit's Raedon Beta has been destroyed.
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_WORLDRAID_MESSAGE_DIE_05);
		});
	}
}
