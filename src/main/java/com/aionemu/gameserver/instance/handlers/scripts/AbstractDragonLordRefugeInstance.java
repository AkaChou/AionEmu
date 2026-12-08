package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.controllers.effect.PlayerEffectController;
import com.aionemu.gameserver.dataholders.DataManager;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.skillengine.model.Effect;
import com.aionemu.gameserver.skillengine.model.SkillTemplate;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 龙王避难所与苦难龙王避难所的共享事件处理器。
 * Shared event handler for Dragon Lord Refuge and Anguished Dragon Lord Refuge.
 * <p>两图共享主神增益、离场与登出清理、提亚马特战斗收尾和退出传送。阶段怪、掉落与场景
 * 仍由各自子类负责。
 * Both maps share the Empyrean Lord buffs, leave/logout cleanup, the Tiamat encounter finish and the exit
 * teleport. Phase NPCs, drops and scripted scenes stay in the concrete subclasses.</p>
 */
public abstract class AbstractDragonLordRefugeInstance extends GeneralInstanceHandler {
	private static final int KAISINEL_LIGHT_SKILL_ID = 20932;
	private static final int MARCHUTAN_GRACE_SKILL_ID = 20936;
	private static final long ENCOUNTER_EXIT_DELAY_MILLIS = 10000L;
	private static final int ELYOS_ARRIVAL_MOVIE_ID = 882;
	private static final int ASMODIANS_ARRIVAL_MOVIE_ID = 884;
	private static final int ELYOS_INNER_PASSAGE_MESSAGE = 1401531;
	private static final int ASMODIANS_INNER_PASSAGE_MESSAGE = 1401532;
	private static final int BATTLE_END_MESSAGE = 1401547;
	private static final int ELYOS_LORD_ATTACK_MESSAGE = 1401538;
	private static final int ASMODIANS_LORD_ATTACK_MESSAGE = 1401539;
	private static final int SPIRITUALIST_MESSAGE = 1401550;
	private static final int ELYOS_LORD_NPC_ID = 283175;
	private static final int ASMODIANS_LORD_NPC_ID = 283176;
	private static final int SPIRITUALIST_NPC_ID = 283166;
	private static final float LORD_X = 551.78796f;
	private static final float LORD_Y = 514.75494f;
	private static final float LORD_Z = 417.40436f;
	private static final float SPIRITUALIST_X = 463f;
	private static final float SPIRITUALIST_Y = 461f;
	private static final float SPIRITUALIST_Z = 417.405f;
	private static final int LORD_SUMMON_DELAY_MS = 15_000;
	private static final int RUSH_START_DELAY_MS = 25_000;

	/**
	 * 返回本图在提亚马特战斗收尾时需要清理的 NPC 模板。
	 * Return the NPC templates this map must clear when the Tiamat encounter finishes.
	 * @return 需要清理的 NPC 模板 ID / NPC template ids to clear
	 */
	protected abstract int[] encounterNpcIds();

	/**
	 * 主神击败提亚马特后清理残存敌人，并在十秒后送全员离场。
	 * Clear remaining enemies after an Empyrean Lord defeats Tiamat, then send everyone out ten seconds later.
	 */
	protected final void finishTiamatEncounter() {
		for (int npcId : encounterNpcIds()) {
			deleteNpc(npcId);
		}
		instance.doOnAllPlayers(member ->
			PacketSendUtility.sendPacket(member, SM_SYSTEM_MESSAGE.IDTIAMAT_TIAMAT_COUNTDOWN_OVER));
		scheduleInstanceTask(() -> {
			instance.doOnAllPlayers(this::onExitInstance);
			onInstanceDestroy();
		}, ENCOUNTER_EXIT_DELAY_MILLIS);
	}

	/**
	 * 玩家从该副本登出时处理。
	 * Handle a player logging out from this instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogOut(Player player) {
		removeEmpyreanLordBuffs(player);
	}

	/**
	 * 玩家离开副本时处理。
	 * Handle a player leaving the instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onLeaveInstance(Player player) {
		removeEmpyreanLordBuffs(player);
	}

	/**
	 * 移除主神赐予的战斗增益。
	 * Remove the combat buffs granted by the Empyrean Lord.
	 * @param player 玩家 / player
	 */
	protected final void removeEmpyreanLordBuffs(Player player) {
		PlayerEffectController effectController = player.getEffectController();
		effectController.removeEffect(KAISINEL_LIGHT_SKILL_ID);
		effectController.removeEffect(MARCHUTAN_GRACE_SKILL_ID);
	}

	/**
	 * 为副本内全部玩家施加凯希内尔之光。
	 * Apply Kaisinel's Light to every player inside the instance.
	 */
	protected final void kaisinelLight() {
		applyEmpyreanLordBuff(KAISINEL_LIGHT_SKILL_ID);
	}

	/**
	 * 为副本内全部玩家施加玛尔库坦的恩典。
	 * Apply Marchutan's Grace to every player inside the instance.
	 */
	protected final void marchutanGrace() {
		applyEmpyreanLordBuff(MARCHUTAN_GRACE_SKILL_ID);
	}

	private void applyEmpyreanLordBuff(int skillId) {
		for (Player player : instance.getPlayersInside()) {
			SkillTemplate skill = DataManager.SKILL_DATA.getSkillTemplate(skillId);
			Effect effect = new Effect(player, player, skill, 1, skill.getEffectsDuration(9));
			effect.initialize();
			effect.applyEffect();
		}
	}

	/**
	 * 播放主神现身迎战提亚马特的开场场景。
	 * Play the opening scene where the Empyrean Lord joins the fight against Tiamat.
	 *
	 * @param player 击杀者 / killer
	 */
	protected final void playEmpyreanLordArrivalScene(Player player) {
		boolean elyos = player.getRace() == Race.ELYOS;
		Race sceneRace = player.getRace();
		spawnCalindiDefeatRelic();
		sendMovieOnce(player, elyos ? ELYOS_ARRIVAL_MOVIE_ID : ASMODIANS_ARRIVAL_MOVIE_ID);
		// 进入内部通道，在凯希内尔对付提亚马特时摧毁其化身。 / Enter the Internal Passage and destroy Tiamat's Incarnations while Kaisinel is dealing with Tiamat.
		sendMsgByRace(elyos ? ELYOS_INNER_PASSAGE_MESSAGE : ASMODIANS_INNER_PASSAGE_MESSAGE, sceneRace, 0);
		// 与提亚马特的战斗将在 30 分钟后自动结束。 / The battle with Tiamat will automatically end in 30 minutes.
		sendMsgByRace(BATTLE_END_MESSAGE, sceneRace, 10_000);
		// 主神凯希内尔/玛尔库坦正全力进攻。 / Empyrean Lord Kaisinel/Marchutan is attacking with all his might.
		sendMsgByRace(elyos ? ELYOS_LORD_ATTACK_MESSAGE : ASMODIANS_LORD_ATTACK_MESSAGE, sceneRace, 15_000);
		// 消灭龙族通灵师，为主神施加增益。 / Eliminate the Balaur Spiritualist to grant a beneficial effect to the Empyrean Lord.
		sendMsgByRace(SPIRITUALIST_MESSAGE, sceneRace, 25_000);
		scheduleInstanceTask(() -> {
			startEmpyreanLordEvent(elyos);
			spawn(elyos ? ELYOS_LORD_NPC_ID : ASMODIANS_LORD_NPC_ID, LORD_X, LORD_Y, LORD_Z, (byte) 60);
		}, LORD_SUMMON_DELAY_MS);
		scheduleInstanceTask(() -> {
			startRushWalkEvent1();
			spawnInitialPassagePortal();
			spawn(SPIRITUALIST_NPC_ID, SPIRITUALIST_X, SPIRITUALIST_Y, SPIRITUALIST_Z, (byte) 17);
		}, RUSH_START_DELAY_MS);
	}

	/**
	 * 召唤第四阶段的首只龙族。
	 * Spawn the first phase-four dragon.
	 */
	protected abstract void spawnCalindiDefeatRelic();

	/**
	 * 召唤提亚马特内部通道的初始传送门。
	 * Spawn the first Tiamat internal-passage portal.
	 */
	protected abstract void spawnInitialPassagePortal();

	/**
	 * 启动本图的主神现身事件。
	 * Start this map's Empyrean-Lord arrival event.
	 */
	protected abstract void startEmpyreanLordEvent(boolean elyos);

	/**
	 * 启动第一波突击。
	 * Start the first rush wave.
	 */
	protected abstract void startRushWalkEvent1();

	/**
	 * 副本销毁时清理资源。
	 * Clean up resources when the instance is destroyed.
	 */
	@Override
	public void onInstanceDestroy() {
		isInstanceDestroyed = true;
		clearPlayedMovies();
	}

	/**
	 * 玩家请求退出副本时处理。
	 * Handle a player exit request.
	 * @param player 玩家 / player
	 */
	public void onExitInstance(Player player) {
		TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
	}
}
