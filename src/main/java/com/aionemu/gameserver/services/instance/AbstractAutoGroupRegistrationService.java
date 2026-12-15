package com.aionemu.gameserver.services.instance;

import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_AUTO_GROUP;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.AutoGroupService;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.World;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * 自动组队副本共用的报名窗口、等级范围和冷却状态。
 * Shared registration window, level range and cooldown state for auto-group instances.
 */
public abstract class AbstractAutoGroupRegistrationService {

	private final AutoGroupService autoGroupService;
	private final int minLevel;
	private final int capLevel;
	private final int maskId;
	private boolean registerAvailable;
	private final List<Integer> playersWithCooldown = new ArrayList<>();

	/**
	 * 注入自动组队服务并固定该副本的报名范围。
	 * Injects the auto-group service and fixes the registration range for the instance.
	 *
	 * @param autoGroupService 自动组队服务 / auto-group service
	 * @param minLevel 最低等级 / minimum level
	 * @param capLevel 上限等级（不含） / exclusive level cap
	 * @param maskId 报名掩码 ID / registration mask id
	 */
	protected AbstractAutoGroupRegistrationService(@NonNull AutoGroupService autoGroupService, int minLevel,
		int capLevel, int maskId) {
		this.autoGroupService = Objects.requireNonNull(autoGroupService, "autoGroupService must not be null");
		this.minLevel = minLevel;
		this.capLevel = capLevel;
		this.maskId = maskId;
	}

	/**
	 * 开启报名窗口，定时关闭并向符合条件的玩家广播。
	 * Opens the registration window, schedules its close and broadcasts to eligible players.
	 *
	 * @param timerMinutes 开启时长（分钟） / open duration in minutes
	 * @param openMessage 开启通知 / opening announcement
	 */
	protected final void openRegistrationWindow(long timerMinutes, SM_SYSTEM_MESSAGE openMessage) {
		registerAvailable = true;
		ThreadPoolManager.getInstance().schedule(() -> {
			registerAvailable = false;
			playersWithCooldown.clear();
			autoGroupService.unRegisterInstance(maskId);
			forEachRegistrationCandidate(player ->
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(maskId, SM_AUTO_GROUP.wnd_EntryIcon, true)));
		}, timerMinutes * 60 * 1000);
		forEachRegistrationCandidate(player -> {
			PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(maskId, SM_AUTO_GROUP.wnd_EntryIcon));
			PacketSendUtility.sendPacket(player, openMessage);
		});
	}

	/**
	 * 报名窗口是否开启。
	 * Whether the registration window is open.
	 *
	 * @return 开启时为 true / true while open
	 */
	protected final boolean isRegistrationAvailable() {
		return registerAvailable;
	}

	/**
	 * 按等级区间解析报名掩码，不符时返回 0。
	 * Resolves the registration mask for the level range, returning zero when ineligible.
	 *
	 * @param player 玩家 / player
	 * @return 报名掩码 / registration mask
	 */
	protected final int resolveInstanceMaskId(Player player) {
		int level = player.getLevel();
		if (level < minLevel || level >= capLevel) {
			return 0;
		}
		return maskId;
	}

	/**
	 * 向匹配当前地图且不在冷却中的玩家显示报名窗口。
	 * Shows the registration window to a matching, non-cooling-down player.
	 *
	 * @param player 玩家 / player
	 * @param instanceMaskId 请求的报名掩码 / requested registration mask
	 */
	protected final void showRegistrationWindow(Player player, int instanceMaskId) {
		if (resolveInstanceMaskId(player) != instanceMaskId) {
			return;
		}
		if (!hasCoolDown(player)) {
			PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(instanceMaskId));
		}
	}

	/**
	 * 将玩家加入报名冷却。
	 * Adds a player to the registration cooldown list.
	 *
	 * @param player 玩家 / player
	 */
	public void addCoolDown(Player player) {
		playersWithCooldown.add(player.getObjectId());
	}

	/**
	 * 判断玩家是否处于报名冷却。
	 * Checks whether a player is in registration cooldown.
	 *
	 * @param player 玩家 / player
	 * @return 冷却中时为 true / true while cooling down
	 */
	public boolean hasCoolDown(Player player) {
		return playersWithCooldown.contains(player.getObjectId());
	}

	private boolean isRegistrationCandidate(Player player) {
		int level = player.getLevel();
		return level > minLevel && level < capLevel;
	}

	private void forEachRegistrationCandidate(Consumer<Player> action) {
		Iterator<Player> iter = World.getInstance().getPlayersIterator();
		while (iter.hasNext()) {
			Player player = iter.next();
			if (isRegistrationCandidate(player)) {
				action.accept(player);
			}
		}
	}
}
