package com.aionemu.gameserver.ai.instance.empyreanCrucible;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.model.actions.PlayerActions;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldPosition;

/**
 * 永恒之塔试炼祭司首领共用的阶段技能、召唤和清理流程。
 * Shared phase skills, summons and cleanup for Empyrean Crucible priest preceptors.
 */
public abstract class AbstractPriestPreceptorAI2 extends AggressiveNpcAI2 {

	private static final int SPAWN_BUFF_SKILL_ID = 19612;
	private static final int SEVENTY_FIVE_SKILL_ID = 19611;
	private static final int TWENTY_FIVE_SKILL_ID = 19610;
	private static final int AREA_SKILL_ID = 19614;
	private static final int SOUL_SICKNESS_SKILL_ID = 19594;
	private static final int SOUL_SICKNESS_SKILL_LEVEL = 4;
	private static final int SKILL_LEVEL = 46;
	private static final int FIRST_PHASE_HP_PERCENT = 75;
	private static final int FINAL_PHASE_HP_PERCENT = 25;
	private static final int TARGET_RANGE = 25;
	private static final int SPAWN_BUFF_DELAY_MILLIS = 1000;
	private static final int SUMMON_DELAY_MILLIS = 2000;
	private static final int AREA_CAST_DELAY_MILLIS = 5000;
	private static final int SOUL_SICKNESS_DELAY_MILLIS = 1000;
	private static final int SOUL_SICKNESS_HP_PERCENT = 50;

	private final AtomicBoolean seventyFiveEventStarted = new AtomicBoolean();
	private final AtomicBoolean twentyFiveEventStarted = new AtomicBoolean();

	@Override
	public void handleSpawned() {
		super.handleSpawned();
		ThreadPoolManager.getInstance().schedule(() -> SkillEngine.getInstance()
			.getSkill(getOwner(), SPAWN_BUFF_SKILL_ID, SKILL_LEVEL, getOwner())
			.useNoAnimationSkill(), SPAWN_BUFF_DELAY_MILLIS);
	}

	@Override
	public void handleAttack(Creature creature) {
		super.handleAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int percentage) {
		if (percentage <= FIRST_PHASE_HP_PERCENT
			&& seventyFiveEventStarted.compareAndSet(false, true)) {
			SkillEngine.getInstance()
				.getSkill(getOwner(), SEVENTY_FIVE_SKILL_ID, SKILL_LEVEL, getTargetPlayer())
				.useNoAnimationSkill();
		}
		if (percentage <= FINAL_PHASE_HP_PERCENT
			&& twentyFiveEventStarted.compareAndSet(false, true)) {
			startEvent();
		}
	}

	private void startEvent() {
		SkillEngine.getInstance()
			.getSkill(getOwner(), TWENTY_FIVE_SKILL_ID, SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
		ThreadPoolManager.getInstance().schedule(() -> {
			SkillEngine.getInstance()
				.getSkill(getOwner(), AREA_SKILL_ID, SKILL_LEVEL, getOwner())
				.useNoAnimationSkill();
			ThreadPoolManager.getInstance().schedule(() -> {
				WorldPosition position = getPosition();
				int npcId = Rnd.get(summonNpcIds());
				applySoulSickness((Npc) spawn(
					npcId, position.getX(), position.getY(), position.getZ(), position.getHeading()));
			}, AREA_CAST_DELAY_MILLIS);
		}, SUMMON_DELAY_MILLIS);
	}

	private Player getTargetPlayer() {
		List<Player> players = new ArrayList<>();
		for (Player player : getKnownList().getKnownPlayers().values()) {
			if (!PlayerActions.isAlreadyDead(player) && MathUtil.isIn3dRange(player, getOwner(), TARGET_RANGE)) {
				players.add(player);
			}
		}
		return players.get(Rnd.get(players.size()));
	}

	private void applySoulSickness(Npc npc) {
		ThreadPoolManager.getInstance().schedule(() -> {
			npc.getLifeStats().setCurrentHpPercent(SOUL_SICKNESS_HP_PERCENT);
			SkillEngine.getInstance()
				.getSkill(npc, SOUL_SICKNESS_SKILL_ID, SOUL_SICKNESS_SKILL_LEVEL, npc)
				.useNoAnimationSkill();
		}, SOUL_SICKNESS_DELAY_MILLIS);
	}

	@Override
	public void handleDespawned() {
		despawnNpcs();
		super.handleDespawned();
	}

	@Override
	public void handleDied() {
		despawnNpcs();
		super.handleDied();
	}

	private void despawnNpcs() {
		for (int npcId : summonNpcIds()) {
			despawnNpc(getPosition().getWorldMapInstance().getNpc(npcId));
		}
	}

	@Override
	protected void handleBackHome() {
		seventyFiveEventStarted.set(false);
		twentyFiveEventStarted.set(false);
		super.handleDied();
	}

	/**
	 * 返回最终阶段随机召唤的三个祭司 NPC 模板 ID。
	 * Returns the three priest NPC template IDs summoned randomly in the final phase.
	 */
	protected abstract List<Integer> summonNpcIds();
}
