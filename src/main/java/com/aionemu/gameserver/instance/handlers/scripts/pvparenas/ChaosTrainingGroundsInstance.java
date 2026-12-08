package com.aionemu.gameserver.instance.handlers.scripts.pvparenas;

import java.util.List;

import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.flyring.FlyRing;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.playerreward.PvPArenaPlayerReward;
import com.aionemu.gameserver.model.templates.flyring.FlyRingTemplate;
import com.aionemu.gameserver.model.utils3d.Point3D;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 混沌训练场副本事件处理器。
 * Instance event handler for Chaos Training Grounds.
 *
 * @author Encom
 */
@InstanceID(300420000)
public class ChaosTrainingGroundsInstance extends PvPArenaInstance {
	/**
	 * 混沌训练场飞行环及其通过奖励。
	 * A Chaos Training Grounds flying ring and the reward for passing it.
	 *
	 * @param name 飞行环名称 / flying-ring name
	 * @param start 环起点 / ring start
	 * @param end 环终点 / ring end
	 * @param next 下一环参考点 / next-ring reference point
	 * @param rewardX 奖励判定点 X 坐标 / reward-check X coordinate
	 * @param rewardY 奖励判定点 Y 坐标 / reward-check Y coordinate
	 * @param rewardZ 奖励判定点 Z 坐标 / reward-check Z coordinate
	 * @param awardedPoints 实际加点 / points actually granted
	 * @param announcedPoints 提示消息中的点数；为零时不提示 / points announced in the message, or zero for silence
	 * @param skillId 通过时施放的技能 ID；为零时不施放 / skill cast on passage, or zero for none
	 */
	private record ArenaRing(String name, Point3D start, Point3D end, Point3D next, float rewardX, float rewardY,
		float rewardZ, int awardedPoints, int announcedPoints, int skillId) {
	}

	private static final int VOID_RING_SKILL_ID = 20059;
	private static final int ARENA_RING_BONUS = 250;
	private static final List<ArenaRing> ARENA_RINGS = List.of(
		new ArenaRing("PVP_ARENA_1",
			new Point3D(674.66974, 1792.8499, 149.77501),
			new Point3D(674.66974, 1792.8499, 155.77501),
			new Point3D(678.83636, 1788.5325, 149.77501),
			674.841f, 1793.065f, 150.964f, 0, ARENA_RING_BONUS, 0),
		new ArenaRing("PVP_ARENA_2",
			new Point3D(688.30615, 1769.7937, 149.88556),
			new Point3D(688.30615, 1769.7937, 155.88556),
			new Point3D(689.42096, 1763.8982, 149.88556),
			688.410f, 1769.611f, 150.964f, ARENA_RING_BONUS, ARENA_RING_BONUS, 0),
		new ArenaRing("PVP_ARENA_3",
			new Point3D(664.2252, 1761.671, 170.95732),
			new Point3D(664.2252, 1761.671, 176.95732),
			new Point3D(669.2843, 1764.8967, 170.95732),
			664.160f, 1761.933f, 171.504f, ARENA_RING_BONUS, ARENA_RING_BONUS, 0),
		new ArenaRing("PVP_ARENA_VOID_1",
			new Point3D(690.28625, 1753.8561, 192.07726),
			new Point3D(690.28625, 1753.8561, 198.07726),
			new Point3D(689.4365, 1747.9165, 192.07726),
			693.061f, 1752.479f, 186.750f, 0, 0, VOID_RING_SKILL_ID),
		new ArenaRing("PVP_ARENA_VOID_2",
			new Point3D(690.1935, 1797.0029, 203.79236),
			new Point3D(690.1935, 1797.0029, 209.79236),
			new Point3D(692.8295, 1802.3928, 203.79236),
			688.061f, 1798.229f, 198.500f, 0, 0, VOID_RING_SKILL_ID),
		new ArenaRing("PVP_ARENA_VOID_3",
			new Point3D(659.2784, 1766.0273, 207.25465),
			new Point3D(659.2784, 1766.0273, 213.25465),
			new Point3D(665.2619, 1766.4718, 207.25465),
			659.311f, 1768.979f, 201.500f, 0, 0, VOID_RING_SKILL_ID));

	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		killBonus = 1000;
		deathFine = -125;
		super.onInstanceCreate(instance);
	}

	@Override
	protected float rewardRate(Player player) {
		return player.getRates().getChaosRewardRate();
	}

	@Override
	protected boolean awardsGatheringPoints() {
		return true;
	}

	@Override
	protected void spawnRings() {
		for (ArenaRing ring : ARENA_RINGS) {
			FlyRing flyRing = new FlyRing(new FlyRingTemplate(ring.name(), mapId,
				ring.start(), ring.end(), ring.next(), 6), instanceId);
			flyRing.spawn();
		}
	}

	@Override
	public boolean onPassFlyingRing(Player player, String flyingRing) {
		PvPArenaPlayerReward playerReward = getPlayerReward(player.getObjectId());
		if (playerReward == null || !instanceReward.isStartProgress()) {
			return false;
		}
		for (ArenaRing ring : ARENA_RINGS) {
			if (ring.name().equals(flyingRing)) {
				collectArenaRing(player, ring);
				break;
			}
		}
		return false;
	}

	private void collectArenaRing(Player player, ArenaRing ring) {
		Npc npc = getNpc(ring.rewardX(), ring.rewardY(), ring.rewardZ());
		if (npc == null || !npc.isSpawned()) {
			return;
		}
		if (ring.skillId() != 0) {
			useSkill(npc, player, ring.skillId(), 1);
		}
		npc.getController().scheduleRespawn();
		npc.getController().onDelete();
		if (ring.awardedPoints() != 0) {
			getPlayerReward(player.getObjectId()).addPoints(ring.awardedPoints());
		}
		if (ring.announcedPoints() == 0) {
			return;
		}
		sendSystemMsg(player, npc, ring.announcedPoints());
		sendPacket();
	}
}
