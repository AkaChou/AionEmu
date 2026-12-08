package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.controllers.effect.PlayerEffectController;
import com.aionemu.gameserver.dataholders.DataManager;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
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
