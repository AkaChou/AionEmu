package com.aionemu.gameserver.ai2;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai2.event.AIEventLog;
import com.aionemu.gameserver.ai2.event.AIEventType;
import com.aionemu.gameserver.ai2.handler.FollowEventHandler;
import com.aionemu.gameserver.ai2.handler.FreezeEventHandler;
import com.aionemu.gameserver.ai2.manager.SimpleAttackManager;
import com.aionemu.gameserver.ai2.manager.WalkManager;
import com.aionemu.gameserver.ai2.poll.AIAnswer;
import com.aionemu.gameserver.ai2.poll.AIAnswers;
import com.aionemu.gameserver.ai2.poll.AIQuestion;
import com.aionemu.gameserver.ai2.scenario.AI2Scenario;
import com.aionemu.gameserver.ai2.scenario.AI2Scenarios;
import com.aionemu.gameserver.configs.main.AIConfig;
import com.aionemu.gameserver.controllers.attack.AttackStatus;
import com.aionemu.gameserver.dataholders.DataManager;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.VisibleObject;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.templates.item.ItemAttackType;
import com.aionemu.gameserver.model.templates.npcshout.ShoutEventType;
import com.aionemu.gameserver.model.templates.spawns.SpawnTemplate;
import com.aionemu.gameserver.spawnengine.SpawnEngine;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldPosition;
import com.google.common.base.Preconditions;
import lombok.Getter;
import lombok.Setter;

/**
 * AI2 抽象基类：管理状态、事件分发、思考锁、场景与通用钩子。
 * Abstract AI2 base: manages state, event dispatch, think lock, scenario and common hooks.
 */
@Getter
@Setter
public abstract class AbstractAI implements AI2 {

	/**
	 * 实例生效的 AI 注册名称（由引擎创建时指定，优先于注解默认值）。
	 * Active registered AI name of this instance (assigned on engine setup, overrides annotation default).
	 */
	private String aiName;

	/**
	 * AI 死亡监听器接口 / AI death listener interface
	 */
	public interface AiDeathListener {
		default void onBeforeDie(AbstractAI obj) {
		}

		void onAfterDie(AbstractAI obj);
	}

	/**
	 * 共享空监听器占位符（范式同 {@code AggroList} 的伤害监听器）：≈12.7 万 AI 各自预制一个
	 * {@code CopyOnWriteArrayList}（≈3 MB），而绝大多数 AI 从不注册死亡监听器。首次写入才物化；
	 * {@code isEmpty}/for-each/remove 在占位符上都是安全空操作，故这些调用点未改。
	 * Shared empty placeholder (same pattern as AggroList's damage listeners): every AI pre-created a
	 * CopyOnWriteArrayList (~3 MB) although almost none registers a death listener. Materialised on the first write;
	 * isEmpty/for-each/remove are no-ops on the placeholder, so those call sites stay untouched.
	 */
	private static final List<AiDeathListener> EMPTY_AI_DEATH_LISTENERS = Collections.emptyList();
	private volatile List<AiDeathListener> aiDeathListeners = EMPTY_AI_DEATH_LISTENERS;

	/**
	 * 物化 AI 死亡监听器列表：双检 + {@code synchronized (this)}，并发首次注册收敛到同一个列表。
	 * Materialises the death-listener list with a double-checked {@code synchronized (this)}.
	 *
	 * @return 可写列表 / writable list
	 */
	private List<AiDeathListener> writableAiDeathListeners() {
		List<AiDeathListener> current = aiDeathListeners;
		if (current != EMPTY_AI_DEATH_LISTENERS) {
			return current;
		}
		synchronized (this) {
			if (aiDeathListeners == EMPTY_AI_DEATH_LISTENERS) {
				aiDeathListeners = new CopyOnWriteArrayList<>();
			}
			return aiDeathListeners;
		}
	}

	public void addAiDeathListener(AiDeathListener listener) {
		writableAiDeathListeners().add(listener);
	}

	public void removeAiDeathListener(AiDeathListener listener) {
		aiDeathListeners.remove(listener);
	}

	/**
	 * 获取 AI 所有者生物（NpcAI2 以下可隐藏更具体类型）。
	 * Returns the AI owner creature (more specific types are hidden below NpcAI2).
	 * -- SETTER --
	 * 绑定所有者生物。
	 * Binds the owner creature.
	 */
	private Creature owner;
	private AIState currentState;
	private AISubState currentSubState;
	private final Lock thinkLock = new ReentrantLock();
	/**
	 * 设置调试日志开关。
	 * Sets the debug logging flag.
	 * 是否启用 / whether enable
	 */
	private boolean logging = false;
	/**
	 * 获取当前技能 ID。
	 * Returns the current skill id.
	 */
	protected int skillId;
	/**
	 * 获取当前技能等级。
	 * Returns the current skill level.
	 */
	protected int skillLevel;
	/**
	 * 获取事件日志（调试用）。
	 * Returns the event log (for debugging).
	 */
	private volatile AIEventLog eventLog;
	/**
	 * 获取当前 AI 场景。
	 * Returns the current AI scenario.
	 */
	private AI2Scenario scenario;

	/**
	 * 构造 AI，初始化为 CREATED/NONE 并清空场景。
	 * Constructs the AI, initializing CREATED/NONE state and clearing scenario.
	 */
	AbstractAI() {
		this.currentState = AIState.CREATED;
		this.currentSubState = AISubState.NONE;
		clearScenario();
	}

	/**
	 * 清空场景为无场景。
	 * Clears the scenario to no-scenario.
	 */
	public void clearScenario() {
		this.scenario = AI2Scenarios.NO_SCENARIO;
	}

	/**
	 * 获取当前主状态。
	 * Returns the current main state.
	 *
	 * @return 主状态 / main state
	 */
	@Override
	public AIState getState() {
		return currentState;
	}

	/**
	 * 判断是否处于指定主状态。
	 * Returns whether the AI is in the given main state.
	 *
	 * @param state 目标状态 / target state
	 * @return 是否匹配 / whether matching
	 */
	public final boolean isInState(AIState state) {
		return currentState == state;
	}

	/**
	 * 获取当前子状态。
	 * Returns the current sub-state.
	 *
	 * @return 子状态 / sub-state
	 */
	@Override
	public AISubState getSubState() {
		return currentSubState;
	}

	/**
	 * 判断是否处于指定子状态。
	 * Returns whether the AI is in the given sub-state.
	 *
	 * @param subState 目标子状态 / target sub-state
	 * @return 是否匹配 / whether matching
	 */
	public final boolean isInSubState(AISubState subState) {
		return currentSubState == subState;
	}

	/**
	 * 获取 AI 名称（优先使用实例设置的 {@link #aiName}，否则取 {@link AIName} 声明的首个主名称，未标注时为 "noname"）。
	 * Returns the AI name (prefers instance {@link #aiName}, falls back to first name from {@link AIName}, or "noname").
	 *
	 * @return AI 名称 / AI name
	 */
	@Override
	public String getName() {
		if (aiName != null) {
			return aiName;
		}
		if (getClass().isAnnotationPresent(AIName.class)) {
			AIName annotation = getClass().getAnnotation(AIName.class);
			String value = annotation.value();
			int commaIndex = value.indexOf(',');
			return commaIndex >= 0 ? value.substring(0, commaIndex).trim() : value.trim();
		}
		return "noname";
	}

	/**
	 * 判断当前状态是否允许处理该事件。
	 * Returns whether the current state allows handling the given event.
	 *
	 * @param eventType 事件类型 / event type
	 * @return 是否可处理 / whether handleable
	 */
	protected boolean canHandleEvent(AIEventType eventType) {
		return switch (this.currentState) {
			case DESPAWNED -> StateEvents.DESPAWN_EVENTS.hasEvent(eventType);
			case DIED -> StateEvents.DEAD_EVENTS.hasEvent(eventType);
			case CREATED -> StateEvents.CREATED_EVENTS.hasEvent(eventType);
			default -> switch (eventType) {
				case DIALOG_START, DIALOG_FINISH -> isNonFightingState();
				case CREATURE_MOVED ->
					getName().equals("trap") || currentState != AIState.FIGHT && isNonFightingState();
				default -> true;
			};
		};
	}

	/**
	 * 判断是否处于非战斗状态（WALKING 或 IDLE）。
	 * Returns whether the AI is in a non-fighting state (WALKING or IDLE).
	 *
	 * @return 是否非战斗 / whether non-fighting
	 */
	public boolean isNonFightingState() {
		return currentState == AIState.WALKING || currentState == AIState.IDLE;
	}

	/**
	 * 若状态不同则切换主状态。
	 * Changes the main state if it differs from the current one.
	 *
	 * @param newState 新状态 / new state
	 * @return 是否发生切换 / whether the state changed
	 */
	public synchronized boolean setStateIfNot(AIState newState) {
		if (this.currentState == newState) {
			if (this.isLogging()) {
				AI2Logger.info(this, "Can't change state to " + newState + " from " + currentState);
			}
			return false;
		}
		if (this.isLogging()) {
			AI2Logger.info(this, "Setting AI state to " + newState);
			if (this.currentState == AIState.DIED && newState == AIState.FIGHT) {
				StackTraceElement[] stack = new Throwable().getStackTrace();
				for (StackTraceElement elem : stack) {
					AI2Logger.info(this, elem.toString());
				}
			}
		}
		if (this.currentState == AIState.FIGHT && newState != AIState.FIGHT
			&& this.currentSubState == AISubState.TARGET_LOST) {
			this.currentSubState = AISubState.NONE;
		}
		this.currentState = newState;
		return true;
	}

	/**
	 * 若子状态不同则切换子状态。
	 * Changes the sub-state if it differs from the current one.
	 *
	 * @param newSubState 新子状态 / new sub-state
	 * @return 是否发生切换 / whether the sub-state changed
	 */
	public synchronized boolean setSubStateIfNot(AISubState newSubState) {
		if (this.currentSubState == newSubState) {
			if (this.isLogging()) {
				AI2Logger.info(this, "Can't change substate to " + newSubState + " from " + currentSubState);
			}
			return false;
		}
		if (this.isLogging()) {
			AI2Logger.info(this, "Setting AI substate to " + newSubState);
		}
		this.currentSubState = newSubState;
		return true;
	}

	/**
	 * 接收通用事件并在允许时分发处理。
	 * Receives a general event and dispatches it when allowed.
	 *
	 * @param event 事件类型 / event type
	 */
	@Override
	public void onGeneralEvent(AIEventType event) {
		if (canHandleEvent(event)) {
			if (this.isLogging()) {
				AI2Logger.info(this, "General event " + event);
			}
			handleGeneralEvent(event);
		}
	}

	/**
	 * 接收生物相关事件并在允许时分发处理。
	 * Receives a creature event and dispatches it when allowed.
	 *
	 * @param event    事件类型 / event type
	 * @param creature 相关生物 / related creature
	 */
	@Override
	public void onCreatureEvent(AIEventType event, Creature creature) {
		Preconditions.checkNotNull(creature, "Creature must not be null");
		if (canHandleEvent(event)) {
			if (this.isLogging()) {
				AI2Logger.info(this, "Creature event " + event + ": " + creature.getObjectTemplate().getTemplateId());
			}
			handleCreatureEvent(event, creature);
		}
	}

	@Override
	public void onAttacked(Creature attacker, AttackStatus status) {
		Preconditions.checkNotNull(attacker, "Attacker must not be null");
		if (canHandleEvent(AIEventType.ATTACK)
			&& !DataManager.TRIBE_RELATIONS_DATA.isFriendlyRelation(getOwner().getTribe(), attacker.getTribe())) {
			handleAttack(attacker, status);
			logEvent(AIEventType.ATTACK);
		}
	}

	@Override
	public void onSpelled(Creature caster, int skillId, int skillLevel) {
		Preconditions.checkNotNull(caster, "Caster must not be null");
		if (canHandleEvent(AIEventType.SPELLED)) {
			handleSpelled(caster, skillId, skillLevel);
			logEvent(AIEventType.SPELLED);
		}
	}

	/**
	 * 接收自定义事件并分发处理。
	 * Receives a custom event and dispatches it.
	 *
	 * @param eventId 事件 ID / event id
	 * @param args    参数 / arguments
	 */
	@Override
	public void onCustomEvent(int eventId, Object... args) {
		if (this.isLogging()) {
			AI2Logger.info(this, "Custom event - id = " + eventId);
		}
		handleCustomEvent(eventId, args);
	}

	/**
	 * 获取所有者对象 ID。
	 * Returns the owner's object id.
	 *
	 * @return 对象 ID / object id
	 */
	public int getObjectId() {
		return owner.getObjectId();
	}

	/**
	 * 获取世界坐标。
	 * Returns the world position.
	 *
	 * @return 世界坐标 / world position
	 */
	public WorldPosition getPosition() {
		return owner.getPosition();
	}

	/**
	 * 获取当前目标。
	 * Returns the current target.
	 *
	 * @return 目标对象 / target object
	 */
	public VisibleObject getTarget() {
		return owner.getTarget();
	}

	/**
	 * 判断所有者是否已死亡。
	 * Returns whether the owner is already dead.
	 *
	 * @return 是否已死亡 / whether already dead
	 */
	public boolean isAlreadyDead() {
		return owner.getLifeStats().isAlreadyDead();
	}

	/**
	 * 尝试获取思考锁（非阻塞）。
	 * Tries to acquire the think lock (non-blocking).
	 *
	 * @return 是否获取成功 / whether acquired
	 */
	public final boolean tryLockThink() {
		return thinkLock.tryLock();
	}

	/**
	 * 释放思考锁。
	 * Releases the think lock.
	 */
	public final void unlockThink() {
		thinkLock.unlock();
	}

	/**
	 * 是否开启调试日志。
	 * Returns whether debug logging is enabled.
	 *
	 * @return 是否记录日志 / whether logging
	 */
	@Override
	public final boolean isLogging() {
		return logging;
	}

	/**
	 * 处理激活 / Handle activate
	 */
	protected abstract void handleActivate();

	/**
	 * 处理停用 / Handle deactivate
	 */
	protected abstract void handleDeactivate();

	/**
	 * 处理刷新完成 / Handle spawned
	 */
	protected abstract void handleSpawned();

	/**
	 * 处理重生 / Handle respawned
	 */
	protected abstract void handleRespawned();

	/**
	 * 处理消失 / Handle despawned
	 */
	protected abstract void handleDespawned();

	/**
	 * 处理死亡 / Handle died
	 */
	protected abstract void handleDied();

	/**
	 * 处理被指定生物击杀 / Handle killed by creature
	 */
	protected abstract void handleKilled(Creature killer);

	/**
	 * 处理移动校验 / Handle move validate
	 */
	protected abstract void handleMoveValidate();

	/**
	 * 处理到达路径点 / Handle move arrived
	 */
	protected abstract void handleMoveArrived();

	/**
	 * 处理攻击完成 / Handle attack complete
	 */
	protected abstract void handleAttackComplete();

	/**
	 * 处理结束攻击 / Handle finish attack
	 */
	protected abstract void handleFinishAttack();

	/**
	 * 处理到达目标 / Handle target reached
	 */
	protected abstract void handleTargetReached();

	/**
	 * 处理目标过远 / Handle target too far
	 */
	protected abstract void handleTargetTooFar();

	/**
	 * 处理放弃目标 / Handle target giveup
	 */
	protected abstract void handleTargetGiveup();

	/**
	 * 处理不在出生点 / Handle not at home
	 */
	protected abstract void handleNotAtHome();

	/**
	 * 处理返回出生点 / Handle back home
	 */
	protected abstract void handleBackHome();

	/**
	 * 处理掉落注册完成 / Handle drop registered
	 */
	protected abstract void handleDropRegistered();

	/**
	 * 处理被攻击 / Handle attack
	 */
	protected abstract void handleAttack(Creature creature);

	protected void handleAttack(Creature creature, AttackStatus status) {
		handleAttack(creature);
	}

	/**
	 * 处理生物需要支援 / Handle creature needs support
	 */
	protected abstract boolean handleCreatureNeedsSupport(Creature creature);

	/**
	 * 处理守卫反击攻击者 / Handle guard against attacker
	 */
	protected abstract boolean handleGuardAgainstAttacker(Creature creature);

	/**
	 * 处理看见生物 / Handle creature see
	 */
	protected abstract void handleCreatureSee(Creature creature);

	/**
	 * 处理看不见生物 / Handle creature not see
	 */
	protected abstract void handleCreatureNotSee(Creature creature);

	/**
	 * 处理生物移动 / Handle creature moved
	 */
	protected abstract void handleCreatureMoved(Creature creature);

	/**
	 * 处理生物仇恨 / Handle creature aggro
	 */
	protected abstract void handleCreatureAggro(Creature creature);

	/**
	 * 处理技能成功作用事件 / Handle successfully affected by skill
	 */
	protected abstract void handleSpelled(Creature caster, int skillId, int skillLevel);

	/**
	 * 处理目标变更 / Handle target changed
	 */
	protected abstract void handleTargetChanged(Creature creature);

	/**
	 * 处理开始跟随 / Handle follow me
	 */
	protected abstract void handleFollowMe(Creature creature);

	/**
	 * 处理停止跟随 / Handle stop follow me
	 */
	protected abstract void handleStopFollowMe(Creature creature);

	/**
	 * 处理对话开始 / Handle dialog start
	 */
	protected abstract void handleDialogStart(Player player);

	/**
	 * 处理对话结束 / Handle dialog finish
	 */
	protected abstract void handleDialogFinish(Player player);

	/**
	 * 处理自定义事件 / Handle custom event
	 */
	protected abstract void handleCustomEvent(int eventId, Object... args);

	/**
	 * 处理模式喊话。
	 * Handles a pattern shout.
	 *
	 * @param event       喊话事件 / shout event
	 * @param pattern     模式字符串 / pattern
	 * @param skillNumber 技能编号 / skill number
	 * @return 是否已处理 / whether handled
	 */
	public abstract boolean onPatternShout(ShoutEventType event, String pattern, int skillNumber);

	/**
	 * 分发通用事件到具体处理器（带回调注解）。
	 * Dispatches a general event to the concrete handler (with callback annotation).
	 *
	 * @param event 事件类型 / event type
	 */
	protected void handleGeneralEvent(AIEventType event) {
		if (this.isLogging()) {
			AI2Logger.info(this, "Handle general event " + event);
		}
		logEvent(event);
		switch (event) {
			case MOVE_VALIDATE:
				handleMoveValidate();
				break;
			case MOVE_ARRIVED:
				handleMoveArrived();
				break;
			case SPAWNED:
				handleSpawned();
				break;
			case RESPAWNED:
				handleRespawned();
				break;
			case DESPAWNED:
				handleDespawned();
				break;
			case DIED:
				if (!aiDeathListeners.isEmpty()) {
					for (AiDeathListener listener : aiDeathListeners) {
						listener.onBeforeDie(this);
					}
				}
				handleDied();
				if (!aiDeathListeners.isEmpty()) {
					for (AiDeathListener listener : aiDeathListeners) {
						listener.onAfterDie(this);
					}
				}
				break;
			case ATTACK_COMPLETE:
				handleAttackComplete();
				break;
			case ATTACK_FINISH:
				handleFinishAttack();
				break;
			case TARGET_REACHED:
				handleTargetReached();
				break;
			case TARGET_TOOFAR:
				handleTargetTooFar();
				break;
			case TARGET_GIVEUP:
				handleTargetGiveup();
				break;
			case NOT_AT_HOME:
				handleNotAtHome();
				break;
			case BACK_HOME:
				handleBackHome();
				break;
			case ACTIVATE:
				handleActivate();
				break;
			case DEACTIVATE:
				handleDeactivate();
				break;
			case FREEZE:
				FreezeEventHandler.onFreeze(this);
				break;
			case UNFREEZE:
				FreezeEventHandler.onUnfreeze(this);
				break;
			case DROP_REGISTERED:
				handleDropRegistered();
				break;
			default:
				break;
		}
	}

	/**
	 * 在开启 EVENT_DEBUG 时记录事件。
	 * Logs the event when EVENT_DEBUG is enabled.
	 *
	 * @param event 事件类型 / event type
	 */
	protected void logEvent(AIEventType event) {
		if (AIConfig.EVENT_DEBUG) {
			if (eventLog == null) {
				synchronized (this) {
					if (eventLog == null) {
						eventLog = new AIEventLog(10);
					}
				}
			}
			eventLog.addFirst(event);
		}
	}

	/**
	 * 分发生物相关事件到具体处理器。
	 * Dispatches a creature event to the concrete handler.
	 *
	 * @param event    事件类型 / event type
	 * @param creature 相关生物 / related creature
	 */
	void handleCreatureEvent(AIEventType event, Creature creature) {
		switch (event) {
			case DIED:
				handleKilled(creature);
				break;
			case ATTACK:
				if (DataManager.TRIBE_RELATIONS_DATA.isFriendlyRelation(getOwner().getTribe(), creature.getTribe())) {
					return;
				}
				handleAttack(creature);
				logEvent(event);
				break;
			case CREATURE_NEEDS_SUPPORT:
				if (!handleCreatureNeedsSupport(creature)) {
					if (creature.getTarget() instanceof Creature targetCreature) {
						if (!handleCreatureNeedsSupport(targetCreature)
							&& !handleGuardAgainstAttacker(creature)) {
							handleGuardAgainstAttacker(targetCreature);
						}
					}
				}
				logEvent(event);
				break;
			case CREATURE_SEE:
				handleCreatureSee(creature);
				break;
			case CREATURE_NOT_SEE:
				handleCreatureNotSee(creature);
				break;
			case CREATURE_MOVED:
				handleCreatureMoved(creature);
				break;
			case CREATURE_AGGRO:
				handleCreatureAggro(creature);
				logEvent(event);
				break;
			case TARGET_CHANGED:
				handleTargetChanged(creature);
				break;
			case FOLLOW_ME:
				handleFollowMe(creature);
				logEvent(event);
				break;
			case STOP_FOLLOW_ME:
				handleStopFollowMe(creature);
				logEvent(event);
				break;
			case DIALOG_START:
				handleDialogStart((Player) creature);
				logEvent(event);
				break;
			case DIALOG_FINISH:
				// 服务端关闭对话（0x5d8 / CM_CLOSE_DIALOG 收尾）必须终结 TALK 子状态，
				// 缺失会让巡逻对话 NPC 停在半路永不恢复（2026-10-06 NPC 203111/任务 14110 事故）。
				// Server-side dialog close must end the TALK substate; without this dispatch a
				// patrolling dialog NPC stalls mid-route forever (2026-10-06 NPC 203111/quest 14110 incident).
				handleDialogFinish((Player) creature);
				logEvent(event);
				break;
			default:
				break;
		}
	}

	/**
	 * 投票式查询：先问实例，再处理通用问题。
	 * Polls a question: instance first, then common questions.
	 *
	 * @param question 问题 / question
	 * @return 是否肯定 / whether positive
	 */
	@Override
	public boolean poll(AIQuestion question) {
		AIAnswer instanceAnswer = pollInstance(question);
		if (instanceAnswer != null) {
			return instanceAnswer.isPositive();
		}
		return switch (question) {
			case DESTINATION_REACHED -> isDestinationReached();
			case CAN_SPAWN_ON_DAYTIME_CHANGE -> isCanSpawnOnDaytimeChange();
			case CAN_SHOUT -> isMayShout();
			default -> false;
		};
	}

	/**
	 * 向具体 AI 实例投票；无特有答案时返回 null。
	 * Polls the concrete AI instance; returns null when no specific answer.
	 *
	 * @param question 问题 / question
	 * @return 答案或 null / answer or null
	 */
	protected AIAnswer pollInstance(AIQuestion question) {
		return null;
	}

	/**
	 * 询问问题，默认否定。
	 * Asks a question; defaults to negative.
	 *
	 * @param question 问题 / question
	 * @return 答案对象 / answer object
	 */
	@Override
	public AIAnswer ask(AIQuestion question) {
		return AIAnswers.NEGATIVE;
	}

	/**
	 * 按当前状态判断是否已到达目的地。
	 * Returns whether the destination is reached based on current state.
	 *
	 * @return 是否已到达 / whether reached
	 */
	protected boolean isDestinationReached() {
		AIState state = currentState;
		return switch (state) {
			case FEAR -> MathUtil.isNearCoordinates(getOwner(), owner.getMoveController().getTargetX2(),
				owner.getMoveController().getTargetY2(), owner.getMoveController().getTargetZ2(), 1);
			case FIGHT -> SimpleAttackManager.isTargetInAttackRange((Npc) owner);
			case RETURNING -> ((Npc) owner).getMoveController().isHomeReturnDestinationReached();
			case FOLLOWING -> FollowEventHandler.isInRange(this, getOwner().getTarget());
			case WALKING -> currentSubState == AISubState.TALK || WalkManager.isArrivedAtPoint((NpcAI2) this);
			default -> true;
		};
	}

	/**
	 * 昼夜切换时是否允许刷新（仅 DESPAWNED/CREATED）。
	 * Returns whether spawn on daytime change is allowed (only DESPAWNED/CREATED).
	 *
	 * @return 是否允许 / whether allowed
	 */
	protected boolean isCanSpawnOnDaytimeChange() {
		return currentState == AIState.DESPAWNED || currentState == AIState.CREATED;
	}

	/**
	 * 是否允许喊话。
	 * Returns whether shouting is allowed.
	 *
	 * @return 是否可喊话 / whether may shout
	 */
	public abstract boolean isMayShout();

	/**
	 * 选择攻击意图。
	 * Chooses the next attack intention.
	 *
	 * @return 攻击意图 / attack intention
	 */
	public abstract AttackIntention chooseAttackIntention();

	/**
	 * 处理对话框选择，默认不处理。
	 * Handles dialog select; not handled by default.
	 *
	 * @return 默认 false / always false
	 */
	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		return false;
	}

	/**
	 * 在与所有者相同世界/实例中刷新对象。
	 * Spawns an object in the same world/instance as the AI owner.
	 *
	 * @param npcId   NPC ID / NPC id
	 * @param x       X 坐标 / x
	 * @param y       Y 坐标 / y
	 * @param z       Z 坐标 / z
	 * @param heading 朝向 / heading
	 * @return 刷新的对象 / spawned object
	 */
	protected VisibleObject spawn(int npcId, float x, float y, float z, byte heading) {
		return spawn(owner.getWorldId(), npcId, x, y, z, heading, 0, getPosition().getInstanceId());
	}

	/**
	 * 在与所有者相同世界/实例中刷新带 entityId 的对象。
	 * Spawns an object with entityId in the same world/instance as the AI owner.
	 *
	 * @param npcId    NPC ID / NPC id
	 * @param x        X 坐标 / x
	 * @param y        Y 坐标 / y
	 * @param z        Z 坐标 / z
	 * @param heading  朝向 / heading
	 * @param entityId 实体 ID / entity id
	 * @return 刷新的对象 / spawned object
	 */
	protected VisibleObject spawn(int npcId, float x, float y, float z, byte heading, int entityId) {
		return spawn(owner.getWorldId(), npcId, x, y, z, heading, entityId, getPosition().getInstanceId());
	}

	/**
	 * 按完整参数刷新对象。
	 * Spawns an object with full parameters.
	 *
	 * @param worldId    世界 ID / world id
	 * @param npcId      NPC ID / NPC id
	 * @param x          X 坐标 / x
	 * @param y          Y 坐标 / y
	 * @param z          Z 坐标 / z
	 * @param heading    朝向 / heading
	 * @param entityId   实体 ID / entity id
	 * @param instanceId 副本实例 ID / instance id
	 * @return 刷新的对象 / spawned object
	 */
	protected VisibleObject spawn(int worldId, int npcId, float x, float y, float z, byte heading, int entityId,
								  int instanceId) {
		SpawnTemplate template = SpawnEngine.addNewSingleTimeSpawn(worldId, npcId, x, y, z, heading);
		template.setEntityId(entityId);
		return SpawnEngine.spawnObject(template, instanceId);
	}

	/**
	 * 在玩家当前坐标延迟刷新一个 NPC。
	 * Spawns one NPC at the player's current coordinates after a delay.
	 *
	 * @param player      目标玩家 / target player
	 * @param npcId       NPC ID / NPC id
	 * @param delayMillis 刷新延迟 / spawn delay
	 */
	protected final void spawnNpcAtPlayerWithDelay(Player player, int npcId, int delayMillis) {
		scheduleNpcSpawnsAtPlayer(player, delayMillis, () -> new int[] {npcId});
	}

	/**
	 * 在玩家当前坐标按指定延迟随机刷新一个候选 NPC。
	 * Spawns one randomly selected candidate NPC at the player's coordinates after a delay.
	 */
	protected final void spawnRandomNpcAtPlayerWithDelay(Player player, int delayMillis, int... npcIds) {
		scheduleNpcSpawnsAtPlayer(player, delayMillis, () -> new int[] {Rnd.get(npcIds)});
	}

	/**
	 * 在玩家当前坐标按指定延迟依次刷新一组固定 NPC。
	 * Spawns a fixed group of NPCs at the player's coordinates after a delay.
	 */
	protected final void spawnNpcGroupAtPlayerWithDelay(Player player, int delayMillis, int... npcIds) {
		scheduleNpcSpawnsAtPlayer(player, delayMillis, () -> npcIds);
	}

	private void scheduleNpcSpawnsAtPlayer(Player player, int delayMillis, Supplier<int[]> npcIds) {
		float x = player.getX();
		float y = player.getY();
		float z = player.getZ();
		if (x > 0 && y > 0 && z > 0) {
			ThreadPoolManager.getInstance().schedule(() -> {
				if (!isAlreadyDead()) {
					for (int npcId : npcIds.get()) {
						spawn(npcId, x, y, z, (byte) 0);
					}
				}
			}, delayMillis);
		}
	}

	/**
	 * 修改对自身伤害，默认原样返回。
	 * Modifies incoming damage; returns original by default.
	 */
	@Override
	public int modifyDamage(int damage) {
		return damage;
	}

	/**
	 * 修改所有者造成的伤害，默认原样返回。
	 * Modifies owner damage; returns original by default.
	 */
	@Override
	public int modifyOwnerDamage(int damage) {
		return damage;
	}

	/**
	 * 处理其他 NPC 的个体事件，默认空实现。
	 * Handles individual NPC event; empty by default.
	 */
	@Override
	public void onIndividualNpcEvent(Creature npc) {
	}

	/**
	 * 修改治疗值，默认原样返回。
	 * Modifies heal value; returns original by default.
	 */
	@Override
	public int modifyHealValue(int value) {
		return value;
	}

	/**
	 * 修改命中/精准值，默认原样返回。
	 * Modifies maccuracy value; returns original by default.
	 */
	@Override
	public int modifyMaccuracy(int value) {
		return value;
	}

	/**
	 * 修改感知范围，默认原样返回。
	 * Modifies sensory range; returns original by default.
	 */
	@Override
	public int modifySensoryRange(int value) {
		if (currentState == AIState.RETURNING && owner instanceof Npc npc) {
			var definition = DataManager.NPC_PATH_BEHAVIOR_DATA == null ? null
				: DataManager.NPC_PATH_BEHAVIOR_DATA.get(npc.getNpcId());
			return value * (definition == null ? 50 : Math.max(0, definition.returnSensoryPercent())) / 100;
		}
		return value;
	}

	/**
	 * 修改攻击类型，默认原样返回。
	 * Modifies attack type; returns original by default.
	 */
	@Override
	public ItemAttackType modifyAttackType(ItemAttackType type) {
		return type;
	}
}
