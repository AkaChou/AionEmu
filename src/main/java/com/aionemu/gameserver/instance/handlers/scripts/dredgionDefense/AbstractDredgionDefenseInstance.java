package com.aionemu.gameserver.instance.handlers.scripts.dredgionDefense;

import com.aionemu.gameserver.controllers.effect.PlayerEffectController;
import com.aionemu.gameserver.dataholders.DataManager;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_PLAY_MOVIE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.skillengine.model.Effect;
import com.aionemu.gameserver.skillengine.model.SkillTemplate;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;

/**
 * 圣所与伏魔殿防御战的共享事件处理器。
 * Shared event handler for the Sanctum and Pandaemonium defenses.
 * <p>
 * 两张地图共享任务登记、战舰主模块屏障、炮塔增益、离场清理、玩家死亡界面
 * 与奖励结算；子类只提供地图专属的波次、NPC、坐标与过场动画。
 * Both maps share task registration, Dredgion main-module barriers, turret buffs,
 * exit cleanup, the player death window and reward settlement; subclasses supply
 * only their map-specific waves, NPCs, coordinates and cutscene.
 */
public abstract class AbstractDredgionDefenseInstance extends GeneralInstanceHandler {
	private static final int FIRST_MAIN_MODULE_NPC_ID = 220866;
	private static final int SECOND_MAIN_MODULE_NPC_ID = 220867;
	private static final int DREDGION_MAIN_MODULE_NPC_ID = 220768;
	private static final int FIRST_SHIP_MODULE_NPC_ID = 220966;
	private static final int SECOND_SHIP_MODULE_NPC_ID = 220967;
	private static final int COMMANDER_ZEDAS_NPC_ID = 220705;
	private static final int COMMANDER_FLAG_NPC_ID = 703406;
	private static final int CAPTAIN_JIDEGA_NPC_ID = 220752;
	private static final int FIRST_SHOCK_CANNON_NPC_ID = 220766;
	private static final int SECOND_SHOCK_CANNON_NPC_ID = 220767;
	private static final int FIRST_BARRIER_CORE_NPC_ID = 220869;
	private static final int SECOND_BARRIER_CORE_START_NPC_ID = 220872;
	private static final int BARRIER_CORE_GROUP_SIZE = 3;
	private static final int[] FIRST_ICY_CORE_NPC_IDS = {220978, 220979, 220980};
	private static final int[] SECOND_ICY_CORE_NPC_IDS = {221005, 221006, 221007};
	private static final int SURKANA_SHOCK_CANNON_COUNT = 2;
	private static final int SHIP_MODULE_DESTROYED_MESSAGE_ID = 1403776;
	private static final int SURKANA_CANNON_DISABLED_MESSAGE_ID = 1403955;
	private static final int ACTIVATION_STONE_READY_MESSAGE_ID = 1403956;
	private static final int MAGIC_WARD_ACTIVATED_MESSAGE_ID = 1403957;
	private static final int ZEDAS_STOP_DELAY_MS = 10_000;
	private static final int EMERGENCY_EXIT_SPAWN_DELAY_MS = 3_000;
	private static final int ICY_CORE_SPAWN_DELAY_MS = 2_000;
	private static final int TEMPLE_RESPAWN_DELAY_MS = 15_000;
	private static final int POWER_CORE_BARRIER_EFFECT_ID = 18298;
	private static final int POWER_CORE_COUNT = 3;
	private static final int MAIN_MODULE_COUNT = 3;
	private static final int ALL_MAIN_MODULES_DESTROYED_MESSAGE_ID = 1403958;
	private static final int DEFENSE_COMPLETION_DELAY_MS = 60_000;
	private static final int MAGIC_WARD_SKILL_ID = 18309;
	private static final int MAGIC_WARD_SKILL_LEVEL = 9;
	private static final int TURRET_SKILL_ID = 18290;
	private static final int SECOND_TURRET_SKILL_ID = 18300;
	private static final int LEAVE_BATTLE_MESSAGE_ID = 1400255;
	private static final int PLAYER_DEATH_WINDOW = 8;
	private static final float DREDGION_ENTRANCE_Z = 2032.4938f;
	private static final byte DREDGION_ENTRANCE_HEADING = 30;
	private static final int OVERSEER_REINFORCEMENT_DELAY_MS = 180_000;
	private static final int TURRET_ACTIVATION_MESSAGE_ID = 1403977;
	private static final int NO_ENERGY_SOURCE_MESSAGE_ID = 1403694;
	private static final int FISSURE_ACTIVATED_MESSAGE_ID = 1403954;
	private static final int WIND_GAP_PASS_REQUIRED_MESSAGE_ID = 1403685;
	private static final int PRISON_CAMP_KEY_REQUIRED_MESSAGE_ID = 1403686;
	private static final int FISSURE_ACTIVATION_MESSAGE_DELAY_MS = 10_000;
	private static final int CHARIOT_CHARGE_COMPLETE_DELAY_MS = 20_000;

	/** 已登记的延迟任务 / registered delayed tasks */
	protected final List<Future<?>> instanceTasks = new ArrayList<>();
	/** 第一组屏障能量核心计数 / first barrier power-core count */
	protected int barrierPowerCore1;
	/** 第二组屏障能量核心计数 / second barrier power-core count */
	protected int barrierPowerCore2;
	/** 已摧毁的战舰主模块数 / destroyed main-module count */
	protected int dredgionMainModule;
	/** 已摧毁的船长室冲击加农数 / destroyed captain-cabin shock-cannon count */
	protected int surkanaShockCannon;

	private final List<Integer> playedMovies = new ArrayList<>();

	/**
	 * 返回战舰被摧毁时播放的过场动画 ID。
	 * Return the cutscene id played when the Dredgion is destroyed.
	 *
	 * @return 动画 ID / movie id
	 */
	protected abstract int destructionMovieId();

	/**
	 * 启动地图专属的波次与阶段性任务。
	 * Start the map-specific waves and staged tasks.
	 */
	protected abstract void startInstanceTask();

	/**
	 * 返回吉德加船长死亡后刷出的紧急出口 NPC。
	 * Return the emergency-exit NPC spawned after Captain Jidega dies.
	 *
	 * @return 紧急出口 NPC / emergency-exit NPC
	 */
	protected abstract int emergencyExitNpcId();

	/**
	 * 处理地图专属 NPC 的死亡分支。
	 * Handle death branches for map-specific NPCs.
	 *
	 * @param npc 死亡的 NPC / dead NPC
	 */
	protected abstract void handleMapSpecificDeath(Npc npc);

	/**
	 * 登记延迟任务，供实例销毁时统一取消。
	 * Registers delayed tasks so instance teardown can cancel them.
	 *
	 * @param task 调度任务 / scheduled task
	 * @return 同一任务 / the same task
	 */
	@Override
	protected final Future<?> trackScheduledTask(final Future<?> task) {
		instanceTasks.add(task);
		return task;
	}

	/**
	 * 副本创建时启动地图专属任务。
	 * Start the map-specific tasks when the instance is created.
	 *
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public final void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		startInstanceTask();
	}

	/**
	 * 副本销毁时取消全部任务并清理动画记录。
	 * Cancel every task and clear the movie record when the instance is destroyed.
	 */
	@Override
	public final void onInstanceDestroy() {
		cancelScheduledTasks(instanceTasks);
		isInstanceDestroyed = true;
		playedMovies.clear();
	}

	/**
	 * 停止防御战并发放奖励。
	 * Stop the defense and grant rewards.
	 *
	 * @param player 玩家 / player
	 */
	protected final void stopInstance(Player player) {
		cancelScheduledTasks(instanceTasks);
		doReward(player);
	}

	/**
	 * 按主模块状态发放防御战奖励。
	 * Grant defense rewards according to the main-module state.
	 *
	 * @param player 获得奖励的玩家 / player receiving rewards
	 */
	@Override
	public final void doReward(Player player) {
		Npc mainModule = instance.getNpc(DredgionDefenseRewards.DREDGION_MAIN_MODULE_NPC_ID);
		DredgionDefenseRewards.grant(player, mainModule);
	}

	/**
	 * 第一组三枚能量核心全部摧毁后解除第一个主模块的屏障。
	 * Remove the first main module's barrier once all three first-group cores are destroyed.
	 */
	protected final void releaseFirstMainModuleBarrier() {
		releaseMainModuleBarrier(barrierPowerCore1, FIRST_MAIN_MODULE_NPC_ID);
	}

	/**
	 * 第二组三枚能量核心全部摧毁后解除第二个主模块的屏障。
	 * Remove the second main module's barrier once all three second-group cores are destroyed.
	 */
	protected final void releaseSecondMainModuleBarrier() {
		releaseMainModuleBarrier(barrierPowerCore2, SECOND_MAIN_MODULE_NPC_ID);
	}

	private void releaseMainModuleBarrier(int destroyedCores, int mainModuleNpcId) {
		if (destroyedCores != POWER_CORE_COUNT) {
			return;
		}
		Npc mainModule = instance.getNpc(mainModuleNpcId);
		if (mainModule != null) {
			mainModule.getEffectController().removeEffect(POWER_CORE_BARRIER_EFFECT_ID);
		}
	}

	/**
	 * 向副本内玩家施加魔法结界能量。
	 * Apply Magic Ward Energy to every player inside the instance.
	 */
	protected final void applyMagicWardEnergy() {
		for (Player player : instance.getPlayersInside()) {
			SkillTemplate template = DataManager.SKILL_DATA.getSkillTemplate(MAGIC_WARD_SKILL_ID);
			Effect effect = new Effect(player, player, template, 1,
				template.getEffectsDuration(MAGIC_WARD_SKILL_LEVEL));
			effect.initialize();
			effect.applyEffect();
		}
	}

	/**
	 * 记录一个战舰主模块的摧毁。
	 * Record one destroyed main module.
	 *
	 * @return 三处主模块是否已全部摧毁 / whether all three main modules have been destroyed
	 */
	protected final boolean recordMainModuleDestruction() {
		dredgionMainModule++;
		return dredgionMainModule == MAIN_MODULE_COUNT;
	}

	/**
	 * 处理两张防御地图共享的 NPC 死亡分支。
	 * Handle NPC death branches shared by both defense maps.
	 *
	 * @param npc 死亡的 NPC / dead NPC
	 */
	@Override
	public final void onDie(Npc npc) {
		int npcId = npc.getObjectTemplate().getTemplateId();
		if (npcId == DREDGION_MAIN_MODULE_NPC_ID) {
			despawnNpc(npc);
		} else if (npcId == FIRST_SHIP_MODULE_NPC_ID || npcId == SECOND_SHIP_MODULE_NPC_ID) {
			despawnNpc(npc);
			sendMsgByRace(SHIP_MODULE_DESTROYED_MESSAGE_ID, Race.PC_ALL, ICY_CORE_SPAWN_DELAY_MS);
		} else if (npcId == COMMANDER_ZEDAS_NPC_ID) {
			despawnNpc(npc);
			ThreadPoolManager.getInstance().schedule(() -> instance.doOnAllPlayers(member -> {
				if (member.isOnline()) {
					stopInstance(member);
				}
			}), ZEDAS_STOP_DELAY_MS);
		} else if (npcId == CAPTAIN_JIDEGA_NPC_ID) {
			killNpcs(getNpcs(703398));
			sp(emergencyExitNpcId(), npc.getX(), npc.getY(), npc.getZ(), (byte) 0,
				EMERGENCY_EXIT_SPAWN_DELAY_MS);
		} else if (npcId == FIRST_SHOCK_CANNON_NPC_ID || npcId == SECOND_SHOCK_CANNON_NPC_ID) {
			handleShockCannonDestruction(npc);
		} else if (npcId >= FIRST_MAIN_MODULE_NPC_ID && npcId <= FIRST_MAIN_MODULE_NPC_ID + 2) {
			despawnNpc(npc);
			if (recordMainModuleDestruction()) {
				sendMovie(npc.getAggroList().getMostPlayerDamage());
				completeDredgionDefense();
			}
		} else if (npcId >= FIRST_BARRIER_CORE_NPC_ID && npcId < SECOND_BARRIER_CORE_START_NPC_ID) {
			handleBarrierCore(npc, true, FIRST_ICY_CORE_NPC_IDS[npcId - FIRST_BARRIER_CORE_NPC_ID]);
		} else if (npcId >= SECOND_BARRIER_CORE_START_NPC_ID
				&& npcId < SECOND_BARRIER_CORE_START_NPC_ID + BARRIER_CORE_GROUP_SIZE) {
			handleBarrierCore(npc, false, SECOND_ICY_CORE_NPC_IDS[npcId - SECOND_BARRIER_CORE_START_NPC_ID]);
		} else {
			handleMapSpecificDeath(npc);
		}
	}

	private void handleShockCannonDestruction(Npc npc) {
		despawnNpc(npc);
		surkanaShockCannon++;
		if (surkanaShockCannon == SURKANA_SHOCK_CANNON_COUNT) {
			killNpcs(getNpcs(703399));
			killNpcs(getNpcs(703400));
			killNpcs(getNpcs(220753));
			killNpcs(getNpcs(220754));
			sendMsgByRace(SURKANA_CANNON_DISABLED_MESSAGE_ID, Race.PC_ALL, ICY_CORE_SPAWN_DELAY_MS);
		}
	}

	private void handleBarrierCore(Npc npc, boolean firstGroup, int icyCoreNpcId) {
		despawnNpc(npc);
		applyMagicWardEnergy();
		if (firstGroup) {
			barrierPowerCore1++;
			releaseFirstMainModuleBarrier();
		} else {
			barrierPowerCore2++;
			releaseSecondMainModuleBarrier();
		}
		sendMsgByRace(ACTIVATION_STONE_READY_MESSAGE_ID, Race.PC_ALL, 0);
		sendMsgByRace(MAGIC_WARD_ACTIVATED_MESSAGE_ID, Race.PC_ALL, ICY_CORE_SPAWN_DELAY_MS);
		sp(icyCoreNpcId, npc.getX(), npc.getY(), npc.getZ(), (byte) 0, ICY_CORE_SPAWN_DELAY_MS);
	}

	/**
	 * 处理神殿首领死亡：清除随从与指挥官，广播占领消息并在 15 秒后按表重生。
	 * Handle a temple boss death: remove its escorts and commander, announce the capture and respawn from the
	 * table after fifteen seconds.
	 *
	 * @param boss 死亡的首领 / dead boss
	 * @param messageId 占领消息 / capture message id
	 * @param respawns 重生名单 / respawn entries
	 */
	protected final void handleTempleBossDeath(Npc boss, int messageId, List<RespawnPoint> respawns) {
		despawnNpc(boss);
		for (RespawnPoint entry : respawns) {
			if (entry.npcId != boss.getNpcId()) {
				deleteNpc(entry.npcId);
			}
		}
		sendMsgByRace(messageId, Race.PC_ALL, 0);
		ThreadPoolManager.getInstance().schedule(() -> {
			for (RespawnPoint entry : respawns) {
				spawn(entry.npcId, entry.x, entry.y, entry.z, entry.heading);
			}
		}, TEMPLE_RESPAWN_DELAY_MS);
	}

	/**
	 * 按首领 NPC 查找并处理神殿占领分支。
	 * Find and handle the temple-capture branch for the dead boss.
	 *
	 * @param npc 死亡的 NPC / dead NPC
	 * @param captures 神殿占领表 / temple-capture table
	 */
	protected final void handleTempleCapture(Npc npc, List<TempleCapture> captures) {
		for (TempleCapture capture : captures) {
			if (capture.bossNpcId() == npc.getNpcId()) {
				handleTempleBossDeath(npc, capture.messageId(), capture.respawns());
				return;
			}
		}
	}

	/**
	 * 监督者死亡后按统一延迟刷出对应增援。
	 * Spawn an overseer's reinforcements after the shared delay when the overseer dies.
	 *
	 * @param npc 死亡的监督者 / dead overseer
	 * @param waves 监督者增援表 / overseer reinforcement table
	 */
	protected final void scheduleOverseerReinforcements(Npc npc, List<OverseerWave> waves) {
		for (OverseerWave wave : waves) {
			if (wave.overseerNpcId() == npc.getNpcId()) {
				scheduleInstanceTask(() -> spawnAll(wave.reinforcements()), OVERSEER_REINFORCEMENT_DELAY_MS);
				return;
			}
		}
	}

	/**
	 * 指挥官死亡后按表刷出下属。
	 * Spawn a commander's escorts from the table when the commander dies.
	 *
	 * @param npc 死亡的指挥官 / dead commander
	 * @param escorts 指挥官下属表 / commander escort table
	 */
	protected final void spawnCommanderEscorts(Npc npc, List<CommanderEscort> escorts) {
		for (CommanderEscort escort : escorts) {
			if (escort.commanderNpcId() == npc.getNpcId()) {
				spawnWithDelays(escort.escorts());
				return;
			}
		}
	}

	/**
	 * 按表广播神殿进攻消息并刷出指挥官与旗帜。
	 * Announce the temple assaults and spawn each commander with its flag from the table.
	 *
	 * @param assaults 神殿进攻表 / temple-assault table
	 */
	protected final void announceTempleAssaults(List<TempleAssault> assaults) {
		for (TempleAssault assault : assaults) {
			sendMsgByRace(assault.messageId(), Race.PC_ALL, assault.delayMillis());
			sp(assault.commanderNpcId(), assault.x(), assault.y(), assault.z(), assault.heading(),
				assault.delayMillis());
			sp(COMMANDER_FLAG_NPC_ID, assault.x(), assault.y(), assault.z(), assault.heading(),
				assault.delayMillis());
		}
	}

	/**
	 * 激活炮台发生器并刷出能量核心与沿路炮台。
	 * Activate a turret generator and spawn its power core and path turrets.
	 *
	 * @param npc 被激活的发生器 / activated generator
	 * @param generators 炮台发生器表 / turret-generator table
	 */
	protected final void activateTurretGenerator(Npc npc, List<TurretGeneratorActivation> generators) {
		for (TurretGeneratorActivation generator : generators) {
			if (generator.generatorNpcId() == npc.getNpcId()) {
				spawnWithDelays(generator.spawns());
				return;
			}
		}
	}

	/**
	 * 激活防御战车并用能量源启动充能序列。
	 * Activate a defense chariot and start its charging sequence with one energy source.
	 *
	 * @param player 使用物品的玩家 / player using the item
	 * @param npc 被激活的战车 / activated chariot
	 * @param energyItemId 能量源物品 ID / energy-source item id
	 * @param activations 战车充能表 / chariot activation table
	 */
	protected final void activateDefenseChariot(Player player, Npc npc, int energyItemId,
			List<ChariotActivation> activations) {
		for (ChariotActivation activation : activations) {
			if (activation.chariotNpcId() == npc.getNpcId()) {
				if (player.getInventory().decreaseByItemId(energyItemId, 1)) {
					spawnWithDelays(activation.sequence());
					sendMsgByRace(TURRET_ACTIVATION_MESSAGE_ID, Race.PC_ALL, CHARIOT_CHARGE_COMPLETE_DELAY_MS);
				} else {
					sendNoEnergySource(player);
				}
				return;
			}
		}
	}

	/**
	 * 使用可操控炮塔并施加防御炮塔技能。
	 * Board a defense turret and apply its skill.
	 *
	 * @param player 使用炮塔的玩家 / player boarding the turret
	 * @param npc 可操控炮塔 / boardable turret
	 */
	protected final void boardDefenseTurret(Player player, Npc npc) {
		despawnNpc(npc);
		SkillEngine.getInstance().getSkill(npc, TURRET_SKILL_ID, 1, player).useNoAnimationSkill();
	}

	/**
	 * 消耗风隙通行证并将玩家传送到战舰入口。
	 * Consume a wind-gap pass and teleport the player to the Dredgion entrance.
	 *
	 * @param player 玩家 / player
	 * @param passItemId 通行证物品 ID / pass item id
	 * @param x 目标 X 坐标 / target X coordinate
	 * @param y 目标 Y 坐标 / target Y coordinate
	 */
	protected final void handleDredgionFissure(Player player, int passItemId, float x, float y) {
		if (player.getInventory().decreaseByItemId(passItemId, 1)) {
			teleportToDredgion(player, x, y);
			sendMsgByRace(FISSURE_ACTIVATED_MESSAGE_ID, Race.PC_ALL, FISSURE_ACTIVATION_MESSAGE_DELAY_MS);
		} else {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(WIND_GAP_PASS_REQUIRED_MESSAGE_ID));
		}
	}

	/**
	 * 消耗战俘营钥匙并移除战俘营障碍。
	 * Consume a prison-camp key and remove the prison-camp obstacle.
	 *
	 * @param player 玩家 / player
	 * @param npc 战俘营障碍 / prison-camp obstacle
	 * @param keyItemId 钥匙物品 ID / key item id
	 */
	protected final void handlePrisonCamp(Player player, Npc npc, int keyItemId) {
		if (player.getInventory().decreaseByItemId(keyItemId, 1)) {
			despawnNpc(npc);
		} else {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(PRISON_CAMP_KEY_REQUIRED_MESSAGE_ID));
		}
	}

	private void sendNoEnergySource(Player player) {
		PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(NO_ENERGY_SOURCE_MESSAGE_ID));
	}

	/**
	 * 立即按表刷出全部 NPC。
	 * Spawn every NPC in the table immediately.
	 *
	 * @param spawns 刷怪点 / spawn points
	 */
	protected final void spawnAll(List<RespawnPoint> spawns) {
		for (RespawnPoint spawn : spawns) {
			spawn(spawn.npcId(), spawn.x(), spawn.y(), spawn.z(), spawn.heading());
		}
	}

	/**
	 * 按每项自带的延迟刷出 NPC。
	 * Spawn each NPC with its own delay.
	 *
	 * @param spawns 带延迟的刷怪点 / timed spawn points
	 */
	protected final void spawnWithDelays(List<TimedSpawn> spawns) {
		for (TimedSpawn spawn : spawns) {
			sp(spawn.npcId(), spawn.x(), spawn.y(), spawn.z(), spawn.heading(),
				spawn.entityId(), spawn.delayMillis(), 0, null);
		}
	}

	/**
	 * 登记可随副本销毁而取消的延迟任务。
	 * Register a delayed task that is cancelled when the instance is destroyed.
	 *
	 * @param task 延迟任务 / delayed task
	 * @param delayMillis 延迟毫秒 / delay in milliseconds
	 */
	protected final void scheduleDefenseTask(Runnable task, long delayMillis) {
		trackScheduledTask(ThreadPoolManager.getInstance().schedule(task, delayMillis));
	}

	/**
	 * 神殿首领重生条目。
	 * Temple-boss respawn entry.
	 * @param npcId NPC 模板 / NPC template
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param heading 朝向 / heading
	 */
	protected record RespawnPoint(int npcId, float x, float y, float z, byte heading) {
	}

	/**
	 * 带实体 ID 和延迟的刷怪点。
	 * Spawn point with an optional entity id and delay.
	 *
	 * @param npcId NPC 模板 / NPC template
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param heading 朝向 / heading
	 * @param entityId 实体 ID，零表示不绑定 / entity id, zero for unbound
	 * @param delayMillis 延迟毫秒 / delay in milliseconds
	 */
	protected record TimedSpawn(int npcId, float x, float y, float z, byte heading, int entityId,
			int delayMillis) {
		protected TimedSpawn(int npcId, float x, float y, float z, byte heading, int delayMillis) {
			this(npcId, x, y, z, heading, 0, delayMillis);
		}

		protected TimedSpawn(int npcId, float x, float y, float z, byte heading) {
			this(npcId, x, y, z, heading, 0, 0);
		}
	}

	/**
	 * 监督者及其死亡增援。
	 * An overseer and its death reinforcements.
	 *
	 * @param overseerNpcId 监督者 NPC / overseer NPC
	 * @param reinforcements 增援点位 / reinforcement points
	 */
	protected record OverseerWave(int overseerNpcId, List<RespawnPoint> reinforcements) {
	}

	/**
	 * 指挥官及其下属。
	 * A commander and its escorts.
	 *
	 * @param commanderNpcId 指挥官 NPC / commander NPC
	 * @param escorts 下属点位 / escort points
	 */
	protected record CommanderEscort(int commanderNpcId, List<TimedSpawn> escorts) {
	}

	/**
	 * 神殿首领、占领消息与重生名单。
	 * A temple boss, its capture message and respawn list.
	 *
	 * @param bossNpcId 首领 NPC / boss NPC
	 * @param messageId 占领消息 / capture message
	 * @param respawns 重生名单 / respawn entries
	 */
	protected record TempleCapture(int bossNpcId, int messageId, List<RespawnPoint> respawns) {
	}

	/**
	 * 神殿进攻消息、指挥官与旗帜位置。
	 * A temple-assault message with its commander and flag position.
	 *
	 * @param messageId 进攻消息 / assault message
	 * @param commanderNpcId 指挥官 NPC / commander NPC
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param heading 朝向 / heading
	 * @param delayMillis 延迟毫秒 / delay in milliseconds
	 */
	protected record TempleAssault(int messageId, int commanderNpcId, float x, float y, float z, byte heading,
			int delayMillis) {
	}

	/**
	 * 炮台发生器及其充能刷怪序列。
	 * A turret generator and its charging spawn sequence.
	 *
	 * @param generatorNpcId 发生器 NPC / generator NPC
	 * @param spawns 充能刷怪序列 / charging spawn sequence
	 */
	protected record TurretGeneratorActivation(int generatorNpcId, List<TimedSpawn> spawns) {
	}

	/**
	 * 防御战车及其充能刷怪序列。
	 * A defense chariot and its charging spawn sequence.
	 *
	 * @param chariotNpcId 战车 NPC / chariot NPC
	 * @param sequence 充能刷怪序列 / charging spawn sequence
	 */
	protected record ChariotActivation(int chariotNpcId, List<TimedSpawn> sequence) {
	}

	/**
	 * 广播战舰摧毁结果，并在延迟后结算防御战。
	 * Broadcast the Dredgion destruction and settle the defense after a delay.
	 */
	protected final void completeDredgionDefense() {
		sendMsgByRace(ALL_MAIN_MODULES_DESTROYED_MESSAGE_ID, Race.PC_ALL, 0);
		ThreadPoolManager.getInstance().schedule(() -> instance.doOnAllPlayers(member -> {
			if (member.isOnline()) {
				stopInstance(member);
			}
		}), DEFENSE_COMPLETION_DELAY_MS);
	}

	/**
	 * 将玩家传送到战舰入口。
	 * Teleport a player to the Dredgion entrance.
	 *
	 * @param player 玩家 / player
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 */
	protected final void teleportToDredgion(Player player, float x, float y) {
		TeleportService2.teleportTo(player, mapId, instanceId, x, y, DREDGION_ENTRANCE_Z,
			DREDGION_ENTRANCE_HEADING);
	}

	/**
	 * 玩家从该副本登出时移除增益并送回副本出口。
	 * Remove buffs and move the player to the instance exit on logout.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public final void onPlayerLogOut(Player player) {
		removeDredgionEffects(player);
		TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
	}

	/**
	 * 玩家请求退出副本时移除增益并送回副本出口。
	 * Remove buffs and move the player to the instance exit on exit request.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public final void onExitInstance(Player player) {
		removeDredgionEffects(player);
		TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
	}

	/**
	 * 玩家离开副本时移除增益并广播离场消息。
	 * Remove buffs and announce the departure when a player leaves the instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public final void onLeaveInstance(Player player) {
		removeDredgionEffects(player);
		PacketSendUtility.sendPacket(player,
			new SM_SYSTEM_MESSAGE(LEAVE_BATTLE_MESSAGE_ID, player.getName()));
	}

	private void removeDredgionEffects(Player player) {
		PlayerEffectController effectController = player.getEffectController();
		effectController.removeEffect(TURRET_SKILL_ID);
		effectController.removeEffect(SECOND_TURRET_SKILL_ID);
	}

	/**
	 * 首次播放地图专属的战舰摧毁动画。
	 * Play the map-specific Dredgion destruction cutscene once.
	 *
	 * @param player 玩家 / player
	 */
	protected final void sendMovie(Player player) {
		if (player == null) {
			return;
		}
		int movieId = destructionMovieId();
		if (!playedMovies.contains(movieId)) {
			playedMovies.add(movieId);
			PacketSendUtility.sendPacket(player, new SM_PLAY_MOVIE(0, movieId));
		}
	}

	/**
	 * 处理玩家死亡界面与死亡动作广播。
	 * Handle the player death window and death-emotion broadcast.
	 *
	 * @param player 玩家 / player
	 * @param lastAttacker 最后攻击者 / last attacker
	 * @return 是否已处理 / whether the death was handled
	 */
	@Override
	public final boolean onDie(final Player player, Creature lastAttacker) {
		PacketSendUtility.broadcastPacket(player,
			new SM_EMOTION(player, EmotionType.DIE, 0,
				player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()),
			true);
		PacketSendUtility.sendPacket(player,
			new SM_DIE(player.haveSelfRezEffect(), player.haveSelfRezItem(), 0, PLAYER_DEATH_WINDOW));
		return true;
	}
}
