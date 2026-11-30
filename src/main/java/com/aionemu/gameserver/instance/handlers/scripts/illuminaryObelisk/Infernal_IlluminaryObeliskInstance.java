package com.aionemu.gameserver.instance.handlers.scripts.illuminaryObelisk;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 地狱模式辉耀方尖碑副本事件处理器。
 * Instance event handler for the infernal Illuminary Obelisk.
 *
 * @author Encom
 */
@InstanceID(301370000)
public class Infernal_IlluminaryObeliskInstance extends AbstractIlluminaryObeliskInstance
{
	@Override
	protected ObeliskVariant variant() {
		return new ObeliskVariant(234720, 234686, 1402424, 1402429);
	}
}
