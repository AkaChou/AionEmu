package com.aionemu.gameserver.ai.instance.elementisForest;

import com.aionemu.gameserver.services.NpcShoutsService;



import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;
import com.aionemu.gameserver.world.WorldPosition;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Elementis Forest 副本 NPC AI：Tuali（@AIName "tuali"），继承 AggressiveNpcAI2。
 * Elementis Forest instance NPC AI: Tuali (@AIName "tuali"), extends AggressiveNpcAI2.
 * @author Luzien
 * @author xTz
 */
@AIName("tuali")
public class TualiAI2 extends AggressiveNpcAI2 {

	private static final int RESTORED_HETGOLEM_NPC_ID = 282307;
	private static final int BROKEN_MINION_NPC_ID = 282308;
	private static final int MAX_BROKEN_MINIONS = 12;
	private static final int MINION_BATCH_SIZE = 6;
	private static final int MINION_MIN_SPAWN_DISTANCE = 5;
	private static final int MINION_MAX_SPAWN_DISTANCE = 12;
	private static final int PERIODIC_SKILL_ID = 19348;
	private static final int PERIODIC_SKILL_LEVEL = 60;
	private static final int PERIODIC_INITIAL_DELAY_MILLIS = 20_000;
	private static final int PERIODIC_INTERVAL_MILLIS = 50_000;
	private static final int BUFF_SKILL_ID = 19511;
	private static final int BUFF_SKILL_LEVEL = 60;
	private static final int[] BUFF_THRESHOLDS = { 65, 45, 25 };

	private final AtomicBoolean isStart = new AtomicBoolean(false);
	private final HealthThresholdActions healthThresholdActions =
		new HealthThresholdActions(BUFF_THRESHOLDS, this::buff);
	private Future<?> task;

	@Override
	public void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (isStart.compareAndSet(false, true)) {
			NpcShoutsService.getInstance().sendMsg(getOwner(), 1500454, getObjectId(), true, 0, 0);
			scheduleSkills();

			task = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
				if (!isAlreadyDead()) {
					SkillEngine.getInstance().getSkill(getOwner(), PERIODIC_SKILL_ID, PERIODIC_SKILL_LEVEL, getOwner())
						.useNoAnimationSkill();
					int size = getPosition().getWorldMapInstance().getNpcs(BROKEN_MINION_NPC_ID).size();
					for (int i = 0; i < MINION_BATCH_SIZE; i++) {
						if (size >= MAX_BROKEN_MINIONS) {
							break;
						}
						size++;
						spawnRandomMinion();
					}
					NpcShoutsService.getInstance().sendMsg(getOwner(), 1401378, 6000);
				}
			}, PERIODIC_INITIAL_DELAY_MILLIS, PERIODIC_INTERVAL_MILLIS);
		}
		healthThresholdActions.check(getLifeStats().getHpPercentage());
	}

	private void buff() {
		SkillEngine.getInstance().getSkill(getOwner(), BUFF_SKILL_ID, BUFF_SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
		NpcShoutsService.getInstance().sendMsg(getOwner(), 1500456, getObjectId(), true, 0, 0);
		NpcShoutsService.getInstance().sendMsg(getOwner(), 1401041, 3500);
	}

	private void spawnRandomMinion() {
		spawnAtRandomDirection(RESTORED_HETGOLEM_NPC_ID,
			Rnd.get(MINION_MIN_SPAWN_DISTANCE, MINION_MAX_SPAWN_DISTANCE));
	}

	@Override
	public void handleDied() {
		cancelTask();
		super.handleDied();
		NpcShoutsService.getInstance().sendMsg(getOwner(), 1500457, getObjectId(), true, 0, 0);
	}

	private void cancelTask() {
		if (task != null && !task.isDone()) {
			task.cancel(true);
		}
	}

	@Override
	protected void handleDespawned() {
		cancelTask();
		super.handleDespawned();
	}

	@Override
	public void handleBackHome() {
		cancelTask();
		WorldPosition p = getPosition();
		if (p != null) {
			WorldMapInstance instance = p.getWorldMapInstance();
			if (instance != null) {
				deleteNpcs(instance.getNpcs(RESTORED_HETGOLEM_NPC_ID));
				deleteNpcs(instance.getNpcs(BROKEN_MINION_NPC_ID));
			}
		}
		super.handleBackHome();
		healthThresholdActions.reset();
		isStart.set(false);
	}

	private void scheduleSkills() {
		if (isAlreadyDead() || !isStart.get()) {
			return;
		}
		ThreadPoolManager.getInstance().schedule(() -> {
			AI2Actions.useSkill(TualiAI2.this, 19512 + Rnd.get(5));
			scheduleSkills();
		}, Rnd.get(18, 22) * 1000L);
	}
}
