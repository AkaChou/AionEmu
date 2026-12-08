package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 神性之塔（光明）副本事件处理器。
 * Instance event handler for Divine Tower Instance L.
 *
 * @author Encom
 */
@InstanceID(310160000)
public class DivineTowerInstanceL extends AbstractDivineTowerInstance {
	@Override
	protected int bossNpcId() {
		return 806731;
	}
}
