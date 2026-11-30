package com.aionemu.gameserver.instance.handlers.scripts.illuminaryObelisk;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 辉耀方尖碑副本事件处理器。
 * Instance event handler for the normal Illuminary Obelisk.
 *
 * @author Encom
 */
@InstanceID(301230000)
public class IlluminaryObeliskInstance extends AbstractIlluminaryObeliskInstance
{
	@Override
	protected ObeliskVariant variant() {
		return new ObeliskVariant(233720, 233740, 1402236, 1402212);
	}
}
