package com.aionemu.gameserver.ai2;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai2.handler.ActivateEventHandler;
import com.aionemu.gameserver.ai2.handler.DiedEventHandler;
import com.aionemu.gameserver.ai2.handler.ShoutEventHandler;
import com.aionemu.gameserver.ai2.handler.SpawnEventHandler;
import com.aionemu.gameserver.ai2.poll.AIAnswer;
import com.aionemu.gameserver.ai2.poll.AIAnswers;
import com.aionemu.gameserver.ai2.poll.AIQuestion;
import com.aionemu.gameserver.ai2.poll.NpcAIPolls;
import com.aionemu.gameserver.configs.main.AIConfig;
import com.aionemu.gameserver.controllers.attack.AggroList;
import com.aionemu.gameserver.controllers.effect.EffectController;
import com.aionemu.gameserver.controllers.movement.NpcMoveController;
import com.aionemu.gameserver.controllers.observer.ItemUseObserver;
import com.aionemu.gameserver.model.EmotionType;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.TaskId;
import com.aionemu.gameserver.model.TribeClass;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.VisibleObject;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.skill.NpcSkillList;
import com.aionemu.gameserver.model.stats.container.NpcLifeStats;
import com.aionemu.gameserver.model.templates.npc.NpcTemplate;
import com.aionemu.gameserver.model.templates.spawns.SpawnTemplate;
import com.aionemu.gameserver.network.aion.serverpackets.SM_EMOTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_USE_OBJECT;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.spawnengine.SpawnEngine;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldPosition;
import com.aionemu.gameserver.world.knownlist.KnownList;

import java.util.List;

/**
 * 通用 NPC AI：封装 NPC 数据访问，并处理激活/刷新/死亡/喊话等基础事件。
 * General NPC AI: wraps NPC data access and handles basic activate/spawn/death/shout events.
 * @author ATracer
 */
@AIName("npc")
public class NpcAI2 extends AITemplate {
	private static final int START_USE_ANIMATION = 1;
	private static final int CANCEL_USE_ANIMATION = 2;
	private static final int DIRECTION_STEPS = 200;
	private static final float DIRECTION_UNITS_PER_HALF_TURN = 100f;

	/**
	 * 获取 NPC 所有者。
	 * Returns the NPC owner.
	 * @return NPC 所有者 / NPC owner
	 */
	@Override
	public Npc getOwner() {
		return (Npc) super.getOwner();
	}

	/**
	 * 获取 NPC 模板。
	 * Returns the NPC object template.
	 * @return NPC 模板 / NPC template
	 */
	protected NpcTemplate getObjectTemplate() {
		return getOwner().getObjectTemplate();
	}

	/**
	 * 获取刷新模板。
	 * Returns the spawn template.
	 * @return 刷新模板 / spawn template
	 */
	protected SpawnTemplate getSpawnTemplate() {
		return getOwner().getSpawn();
	}

	/**
	 * 在 NPC 当前位置周围按随机方向刷新指定距离的新 NPC。
	 * Spawns a new NPC at the supplied distance in a random direction around this NPC.
	 *
	 * @param npcId 新 NPC 模板 ID / new NPC template ID
	 * @param distance 距当前 NPC 的半径 / radius around this NPC
	 * @return 新刷新的 NPC / spawned NPC
	 */
	protected final Npc spawnAtRandomDirection(int npcId, float distance) {
		WorldPosition position = getPosition();
		return spawnAtRandomDirection(npcId, distance, position.getX(), position.getY(), position.getZ(), (byte) 0);
	}

	/**
	 * 在 NPC 当前位置周围按随机方向刷新指定朝向的新 NPC。
	 * Spawns a new NPC at the supplied distance in a random direction using the supplied heading.
	 *
	 * @param npcId 新 NPC 模板 ID / new NPC template ID
	 * @param distance 距当前 NPC 的半径 / radius around this NPC
	 * @param heading 新 NPC 朝向 / new NPC heading
	 * @return 新刷新的 NPC / spawned NPC
	 */
	protected final Npc spawnAtRandomDirection(int npcId, float distance, byte heading) {
		WorldPosition position = getPosition();
		return spawnAtRandomDirection(npcId, distance, position.getX(), position.getY(), position.getZ(), heading);
	}

	/**
	 * 在指定坐标周围按随机方向刷新新 NPC。
	 * Spawns a new NPC at a random direction around the supplied coordinates.
	 *
	 * @param npcId 新 NPC 模板 ID / new NPC template ID
	 * @param distance 相对指定坐标的半径 / radius around the supplied coordinates
	 * @param x 中心 X 坐标 / center X coordinate
	 * @param y 中心 Y 坐标 / center Y coordinate
	 * @param z 中心 Z 坐标 / center Z coordinate
	 * @param heading 新 NPC 朝向 / new NPC heading
	 * @return 新刷新的 NPC / spawned NPC
	 */
	protected final Npc spawnAtRandomDirection(int npcId, float distance, float x, float y, float z, byte heading) {
		RandomOffset offset = randomDirectionOffset(distance);
		return (Npc) spawn(npcId, x + offset.x(), y + offset.y(), z, heading);
	}

	/**
	 * 创建在当前 NPC 周围随机方向、保留当前朝向的刷新模板。
	 * Creates a spawn template at a random direction around this NPC while preserving its heading.
	 *
	 * @param npcId 新 NPC 模板 ID / new NPC template ID
	 * @param distance 距当前 NPC 的半径 / radius around this NPC
	 * @return 新刷新模板 / spawn template
	 */
	protected final SpawnTemplate createRandomDirectionSpawnTemplate(int npcId, float distance) {
		WorldPosition position = getPosition();
		RandomOffset offset = randomDirectionOffset(distance);
		return SpawnEngine.addNewSingleTimeSpawn(position.getMapId(), npcId, position.getX() + offset.x(),
			position.getY() + offset.y(), position.getZ(), position.getHeading());
	}

	/**
	 * 计算指定距离的随机方向二维偏移。
	 * Calculates a random-direction 2D offset for the supplied distance.
	 *
	 * @param distance 偏移半径 / offset radius
	 * @return 二维偏移 / 2D offset
	 */
	protected final RandomOffset randomDirectionOffset(float distance) {
		float direction = Rnd.get(0, DIRECTION_STEPS - 1) / DIRECTION_UNITS_PER_HALF_TURN;
		return new RandomOffset((float) (Math.cos(Math.PI * direction) * distance),
			(float) (Math.sin(Math.PI * direction) * distance));
	}

	/**
	 * 随机方向刷新助手的二维偏移结果。
	 * 2D offset result for random-direction spawn helpers.
	 */
	protected record RandomOffset(float x, float y) {
	}

	/**
	 * 向当前 NPC 所在世界地图实例发送喊话消息。
	 * Sends a shout message to the world-map instance containing this NPC.
	 *
	 * @param messageId 消息 ID / message ID
	 * @param objectId 消息来源对象 ID / source object ID
	 * @param isShout 是否作为喊话发送 / whether the message is a shout
	 * @param delayMillis 延迟毫秒数 / delay in milliseconds
	 */
	protected final void sendMsg(int messageId, int objectId, boolean isShout, int delayMillis) {
		NpcShoutsService.getInstance().sendMsg(getPosition().getWorldMapInstance(), messageId, objectId, isShout, 0,
			delayMillis);
	}

	/**
	 * 获取生命状态。
	 * Returns the life stats.
	 * @return 生命状态 / life stats
	 */
	protected NpcLifeStats getLifeStats() {
		return getOwner().getLifeStats();
	}

	/**
	 * 获取种族。
	 * Returns the race.
	 * @return 阵营 / race
	 */
	protected Race getRace() {
		return getOwner().getRace();
	}

	/**
	 * 获取部落。
	 * Returns the tribe.
	 * @return 部落 / tribe
	 */
	protected TribeClass getTribe() {
		return getOwner().getTribe();
	}

	/**
	 * 获取效果控制器。
	 * Returns the effect controller.
	 * @return 效果控制器 / effect controller
	 */
	protected EffectController getEffectController() {
		return getOwner().getEffectController();
	}

	/**
	 * 获取已知对象列表。
	 * Returns the known list.
	 * @return 已知对象列表 / known list
	 */
	protected KnownList getKnownList() {
		return getOwner().getKnownList();
	}

	/**
	 * 获取仇恨列表。
	 * Returns the aggro list.
	 * @return 仇恨列表 / aggro list
	 */
	protected AggroList getAggroList() {
		return getOwner().getAggroList();
	}

	/**
	 * 获取技能列表。
	 * Returns the NPC skill list.
	 * @return 技能列表 / skill list
	 */
	protected NpcSkillList getSkillList() {
		return getOwner().getSkillList();
	}

	/**
	 * 获取创建者对象。
	 * Returns the creator object.
	 * @return 创建者 / creator
	 */
	protected VisibleObject getCreator() {
		return getOwner().getCreator();
	}

	/**
	 * 移除指定 NPC ID 对应的所有 NPC。
	 * Despawns every NPC that matches the given NPC id.
	 * @param npcId NPC 模板 ID / NPC template id
	 */
	protected void despawnNpc(int npcId) {
		deleteNpcs(getPosition().getWorldMapInstance().getNpcs(npcId));
	}

	/**
	 * 移除列表中的全部 NPC；空列表与 {@code null} 元素忽略。
	 * Despawns every NPC in the list; an empty list and {@code null} elements are ignored.
	 * @param npcs 目标 NPC 列表 / target NPC list
	 */
	protected void deleteNpcs(List<Npc> npcs) {
		if (npcs == null) {
			return;
		}
		for (Npc npc : npcs) {
			if (npc != null) {
				npc.getController().onDelete();
			}
		}
	}

	/**
	 * 移除指定 NPC。
	 * Despawns the given NPC.
	 * @param npc 目标 NPC / target NPC
	 */
	protected void despawnNpc(Npc npc) {
		if (npc != null) {
			npc.getController().onDelete();
		}
	}

	/**
	 * 静默击杀当前地图实例中匹配指定模板 ID 的全部 NPC。
	 * Silently kills every NPC of the given template id in the current map instance.
	 *
	 * @param npcId NPC 模板 ID / NPC template id
	 */
	protected void killNpcs(int npcId) {
		killNpcs(getPosition().getWorldMapInstance().getNpcs(npcId));
	}

	/**
	 * 静默击杀列表中的全部 NPC；空列表与 {@code null} 元素忽略。
	 * Silently kills every NPC in the list; an empty list and {@code null} elements are ignored.
	 *
	 * @param npcs 目标 NPC 列表 / target NPC list
	 */
	protected void killNpcs(List<Npc> npcs) {
		if (npcs == null) {
			return;
		}
		for (Npc npc : npcs) {
			if (npc != null) {
				AI2Actions.killSilently(this, npc);
			}
		}
	}

	/**
	 * 获取移动控制器（已不推荐直接使用，移动应由 AI 命令驱动）。
	 * Returns the move controller (deprecated: movements should be AI-driven commands).
	 * @return 移动控制器 / move controller
	 */
	protected NpcMoveController getMoveController() {
		return getOwner().getMoveController();
	}

	/**
	 * 获取 NPC 模板 ID。
	 * Returns the NPC template id.
	 * @return NPC 模板 ID / NPC id
	 */
	protected int getNpcId() {
		return getOwner().getNpcId();
	}

	/**
	 * 获取创建者 ID。
	 * Returns the creator id.
	 * @return 创建者 ID / creator id
	 */
	protected int getCreatorId() {
		return getOwner().getCreatorId();
	}

	/**
	 * 判断与指定对象是否在三维距离范围内。
	 * Returns whether the given object is within 3D range.
	 * @param object 目标对象 / target object
	 * @param range 距离范围 / range
	 * @return 是否在范围内 / whether in range
	 */
	protected boolean isInRange(VisibleObject object, int range) {
		return MathUtil.isIn3dRange(getOwner(), object, range);
	}

	/**
	 * 处理激活事件。
	 * Handles the activate event.
	 */
	@Override
	protected void handleActivate() {
		ActivateEventHandler.onActivate(this);
	}

	/**
	 * 处理停用事件。
	 * Handles the deactivate event.
	 */
	@Override
	protected void handleDeactivate() {
		ActivateEventHandler.onDeactivate(this);
	}

	/**
	 * 处理刷新完成事件。
	 * Handles the spawned event.
	 */
	@Override
	protected void handleSpawned() {
		SpawnEventHandler.onSpawn(this);
	}

	/**
	 * 处理重生事件。
	 * Handles the respawned event.
	 */
	@Override
	protected void handleRespawned() {
		SpawnEventHandler.onRespawn(this);
	}

	/**
	 * 处理消失事件（可先触发喊话）。
	 * Handles the despawned event (may shout first).
	 */
	@Override
	protected void handleDespawned() {
		if (poll(AIQuestion.CAN_SHOUT)) {
			ShoutEventHandler.onBeforeDespawn(this);
		}
		SpawnEventHandler.onDespawn(this);
	}

	/**
	 * 处理死亡事件。
	 * Handles the died event.
	 */
	@Override
	protected void handleDied() {
		DiedEventHandler.onSimpleDie(this);
	}

	/**
	 * 处理到达路径点事件（可触发喊话）。
	 * Handles move-arrived (may trigger path-point shout).
	 */
	@Override
	protected void handleMoveArrived() {
		if (!poll(AIQuestion.CAN_SHOUT) || getSpawnTemplate().getWalkerId() == null) {
			return;
		}
		ShoutEventHandler.onReachedWalkPoint(this);
	}

	/**
	 * 处理目标变更事件（可触发喊话）。
	 * Handles target-changed (may trigger shout).
	 * @param creature 新目标 / new target
	 */
	@Override
	protected void handleTargetChanged(Creature creature) {
		super.handleMoveArrived();
		if (!poll(AIQuestion.CAN_SHOUT)) {
			return;
		}
		ShoutEventHandler.onSwitchedTarget(this, creature);
	}

	/**
	 * 按问题返回 NPC 特有投票答案。
	 * Returns NPC-specific poll answers for the given question.
	 * @param question 问题 / question
	 * @return 答案，未知问题返回 null / answer, or null if unknown
	 */
	@Override
	protected AIAnswer pollInstance(AIQuestion question) {
		return switch (question) {
			case SHOULD_DECAY -> NpcAIPolls.shouldDecay(this);
			case SHOULD_RESPAWN -> NpcAIPolls.shouldRespawn(this);
			case SHOULD_REWARD -> AIAnswers.POSITIVE;
			case CAN_SHOUT -> isMayShout() ? AIAnswers.POSITIVE : AIAnswers.NEGATIVE;
			default -> null;
		};
	}

	/**
	 * 开始使用交互物并播放进度条，延迟结束后调用完成回调。
	 * Starts using an interactive object with a progress bar and calls the completion hook after its delay.
	 * @param player 玩家 / player
	 */
	protected void handleUseItemStart(final Player player) {
		final int delay = getTalkDelay();
		if (delay != 0) {
			final ItemUseObserver observer = new ItemUseObserver() {
				@Override
				public void abort() {
					player.getController().cancelTask(TaskId.ACTION_ITEM_NPC);
					PacketSendUtility.broadcastPacket(player,
						new SM_EMOTION(player, EmotionType.END_QUESTLOOT, 0, getObjectId()), true);
					PacketSendUtility.sendPacket(player,
						new SM_USE_OBJECT(player.getObjectId(), getObjectId(), 0, CANCEL_USE_ANIMATION));
					player.getObserveController().removeObserver(this);
				}
			};
			player.getObserveController().attach(observer);
			PacketSendUtility.sendPacket(player,
				new SM_USE_OBJECT(player.getObjectId(), getObjectId(), getTalkDelay(), START_USE_ANIMATION));
			PacketSendUtility.broadcastPacket(player,
				new SM_EMOTION(player, EmotionType.START_QUESTLOOT, 0, getObjectId()), true);
			player.getController().addTask(TaskId.ACTION_ITEM_NPC, ThreadPoolManager.getInstance().schedule(() -> {
				PacketSendUtility.broadcastPacket(player,
					new SM_EMOTION(player, EmotionType.END_QUESTLOOT, 0, getObjectId()), true);
				PacketSendUtility.sendPacket(player,
					new SM_USE_OBJECT(player.getObjectId(), getObjectId(), getTalkDelay(), CANCEL_USE_ANIMATION));
				player.getObserveController().removeObserver(observer);
				handleUseItemFinish(player);
			}, delay));
		} else {
			handleUseItemFinish(player);
		}
	}

	/**
	 * 使用交互物完成时的回调，由需要交互行为的子类覆写。
	 * Completion hook for interactive object use, overridden by subclasses with use-item behavior.
	 * @param player 玩家 / player
	 */
	protected void handleUseItemFinish(Player player) {
	}

	/**
	 * 返回交互进度条时长（毫秒）。
	 * Returns the interaction progress-bar duration in milliseconds.
	 * @return 进度条时长 / progress-bar duration
	 */
	protected int getTalkDelay() {
		return getObjectTemplate().getTalkDelay() * 1000;
	}

	/**
	 * 判断是否允许喊话。
	 * Returns whether shouting is allowed.
	 * @return 是否可喊话 / whether may shout
	 */
	@Override
	public boolean isMayShout() {
		// 临时修复；因继承关系不应依赖它 / temp fix, we shouldn't rely on it because of inheritance
		if (AIConfig.SHOUTS_ENABLE) {
			return getOwner().mayShout(0);
		}
		return false;
	}

	/**
	 * 判断是否支持移动（有移速且未冻结）。
	 * Returns whether movement is supported (has speed and not frozen).
	 * @return 是否可移动 / whether move is supported
	 */
	public boolean isMoveSupported() {
		return getOwner().getGameStats().getMovementSpeedFloat() > 0 && !this.isInSubState(AISubState.FREEZE);
	}
}
