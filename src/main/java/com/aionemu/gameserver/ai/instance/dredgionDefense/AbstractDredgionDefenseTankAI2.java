package com.aionemu.gameserver.ai.instance.dredgionDefense;

import com.aionemu.gameserver.ai.GeneralNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.manager.WalkManager;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.item.ItemService;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 德雷得奇安防御地图四辆能源战车共用的路线触发、奖励和增援流程。
 * Shared route triggers, rewards and reinforcements for the four energy tanks in Dredgion Defense.
 */
public abstract class AbstractDredgionDefenseTankAI2 extends GeneralNpcAI2 {

	private static final int ENERGY_ITEM_QUANTITY = 1;
	private static final int ROUTE_SPAWN_NPC_ID = 220810;
	private static final int ROUTE_EFFECT_NPC_ID = 220814;
	private static final int TRIGGER_DISTANCE = 5;
	private static final int TANK_ATTACKED_MESSAGE = 1403978;
	private static final int TANK_DESTROYED_MESSAGE = 1403975;
	private static final int TANK_DEPLETED_MESSAGE = 1403976;

	private final TankProfile profile;
	private boolean thinkingEnabled = true;
	private final AtomicBoolean aggroAnnounced = new AtomicBoolean(false);
	private final AtomicBoolean routeStarted = new AtomicBoolean(false);

	/**
	 * 固定一辆战车的巡逻路线、补给奖励和出生点。
	 * Fixes a tank's patrol route, supply reward and spawn points.
	 *
	 * @param profile 战车配置 / tank profile
	 */
	protected AbstractDredgionDefenseTankAI2(TankProfile profile) {
		this.profile = profile;
	}

	@Override
	public boolean canThink() {
		return thinkingEnabled;
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		if (creature instanceof Player player
			&& MathUtil.getDistance(getOwner(), player) <= TRIGGER_DISTANCE
			&& routeStarted.compareAndSet(false, true)) {
			thinkingEnabled = false;
			getSpawnTemplate().setWalkerId(profile.walkerId());
			WalkManager.startWalking(this);
			getOwner().setState(1);
			PacketSendUtility.broadcastPacket(getOwner(),
				new SM_EMOTION(getOwner(), EmotionType.START_EMOTE2, 0, getObjectId()));
			ThreadPoolManager.getInstance().schedule(() -> {
				if (!isAlreadyDead()) {
					AI2Actions.deleteOwner(this);
					broadcastInstanceMessage(TANK_DEPLETED_MESSAGE);
					ItemService.addItem(player, profile.energyItemId(), ENERGY_ITEM_QUANTITY);
					spawn(profile.energyNpc());
					spawn(profile.carrierNpc());
				}
			}, profile.arrivalDelayMillis());
		}
	}

	@Override
	protected void handleMoveArrived() {
		int point = getOwner().getMoveController().getCurrentPoint();
		super.handleMoveArrived();
		if (getNpcId() == profile.tankNpcId() && isRoutePoint(point)) {
			spawn(ROUTE_SPAWN_NPC_ID, getOwner().getX(), getOwner().getY(), getOwner().getZ(),
				getOwner().getHeading());
			spawn(ROUTE_EFFECT_NPC_ID, getOwner().getX(), getOwner().getY(), getOwner().getZ(),
				getOwner().getHeading());
		}
	}

	private boolean isRoutePoint(int point) {
		for (int routePoint : profile.routePoints()) {
			if (routePoint == point) {
				return true;
			}
		}
		return false;
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (aggroAnnounced.compareAndSet(false, true) && getNpcId() == profile.tankNpcId()) {
			broadcastInstanceMessage(TANK_ATTACKED_MESSAGE);
		}
	}

	@Override
	protected void handleDied() {
		broadcastInstanceMessage(TANK_DESTROYED_MESSAGE);
		spawn(profile.deathNpc());
		super.handleDied();
	}

	private void spawn(SpawnPoint spawnPoint) {
		spawn(spawnPoint.npcId(), spawnPoint.x(), spawnPoint.y(), spawnPoint.z(), spawnPoint.heading());
	}

	private void broadcastInstanceMessage(int messageId) {
		getPosition().getWorldMapInstance().doOnAllPlayers(player -> {
			if (player.isOnline()) {
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(messageId));
			}
		});
	}

	/**
	 * 地图内固定坐标的 NPC 出生点。
	 * Fixed NPC spawn point within the map.
	 *
	 * @param npcId NPC 模板 ID / NPC template id
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param heading 朝向 / heading
	 */
	protected record SpawnPoint(int npcId, float x, float y, float z, byte heading) {
	}

	/**
	 * 单辆战车的路线和阶段生成配置。
	 * Route and phase-spawn configuration for one tank.
	 *
	 * @param walkerId 行走路线 ID / walker route id
	 * @param tankNpcId 战车 NPC ID / tank NPC id
	 * @param energyItemId 掉落能量物品 ID / dropped energy item id
	 * @param arrivalDelayMillis 到达后的结算延迟 / settlement delay after arrival
	 * @param energyNpc 能量 NPC 出生点 / energy NPC spawn point
	 * @param carrierNpc 运输器 NPC 出生点 / carrier NPC spawn point
	 * @param routePoints 路线节点编号 / route point numbers
	 * @param deathNpc 战车被摧毁时生成的 NPC / NPC spawned on tank destruction
	 */
	protected record TankProfile(String walkerId, int tankNpcId, int energyItemId, int arrivalDelayMillis,
		SpawnPoint energyNpc, SpawnPoint carrierNpc, int[] routePoints, SpawnPoint deathNpc) {
	}
}
