package com.aionemu.gameserver.instance.handlers.scripts.event;


import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.instance.handlers.scripts.AbstractFissureOfOblivionInstance;
import com.aionemu.gameserver.model.gameobjects.Npc;

import java.util.List;

/**
 * 机遇·遗忘裂隙副本事件处理器。
 * Instance event handler for Opportunity Fissure Of Oblivion.
 *
 * @author Encom
 */

@InstanceID(302110000)
public class Opportunity_FissureOfOblivionInstance extends AbstractFissureOfOblivionInstance {

	/**
	 * npc ids bonus monster / npc ids bonus monster
	 */
	private static final int[][] NPC_IDS_BONUS_MONSTER = {
		{248037, 248038, 248039, 248040},
		{248041, 248042, 248043, 248044},
		{248045, 248046, 248047, 248048},
		{248049, 248050, 248051, 248052},
		{248053, 248054, 248055, 248056},
		{248057, 248058, 248059, 248060},
		{248061, 248062, 248063, 248064},
		{248065, 248066, 248067, 248068},
		{248069, 248070, 248071, 248072},
		{248073, 248074, 248075, 248076}
	};

	@Override
	protected boolean isBonusMonster(int npcId) {
		return containsNpcId(npcId, NPC_IDS_BONUS_MONSTER);
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 *
	 * @param npc 死亡的 NPC / dead NPC
	 */
	@Override
	public void onDie(Npc npc) {
		int points = 0;
		int npcId = npc.getNpcId();

		int monsterLevel = monsterLevelFor(npcId);
		if (monsterLevel > 0) {
			handleMonsterKill(monsterLevel);
			points = MONSTER_KILL_POINTS;
			despawnNpc(npc);
		}

		if (containsNpcId(npcId, NPC_IDS_HIGH_ERESH) || containsNpcId(npcId, NPC_IDS_HIGH_VRITRA) ||
			containsNpcId(npcId, NPC_IDS_HIGH_TIAMAT) || containsNpcId(npcId, NPC_IDS_WARP) ||
			containsNpcId(npcId, NPC_IDS_RANGER)) {
			points = MONSTER_KILL_POINTS;
			despawnNpc(npc);
		}

		if (containsNpcId(npcId, NPC_IDS_GUARD_ERESH) || containsNpcId(npcId, NPC_IDS_GUARD_VRITRA) ||
			containsNpcId(npcId, NPC_IDS_GUARD_TIAMAT) || containsNpcId(npcId, NPC_IDS_DEVA_GUARD) ||
			containsNpcId(npcId, NPC_IDS_DROP_DRAGON) || containsNpcId(npcId, NPC_IDS_STUMBLE_ERESH) ||
			containsNpcId(npcId, NPC_IDS_STUMBLE_VRITRA) || containsNpcId(npcId, NPC_IDS_STUMBLE_TIAMAT) ||
			containsNpcId(npcId, NPC_IDS_DEVA_STUMBLE)) {
			points = GUARD_KILL_POINTS;
			despawnNpc(npc);
			doors.get(183).setOpen(true);
		}

		if (inAnyRange(npcId, FINAL_BOSS_RANGES)) {
			points = FINAL_BOSS_KILL_POINTS;
			despawnNpc(npc);
			deleteFinalBossControllers();
			finishFinalBoss();
		}

		awardKill(npc, points);
	}

	/**
	 * 返回机遇副本的奖励怪模板 ID。
	 * Return the opportunity map's bonus-monster template id.
	 *
	 * @param levelIndex 等级下标 / level index
	 * @param slot 随机档位下标 / random slot index
	 * @return 奖励怪模板 ID / bonus-monster template id
	 */
	@Override
	protected int bonusMonsterId(int levelIndex, int slot) {
		return NPC_IDS_BONUS_MONSTER[levelIndex][slot];
	}

	@Override
	protected void deleteFinalBossControllers() {
		Npc controller = getNpc(245405);
		if (controller != null) {
			controller.getController().onDelete();
		}
	}

	@Override
	protected void killNpcs(List<Npc> npcs) {
		if (npcs == null) return;
		for (Npc npc : npcs) {
			if (npc != null && !npc.getLifeStats().isAlreadyDead()) {
				npc.getController().die();
			}
		}
	}

}
