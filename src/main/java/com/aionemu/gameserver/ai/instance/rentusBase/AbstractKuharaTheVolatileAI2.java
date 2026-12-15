package com.aionemu.gameserver.ai.instance.rentusBase;

import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIState;
import com.aionemu.gameserver.ai2.manager.EmoteManager;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.geometry.Point3D;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldPosition;

/**
 * 兰图斯基地两种库哈拉首领共用的门控、油桶、炸弹阶段和主动技能流程。
 * Shared doors, oil barrels, bomb phase and active-skill flow for both Kuhara bosses in Rentus Base.
 */
public abstract class AbstractKuharaTheVolatileAI2 extends AggressiveNpcAI2 {

	private static final int START_DOOR_ID = 43;
	private static final int RESET_DOOR_ID = 150;
	private static final int OIL_CASK_NPC_ID = 282394;
	private static final int SPILLED_OIL_NPC_ID = 282395;
	private static final int BOMB_NPC_ID = 282396;
	private static final int FIRST_AGGRO_MESSAGE_ID = 1500393;
	private static final int BOMB_PHASE_MESSAGE_ID = 1500394;
	private static final int ACTIVE_PHASE_MESSAGE_ID = 1500395;
	private static final int BARREL_INITIAL_DELAY_MILLIS = 15000;
	private static final int BARREL_PERIOD_MILLIS = 15000;
	private static final int BOMB_TRIGGER_DELAY_MILLIS = 14000;
	private static final int BOMB_DURATION_MILLIS = 11000;
	private static final int ACTIVE_EVENT_INITIAL_DELAY_MILLIS = 8000;
	private static final int ACTIVE_EVENT_PERIOD_MILLIS = 14000;
	private static final int ACTIVE_FIRST_SKILL_DELAY_MILLIS = 1000;
	private static final int ACTIVE_SECOND_SKILL_DELAY_MILLIS = 3500;
	private static final int BOMB_PHASE_SKILL_ID = 19703;
	private static final int RESUME_SKILL_ID = 19375;
	private static final int ACTIVE_FIRST_SKILL_ID = 19704;
	private static final int ACTIVE_SECOND_SKILL_ID = 19705;
	private static final int EVENT_SKILL_LEVEL = 60;
	private static final int BARREL_WEAK_NOTICE_DELAY_MILLIS = 5000;
	private static final int BOMB_MIN_DISTANCE = 0;
	private static final int BOMB_MAX_DISTANCE = 2;

	private static final List<List<BarrelSpawn>> BARREL_SPAWN_GROUPS = List.of(
		List.of(
			new BarrelSpawn(163.79257f, 266.18692f, 210.0678f, (byte) 74),
			new BarrelSpawn(166.12807f, 263.00272f, 210.11052f, (byte) 74),
			new BarrelSpawn(162.76723f, 263.038f, 210.0678f, (byte) 74)),
		List.of(
			new BarrelSpawn(158.55418f, 236.08423f, 210.0678f, (byte) 42),
			new BarrelSpawn(155.07852f, 234.39168f, 210.06781f, (byte) 40),
			new BarrelSpawn(155.78406f, 237.70297f, 210.0678f, (byte) 39)),
		List.of(
			new BarrelSpawn(119.849335f, 243.8364f, 210.06781f, (byte) 12),
			new BarrelSpawn(117.94701f, 246.95924f, 210.06781f, (byte) 12),
			new BarrelSpawn(121.0155f, 246.60715f, 210.06781f, (byte) 11)),
		List.of(
			new BarrelSpawn(124.52082f, 273.96237f, 210.06781f, (byte) 105),
			new BarrelSpawn(127.199356f, 276.00143f, 210.06781f, (byte) 104),
			new BarrelSpawn(127.42693f, 273.05597f, 210.06781f, (byte) 103)));
	private static final List<Point3D> BOMB_SPAWN_POINTS = List.of(
		new Point3D(126.528755f, 274.48883f, 209.81859f),
		new Point3D(162.22261f, 263.89288f, 209.81859f),
		new Point3D(156.32321f, 235.733f, 209.81859f),
		new Point3D(119.23888f, 245.8903f, 209.81859f));

	private Future<?> activeEventTask;
	private Future<?> barrelEventTask;
	private Future<?> bombEventTask;
	private final AtomicBoolean isHome = new AtomicBoolean(true);
	private Phase phase = Phase.ACTIVE;
	private boolean canThink = true;

	private enum Phase {
		ACTIVE,
		BOMBS,
	}

	@Override
	public boolean canThink() {
		return canThink;
	}

	@Override
	public void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (isHome.compareAndSet(true, false)) {
			getPosition().getWorldMapInstance().getDoors().get(START_DOOR_ID).setOpen(true);
			getPosition().getWorldMapInstance().getDoors().get(RESET_DOOR_ID).setOpen(false);
			NpcShoutsService.getInstance().sendMsg(getOwner(), FIRST_AGGRO_MESSAGE_ID, getObjectId(), 0, 0);
			startActiveEvent();
			startBarrelEvent();
			announceOilBarrel();
		}
	}

	private void cancelActiveEventTask() {
		if (activeEventTask != null && !activeEventTask.isDone()) {
			activeEventTask.cancel(true);
		}
	}

	private void cancelBarrelEventTask() {
		if (barrelEventTask != null && !barrelEventTask.isDone()) {
			barrelEventTask.cancel(true);
		}
	}

	private void cancelBombEventTask() {
		if (bombEventTask != null && !bombEventTask.isDone()) {
			bombEventTask.cancel(true);
		}
	}

	private void startBarrelEvent() {
		barrelEventTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelBarrelEventTask();
			} else {
				spawnBarrelGroup();
				startBombEvent();
				announceWeakKuhara();
			}
		}, BARREL_INITIAL_DELAY_MILLIS, BARREL_PERIOD_MILLIS);
	}

	private void spawnBarrelGroup() {
		List<BarrelSpawn> group = BARREL_SPAWN_GROUPS.get(Rnd.get(0, BARREL_SPAWN_GROUPS.size() - 1));
		for (BarrelSpawn spawn : group) {
			spawn(OIL_CASK_NPC_ID, spawn.x(), spawn.y(), spawn.z(), spawn.heading());
		}
	}

	private void announceOilBarrel() {
		getPosition().getWorldMapInstance().doOnAllPlayers(player -> {
			if (player.isOnline()) {
				// 鸢族军需官发现油桶。引爆可伤害库哈拉。
				// The Reian Quartermaster found an oil barrel. Kuhara will be hurt if you make it explode.
				PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDYun_Kuhara_Barrel_Spawn, 0);
			}
		});
	}

	private void announceWeakKuhara() {
		getPosition().getWorldMapInstance().doOnAllPlayers(player -> {
			if (player.isOnline()) {
				// 库哈拉耗尽全部能量，防御会短暂变得非常脆弱。
				// Kuhara used up all his energy. His defenses will be very weak for a short while.
				PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDYun_Kuhara_StatDown,
					BARREL_WEAK_NOTICE_DELAY_MILLIS);
			}
		});
	}

	private void startBombEvent() {
		bombEventTask = ThreadPoolManager.getInstance().schedule(() -> {
			if (!isAlreadyDead() && !isHome.get() && phase == Phase.ACTIVE) {
				phase = Phase.BOMBS;
				cancelActiveEventTask();
				NpcShoutsService.getInstance().sendMsg(getOwner(), BOMB_PHASE_MESSAGE_ID, getObjectId(), 0, 0);
				canThink = false;
				EmoteManager.emoteStopAttacking(getOwner());
				setStateIfNot(AIState.WALKING);
				SkillEngine.getInstance().getSkill(getOwner(), BOMB_PHASE_SKILL_ID, EVENT_SKILL_LEVEL, getOwner())
					.useNoAnimationSkill();
				spawnBombEvent();
				bombEventTask = ThreadPoolManager.getInstance().schedule(() -> {
					if (!isAlreadyDead() && !isHome.get() && phase == Phase.BOMBS) {
						phase = Phase.ACTIVE;
						canThink = true;
						Creature creature = getAggroList().getMostHated();
						if (creature == null || creature.getLifeStats().isAlreadyDead() || !getOwner().canSee(creature)) {
							setStateIfNot(AIState.FIGHT);
							think();
						} else {
							getMoveController().abortMove();
							getOwner().setTarget(creature);
							getOwner().getGameStats().renewLastAttackTime();
							getOwner().getGameStats().renewLastAttackedTime();
							getOwner().getGameStats().renewLastChangeTargetTime();
							getOwner().getGameStats().renewLastSkillTime();
							setStateIfNot(AIState.FIGHT);
							handleMoveValidate();
							SkillEngine.getInstance().getSkill(getOwner(), RESUME_SKILL_ID, EVENT_SKILL_LEVEL, getOwner())
								.useNoAnimationSkill();
						}
						deleteNpcs(getPosition().getWorldMapInstance().getNpcs(BOMB_NPC_ID));
					}
				}, BOMB_DURATION_MILLIS);
			}
		}, BOMB_TRIGGER_DELAY_MILLIS);
	}

	private void spawnBombEvent() {
		for (Point3D position : BOMB_SPAWN_POINTS) {
			moveBombToBoss(spawnBombNear(Rnd.get(BOMB_MIN_DISTANCE, BOMB_MAX_DISTANCE), position));
			moveBombToBoss(spawnBombNear(Rnd.get(BOMB_MIN_DISTANCE, BOMB_MAX_DISTANCE), position));
		}
	}

	private void moveBombToBoss(Npc npc) {
		if (!isAlreadyDead() && !isHome.get()) {
			npc.setTarget(getOwner());
			npc.getMoveController().moveToTargetObject();
		}
	}

	private Npc spawnBombNear(float distance, Point3D position) {
		float direction = Rnd.get(0, 199) / 100f;
		float xOffset = (float) (Math.cos(Math.PI * direction) * distance);
		float yOffset = (float) (Math.sin(Math.PI * direction) * distance);
		return (Npc) spawn(BOMB_NPC_ID, position.getX() + xOffset, position.getY() + yOffset, position.getZ(), (byte) 0);
	}

	private void startActiveEvent() {
		activeEventTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelActiveEventTask();
			} else {
				NpcShoutsService.getInstance().sendMsg(getOwner(), ACTIVE_PHASE_MESSAGE_ID, getObjectId(), 0, 0);
				ThreadPoolManager.getInstance().schedule(() -> {
					if (!isAlreadyDead() && !isHome.get() && phase == Phase.ACTIVE) {
						SkillEngine.getInstance()
							.getSkill(getOwner(), ACTIVE_FIRST_SKILL_ID, EVENT_SKILL_LEVEL, getOwner())
							.useNoAnimationSkill();
						ThreadPoolManager.getInstance().schedule(() -> {
							if (!isAlreadyDead() && !isHome.get() && phase == Phase.ACTIVE) {
								SkillEngine.getInstance()
									.getSkill(getOwner(), ACTIVE_SECOND_SKILL_ID, EVENT_SKILL_LEVEL, getOwner())
									.useNoAnimationSkill();
							}
						}, ACTIVE_SECOND_SKILL_DELAY_MILLIS);
					}
				}, ACTIVE_FIRST_SKILL_DELAY_MILLIS);
			}
		}, ACTIVE_EVENT_INITIAL_DELAY_MILLIS, ACTIVE_EVENT_PERIOD_MILLIS);
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		cancelActiveEventTask();
		cancelBarrelEventTask();
		cancelBombEventTask();
	}

	@Override
	protected void handleBackHome() {
		isHome.set(true);
		phase = Phase.ACTIVE;
		canThink = true;
		cancelActiveEventTask();
		cancelBarrelEventTask();
		cancelBombEventTask();
		getPosition().getWorldMapInstance().getDoors().get(START_DOOR_ID).setOpen(false);
		getPosition().getWorldMapInstance().getDoors().get(RESET_DOOR_ID).setOpen(true);
		super.handleBackHome();
	}

	@Override
	protected void handleDied() {
		cancelActiveEventTask();
		cancelBarrelEventTask();
		cancelBombEventTask();
		WorldPosition position = getPosition();
		if (position != null) {
			deleteNpcs(position.getWorldMapInstance().getNpcs(OIL_CASK_NPC_ID));
			deleteNpcs(position.getWorldMapInstance().getNpcs(SPILLED_OIL_NPC_ID));
			deleteNpcs(position.getWorldMapInstance().getNpcs(BOMB_NPC_ID));
			spawn(treasureBoxNpcId(), position.getX(), position.getY(), position.getZ(), position.getHeading());
			position.getWorldMapInstance().getDoors().get(START_DOOR_ID).setOpen(false);
			position.getWorldMapInstance().getDoors().get(RESET_DOOR_ID).setOpen(true);
		}
		super.handleDied();
		AI2Actions.deleteOwner(this);
	}

	/**
	 * 返回该变体死亡后生成的宝箱 NPC ID。
	 * Returns the treasure-box NPC id spawned on death for this variant.
	 */
	protected abstract int treasureBoxNpcId();

	/**
	 * 油桶生成组中的一个落点。
	 * One spawn point in an oil-cask group.
	 */
	private record BarrelSpawn(float x, float y, float z, byte heading) {
	}
}
