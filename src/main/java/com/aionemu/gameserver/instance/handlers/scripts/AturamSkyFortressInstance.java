package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 阿图拉姆天空要塞副本事件处理器。
 * Instance event handler for Aturam Sky Fortress.
 *
 * @author Encom
 */
@InstanceID(300240000)
public class AturamSkyFortressInstance extends AbstractAturamSkyFortressInstance {
	@Override
	protected boolean dropsMinionContracts() {
		return true;
	}
}
