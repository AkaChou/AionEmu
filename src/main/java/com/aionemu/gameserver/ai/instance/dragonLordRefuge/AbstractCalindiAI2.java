package com.aionemu.gameserver.ai.instance.dragonLordRefuge;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.model.actions.PlayerActions;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.templates.spawns.SpawnTemplate;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.spawnengine.SpawnEngine;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;
import com.aionemu.gameserver.world.WorldPosition;

/**
 * 龙主避难所 Calindi 共用的生命阶段、火焰刻印和召唤物处理。
 * Shared health phases, fire engraving and helper handling for Calindi in Dragon Lord Refuge.
 */
public abstract class AbstractCalindiAI2 extends AggressiveNpcAI2 {

	private static final int FINAL_BUFF_SKILL_ID = 20915;
	private static final int VICTORY_SKILL_ID = 20911;
	private static final int VICTORY_EFFECT_ONE_ID = 20590;
	private static final int VICTORY_EFFECT_TWO_ID = 20591;
	private static final int ENGRAVING_SKILL_ID = 20913;
	private static final int ENGRAVING_MESSAGE = 1500718;
	private static final int DEATH_MESSAGE = 1500728;
	private static final int ENGRAVING_NPC_ID = 283130;
	private static final int FIRE_HELPER_NPC_ID = 283132;
	private static final int FIRE_HELPER_COUNT = 5;
	private static final int FINAL_BUFF_HP_PERCENT = 12;
	private static final int PHASE_INITIAL_DELAY_MILLIS = 5000;
	private static final int PHASE_INTERVAL_MILLIS = 80000;
	private static final int TARGET_RANGE = 50;

	private final int victoryNpcId;
	private boolean canThink = true;
	private Future<?> phaseTask;
	private boolean finalBuffActive;
	private final AtomicBoolean atHome = new AtomicBoolean(true);

	/**
	 * 固定胜利场景中生成的 NPC。
	 * Fixes the NPC spawned during the victory scene.
	 *
	 * @param victoryNpcId 胜利场景 NPC ID / victory scene NPC id
	 */
	protected AbstractCalindiAI2(int victoryNpcId) {
		this.victoryNpcId = victoryNpcId;
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (atHome.compareAndSet(true, false)) {
			startPhaseTask();
		}
		if (!finalBuffActive) {
			blazeEngraving();
			if (getOwner().getLifeStats().getHpPercentage() <= FINAL_BUFF_HP_PERCENT) {
				finalBuffActive = true;
				cancelPhaseTask();
				AI2Actions.useSkill(this, FINAL_BUFF_SKILL_ID);
			}
		}
	}

	private void startPhaseTask() {
		phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			} else {
				startVictoryEvent();
			}
		}, PHASE_INITIAL_DELAY_MILLIS, PHASE_INTERVAL_MILLIS);
	}

	private void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isCancelled()) {
			phaseTask.cancel(true);
		}
	}

	private void startVictoryEvent() {
		if (getPosition().getWorldMapInstance().getNpc(victoryNpcId) == null) {
			AI2Actions.useSkill(this, VICTORY_SKILL_ID);
			SkillEngine.getInstance().applyEffectDirectly(VICTORY_EFFECT_ONE_ID, getOwner(), getOwner(), 0);
			SkillEngine.getInstance().applyEffectDirectly(VICTORY_EFFECT_TWO_ID, getOwner(), getOwner(), 0);
			spawn(victoryNpcId, 482.21f, 458.06f, 427.42f, (byte) 98);
			spawn(victoryNpcId, 482.21f, 571.16f, 427.42f, (byte) 22);
			spawnFireHelpers();
		}
	}

	private void blazeEngraving() {
		if (Rnd.get(0, 100) < 2 && getPosition().getWorldMapInstance().getNpc(ENGRAVING_NPC_ID) == null) {
			NpcShoutsService.getInstance().sendMsg(getOwner(), ENGRAVING_MESSAGE, getObjectId(), 0, 0);
			SkillEngine.getInstance().getSkill(getOwner(), ENGRAVING_SKILL_ID, 60, getOwner().getTarget())
				.useNoAnimationSkill();
			Player target = getRandomLivingTarget();
			if (target == null) {
				return;
			}
			spawn(ENGRAVING_NPC_ID, target.getX(), target.getY(), target.getZ(), (byte) 0);
		}
	}

	private void spawnFireHelpers() {
		for (int i = 0; i < FIRE_HELPER_COUNT; i++) {
			SpawnTemplate template = randomHelperSpawn();
			SpawnEngine.spawnObject(template, getPosition().getInstanceId());
		}
	}

	private SpawnTemplate randomHelperSpawn() {
		float direction = Rnd.get(0, 199) / 100f;
		int range = Rnd.get(5, 20);
		float offsetX = (float) (Math.cos(Math.PI * direction) * range);
		float offsetY = (float) (Math.sin(Math.PI * direction) * range);
		WorldPosition position = getPosition();
		return SpawnEngine.addNewSingleTimeSpawn(position.getMapId(), FIRE_HELPER_NPC_ID,
			position.getX() + offsetX, position.getY() + offsetY, position.getZ(), position.getHeading());
	}

	private Player getRandomLivingTarget() {
		List<Player> players = new ArrayList<>();
		for (Player player : getKnownList().getKnownPlayers().values()) {
			if (!PlayerActions.isAlreadyDead(player) && MathUtil.isIn3dRange(player, getOwner(), TARGET_RANGE)) {
				players.add(player);
			}
		}
		if (players.isEmpty()) {
			return null;
		}
		return players.get(Rnd.get(players.size()));
	}

	private void deleteHelpers() {
		WorldMapInstance instance = getPosition().getWorldMapInstance();
		if (instance != null) {
			deleteNpcs(instance.getNpcs(ENGRAVING_NPC_ID));
			deleteNpcs(instance.getNpcs(FIRE_HELPER_NPC_ID));
			deleteNpcs(instance.getNpcs(victoryNpcId));
		}
	}

	@Override
	protected void handleDied() {
		cancelPhaseTask();
		WorldPosition position = getPosition();
		if (position != null) {
			deleteNpcs(position.getWorldMapInstance().getNpcs(ENGRAVING_NPC_ID));
			deleteNpcs(position.getWorldMapInstance().getNpcs(FIRE_HELPER_NPC_ID));
			deleteNpcs(position.getWorldMapInstance().getNpcs(victoryNpcId));
		}
		sendDeathMessage();
		super.handleDied();
	}

	@Override
	public boolean canThink() {
		return canThink;
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		cancelPhaseTask();
	}

	@Override
	protected void handleBackHome() {
		super.handleBackHome();
		cancelPhaseTask();
		deleteHelpers();
		finalBuffActive = false;
		atHome.set(true);
		canThink = true;
	}

	private void sendDeathMessage() {
		NpcShoutsService.getInstance().sendMsg(getOwner(), DEATH_MESSAGE, getObjectId(), 0, 0);
	}
}
