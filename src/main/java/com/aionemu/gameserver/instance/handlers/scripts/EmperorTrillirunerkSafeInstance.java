package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 皇帝特里鲁内克保险箱副本事件处理器。
 * Instance event handler for Emperor Trillirunerk Safe.
 *
 * @author Encom
 */
@InstanceID(301590000)
public class EmperorTrillirunerkSafeInstance extends AbstractShugoEmperorVaultInstance {
	private static final int[] SUPPLY_BOX_ITEMS = {162002079, 162002080, 162002081, 162002082, 162002083, 162002084};
	private static final int[] REMOVAL_ITEM_IDS = {162002031, 162002032, 162002033, 162002034, 162002035, 162002036};

	@Override
	protected VaultItems vaultItems() {
		return new VaultItems(SUPPLY_BOX_ITEMS, REMOVAL_ITEM_IDS, SUPPLY_BOX_ITEMS);
	}
}
