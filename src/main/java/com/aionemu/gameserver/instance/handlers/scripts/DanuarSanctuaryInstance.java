package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.List;

/**
 * 达努亚尔圣所副本事件处理器。
 * Instance event handler for Danuar Sanctuary.
 * @author Encom
 */

@InstanceID(301380000)
public class DanuarSanctuaryInstance extends AbstractDanuarSanctuaryInstance {
	private static final List<Integer> BOSS_NPC_IDS = List.of(235624, 235625, 235626);
	private static final List<Integer> BOSS_REWARD_IDS = List.of(188052572, 188053998);

	/**
	 * {@inheritDoc}
	 */
	@Override
	protected SanctuaryProfile profile() {
		return new SanctuaryProfile(235600, 235658, BOSS_NPC_IDS, BOSS_REWARD_IDS);
	}

	/**
	 * 首次创建时随机刷出三名指挥官之一。
	 * Spawn one of the three commanders at random on first creation.
	 *
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	protected void spawnInitialBoss(WorldMapInstance instance) {
		switch (Rnd.get(1, 3)) {
			case 1:
				spawn(235624, 1056.5698f, 693.86584f, 282.0391f, (byte) 30);
				break;
			case 2:
				spawn(235625, 1045.4534f, 682.2679f, 282.0391f, (byte) 60);
				break;
			case 3:
				spawn(235626, 1056.4889f, 670.9826f, 282.0391f, (byte) 91);
				break;
			default:
				break;
		}
	}

	/**
	 * 每次指挥官死亡后刷出出口。
	 * Spawn the exit after each commander dies.
	 *
	 * @param bossNpcId 死亡 Boss 的模板 ID / dead boss template id
	 */
	@Override
	protected void handleBossDeath(int bossNpcId) {
		spawnExit();
	}
}
