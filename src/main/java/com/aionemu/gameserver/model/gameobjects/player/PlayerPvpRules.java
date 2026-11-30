package com.aionemu.gameserver.model.gameobjects.player;

import java.util.List;

import com.aionemu.gameserver.dataholders.DataManager;
import com.aionemu.gameserver.model.NpcType;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.TribeClass;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.templates.npc.AbyssNpcType;
import com.aionemu.gameserver.model.templates.zone.ZoneType;
import com.aionemu.gameserver.services.events.FFAService;
import com.aionemu.gameserver.world.World;
import com.aionemu.gameserver.world.zone.ZoneInstance;

/**
 * 玩家 PvP 判定规则域。
 * Player PvP-rule domain.
 * <p>该类型只服务 {@link Player}：负责世界 PvP 开关、PvP 禁区与同族 PvP 区域判定。
 * 公开关系入口仍保留在 {@link Player}，此处为无状态静态策略。
 * This type only serves {@link Player}: it owns world PvP flags, PvP-disabled zones and same-race
 * PvP zone checks. The public relation entry points stay on {@link Player}; this is a stateless
 * static policy.</p>
 */
final class PlayerPvpRules {

	private PlayerPvpRules() {
	}

	/**
	 * 判断两个玩家是否满足 PvP 规则。
	 * Decides whether two players satisfy the PvP rules.
	 * @param player 当前玩家 / current player
	 * @param enemy 目标玩家 / target player
	 * @return 满足 PvP 规则时为 true / true when PvP rules allow it
	 */
	static boolean canPvP(Player player, Player enemy) {
		int worldId = enemy.getWorldId();
		if (!enemy.getRace().equals(player.getRace())) {
			if (World.getInstance().getWorldMap(player.getWorldId()).isPvpAllowed()) {
				return !isInDisablePvPZone(player) && !isInDisablePvPZone(enemy);
			} else {
				return isInPvPZone(player) && isInPvPZone(enemy);
			}
		} else {
			if (worldId != 210020000 && // Elten.
					worldId != 210040000 && // Heiron.
					worldId != 210060000 && // Theobomos.
					worldId != 210070000 && // Cygnea.
					worldId != 210100000 && // Iluma.
					worldId != 210050000 && // Inggison.
					worldId != 220020000 && // Morheim.
					worldId != 220040000 && // Beluslan.
					worldId != 220050000 && // Brusthonin.
					worldId != 220080000 && // Enshar.
					worldId != 220110000 && // Norsvold.
					worldId != 220070000 && // Gelkmaros.
					worldId != 220140000 && // Gelkmaros [Master Server].
					// \\//\\//\\//\\//\\//
					worldId != 400010000 && // Reshanta.
					// \\//帕内斯特拉//\\// / \\//Panesterra//\\//
					worldId != 400020000 && // 贝洛斯 / Belus.
					worldId != 400040000 && // Aspida.
					worldId != 400050000 && // Atanatos.
					worldId != 400060000 && // Disillon.
					// \\//\\//\\//\\//\\//
					worldId != 600040000 && // Tiamaranta's Eye.
					worldId != 600041000 && // Tiamaranta's Eye [Master Server].
					worldId != 600050000 && // Katalam.
					worldId != 600090000 && // Kaldor.
					worldId != 600100000 && // Levinshor.
					worldId != 600010000 && // Silentera Canyon.
					worldId != 600110000) { // Silentera Canyon [Master Server].
				return player.isInsideZoneType(ZoneType.PVP)
						&& enemy.isInsideZoneType(ZoneType.PVP)
						&& !player.isInSameTeam(enemy);
			}
		}
		return false;
	}

	/**
	 * 判断玩家是否将另一玩家视为敌人。
	 * Decides whether a player treats another player as an enemy.
	 * @param player 当前玩家 / current player
	 * @param enemy 目标玩家 / target player
	 * @return 目标为敌人时为 true / true when the target is an enemy
	 */
	static boolean isEnemyFrom(Player player, Player enemy) {
		if (player.getAdminEnmity() > 1 || enemy.getAdminEnmity() > 1) {
			return false;
		}
		if (enemy.isInPvEMode() || player.isInPvEMode()) {
			return false;
		}
		if (player.sameObjectId(enemy.getObjectId())) {
			return false;
		}
		if (enemy.getBattleground() != null && player.getBattleground() != null) {
			return true;
		}
		if (FFAService.getInstance().isInArena(enemy) && enemy.isFFA()) {
			return true;
		}
		if (!enemy.getRace().equals(player.getRace()) || player.getController().isDueling(enemy) || enemy.isBandit()) {
			return true;
		}
		if (enemy.isInPkMode() || player.isInPkMode()) {
			return !player.isInSameTeam(enemy);
		}
		if (player.isBandit()) {
			return true;
		}
		return canPvP(player, enemy) || player.getController().isDueling(enemy);
	}

	/**
	 * 判断是否应在玩家头顶显示仇恨图标。
	 * Decides whether the aggro icon should be shown for another player.
	 * @param player 当前玩家 / current player
	 * @param other 目标玩家 / target player
	 * @return 应显示仇恨图标时为 true / true when the aggro icon should be shown
	 */
	static boolean isAggroIconTo(Player player, Player other) {
		if (player.getAdminEnmity() > 1 || other.getAdminEnmity() > 1) {
			return true;
		}
		if (other.isBandit() || player.isBandit()) {
			return true;
		}
		return !other.getRace().equals(player.getRace()) || other.getBattleground() != null
				|| FFAService.getInstance().isInArena(other) && other.isFFA() || other.isBandit();
	}

	/**
	 * 判断是否应将 NPC 视为仇恨目标。
	 * Decides whether an NPC should be treated as an aggro target.
	 * @param player 当前玩家 / current player
	 * @param npc 目标 NPC / target NPC
	 * @return 应显示仇恨图标时为 true / true when the aggro icon should be shown
	 */
	static boolean isAggroIconTo(Player player, Npc npc) {
		Race race = npc.getRace();
		TribeClass tribe = npc.getTribe();
		if (player.getAdminEnmity() == 1 || player.getAdminEnmity() == 3) {
			return true;
		}
		// 按部落例外 / Exception by Tribe
		if (tribe == TribeClass.USEALL) {
			return false;
		}
		// AbyssType != NONE -> SiegeNpc。
		if (npc.getObjectTemplate().getAbyssNpcType() != AbyssNpcType.NONE) {
			return checkSiegeRelations(player, npc);
		}
		if (npc.getObjectTemplate().getNpcType().equals(NpcType.PEACE)) {
			return false;
		}
		if (npc.getObjectTemplate().getNpcType().equals(NpcType.INVULNERABLE)) {
			return false;
		}
		if (npc.getObjectTemplate().getNpcType() == NpcType.NON_ATTACKABLE
				&& (npc.getWorldId() == 310010000 || npc.getWorldId() == 320010000)) {
			return false;
		}
		return switch (player.getTribe()) {
			case PC -> {
				if (race == Race.ASMODIANS || tribe == null || tribe.isDarkGuard()) {
					yield true;
				}
				yield DataManager.TRIBE_RELATIONS_DATA.isAggressiveRelation(tribe, TribeClass.PC);
			}
			case PC_DARK -> {
				if (race == Race.ELYOS || tribe == null || tribe.isLightGuard()) {
					yield true;
				}
				yield DataManager.TRIBE_RELATIONS_DATA.isAggressiveRelation(tribe, TribeClass.PC_DARK);
			}
			default -> false;
		};
	}

	/**
	 * 判断攻城 NPC 与玩家的敌对关系。
	 * Resolves the hostile relation between a siege NPC and a player.
	 * @param player 当前玩家 / current player
	 * @param npc 攻城 NPC / siege NPC
	 * @return 敌对时为 true / true when hostile
	 */
	static boolean checkSiegeRelations(Player player, Npc npc) {
		Race race = npc.getRace();
		NpcType npcType = npc.getNpcType();
		TribeClass tribe = npc.getTribe();
		// 神器不能是敌人 / Artifact can't be Enemy
		if (npc.getObjectTemplate().getAbyssNpcType().equals(AbyssNpcType.ARTIFACT)) {
			return false;
		}
		// 例外友方龙族 / Exception friendly Balaur's
		if (race == Race.DRAKAN && npcType == NpcType.NON_ATTACKABLE) {
			return false;
		}
		switch (player.getRace()) {
			case ELYOS:
				// 天族之门 / Elyos Gate
				if (race == Race.PC_LIGHT_CASTLE_DOOR)
					return false;
				// 天族将军 / Elyos General
				if (race == Race.GCHIEF_LIGHT)
					return false;
				// 天族传送者 / Elyos Teleporter
				if (race == Race.TELEPORTER && tribe == TribeClass.GENERAL)
					return false;
				// 天族护盾发生器 / Elyos Shield generators
				if ((race == Race.CONSTRUCT || race == Race.BARRIER)
						&& (tribe == TribeClass.GENERAL || tribe == TribeClass.F4GUARD_LIGHT))
					return false;
				break;
			case ASMODIANS:
				// 魔族之门 / Asmo Gate
				if (race == Race.PC_DARK_CASTLE_DOOR)
					return false;
				// 魔族将军 / Asmo General
				if (race == Race.GCHIEF_DARK)
					return false;
				// 魔族传送者 / Asmo Teleporter
				if (race == Race.TELEPORTER && tribe == TribeClass.GENERAL_DARK)
					return false;
				// 天族护盾发生器 / Elyos Shield generators
				if ((race == Race.CONSTRUCT || race == Race.BARRIER)
						&& (tribe == TribeClass.GENERAL_DARK || tribe == TribeClass.F4GUARD_DARK))
					return false;
				break;
			default:
				break;
		}
		return player.getRace() != race;
	}

	private static boolean isInDisablePvPZone(Player player) {
		List<ZoneInstance> zones = player.getPosition().getMapRegion().getZones(player);
		for (ZoneInstance zone : zones) {
			if (!zone.isPvpAllowed()) {
				return true;
			}
		}
		return false;
	}

	private static boolean isInPvPZone(Player player) {
		List<ZoneInstance> zones = player.getPosition().getMapRegion().getZones(player);
		for (ZoneInstance zone : zones) {
			if (!zone.isPvpAllowed()) {
				return true;
			}
		}
		return false;
	}
}
