package com.aionemu.gameserver.instance.handlers.scripts;


import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.utils.ThreadPoolManager;

import java.util.List;

/**
 * 遗忘裂隙副本事件处理器。
 * Instance event handler for Fissure Of Oblivion.
 *
 * @author Encom
 */

@InstanceID(302100000)
public class FissureOfOblivionInstance extends AbstractFissureOfOblivionInstance {

	/**
	 * TypeA..D 是否已召唤(原版每 Type 独立判定)。 / Per-type summon flags (independent per retail Type).
	 */
	private final boolean[] summonedBossTypes = new boolean[4];

	/**
	 * npc ids bonus monster / npc ids bonus monster
	 */
	private static final int[] NPC_IDS_BONUS_MONSTER = {
		246200, 246201, 246202, 246203,
		246204, 246205, 246206, 246207,
		246208, 246209, 246210, 246211,
		246212, 246213, 246214, 246215,
		246216, 246217, 246218, 246219,
		246220, 246221, 246222, 246223,
		246224, 246225, 246226, 246227,
		246228, 246229, 246230, 246231,
		246232, 246233, 246234, 246235,
		246236, 246237, 246238, 246239
	};

	// ---- 原版 IDTransform 任务战斗链(2026-10-08 按 58Server/Map 原版数据移植)----
	// Retail IDTransform task chain, ported from the retail Map data (world.xml + NpcAIPatterns).
	// Sado 刷怪由第一/二/三房 AI 按房间分批承担(每房 4 只,killCounters 4/8/12 开门),本文件
	// 不重复刷;这里只补原版缺的「Boss_Base 召唤 TypeA..D」链。原版模板轴:Boss_Base 66 级
	// 244490、每级 +41,TypeA..D = +1..+4。
	// Sado waves stay with the existing per-room AIs (4 per room, doors at 4/8/12); this file only
	// adds the missing retail base-summons chain. Retail axis: Boss_Base 244490 at 66, +41/level,
	// TypeA..D = +1..+4.

	/**
	 * Boss_Base 66 级模板(244490),每级 +41;TypeA..D = +1..+4。 / Retail Boss_Base id axis.
	 */
	private static final int BOSS_ID_BASE = 244490;
	/**
	 * 原版 on_battle_timer 召唤条件:HP < 80%、每 Type 每轮 30%。 / Retail summon gate: HP<80%, 30% per type.
	 */
	private static final int RETAIL_BOSS_SUMMON_HP_PERCENT = 80;
	private static final int RETAIL_BOSS_SUMMON_CHANCE_PERCENT = 30;
	/**
	 * 原版 on_enter_attack_state 的 add_battle_timer delay = 5000ms。 / The retail battle-timer delay.
	 */
	private static final int RETAIL_BOSS_TIMER_MS = 5000;

	@Override
	protected boolean isBonusMonster(int npcId) {
		return npcId >= 246200 && npcId <= 246239;
	}

	@Override
	protected boolean bonusMonstersDropConsumables() {
		return true;
	}

	@Override
	protected boolean isConsumableDropNpc(int npcId) {
		return inAnyRange(npcId, FINAL_BOSS_RANGES);
	}

	@Override
	protected void clearRoomController(int controllerId) {
		super.clearRoomController(controllerId);
		deleteNpcs(controllerId);
	}

	@Override
	protected void deleteFinalBossControllers() {
		deleteNpcs(245405);
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 *
	 * @param npc NPC / npc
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

		if (inAnyRange(npcId, MAIN_REGULAR_KILL_RANGES)) {
			points = MONSTER_KILL_POINTS;
			despawnNpc(npc);
		}

		if (inAnyRange(npcId, MAIN_GUARD_KILL_RANGES)) {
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
	 * 判断玩家等级是否在可刷怪范围内。
	 * Decide whether a player level is in the spawn range.
	 *
	 * @param level 玩家等级 / player level
	 * @return 是否在 66–75 内 / whether the level is within 66-75
	 */
	@Override
	protected boolean acceptsPlayerLevel(int level) {
		return level >= 66 && level <= 75;
	}

	@Override
	protected int bonusMonsterId(int levelIndex, int slot) {
		return NPC_IDS_BONUS_MONSTER[levelIndex * 4 + slot];
	}

	/**
	 * 启动 Boss_Base 召唤扫描循环。
	 * Start the Boss_Base summon scan cycle.
	 */
	@Override
	protected void onMonstersSpawned() {
		startBossSummonCycle();
	}

	/**
	 * 按玩家等级启动 Boss_Base 召唤扫描循环。
	 * Sado 由第一/二/三房 AI(IDTransformTransRoom01/02/03AI2)按房间分批刷(每房 4 只,
	 * killCounters 4/8/12 开门)——既有分批结构保持原样,本handler只补原版缺的「Base 召 Type」链。
	 * Starts the Boss_Base summon scan cycle. Sado waves come from the existing per-room AIs
	 * (4 per room, doors open at 4/8/12); this handler only adds the missing retail base-summons.
	 */
	private void startBossSummonCycle() {
		scheduleBossSummonCycle();
	}

	/**
	 * 原版 Boss_Base on_battle_timer 召唤链的副本扫描面。Boss_Base 由第四房 AI
	 * ({@code IDTransformTransRoom04AI2})按玩家等级刷出(244490 轴);本循环每 5s 扫描实例内的
	 * Base 并按原版 on_battle_timer 语义推进:Base 在战斗中且 HP&lt;80% 时,对未召唤的 TypeA..D
	 * 各按 30% 独立判定召唤(位置 = Base 自身,原版 SPAWN_LOCATION_MY_POINT)。Base 本体杀掉
	 * 不计任务数(原版 on_killed_by_user 只置 boss=3),TypeA..D 才是 SECTION_2 的计数目标
	 * (DD 路由已按原版全等级族登记)。已知偏差:原版 Type 带 despawn_at_attack_state
	 * (Base 脱战即消失),本服 Type 存活至死亡或副本清理。
	 * <p>
	 * Instance-scan face of the retail Boss_Base on_battle_timer chain. Boss_Base is spawned by the
	 * fourth-room AI ({@code IDTransformTransRoom04AI2}) per player level; this cycle scans the
	 * instance every 5s and, while a base is in battle below 80% HP, rolls each un-summoned
	 * TypeA..D independently at 30% (spawned at the base's own point, retail MY_POINT). The base
	 * itself never counts; only its summons feed SECTION_2. Known deviation: retail types despawn
	 * when the base leaves battle; here they persist until killed or the instance tears down.
	 */
	private void scheduleBossSummonCycle() {
		trackScheduledTask(ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isInstanceDestroyed) {
				return;
			}
			for (int levelIdx = 0; levelIdx < 10; levelIdx++) {
				List<Npc> bases = getNpcs(BOSS_ID_BASE + levelIdx * 41);
				if (bases == null) {
					continue;
				}
				for (Npc base : bases) {
					summonMissingBossTypes(base, levelIdx);
				}
			}
		}, RETAIL_BOSS_TIMER_MS, RETAIL_BOSS_TIMER_MS));
	}

	/**
	 * 单只 Boss_Base 的召唤/清场同步(原版 on_battle_timer + on_leave_attack_state)。 / One base's sync pass.
	 */
	private void summonMissingBossTypes(Npc base, int levelIdx) {
		if (base.getLifeStats().isAlreadyDead()) {
			// 原版 on_killed_by_user 同样 despawn SPAWN_ID_1:本体死亡,召出物随战清场。
			// Retail on_killed_by_user also despawns SPAWN_ID_1: summons clear with the base's death.
			despawnSummonedBossTypes(levelIdx);
			java.util.Arrays.fill(summonedBossTypes, false);
			return;
		}
		// 原版 on_leave_attack_state:despawn SPAWN_ID_1(召出的 Type 全清)+ 状态复位——
		// Type 与本体战斗绑定,脱战即消,再进战重新判定;不跨战斗积累。
		// Retail on_leave_attack_state: despawn SPAWN_ID_1 (all summons) + state reset — types are
		// battle-bound, never accumulate across fights, and re-roll on the next engagement.
		if (base.getAggroList().getList().isEmpty()) {
			despawnSummonedBossTypes(levelIdx);
			java.util.Arrays.fill(summonedBossTypes, false);
			return;
		}
		if (base.getLifeStats().getHpPercentage() >= RETAIL_BOSS_SUMMON_HP_PERCENT) {
			return;
		}
		for (int type = 1; type <= 4; type++) {
			if (summonedBossTypes[type - 1]) {
				continue;
			}
			if (Rnd.chance(RETAIL_BOSS_SUMMON_CHANCE_PERCENT)) {
				summonedBossTypes[type - 1] = true;
				spawn(BOSS_ID_BASE + levelIdx * 41 + type, base.getX(), base.getY(), base.getZ(),
					base.getHeading());
			}
		}
	}

	/**
	 * 原版 on_leave_attack_state 的 despawn SPAWN_ID_1 面:清掉该等级 Base 召出且仍存活的 TypeA..D。
	 */
	private void despawnSummonedBossTypes(int levelIdx) {
		for (int type = 1; type <= 4; type++) {
			List<Npc> summoned = getNpcs(BOSS_ID_BASE + levelIdx * 41 + type);
			if (summoned == null) {
				continue;
			}
			for (Npc typeNpc : summoned) {
				if (!typeNpc.getLifeStats().isAlreadyDead()) {
					typeNpc.getController().onDelete();
				}
			}
		}
	}

	/**
	 * 删除当前实例中指定模板的全部 NPC，包括同模板的成对空气墙控制实体。
	 * Deletes every NPC with the given template, including paired air-wall controllers.
	 *
	 * @param npcId NPC 模板 ID / NPC template id
	 */
	private void deleteNpcs(int npcId) {
		List<Npc> npcs = getNpcs(npcId);
		if (npcs != null) {
			for (Npc npc : npcs) {
				npc.getController().onDelete();
			}
		}
	}

	@Override
	protected void killNpcs(List<Npc> npcs) {
		for (Npc npc : npcs) {
			npc.getController().die();
		}
	}

}
