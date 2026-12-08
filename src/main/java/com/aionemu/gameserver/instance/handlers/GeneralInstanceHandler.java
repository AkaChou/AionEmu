package com.aionemu.gameserver.instance.handlers;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai2.AIState;
import com.aionemu.gameserver.ai2.AbstractAI;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.ai2.manager.WalkManager;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Gatherable;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.VisibleObject;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.StageType;
import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;
import com.aionemu.gameserver.model.templates.spawns.SpawnTemplate;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_PLAY_MOVIE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.spawnengine.SpawnEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;
import com.aionemu.gameserver.world.zone.ZoneInstance;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Future;

/**
 * 通用副本处理器基类：提供空默认实现与常用刷怪/消息工具方法。
 * General instance-handler base: no-op defaults plus common spawn/message helpers.
 * @author ATracer
 */
public class GeneralInstanceHandler implements InstanceHandler {
	/** 冲锋调度延迟（毫秒） / rush schedule delay in milliseconds */
	private static final int RUSH_DELAY_MS = 1_000;
	/** 本副本已播放的过场动画 / movies already played in this instance */
	private final Set<Integer> playedMovies = new HashSet<>();

	/**
	 * 三维刷怪坐标。
	 * Three-dimensional spawn position.
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 */
	protected record SpawnPosition(float x, float y, float z) {
	}

	/**
	 * 随机掉落候选物品及其数量。
	 * A candidate item for random-drop registration and the quantity to grant.
	 *
	 * @param itemId 物品 ID / item id
	 * @param quantity 数量 / quantity
	 */
	protected record DropChoice(int itemId, int quantity) {
	}

	/**
	 * 构造一个随机掉落候选。
	 * Creates one random-drop candidate.
	 *
	 * @param itemId 物品 ID / item id
	 * @param quantity 数量 / quantity
	 * @return 掉落候选 / the drop candidate
	 */
	protected static DropChoice dropChoice(int itemId, int quantity) {
		return new DropChoice(itemId, quantity);
	}

	/**
	 * 登记一件归属玩家的掉落并返回下一个可用索引。
	 * Register one drop owned by the given player and return the next available index.
	 *
	 * @param dropItems 当前掉落集合 / current drop set
	 * @param npcId NPC 模板 ID / NPC template id
	 * @param index 当前掉落索引 / current drop index
	 * @param playerObjId 玩家归属对象 ID / owning player id
	 * @param itemId 物品 ID / item id
	 * @param quantity 数量 / quantity
	 * @return 下一个可用索引 / the next available index
	 */
	protected int addPlayerDrop(Set<DropItem> dropItems, int npcId, int index, int playerObjId, int itemId,
		long quantity) {
		dropItems.add(DropRegistrationService.getInstance().regDropItem(index, playerObjId, npcId, itemId, quantity));
		return index + 1;
	}

	/**
	 * 登记“机遇”包裹的四个无归属奖励。
	 * Registers the four unowned rewards of an Opportunity Bundle.
	 *
	 * @param dropItems 当前掉落集合 / current drop set
	 * @param npcId NPC 模板 ID / NPC template id
	 */
	protected static void addOpportunityBundleDrops(Set<DropItem> dropItems, int npcId) {
		dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 186000051, 30));
		dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 186000052, 30));
		dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 186000236, 50));
		dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 186000237, 50));
	}

	/** 四种随从契约各 2 个，第 5 项为 50 个米尼姆 / four contracts at 2 each, fifth choice 50 minium */
	protected static final List<DropChoice> MINION_CONTRACT_DROPS_TWO_EACH = List.of(
		dropChoice(190080005, 2),
		dropChoice(190080006, 2),
		dropChoice(190080007, 2),
		dropChoice(190080008, 2),
		dropChoice(190200000, 50));

	/** 四种随从契约各 3 个，第 5 项为 50 个米尼姆 / four contracts at 3 each, fifth choice 50 minium */
	protected static final List<DropChoice> MINION_CONTRACT_DROPS_THREE_EACH = List.of(
		dropChoice(190080005, 3),
		dropChoice(190080006, 3),
		dropChoice(190080007, 3),
		dropChoice(190080008, 3),
		dropChoice(190200000, 50));

	/** 四种随从契约各 5 个，第 5 项为 150 个米尼姆 / four contracts at 5 each, fifth choice 150 minium */
	protected static final List<DropChoice> MINION_CONTRACT_DROPS_FIVE_EACH = List.of(
		dropChoice(190080005, 5),
		dropChoice(190080006, 5),
		dropChoice(190080007, 5),
		dropChoice(190080008, 5),
		dropChoice(190200000, 150));

	/** 仅四种随从契约各 5 个，不包含米尼姆 / four contracts at 5 each without minium */
	protected static final List<DropChoice> MINION_CONTRACT_ONLY_DROPS_FIVE_EACH = List.of(
		dropChoice(190080005, 5),
		dropChoice(190080006, 5),
		dropChoice(190080007, 5),
		dropChoice(190080008, 5));

	/** 钢耙号蓝色伊甸水晶六选二 / steel-rake blue idian six-to-two choices */
	protected static final List<DropChoice> BLUE_IDIAN_DROPS = List.of(
		dropChoice(166050017, 2),
		dropChoice(166050018, 2),
		dropChoice(166050019, 2),
		dropChoice(166050020, 2),
		dropChoice(166050021, 2),
		dropChoice(166050022, 2));

	/** 创建时间戳（毫秒） / creation timestamp (ms) */
	protected final long creationTime;
	/** 绑定的世界地图实例 / bound world-map instance */
	protected WorldMapInstance instance;
	/** 副本实例 ID / instance id */
	protected int instanceId;
	/** 地图 ID / map id */
	protected Integer mapId;
	/** 副本是否已销毁 / whether the instance has been destroyed */
	protected boolean isInstanceDestroyed;

	/**
	 * 构造处理器并记录创建时间。
	 * Construct the handler and record creation time.
	 */
	public GeneralInstanceHandler() {
		creationTime = System.currentTimeMillis();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		this.instance = instance;
		this.instanceId = instance.getInstanceId();
		this.mapId = instance.getMapId();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onInstanceDestroy() {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onPlayerLogin(Player player) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onPlayerLogOut(Player player) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onEnterInstance(Player player) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onLeaveInstance(Player player) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onOpenDoor(Player player, int door) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onEnterZone(Player player, ZoneInstance zone) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onLeaveZone(Player player, ZoneInstance zone) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onPlayMovieEnd(Player player, int movieId) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean onReviveEvent(Player player) {
		return false;
	}

	/**
	 * 在当前副本刷出一次性 NPC。
	 * Spawn a one-shot NPC in the current instance.
	 * @param npcId NPC 模板 ID / NPC template id
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param heading 朝向 / heading
	 * @return 生成的可见对象 / spawned visible object
	 */
	protected VisibleObject spawn(int npcId, float x, float y, float z, byte heading) {
		SpawnTemplate template = SpawnEngine.addNewSingleTimeSpawn(mapId, npcId, x, y, z, heading);
		return SpawnEngine.spawnObject(template, instanceId);
	}

	protected VisibleObject spawnPartyMember(String partyId, int npcId, float x, float y, float z, byte heading) {
		if (partyId == null || partyId.isBlank()) {
			throw new IllegalArgumentException("NPC party id must not be blank");
		}
		SpawnTemplate template = SpawnEngine.addNewSingleTimeSpawn(mapId, npcId, x, y, z, heading);
		template.setNpcPartyId(partyId);
		return SpawnEngine.spawnObject(template, instanceId);
	}

	/**
	 * 在当前副本刷出绑定实体 ID 的一次性 NPC。
	 * Spawn a one-shot NPC bound to an entity id in the current instance.
	 * @param npcId NPC 模板 ID / NPC template id
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param heading 朝向 / heading
	 * @param entityId 实体 ID / entity id
	 * @return 生成的可见对象 / spawned visible object
	 */
	protected VisibleObject spawn(int npcId, float x, float y, float z, byte heading, int entityId) {
		SpawnTemplate template = SpawnEngine.addNewSingleTimeSpawn(mapId, npcId, x, y, z, heading);
		template.setEntityId(entityId);
		return SpawnEngine.spawnObject(template, instanceId);
	}

	/**
	 * 延迟 1 秒让 NPC 依次冲向当前副本内的每名玩家。
	 * After one second, make the NPC rush toward every player currently inside the instance.
	 *
	 * @param npc 冲锋的 NPC / NPC that will rush
	 */
	protected final void scheduleRushToPlayers(final Npc npc) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed) {
				for (Player player : instance.getPlayersInside()) {
					npc.setTarget(player);
					startWalking(npc);
					npc.getMoveController().moveToTargetObject();
					PacketSendUtility.broadcastPacket(npc,
						new SM_EMOTION(npc, EmotionType.START_EMOTE2, 0, npc.getObjectId()));
				}
			}
		}, RUSH_DELAY_MS);
	}

	/**
	 * 延迟执行任务；保留脚本原本的销毁后执行语义。
	 * Schedule a task while preserving each script's original post-teardown behavior.
	 * @param task 延迟任务 / delayed task
	 * @param delayMillis 延迟毫秒 / delay in milliseconds
	 */
	protected final void scheduleInstanceTask(final Runnable task, final long delayMillis) {
		ThreadPoolManager.getInstance().schedule(task, delayMillis);
	}

	/**
	 * 向玩家播放一次过场动画，同一副本内同一动画只播放一次。
	 * Play a movie once per instance and player.
	 *
	 * @param player 目标玩家 / target player
	 * @param movie 过场动画 ID / movie id
	 * @return 实际发送时为 true / true when the packet was sent
	 */
	protected final boolean sendMovie(Player player, int movie) {
		if (player == null || !playedMovies.add(movie)) {
			return false;
		}
		PacketSendUtility.sendPacket(player, new SM_PLAY_MOVIE(0, movie));
		return true;
	}

	/**
	 * 向玩家播放一次过场动画，同一副本内同一动画只播放一次。
	 * Play a movie once per instance and player.
	 *
	 * @param player 目标玩家 / target player
	 * @param movie 过场动画 ID / movie id
	 * @return 实际发送时为 true / true when the packet was sent
	 */
	protected final boolean sendMovieOnce(Player player, int movie) {
		return sendMovie(player, movie);
	}

	/**
	 * 判断过场动画是否已在当前副本播放。
	 * Test whether a movie has already played in this instance.
	 *
	 * @param movie 过场动画 ID / movie id
	 * @return 是否已播放 / whether already played
	 */
	protected final boolean hasPlayedMovie(int movie) {
		return playedMovies.contains(movie);
	}

	/**
	 * 清空已播放动画记录。
	 * Clear the played-movie record.
	 */
	protected final void clearPlayedMovies() {
		playedMovies.clear();
	}

	/**
	 * 让 NPC 走向指定坐标并广播迈步表情。
	 * Make the NPC walk toward the given point and broadcast its step emotion.
	 * @param npc 移动的 NPC / moving NPC
	 * @param x 目标 X 坐标 / target X coordinate
	 * @param y 目标 Y 坐标 / target Y coordinate
	 * @param z 目标 Z 坐标 / target Z coordinate
	 */
	protected final void moveNpcToPoint(final Npc npc, float x, float y, float z) {
		startWalking(npc);
		npc.getMoveController().moveToPoint(x, y, z);
		PacketSendUtility.broadcastPacket(npc, new SM_EMOTION(npc, EmotionType.START_EMOTE2, 0, npc.getObjectId()));
	}

	private static void startWalking(Npc npc) {
		((AbstractAI) npc.getAi2()).setStateIfNot(AIState.WALKING);
		npc.setState(1);
	}

	/**
	 * 返回击杀者坐标；没有玩家归属时回退到 NPC 自身坐标。
	 * Return the killer's position, falling back to the NPC's own position when no player is attributed.
	 * @param player 击杀者，可为 {@code null} / killer, possibly {@code null}
	 * @param npc 死亡 NPC / dead NPC
	 * @return 刷怪坐标 / spawn position
	 */
	protected static SpawnPosition positionOf(Player player, Npc npc) {
		if (player == null) {
			return new SpawnPosition(npc.getX(), npc.getY(), npc.getZ());
		}
		return new SpawnPosition(player.getX(), player.getY(), player.getZ());
	}

	/**
	 * 按 NPC 模板 ID 从当前实例查找 NPC。
	 * Look up an NPC by template id in the current instance.
	 * @param npcId NPC 模板 ID / NPC template id
	 * @return NPC；不存在则为 {@code null} / NPC, or {@code null}
	 */
	protected Npc getNpc(final int npcId) {
		return instance.getNpc(npcId);
	}

	/**
	 * 返回当前实例内指定模板的全部 NPC；副本已销毁时返回 {@code null}。
	 * Return all NPCs of the given template in the current instance; {@code null} once destroyed.
	 * @param npcId NPC 模板 ID / NPC template id
	 * @return NPC 列表，副本已销毁时为 {@code null} / NPC list, or {@code null} when destroyed
	 */
	protected List<Npc> getNpcs(final int npcId) {
		if (!isInstanceDestroyed) {
			return instance.getNpcs(npcId);
		}
		return null;
	}

	/**
	 * 按 NPC 模板 ID 删除当前实例中的 NPC；不存在时忽略。
	 * Delete the NPC with the given template id from the current instance; ignore it when absent.
	 * @param npcId NPC 模板 ID / NPC template id
	 */
	protected void deleteNpc(final int npcId) {
		despawnNpc(getNpc(npcId));
	}

	/**
	 * 按 NPC 模板 ID 删除当前实例中的全部匹配 NPC；副本已销毁或没有匹配项时忽略。
	 * Delete every NPC matching the template id in the current instance; ignore a destroyed instance or no match.
	 * @param npcId NPC 模板 ID / NPC template id
	 */
	protected void deleteNpcs(final int npcId) {
		deleteNpcs(getNpcs(npcId));
	}

	/**
	 * 删除列表中的全部 NPC；{@code null} 列表与 {@code null} 元素忽略。
	 * Delete every NPC in the list; a {@code null} list and {@code null} elements are ignored.
	 * @param npcs NPC 列表 / NPC list
	 */
	protected void deleteNpcs(final List<Npc> npcs) {
		if (npcs == null) {
			return;
		}
		for (Npc npc : npcs) {
			despawnNpc(npc);
		}
	}

	/**
	 * 安全删除 NPC；{@code null} 时忽略。
	 * Safely despawn an NPC; {@code null} is ignored.
	 * @param npc 目标 NPC / target NPC
	 */
	protected void despawnNpc(final Npc npc) {
		if (npc != null) {
			npc.getController().onDelete();
		}
	}

	/**
	 * 在 2 秒后把倒地的 NPC 替换为指定 NPC，并在 1 秒后清理原 NPC。
	 * Replace a fallen NPC with the given NPC after two seconds and remove the original after one second.
	 *
	 * @param npc 倒地的 NPC / fallen NPC
	 * @param replacementNpcId 替换 NPC / replacement NPC
	 */
	protected final void scheduleNpcReplacement(final Npc npc, final int replacementNpcId) {
		float x = npc.getX();
		float y = npc.getY();
		float z = npc.getZ();
		byte heading = npc.getHeading();
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed && x > 0 && y > 0 && z > 0) {
				spawn(replacementNpcId, x, y, z, heading);
			}
		}, 2_000);
		ThreadPoolManager.getInstance().schedule(() -> despawnNpc(npc), 1_000);
	}

	/**
	 * 让指定 NPC 集合直接死亡；{@code null} 集合、{@code null} 元素与已死亡 NPC 忽略。
	 * Kill every NPC in the given collection; a {@code null} collection, {@code null} elements and dead NPCs
	 * are ignored.
	 * @param npcs NPC 列表 / NPC list
	 */
	protected void killNpcs(List<Npc> npcs) {
		if (npcs == null) {
			return;
		}
		for (Npc npc : npcs) {
			if (npc != null && !npc.getLifeStats().isAlreadyDead()) {
				npc.getController().die();
			}
		}
	}

	/**
	 * 延迟刷出 NPC。
	 * Spawn an NPC after a delay.
	 * @param npcId NPC 模板 ID / NPC template id
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param h 朝向 / heading
	 * @param time 延迟毫秒 / delay in milliseconds
	 * @return 调度任务 / scheduled task
	 */
	protected Future<?> sp(final int npcId, final float x, final float y, final float z, final byte h,
		final int time) {
		return sp(npcId, x, y, z, h, 0, time, 0, null);
	}

	/**
	 * 延迟刷出 NPC 并向指定阵营发送系统消息。
	 * Spawn an NPC after a delay and send a system message to the given race.
	 * @param npcId NPC 模板 ID / NPC template id
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param h 朝向 / heading
	 * @param time 延迟毫秒 / delay in milliseconds
	 * @param msg 系统消息 ID / system message id
	 * @param race 目标阵营 / target race
	 * @return 调度任务 / scheduled task
	 */
	protected Future<?> sp(final int npcId, final float x, final float y, final float z, final byte h,
		final int time, final int msg, final Race race) {
		return sp(npcId, x, y, z, h, 0, time, msg, race);
	}

	/**
	 * 延迟刷出绑定实体 ID 的 NPC 并可选发送系统消息。
	 * Spawn an entity-bound NPC after a delay and optionally send a system message.
	 * @param npcId NPC 模板 ID / NPC template id
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param h 朝向 / heading
	 * @param entityId 实体 ID / entity id
	 * @param time 延迟毫秒 / delay in milliseconds
	 * @param msg 系统消息 ID / system message id
	 * @param race 目标阵营 / target race
	 * @return 调度任务 / scheduled task
	 */
	protected Future<?> sp(final int npcId, final float x, final float y, final float z, final byte h,
		final int entityId, final int time, final int msg, final Race race) {
		return trackScheduledTask(ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed) {
				spawn(npcId, x, y, z, h, entityId);
				if (msg > 0) {
					sendMsgByRace(msg, race, 0);
				}
			}
		}, time));
	}

	/**
	 * 延迟刷出沿指定路线行走的 NPC。
	 * Spawn an NPC after a delay that walks along the given route.
	 * @param npcId NPC 模板 ID / NPC template id
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param h 朝向 / heading
	 * @param time 延迟毫秒 / delay in milliseconds
	 * @param walkerId 巡行路线 ID / walker route id
	 * @return 调度任务 / scheduled task
	 */
	protected Future<?> sp(final int npcId, final float x, final float y, final float z, final byte h,
		final int time, final String walkerId) {
		return trackScheduledTask(ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed) {
				Npc npc = (Npc) spawn(npcId, x, y, z, h);
				npc.getSpawn().setWalkerId(walkerId);
				WalkManager.startWalking((NpcAI2) npc.getAi2());
			}
		}, time));
	}

	/**
	 * 延迟向指定阵营广播系统消息。
	 * Broadcast a system message to the given race after a delay.
	 * @param msg 系统消息 ID / system message id
	 * @param race 目标阵营 / target race
	 * @param time 延迟毫秒 / delay in milliseconds
	 * @return 调度任务 / scheduled task
	 */
	protected Future<?> sendMsgByRace(final int msg, final Race race, final int time) {
		return trackScheduledTask(ThreadPoolManager.getInstance().schedule(
			() -> instance.doOnAllPlayers(player -> {
				if (player.getRace().equals(race) || race.equals(Race.PC_ALL)) {
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(msg));
				}
			}), time));
	}

	/**
	 * 登记刚创建的调度任务；默认不保存，需要取消语义的子类覆写并加入自己的任务列表。
	 * Registers a freshly created scheduled task; subclasses that need cancellation track it in their own list.
	 * @param task 调度任务 / scheduled task
	 * @return 同一任务，便于直接返回 / the same task, for direct return
	 */
	protected Future<?> trackScheduledTask(final Future<?> task) {
		return task;
	}

	/** 按登记顺序请求中断每个非空任务。 / Requests cancellation of each non-null task in registration order. */
	protected static void cancelScheduledTasks(Iterable<? extends Future<?>> tasks) {
		for (Future<?> task : tasks) {
			if (task != null) {
				task.cancel(true);
			}
		}
	}

	/**
	 * 从候选中随机取出一项。
	 * Pick one candidate at random.
	 *
	 * @param choices 候选物品及数量 / candidate items and quantities
	 * @return 选中的候选 / the selected candidate
	 */
	protected static DropChoice randomChoice(List<DropChoice> choices) {
		return choices.get(Rnd.get(choices.size()));
	}

	/**
	 * 从候选中随机登记一件无归属掉落。
	 * Register one randomly selected ownerless drop from the candidates.
	 *
	 * @param dropItems 掉落集合 / drop set
	 * @param npcId NPC 标识，沿用调用方的模板 ID 或对象 ID / NPC identifier as supplied by the caller
	 * @param choices 候选物品及数量 / candidate items and quantities
	 */
	protected static void addRandomDrop(Set<DropItem> dropItems, int npcId, List<DropChoice> choices) {
		addRandomDrop(dropItems, 0, npcId, choices);
	}

	/**
	 * 从候选中随机登记一件归属指定玩家的掉落。
	 * Register one randomly selected drop owned by the given player.
	 *
	 * @param dropItems 掉落集合 / drop set
	 * @param ownerObjectId 归属玩家对象 ID / owner player object id
	 * @param npcId NPC 标识，沿用调用方的模板 ID 或对象 ID / NPC identifier as supplied by the caller
	 * @param choices 候选物品及数量 / candidate items and quantities
	 */
	protected static void addRandomDrop(Set<DropItem> dropItems, int ownerObjectId, int npcId,
			List<DropChoice> choices) {
		DropChoice choice = randomChoice(choices);
		dropItems.add(DropRegistrationService.getInstance().regDropItem(
			1, ownerObjectId, npcId, choice.itemId(), choice.quantity()));
	}

	/**
	 * 向副本内发送喊话/系统消息（立即）。
	 * Send a shout/system message inside the instance (immediately).
	 * @param msg 消息 ID / message id
	 * @param Obj 关联对象 ID / related object id
	 * @param isShout 是否喊话 / whether shout
	 * @param color 颜色 / color
	 */
	protected void sendMsg(int msg, int Obj, boolean isShout, int color) {
		sendMsg(msg, Obj, isShout, color, 0);
	}

	/**
	 * 向副本内发送喊话/系统消息（可延迟）。
	 * Send a shout/system message inside the instance (optionally delayed).
	 * @param msg 消息 ID / message id
	 * @param Obj 关联对象 ID / related object id
	 * @param isShout 是否喊话 / whether shout
	 * @param color 颜色 / color
	 * @param time 延迟毫秒 / delay in ms
	 */
	protected void sendMsg(int msg, int Obj, boolean isShout, int color, int time) {
		NpcShoutsService.getInstance().sendMsg(instance, msg, Obj, isShout, color, time);
	}

	/**
	 * 向副本内发送默认样式系统消息。
	 * Send a default-style system message inside the instance.
	 * @param msg message id
	 */
	protected void sendMsg(int msg) {
		sendMsg(msg, 0, false, 25);
	}

	/**
	 * 向副本内所有玩家发送居中的白色文本消息。
	 * Send a centered white text message to every player in the instance.
	 * @param message 文本消息 / text message
	 */
	protected void sendMsg(final String message) {
		instance.doOnAllPlayers(player -> PacketSendUtility.sendWhiteMessageOnCenter(player, message));
	}

	/**
	 * 延迟向副本内发送系统消息；延迟为 0 时立即发送。
	 * Send a system message inside the instance after a delay; zero means immediately.
	 * @param msgId 系统消息 ID / system message id
	 * @param delay 延迟毫秒 / delay in milliseconds
	 */
	protected void sendMessage(final int msgId, final long delay) {
		if (delay == 0) {
			sendMsg(msgId);
		} else {
			ThreadPoolManager.getInstance().schedule(() -> sendMsg(msgId), delay);
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onExitInstance(Player player) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void doReward(Player player) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean onDie(Player player, Creature lastAttacker) {
		return false;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onStopTraining(Player player) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onDie(Npc npc) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onChangeStage(StageType type) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public StageType getStage() {
		return StageType.DEFAULT;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onDropRegistered(Npc npc) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onGather(Player player, Gatherable gatherable) {
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public InstanceReward<?> getInstanceReward() {
		return null;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean onPassFlyingRing(Player player, String flyingRing) {
		return false;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
	}

	@Override
	public boolean supportsRetailNpcScore(int npcId) {
		return false;
	}

	@Override
	public boolean onRetailNpcScore(Player player, Npc npc, int points) {
		return false;
	}
}
