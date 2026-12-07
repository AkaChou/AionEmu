package com.aionemu.gameserver.instance.handlers.scripts.event;

import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.instance.handlers.scripts.AbstractAturamSkyFortressInstance;

/**
 * 活动·阿图拉姆天空要塞副本事件处理器。
 * Instance event handler for Event Aturam Sky Fortress.
 *
 * @author Encom
 */
@InstanceID(300241000)
public class Event_AturamSkyFortressInstance extends AbstractAturamSkyFortressInstance {
	@Override
	protected boolean dropsMinionContracts() {
		return false;
	}
}
