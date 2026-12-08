package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.InstanceID;

import java.util.List;

/**
 * 被夺取的达努亚尔圣所副本事件处理器。
 * Instance event handler for Seized Danuar Sanctuary.
 * @author Encom
 */

@InstanceID(301140000)
public class SeizedDanuarSanctuaryInstance extends AbstractDanuarSanctuaryInstance {
	private static final List<Integer> BOSS_NPC_IDS = List.of(235619, 235620, 235621);
	private static final List<Integer> BOSS_REWARD_IDS = List.of(188053495, 188053083);
	private int defeatedBossCount;

	/**
	 * {@inheritDoc}
	 */
	@Override
	protected SanctuaryProfile profile() {
		return new SanctuaryProfile(235574, 235655, BOSS_NPC_IDS, BOSS_REWARD_IDS);
	}

	/**
	 * 三个首领全部死亡后刷出随机修道院箱子和出口。
	 * Spawn the random Abbey Box and exit after all three bosses die.
	 *
	 * @param bossNpcId 死亡 Boss 的模板 ID / dead boss template id
	 */
	@Override
	protected void handleBossDeath(int bossNpcId) {
		defeatedBossCount++;
		if (defeatedBossCount != BOSS_NPC_IDS.size()) {
			return;
		}
		switch (Rnd.get(1, 2)) {
			case 1:
				spawn(702658, 1053.4221f, 565.259f, 282.28778f, (byte) 19);
				break;
			case 2:
				spawn(702659, 1060.8652f, 565.46436f, 282.2873f, (byte) 41);
				break;
			default:
				break;
		}
		spawnExit();
	}
}
