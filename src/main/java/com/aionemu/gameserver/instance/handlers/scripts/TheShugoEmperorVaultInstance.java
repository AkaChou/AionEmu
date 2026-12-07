package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.instance.handlers.InstanceID;

/**
 * 术古皇帝金库副本事件处理器。
 * Instance event handler for The Shugo Emperor Vault.
 *
 * @author Encom
 */
@InstanceID(301400000)
public class TheShugoEmperorVaultInstance extends AbstractShugoEmperorVaultInstance {
	private static final int[] SUPPLY_BOX_ITEMS = {162002031, 162002032, 162002033, 162002034, 162002035, 162002036};

	@Override
	protected VaultItems vaultItems() {
		return new VaultItems(SUPPLY_BOX_ITEMS, SUPPLY_BOX_ITEMS, SUPPLY_BOX_ITEMS);
	}
}
