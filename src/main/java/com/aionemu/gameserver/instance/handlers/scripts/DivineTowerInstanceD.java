package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 神性之塔（黑暗）副本事件处理器。
 * Instance event handler for Divine Tower Instance D.
 *
 * @author Encom
 */
@InstanceID(320160000)
public class DivineTowerInstanceD extends AbstractDivineTowerInstance {
	@Override
	protected int bossNpcId() {
		return 806732;
	}
}
