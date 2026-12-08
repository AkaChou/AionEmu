package com.aionemu.gameserver.instance.handlers.scripts.ophidanBridge;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.gameobjects.Npc;

/**
 * 幸运奥菲丹桥副本事件处理器。
 * Instance event handler for Lucky Ophidan Bridge.
 * <p>与普通版共用初始化和掉落；区别仅在 Velkur 死亡后额外随机刷出一个修道院箱子。
 * Shares initialization and drops with the regular map; only adds a random Abbey Box after a Velkur death.</p>
 * @author Encom
 */
@InstanceID(301320000)
public class Lucky_OphidanBridgeInstance extends AbstractOphidanBridgeInstance {
	/**
	 * 在 Velkur 死亡点随机刷出普通或高级修道院箱子。
	 * Spawns either the ordinary or noble Abbey Box at the Velkur death site.
	 *
	 * @param npc 死亡 NPC / dead NPC
	 */
	@Override
	protected void spawnBonusReward(Npc npc) {
		int boxNpcId = Rnd.get(1, 2) == 1 ? 702658 : 702659;
		spawn(boxNpcId, 349.57327f, 495.25214f, 606.76013f, (byte) 91);
	}
}
