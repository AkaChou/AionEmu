package com.aionemu.gameserver.services.instance;


import com.aionemu.boot.i18n.I18n;
import com.aionemu.commons.services.CronService;
import com.aionemu.gameserver.configs.main.AutoGroupConfig;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.AutoGroupService;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;


/**
 * 铁壁前线报名服务，管理开启窗口与冷却。
 * Iron Wall Warfront registration service managing open windows and cooldowns.
 */

@Slf4j

public class IronWallWarfrontService extends AbstractAutoGroupRegistrationService {

	/**
	 * 使用 Spring 提供的 AutoGroupService 构造服务。
	 * Constructs the service with the Spring-provided AutoGroupService.
	 *
	 * @param autoGroupService AutoGroupService 实例 / AutoGroupService instance
	 */
	public IronWallWarfrontService(@NonNull AutoGroupService autoGroupService) {
		super(autoGroupService, minLevel, capLevel, maskId);
	}
	private static volatile ObjectProvider<IronWallWarfrontService> instanceProvider;
	private static volatile IronWallWarfrontService resolvedInstance;
	public static final byte minLevel = 66, capLevel = 76;
	public static final int maskId = 109;

	/**
	 * 初始化钢铁城墙战线报名：按配置调度开启报名。
	 * Initializes Iron Wall Warfront registration by scheduling open windows per config.
	 */
	public void initIronWallWarfront() {
		log.info(I18n.get("log.578bb9df9c44"));
		if (AutoGroupConfig.BASTION_ENABLED) {
			// 铁壁战线 周五 23:00–00:00 / Iron Wall Warfront FRI "11PM-0AM"
            CronService.requireCurrent().schedule(this::startBastionRegistration, AutoGroupConfig.BASTION_SCHEDULE_MIDNIGHT);
		}
	}

	private void startBastionRegistration() {
		openRegistrationWindow(AutoGroupConfig.BASTION_TIMER, SM_SYSTEM_MESSAGE.STR_MSG_INSTANCE_OPEN_IDF5_TD_war);
	}

	/**
	 * 报名是否可用。
	 * Whether registration is available.
	 * @return 结果 / result
	 */
	public boolean isBastionAvailable() {
		return isRegistrationAvailable();
	}

	/**
	 * 获取玩家的报名掩码 ID；等级不符时返回 0。
	 * Returns the registration mask id for the player, or 0 if level mismatch.
	 * 玩家 / player
	 * @return 结果 / result
	 */
	public byte getInstanceMaskId(Player player) {
		return (byte) resolveInstanceMaskId(player);
	}

	/**
	 * 显示报名窗口。
	 * Shows the registration window.
	 * @param player 玩家 / player
	 * @param instanceMaskId 副本掩码 ID / instance mask id
	 */
	public void showWindow(Player player, byte instanceMaskId) {
		showRegistrationWindow(player, instanceMaskId);
	}

	/**
	 * 获取实例：必须由 Spring 提供（{@link #setInstanceProvider(ObjectProvider)}）。
	 * Returns the instance, which must be supplied by Spring.
	 * <p>双源静态兜底已退役：缺少 provider 时直接 fail-fast，避免在容器之外静默创建第二套实例。
	 * The legacy static fallback is retired: a missing provider now fails fast instead of silently
	 * creating a second instance outside the container.</p>
	 * @return 由 Spring 提供的实例 / the Spring-provided instance
	 * @throws IllegalStateException provider 未注入或容器中没有该 Bean /
	 *         when no provider or bean is available
	 */
	public static IronWallWarfrontService getInstance() {
		IronWallWarfrontService resolved = resolvedInstance;
		if (resolved != null) {
			return resolved;
		}
		ObjectProvider<IronWallWarfrontService> provider = instanceProvider;
		resolved = provider == null ? null : provider.getIfAvailable();
		if (resolved == null) {
			throw new IllegalStateException("IronWallWarfrontService 未由 Spring 提供："
				+ (provider == null ? "instanceProvider 未注入" : "容器中不存在该 Bean")
				+ "（静态兜底已退役，见 LegacySingletonFallbackAuditTest）");
		}
		resolvedInstance = resolved;
		return resolved;
	}

	/**
	 * 注入 Spring 的实例提供者。
	 * Sets the Spring instance provider.
	 *
	 * @param instanceProvider 实例提供者 / instance provider
	 */
	public static void setInstanceProvider(ObjectProvider<IronWallWarfrontService> instanceProvider) {
		IronWallWarfrontService.instanceProvider = instanceProvider;
		resolvedInstance = null;
	}

}
