package com.aionemu.gameserver.spawnengine;

import com.aionemu.boot.i18n.I18n;
import com.aionemu.gameserver.ai.RetailConditionSpawnEngine;
import com.aionemu.gameserver.ai.RetailNpcPartyEngine;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.configs.administration.DeveloperConfig;
import com.aionemu.gameserver.controllers.StaticObjectController;
import com.aionemu.gameserver.dataholders.DataManager;
import com.aionemu.gameserver.model.NpcType;
import com.aionemu.gameserver.model.actions.NpcActions;
import com.aionemu.gameserver.model.gameobjects.Gatherable;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticObject;
import com.aionemu.gameserver.model.gameobjects.VisibleObject;
import com.aionemu.gameserver.model.siege.SiegeModType;
import com.aionemu.gameserver.model.siege.SiegeRace;
import com.aionemu.gameserver.model.templates.VisibleObjectTemplate;
import com.aionemu.gameserver.model.templates.npc.NpcTemplate;
import com.aionemu.gameserver.model.templates.spawns.SpawnGroup2;
import com.aionemu.gameserver.model.templates.spawns.SpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.agentspawns.AgentSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.anohaspawns.AnohaSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.basespawns.BaseSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.beritraspawns.BeritraSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.conquestspawns.ConquestSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.dynamicriftspawns.DynamicRiftSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.idiandepthsspawns.IdianDepthsSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.instanceriftspawns.InstanceRiftSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.iuspawns.IuSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.landingspawns.LandingSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.landingspecialspawns.LandingSpecialSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.moltenusspawns.MoltenusSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.nightmarecircusspawns.NightmareCircusSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.outpostspawns.OutpostSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.riftspawns.RiftSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.rvrspawns.RvrSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.siegespawns.SiegeSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.svsspawns.SvsSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.towerofeternityspawns.TowerOfEternitySpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.vortexspawns.VortexSpawnTemplate;
import com.aionemu.gameserver.model.templates.spawns.zorshivdredgionspawns.ZorshivDredgionSpawnTemplate;
import com.aionemu.gameserver.model.templates.world.WorldMapTemplate;
import com.aionemu.gameserver.services.HousingService;
import com.aionemu.gameserver.services.rift.RiftManager;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.utils.idfactory.IDFactory;
import com.aionemu.gameserver.world.World;
import com.aionemu.gameserver.world.WorldMap;
import com.aionemu.gameserver.world.WorldMapInstance;
import com.aionemu.gameserver.world.geo.GeoService;
import com.aionemu.gameserver.world.geo.path.PathService;
import com.aionemu.gameserver.world.knownlist.PlayerAwareKnownList;
import com.aionemu.gameserver.world.knownlist.Visitor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * NPC 刷怪引擎入口：按模板创建可见对象并刷入世界。
 * NPC spawn engine entry: creates visible objects from templates and brings them into the world.
 * <p>
 * 当前实现为临时方案，后续可能替换。
 * Current implementation is temporal and may be replaced.
 *
 * @author Luno
 * @author ATracer
 * @author Source
 * @author Wakizashi
 * @author xTz
 * @author nrg
 */
@Slf4j
public class SpawnEngine {

	/**
	 * geo 兜底与数据 Z 偏差超过该值（米）时记录 WARN。 / Warn when the geo fallback deviates from the authored Z by more than this many meters.
	 */
	private static final float GEO_FALLBACK_WARN_DELTA = 10.0f;

	/**
	 * 地形贴合容差（米）：地形高度图与作者 Z 贴合时直接采用地形。
	 * Tolerance (m) for accepting the terrain heightmap as the authored standing ground.
	 */
	private static final float AUTHORED_TERRAIN_DELTA = 1.0f;

	/**
	 * 碰撞面贴合容差（米）：作者 Z 与物理碰撞面的最大允许偏差。
	 * Tolerance (m) for accepting a physical collision surface as the authored standing ground.
	 */
	private static final float AUTHORED_SURFACE_DELTA = 2.0f;

	/**
	 * 已告警的 (worldId, npcId) 与上限，避免同一模板在启动期刷屏。 / Warned (worldId, npcId) pairs and their cap, to avoid startup log flooding.
	 */
	private static final Set<Long> GEO_FALLBACK_WARNED = ConcurrentHashMap.newKeySet();
	private static final int GEO_FALLBACK_WARN_CAP = 2048;

	/**
	 * 根据刷怪模板创建并刷出 VisibleObject。
	 * Creates and spawns a VisibleObject from the given spawn template.
	 *
	 * @param spawn         刷怪模板 / spawn template
	 * @param instanceIndex 实例索引 / instance index
	 * @return 已创建并刷出的可见对象 / created and spawned visible object
	 */
	public static VisibleObject spawnObject(SpawnTemplate spawn, int instanceIndex) {
		final VisibleObject visObj = getSpawnedObject(spawn, instanceIndex);
		if (spawn.isEventSpawn()) {
			spawn.getEventTemplate().addSpawnedObject(visObj);
		}
		spawn.setVisibleObject(visObj);
		spawn.addVisibleObject(visObj);
		return visObj;
	}

	/**
	 * 短暂刷出 NPC 后立即移除，让客户端观察对应场景效果。
	 * Spawns an NPC briefly and removes it immediately so the client observes the scene effect.
	 *
	 * @param worldId 世界 ID / world id
	 * @param instanceId 副本实例 ID / instance id
	 * @param npcId NPC 模板 ID / NPC template id
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param heading 朝向 / heading
	 */
	public static void spawnTransientNpc(int worldId, int instanceId, int npcId, float x, float y, float z,
		byte heading) {
		Npc npc = (Npc) spawnObject(addNewSingleTimeSpawn(worldId, npcId, x, y, z, heading), instanceId);
		NpcActions.delete(npc);
	}

	/**
	 * 按模板类型分派到具体刷怪实现。
	 * Dispatches to a concrete spawner by template type.
	 *
	 * @param spawn         刷怪模板 / spawn template
	 * @param instanceIndex 实例索引 / instance index
	 * @return 刷出的可见对象 / spawned visible object
	 */
	private static VisibleObject getSpawnedObject(SpawnTemplate spawn, int instanceIndex) {
		int objectId = spawn.getNpcId();
		if (objectId > 400000 && objectId < 499999) {
			return VisibleObjectSpawner.spawnGatherable(spawn, instanceIndex);
		} else if (spawn instanceof SiegeSpawnTemplate) {
			return VisibleObjectSpawner.spawnSiegeNpc((SiegeSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof BaseSpawnTemplate) {
			return VisibleObjectSpawner.spawnBaseNpc((BaseSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof OutpostSpawnTemplate) {
			return VisibleObjectSpawner.spawnOutpostNpc((OutpostSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof RiftSpawnTemplate) {
			return VisibleObjectSpawner.spawnRiftNpc((RiftSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof VortexSpawnTemplate) {
			return VisibleObjectSpawner.spawnInvasionNpc((VortexSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof BeritraSpawnTemplate) {
			return VisibleObjectSpawner.spawnBeritraNpc((BeritraSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof AgentSpawnTemplate) {
			return VisibleObjectSpawner.spawnAgentNpc((AgentSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof AnohaSpawnTemplate) {
			return VisibleObjectSpawner.spawnAnohaNpc((AnohaSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof ConquestSpawnTemplate) {
			return VisibleObjectSpawner.spawnConquestNpc((ConquestSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof SvsSpawnTemplate) {
			return VisibleObjectSpawner.spawnSvsNpc((SvsSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof RvrSpawnTemplate) {
			return VisibleObjectSpawner.spawnRvrNpc((RvrSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof IuSpawnTemplate) {
			return VisibleObjectSpawner.spawnIuNpc((IuSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof MoltenusSpawnTemplate) {
			return VisibleObjectSpawner.spawnMoltenusNpc((MoltenusSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof DynamicRiftSpawnTemplate) {
			return VisibleObjectSpawner.spawnDynamicRiftNpc((DynamicRiftSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof InstanceRiftSpawnTemplate) {
			return VisibleObjectSpawner.spawnInstanceRiftNpc((InstanceRiftSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof NightmareCircusSpawnTemplate) {
			return VisibleObjectSpawner.spawnNightmareCircusNpc((NightmareCircusSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof IdianDepthsSpawnTemplate) {
			return VisibleObjectSpawner.spawnIdianDepthsNpc((IdianDepthsSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof ZorshivDredgionSpawnTemplate) {
			return VisibleObjectSpawner.spawnZorshivDredgionNpc((ZorshivDredgionSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof LandingSpawnTemplate) {
			return VisibleObjectSpawner.spawnLandingNpc((LandingSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof LandingSpecialSpawnTemplate) {
			return VisibleObjectSpawner.spawnLandingSpecialNpc((LandingSpecialSpawnTemplate) spawn, instanceIndex);
		} else if (spawn instanceof TowerOfEternitySpawnTemplate) {
			return VisibleObjectSpawner.spawnTowerOfEternityNpc((TowerOfEternitySpawnTemplate) spawn, instanceIndex);
		} else {
			return VisibleObjectSpawner.spawnNpc(spawn, instanceIndex);
		}
	}

	/**
	 * 创建基础刷怪模板（无重生、无主人）。
	 * Creates a basic spawn template (no respawn, no master).
	 *
	 * @param worldId 世界 ID / world id
	 * @param npcId   NPC 模板 ID / npc template id
	 * @param x       X 坐标 / X
	 * @param y       Y 坐标 / Y
	 * @param z       Z 坐标 / Z
	 * @param heading 朝向 / heading
	 * @return 刷怪模板 / spawn template
	 */
	static SpawnTemplate createSpawnTemplate(int worldId, int npcId, float x, float y, float z, byte heading) {
		return new SpawnTemplate(new SpawnGroup2(worldId, npcId), x, y, z, heading, 0, null, 0, 0);
	}

	/**
	 * 创建带创建者与主人名的刷怪模板（如代码侧攻城刷怪）。
	 * Creates a spawn template with creator and master name (e.g. code-side siege spawns).
	 *
	 * @param worldId    世界 ID / world id
	 * @param npcId      NPC 模板 ID / npc template id
	 * @param x          X 坐标 / X
	 * @param y          Y 坐标 / Y
	 * @param z          Z 坐标 / Z
	 * @param heading    朝向 / heading
	 * @param creatorId  创建者 ID / creator id
	 * @param masterName 主人名 / master name
	 * @return 刷怪模板 / spawn template
	 */
	static SpawnTemplate createSpawnTemplate(int worldId, int npcId, float x, float y, float z, byte heading,
											 int creatorId, String masterName) {
		SpawnTemplate template = createSpawnTemplate(worldId, npcId, x, y, z, heading);
		template.setCreatorId(creatorId);
		template.setMasterName(masterName);
		return template;
	}

	/**
	 * 添加攻城刷怪模板（非 static_data，如 CustomBalaurAssault）。
	 * Adds a siege spawn template from code rather than static_data (e.g. CustomBalaurAssault).
	 *
	 * @param worldId 世界 ID / world id
	 * @param npcId   NPC 模板 ID / npc template id
	 * @param siegeId 攻城 ID / siege id
	 * @param race    攻城种族 / siege race
	 * @param mod     攻城模式类型 / siege mod type
	 * @param x       X 坐标 / X
	 * @param y       Y 坐标 / Y
	 * @param z       Z 坐标 / Z
	 * @param heading 朝向 / heading
	 * @return 攻城刷怪模板 / siege spawn template
	 */
	public static SiegeSpawnTemplate addNewSiegeSpawn(int worldId, int npcId, int siegeId, SiegeRace race,
													  SiegeModType mod, float x, float y, float z, byte heading) {
		SiegeSpawnTemplate spawnTemplate = new SiegeSpawnTemplate(new SpawnGroup2(worldId, npcId), x, y, z, heading, 0,
			null, 0, 0);
		spawnTemplate.setSiegeId(siegeId);
		spawnTemplate.setSiegeRace(race);
		spawnTemplate.setSiegeModType(mod);
		return spawnTemplate;
	}

	/**
	 * 添加可配置重生时间的刷怪模板；死亡后是否删除由 respawnTime 决定。
	 * Adds a spawn template with configurable respawn; death cleanup depends on respawnTime.
	 * <p>
	 * 通过本方法创建的刷怪不会被 //save_spawn 持久化。
	 * Spawns created this way are not saved by //save_spawn.
	 *
	 * @param worldId     世界 ID / world id
	 * @param npcId       NPC 模板 ID / npc template id
	 * @param x           X 坐标 / X
	 * @param y           Y 坐标 / Y
	 * @param z           Z 坐标 / Z
	 * @param heading     朝向 / heading
	 * @param respawnTime 重生时间（秒，0 表示不重生） / respawn time in seconds (0 = no respawn)
	 * @return 刷怪模板 / spawn template
	 */
	public static SpawnTemplate addNewSpawn(int worldId, int npcId, float x, float y, float z, byte heading,
											int respawnTime) {
		SpawnTemplate spawnTemplate = createSpawnTemplate(worldId, npcId, x, y, z, heading);
		spawnTemplate.setRespawnTime(respawnTime);
		return spawnTemplate;
	}

	/**
	 * 创建一次性、无重生的刷怪模板。
	 * Creates a non-permanent spawn template with no respawn.
	 *
	 * @param worldId 世界 ID / world id
	 * @param npcId   NPC 模板 ID / npc template id
	 * @param x       X 坐标 / X
	 * @param y       Y 坐标 / Y
	 * @param z       Z 坐标 / Z
	 * @param heading 朝向 / heading
	 * @return 刷怪模板 / spawn template
	 */
	public static SpawnTemplate addNewSingleTimeSpawn(int worldId, int npcId, float x, float y, float z, byte heading) {
		return addNewSpawn(worldId, npcId, x, y, z, heading, 0);
	}

	/**
	 * 创建带创建者与主人名的一次性刷怪模板。
	 * Creates a single-time spawn template with creator and master name.
	 *
	 * @param worldId    世界 ID / world id
	 * @param npcId      NPC 模板 ID / npc template id
	 * @param x          X 坐标 / X
	 * @param y          Y 坐标 / Y
	 * @param z          Z 坐标 / Z
	 * @param heading    朝向 / heading
	 * @param creatorId  创建者 ID / creator id
	 * @param masterName 主人名 / master name
	 * @return 刷怪模板 / spawn template
	 */
	public static SpawnTemplate addNewSingleTimeSpawn(int worldId, int npcId, float x, float y, float z, byte heading,
													  int creatorId, String masterName) {
		SpawnTemplate template = addNewSpawn(worldId, npcId, x, y, z, heading, 0);
		template.setCreatorId(creatorId);
		template.setMasterName(masterName);
		return template;
	}

	/**
	 * 将可见对象按刷怪模板坐标刷入指定实例。
	 * Brings a visible object into the world using spawn template coordinates.
	 *
	 * @param visibleObject 可见对象 / the visible object
	 * @param spawn         刷怪模板 / spawn template
	 * @param instanceIndex 实例索引 / instance index
	 */
	static void bringIntoWorld(VisibleObject visibleObject, SpawnTemplate spawn, int instanceIndex) {
		float z = spawn.isResolveZ() ? SpawnSurfaceResolver.resolve(spawn, instanceIndex)
			: projectedSpawnZ(visibleObject, spawn, npc -> PathService.getInstance()
			.projectGroundPoint(npc, spawn.getX(), spawn.getY(), spawn.getZ()));
		bringIntoWorld(visibleObject, spawn.getWorldId(), instanceIndex, spawn.getX(), spawn.getY(), z,
			spawn.getHeading());
	}

	static float projectedSpawnZ(VisibleObject visibleObject, SpawnTemplate spawn, Function<Npc, float[]> projector) {
		return projectedSpawnZ(visibleObject, spawn, projector, npc ->
			GeoService.getInstance().getTerrainZ(npc.getWorldId(), spawn.getX(), spawn.getY()), npc ->
			GeoService.getInstance().projectGroundZ(spawn.getWorldId(), spawn.getX(), spawn.getY(),
				spawn.getZ(), npc.getInstanceId()));
	}

	static float projectedSpawnZ(VisibleObject visibleObject, SpawnTemplate spawn, Function<Npc, float[]> projector,
								 Function<Npc, Float> terrainHeight) {
		return projectedSpawnZ(visibleObject, spawn, projector, terrainHeight, ignored -> Float.NaN);
	}

	/**
	 * 解析刷点出生 Z：按可行走地面、地形高度、碰撞面、作者高度依次兜底。
	 * Resolves the spawn Z: walkable PATH ground, terrain height, collision surface, authored Z.
	 * <p>
	 * 地形高度图不包含岩石、建筑、桥面等道具网格，因此当作者 Z 明显高于地形、
	 * 却有 geo 碰撞面与作者 Z 贴合时，采用的是该碰撞面而不是地形。
	 * The terrain heightmap excludes prop meshes (rocks, buildings, bridges), so a geo collision
	 * surface matching the authored Z wins over the terrain fallback.
	 *
	 * @param visibleObject 可见对象 / visible object
	 * @param spawn         刷怪模板 / spawn template
	 * @param projector     PATH 地面投影 / PATH ground projector
	 * @param terrainHeight 地形高度采样 / terrain height sampler
	 * @param geoGround     geo 碰撞面采样 / geo collision surface sampler
	 * @return 出生 Z / spawn Z
	 */
	static float projectedSpawnZ(VisibleObject visibleObject, SpawnTemplate spawn, Function<Npc, float[]> projector,
								 Function<Npc, Float> terrainHeight, Function<Npc, Float> geoGround) {
		// 零移速交互物可能使用水面或摆件高度，必须保留静态数据中的 Z。 / Immobile objects may use authored water/prop height.
		if (!(visibleObject instanceof Npc npc) || spawn.canFly()
			|| !(npc.getAi2() instanceof NpcAI2 ai) || !ai.isMoveSupported()) {
			return spawn.getZ();
		}
		float[] point = projector.apply(npc);
		if (point != null) {
			return point[2];
		}
		float authoredZ = spawn.getZ();
		// PATH 节点容差外的出生点（如出生 Z 悬空于树冠上方）：用地形高度兜底，避免出生即悬空
		float terrainZ = terrainHeight.apply(npc);
		if (!Float.isNaN(terrainZ)) {
			if (Math.abs(terrainZ - authoredZ) <= AUTHORED_TERRAIN_DELTA) {
				return terrainZ;
			}
			// 作者 Z 明显高于地形，如 geo 碰撞面与作者 Z 贴合，说明 NPC 站在地形高度图不含的
			// 网格面上（岩石/建筑/桥面/机关）；此时地形兜底会把出生点压到下层地面，改用该面。
			// When the authored Z clearly sits above the terrain yet a geo surface matches it, the NPC
			// stands on a mesh the heightmap lacks; that surface must win over the terrain fallback.
			float surfaceZ = geoGround.apply(npc);
			if (Float.isFinite(surfaceZ) && Math.abs(surfaceZ - authoredZ) <= AUTHORED_SURFACE_DELTA) {
				return surfaceZ;
			}
			return terrainZ;
		}
		// 非攻击对象（要塞护盾/发生器、机关、传送门等）的高度是数据作者摆放的，
		// geo 兜底会把它们压到下层地面，因此保留作者高度。
		// Non-attackable objects (siege shields, traps, portals) keep their authored height:
		// the geo fallback would drag them down to a lower surface.
		if (keepsAuthoredZ(npc)) {
			return authoredZ;
		}
		// 无地形图的 world（TERRAIN_DISABLED_MAPS 或缺少 PNG）再退一步用 geo 碰撞面兜底，
		// 否则只能退回 XML 的 z，出生即可能悬空。 / Terrain-less maps fall back to the geo surface.
		float geoZ = geoGround.apply(npc);
		if (!Float.isFinite(geoZ)) {
			return authoredZ;
		}
		float delta = Math.abs(geoZ - authoredZ);
		long warnKey = ((long) spawn.getWorldId() << 32) | (spawn.getNpcId() & 0xFFFFFFFFL);
		if (delta > GEO_FALLBACK_WARN_DELTA && GEO_FALLBACK_WARNED.size() < GEO_FALLBACK_WARN_CAP
			&& GEO_FALLBACK_WARNED.add(warnKey)) {
			log.warn(I18n.get("log.4e874ec198eb", spawn.getWorldId(), spawn.getNpcId(), npc.getObjectId(),
				spawn.getX(), spawn.getY(), spawn.getZ(), geoZ, Math.round(delta * 100f) / 100f));
		}
		return geoZ;
	}

	/**
	 * 判断是否为作者摆放的非生物对象（NON_ATTACKABLE / UNKNOWN），这类对象不参与 geo 贴地兜底。
	 * Returns whether the NPC is an authored non-creature object (NON_ATTACKABLE / UNKNOWN), which must keep
	 * its authored Z instead of being snapped to the geo surface.
	 *
	 * @param npc NPC / npc
	 * @return 保留作者高度时为 true / true when the authored Z must be kept
	 */
	static boolean keepsAuthoredZ(Npc npc) {
		NpcTemplate template = npc.getObjectTemplate();
		if (template == null) {
			return false;
		}
		NpcType type = template.getNpcType();
		return type == NpcType.NON_ATTACKABLE || type == NpcType.UNKNOWN;
	}

	/**
	 * 将可见对象登记、定位并刷入世界；目标实例已注销（副本销毁竞态）时放弃生成并记警告。
	 * Stores, positions and spawns a visible object into the world; when the target instance is already
	 * unregistered (instance-teardown race) the spawn is abandoned with a warning.
	 *
	 * @param visibleObject 可见对象 / the visible object
	 * @param worldId       世界 ID / world id
	 * @param instanceIndex 实例索引 / instance index
	 * @param x             X 坐标 / X
	 * @param y             Y 坐标 / Y
	 * @param z             Z 坐标 / Z
	 * @param h             朝向 / heading
	 */
	public static void bringIntoWorld(VisibleObject visibleObject, int worldId, int instanceIndex, float x, float y,
									  float z, byte h) {
		World world = World.getInstance();
		// 目标实例可能已在副本销毁流程中注销：destroyInstance 先 removeWorldMapInstance 再逐个删除场内对象，
		// 期间 AI 的 despawn 链仍会执行 spawn 动作（AI 路径不在实例处理器的 isInstanceDestroyed 护栏内）；
		// 此时 setPosition 会静默失败、mapRegion 保持 null，继续 spawn 必然在 onBeforeSpawn 处 NPE，
		// 并在 World 注册表里残留未生成的幽灵对象。
		// The target instance may already be unregistered during instance teardown: destroyInstance removes it
		// before deleting its objects, while AI despawn chains can still execute spawn actions (the AI path is
		// outside the instance handler's isInstanceDestroyed guard). setPosition would then silently leave
		// mapRegion null, and spawning would NPE in onBeforeSpawn while leaving an unborn ghost object
		// registered in World.
		// 地图未注册（如单测的极简 World、启动早期）不构成销毁竞态，必须走原有 spawn 路径；
		// getWorldMap 对未注册 id 会抛 NPE/越界，故仅当「地图在册而实例已注销」才判定为竞态并放弃。
		// An unregistered map (minimal test World, early boot) is not a teardown race and must keep the
		// legacy spawn path; getWorldMap throws on unknown ids, so only "map registered but instance gone"
		// counts as the teardown race.
		if (isInstanceGone(world, worldId, instanceIndex)) {
			VisibleObjectTemplate objectTemplate = visibleObject.getObjectTemplate();
			int objectTemplateId = objectTemplate == null ? visibleObject.getObjectId() : objectTemplate.getTemplateId();
			log.warn(I18n.get("log.3e552d08a3b9", objectTemplateId, worldId, instanceIndex));
			return;
		}
		world.storeObject(visibleObject);
		world.setPosition(visibleObject, worldId, instanceIndex, x, y, z, h);
		world.spawn(visibleObject);
	}

	/**
	 * 仅当地图已在注册表中而目标实例已被注销时为 true；注册表本身不可解析（极简 World/启动早期）时放行为 false。
	 * True only when the map IS registered but the instance was torn down; fail-open (false) when the map
	 * registry itself cannot resolve the id (minimal test worlds, early boot).
	 */
	private static boolean isInstanceGone(World world, int worldId, int instanceIndex) {
		try {
			return world.getWorldMap(worldId).getWorldMapInstanceById(instanceIndex) == null;
		} catch (RuntimeException mapNotResolvable) {
			return false;
		}
	}

	/**
	 * 将已有位置的可见对象登记并刷入世界。
	 * Stores and spawns a visible object that already has a position.
	 *
	 * @param visibleObject 可见对象 / the visible object
	 * @throws IllegalArgumentException 位置为空时 / when position is null
	 */
	public static void bringIntoWorld(VisibleObject visibleObject) {
		if (visibleObject.getPosition() == null)
			throw new IllegalArgumentException("Position is null");
		World world = World.getInstance();
		world.storeObject(visibleObject);
		world.spawn(visibleObject);
	}

	/**
	 * 从模板刷出所有非副本世界的 NPC。
	 * Spawns all NPCs from templates for non-instance world maps.
	 * <p>
	 * 各地图的生成相互独立且共享状态均有并发保护（IDFactory、World 容器、
	 * TemporarySpawnEngine、WalkerFormationsCache、门状态等，见各实现），因此按地图
	 * 并行执行；全部地图完成后统一清理模板并打印统计。任一地图失败时等待其余地图
	 * 收尾后再抛出，避免留下半初始化世界。
	 * Per-map generation is independent and all shared state is concurrently protected
	 * (IDFactory, World containers, TemporarySpawnEngine, WalkerFormationsCache, door
	 * state, etc., see each implementation), so maps spawn in parallel; template cleanup
	 * and stats run after all maps finish. On failure, await the remaining maps before
	 * throwing so the world is not left half-initialized.
	 */
	public static void spawnAll() {
		if (!DeveloperConfig.SPAWN_ENABLE) {
			log.debug(I18n.get("log.6bd421074785"));
			return;
		}
		List<WorldMapTemplate> worldTemplates = new ArrayList<>();
		for (WorldMapTemplate worldMapTemplate : DataManager.WORLD_MAPS_DATA) {
			if (!worldMapTemplate.isInstance()) {
				worldTemplates.add(worldMapTemplate);
			}
		}
		java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newFixedThreadPool(
			Math.min(worldTemplates.size(), Runtime.getRuntime().availableProcessors()), runnable -> {
				Thread thread = new Thread(runnable, "world-spawner");
				thread.setDaemon(true);
				return thread;
			});
		try {
			List<CompletableFuture<Void>> futures = new ArrayList<>(worldTemplates.size());
			for (WorldMapTemplate worldMapTemplate : worldTemplates) {
				futures.add(CompletableFuture.runAsync(
					() -> spawnBasedOnTemplate(worldMapTemplate), executor));
			}
			CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
		} catch (CompletionException e) {
			Throwable cause = e.getCause();
			if (cause instanceof RuntimeException runtimeException) {
				throw runtimeException;
			}
			if (cause instanceof Error error) {
				throw error;
			}
			throw e;
		} finally {
			executor.shutdown();
		}
		DataManager.SPAWNS_DATA2.clearTemplates();
		printWorldSpawnStats();
	}

	/**
	 * 刷出指定世界地图（非副本）的全部刷怪。
	 * Spawns all objects for the given non-instance world map.
	 *
	 * @param worldId 世界 ID / world id
	 */
	public static void spawnWorldMap(int worldId) {
		WorldMapTemplate template = DataManager.WORLD_MAPS_DATA.getTemplate(worldId);
		if (template != null && !template.isInstance()) {
			spawnBasedOnTemplate(template);
		}
	}

	/**
	 * 按世界模板刷出所有双子实例。
	 * Spawns all twin instances defined by the world map template.
	 *
	 * @param worldMapTemplate 世界地图模板 / world map template
	 */
	private static void spawnBasedOnTemplate(WorldMapTemplate worldMapTemplate) {
		int maxTwin = worldMapTemplate.getTwinCount();
		final int mapId = worldMapTemplate.getMapId();
		int numberToSpawn = maxTwin > 0 ? maxTwin : 1;

		for (int instanceId = 1; instanceId <= numberToSpawn; instanceId++) {
			spawnInstance(mapId, instanceId, 0);
		}
	}

	/**
	 * 刷出指定世界实例（难度 0）。
	 * Spawns the given world instance with difficulty 0.
	 *
	 * @param worldId     世界 ID / world id
	 * @param instanceId  实例 ID / instance id
	 * @param difficultId 难度 ID / difficulty id
	 */
	public static void spawnInstance(int worldId, int instanceId, int difficultId) {
		spawnInstance(worldId, instanceId, difficultId, 0);
	}

	/**
	 * 刷出指定世界实例的门、NPC、静态物与房屋。
	 * Spawns doors, NPCs, static objects and houses for the world instance.
	 *
	 * @param worldId     世界 ID / world id
	 * @param instanceId  实例 ID / instance id
	 * @param difficultId 难度 ID / difficulty id
	 * @param ownerId     房屋所有者 ID / house owner id
	 */
	public static void spawnInstance(int worldId, int instanceId, int difficultId, int ownerId) {
		spawnInstance(worldId, instanceId, difficultId, 0, ownerId);
	}

	/**
	 * 刷出指定世界实例，并独立匹配难度与原版出生页。
	 * Spawns a world instance while matching difficulty and retail spawn page independently.
	 *
	 * @param worldId     世界 ID / world id
	 * @param instanceId  实例 ID / instance id
	 * @param difficultId 难度 ID / difficulty id
	 * @param spawnPage   原版出生页 / retail spawn page
	 * @param ownerId     房屋所有者 ID / house owner id
	 */
	public static void spawnInstance(int worldId, int instanceId, int difficultId, int spawnPage, int ownerId) {
		List<SpawnGroup2> worldSpawns = DataManager.SPAWNS_DATA2.getSpawnsByWorldId(worldId);
		WorldMapTemplate worldTemplate = DataManager.WORLD_MAPS_DATA.getTemplate(worldId);
		WorldMap worldMap = World.getInstance().getWorldMap(worldId);
		WorldMapInstance instance = worldMap.getWorldMapInstanceById(instanceId);
		long instanceCreatedAt = System.currentTimeMillis();
		StaticDoorSpawnManager.spawnTemplate(worldId, instanceId);
		int spawnedCounter = 0;
		if (worldSpawns != null) {
			for (SpawnGroup2 spawn : worldSpawns) {
				if (!matchesInstance(spawn, difficultId, spawnPage)) {
					continue;
				}

				// 副本中禁用临时生成，TemporarySpawnEngine / Disable temporary spawns in instances, TemporarySpawnEngine
				// 不支持移除生成 / doesn't support removing spawns
				if (spawn.isTemporarySpawn() && !worldTemplate.isInstance()) {
					TemporarySpawnEngine.addSpawnGroup(spawn, instanceId);
					continue;
				}

				if (spawn.getInitialDelay() > 0) {
					long deadline = initialSpawnDeadline(spawn, instanceCreatedAt);
					long now = System.currentTimeMillis();
					if (deadline <= now) {
						spawnedCounter += spawnGroup(spawn, instanceId);
					} else {
						ThreadPoolManager.getInstance().schedule(() -> {
							if (worldMap.getWorldMapInstanceById(instanceId) == instance) {
								spawnGroup(spawn, instanceId);
							}
						}, deadline - now);
					}
				} else {
					spawnedCounter += spawnGroup(spawn, instanceId);
				}
			}
			WalkerFormator.organizeAndSpawn(worldId, instanceId);
		}
		log.debug(I18n.get("log.1a270a579228", worldId, instanceId, spawnedCounter));
		HousingService.getInstance().spawnHouses(worldId, instanceId, ownerId);
		RetailNpcPartyEngine.initialize(instance);
		RetailConditionSpawnEngine.initialize(instance);
	}

	static boolean matchesInstance(SpawnGroup2 spawn, int difficultId, int spawnPage) {
		boolean matchesDifficulty = spawn.getDifficultId() == 0 || spawn.getDifficultId() == difficultId;
		boolean matchesPage = !spawn.hasSpawnPage()
			|| spawnPage >= spawn.getSpawnPage() && spawnPage <= spawn.getSpawnPageEnd();
		return matchesDifficulty && matchesPage;
	}

	static long initialSpawnDeadline(SpawnGroup2 spawn, long instanceCreatedAt) {
		return instanceCreatedAt + spawn.getInitialDelay() * 1000L;
	}

	private static int spawnGroup(SpawnGroup2 spawn, int instanceId) {
		if (spawn.getHandlerType() != null) {
			switch (spawn.getHandlerType()) {
				case RIFT:
				case VOLATILE_RIFT:
					RiftManager.addRiftSpawnTemplate(spawn);
					break;
				case STATIC:
					spawnStaticObjectTemplate(spawn, instanceId);
				default:
					break;
			}
			return 0;
		}
		if (spawn.hasPool() && checkPool(spawn)) {
			int spawned = 0;
			for (int i = 0; i < spawn.getPool(); i++) {
				SpawnTemplate template = spawn.getRndTemplate(instanceId);
				if (template == null)
					break;
				spawnObject(template, instanceId);
				spawned++;
			}
			return spawned;
		}
		for (SpawnTemplate template : spawn.getSpawnTemplates()) {
			spawnObject(template, instanceId);
		}
		return spawn.getSpawnTemplates().size();
	}

	/**
	 * 校验池大小是否不超过可用模板数。
	 * Validates that pool size does not exceed available templates.
	 *
	 * @param spawn 刷怪组 / the spawn group
	 * @return 池大小有效则为 true / true if valid
	 */
	private static boolean checkPool(SpawnGroup2 spawn) {
		if (spawn.getSpawnTemplates().size() < spawn.getPool()) {
			log.warn(I18n.get("log.05d6e85f725b", spawn.getNpcId(), spawn.getWorldId()));
			return false;
		}
		return true;
	}

	/**
	 * 统计并打印世界中 NPC 与采集物数量。
	 * Counts and logs NPC and gatherable totals in the world.
	 */
	public static void printWorldSpawnStats() {
		StatsCollector visitor = new StatsCollector();
		World.getInstance().doOnAllObjects(visitor);
		log.info(I18n.get("log.6931cfbae670", visitor.getNpcCount()));
		log.info(I18n.get("log.a6e250bd76ce", visitor.getGatherableCount()));
	}

	/**
	 * 世界对象统计访问者。
	 * Visitor that tallies NPCs and gatherables.
	 */
	@Getter
	static class StatsCollector implements Visitor<VisibleObject> {

		/**
		 * NPC 计数。
		 * NPC count.
		 * -- GETTER --
		 * NPC 数量 / npc count
		 */
		int npcCount;

		/**
		 * 采集物计数。
		 * Gatherable count.
		 * -- GETTER --
		 */
		int gatherableCount;

		@Override
		public void visit(VisibleObject object) {
			if (object instanceof Npc) {
				npcCount++;
			} else if (object instanceof Gatherable) {
				gatherableCount++;
			}
		}

	}

	/**
	 * 按刷怪组在指定实例中刷出静态物体（原 StaticObjectSpawnManager）。
	 * Spawns static objects from a spawn group into the given instance (merged from StaticObjectSpawnManager).
	 *
	 * @param spawn         刷怪组 / the spawn group
	 * @param instanceIndex 实例索引 / instance index
	 */
	private static void spawnStaticObjectTemplate(SpawnGroup2 spawn, int instanceIndex) {
		VisibleObjectTemplate objectTemplate = DataManager.ITEM_DATA.getItemTemplate(spawn.getNpcId());
		if (objectTemplate == null) {
			return;
		}
		if (spawn.hasPool()) {
			spawn.resetTemplates(instanceIndex);
			for (int i = 0; i < spawn.getPool(); i++) {
				SpawnTemplate template = spawn.getRndTemplate(instanceIndex);
				int objectId = IDFactory.getInstance().nextId();
				StaticObject staticObject = new StaticObject(objectId, new StaticObjectController(), template,
					objectTemplate);
				staticObject.setKnownlist(new PlayerAwareKnownList(staticObject));
				bringStaticObjectIntoWorld(staticObject, template, instanceIndex);
			}
		} else {
			for (SpawnTemplate template : spawn.getSpawnTemplates()) {
				int objectId = IDFactory.getInstance().nextId();
				StaticObject staticObject = new StaticObject(objectId, new StaticObjectController(), template,
					objectTemplate);
				staticObject.setKnownlist(new PlayerAwareKnownList(staticObject));
				bringStaticObjectIntoWorld(staticObject, template, instanceIndex);
			}
		}
	}

	/**
	 * 将静态物体登记、定位并刷入世界。
	 * Stores, positions and spawns the static object into the world.
	 */
	private static void bringStaticObjectIntoWorld(VisibleObject visibleObject, SpawnTemplate spawn, int instanceIndex) {
		World world = World.getInstance();
		world.storeObject(visibleObject);
		world.setPosition(visibleObject, spawn.getWorldId(), instanceIndex, spawn.getX(), spawn.getY(), spawn.getZ(),
			spawn.getHeading());
		world.spawn(visibleObject);
	}
}
