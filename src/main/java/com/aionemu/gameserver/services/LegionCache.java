package com.aionemu.gameserver.services;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.aionemu.gameserver.model.team.legion.Legion;
import com.aionemu.gameserver.model.team.legion.LegionMember;
import com.aionemu.gameserver.model.team.legion.LegionMemberEx;
import com.aionemu.gameserver.world.container.LegionContainer;
import com.aionemu.gameserver.world.container.LegionMemberContainer;

/**
 * 军团缓存域：维护已加载军团与成员的进程内索引，并按需从数据库回填。
 * Legion cache domain: keeps the in-process index of loaded legions and members, filling from the database on demand.
 * <p>本类从 {@link LegionService} 拆出，只负责缓存与加载；业务规则仍由宿主及其伴生域决定。</p>
 * <p>Split out of {@link LegionService}; this class only owns caching and loading, while business rules stay
 * with the host and its companion domains.</p>
 */
final class LegionCache {

	/**
	 * 宿主军团服务。 / hosting legion service.
	 */
	private final LegionService service;

	/**
	 * 已加载军团索引。 / index of loaded legions.
	 */
	private final LegionContainer legions = new LegionContainer();

	/**
	 * 已加载成员索引。 / index of loaded members.
	 */
	private final LegionMemberContainer members = new LegionMemberContainer();

	/**
	 * 绑定宿主军团服务。
	 * Binds the hosting legion service.
	 *
	 * @param service 军团服务 / legion service
	 */
	LegionCache(LegionService service) {
		this.service = service;
	}

	/**
	 * 返回已缓存军团的迭代器（快照）。
	 * Returns a snapshot iterator over cached legions.
	 *
	 * @return 军团迭代器 / legion iterator
	 */
	Iterator<Legion> iterator() {
		return legions.iterator();
	}

	/**
	 * 按名称获取军团（缓存优先，未命中则读库并回填）。
	 * Gets a legion by name (cache first, database fallback and fill).
	 *
	 * @param name 军团名称 / legion name
	 * @return 军团或 null / legion, or null
	 */
	Legion get(String name) {
		Legion cached = legions.get(name);
		if (cached != null) {
			return cached;
		}
		Legion legion = service.legionDAO().loadLegion(name);
		if (legion != null) {
			loadInfo(legion);
			legions.add(legion);
		}
		return legion;
	}

	/**
	 * 按 ID 获取军团（缓存优先，未命中则读库并回填）。
	 * Gets a legion by id (cache first, database fallback and fill).
	 *
	 * @param legionId 军团 ID / legion id
	 * @return 军团或 null / legion, or null
	 */
	Legion get(int legionId) {
		Legion cached = legions.get(legionId);
		if (cached != null) {
			return cached;
		}
		Legion legion = service.legionDAO().loadLegion(legionId);
		if (legion != null) {
			loadInfo(legion);
			legions.add(legion);
		}
		return legion;
	}

	/**
	 * 将新军团加入缓存。
	 * Adds a new legion to the cache.
	 *
	 * @param legion 军团 / legion
	 */
	void add(Legion legion) {
		legions.add(legion);
	}

	/**
	 * 从数据库与缓存彻底移除军团。
	 * Completely removes a legion from the database and the cache.
	 *
	 * @param legion 军团 / legion
	 */
	void delete(Legion legion) {
		legions.remove(legion);
		service.legionDAO().deleteLegion(legion.getLegionId());
	}

	/**
	 * 返回已缓存军团的快照列表。
	 * Returns a snapshot list of cached legions.
	 *
	 * @return 军团列表 / legion list
	 */
	List<Legion> snapshot() {
		return legions.getAllLegions();
	}

	/**
	 * 按玩家 objectId 取成员缓存（不读库）。
	 * Gets a cached member by player object id (no database read).
	 *
	 * @param playerObjId 玩家 objectId / player object id
	 * @return 成员或 null / member, or null
	 */
	LegionMember member(int playerObjId) {
		return members.getMember(playerObjId);
	}

	/**
	 * 缓存一名成员。
	 * Caches a member.
	 *
	 * @param member 成员 / member
	 */
	void addMember(LegionMember member) {
		members.addMember(member);
	}

	/**
	 * 从缓存移除成员扩展信息。
	 * Removes extended member info from the cache.
	 *
	 * @param member 成员扩展信息 / extended member info
	 */
	void removeMemberEx(LegionMemberEx member) {
		members.remove(member);
	}

	/**
	 * 暴露成员缓存容器给宿主伴生域。
	 * Exposes the member cache container to the host companion domains.
	 *
	 * @return 成员缓存容器 / member cache container
	 */
	LegionMemberContainer members() {
		return members;
	}

	/**
	 * 暴露军团缓存容器给宿主伴生域。
	 * Exposes the legion cache container to the host companion domains.
	 *
	 * @return 军团缓存容器 / legion cache container
	 */
	LegionContainer legions() {
		return legions;
	}

	/**
	 * 为刚读出的军团补全成员、公告、徽章、仓库、排名与历史。
	 * Fills members, announcements, emblem, warehouse, rank and history for a freshly loaded legion.
	 *
	 * @param legion 军团 / legion
	 */
	private void loadInfo(Legion legion) {
		if (legion == null) {
			return;
		}
		int legionId = legion.getLegionId();
		legion.setLegionMembers(service.legionMemberDAO().loadLegionMembers(legionId));
		legion.setAnnouncementList(service.legionDAO().loadAnnouncementList(legionId));
		legion.setLegionEmblem(service.legionDAO().loadLegionEmblem(legionId));
		legion.setLegionWarehouse(service.legionDAO().loadLegionStorage(legion));

		Map<Integer, Integer> legionRanking = service.legionRanking();
		if (legionRanking != null) {
			Integer rank = legionRanking.get(legionId);
			if (rank != null) {
				legion.setLegionRank(rank);
			}
		}
		service.legionDAO().loadLegionHistory(legion);
	}
}
