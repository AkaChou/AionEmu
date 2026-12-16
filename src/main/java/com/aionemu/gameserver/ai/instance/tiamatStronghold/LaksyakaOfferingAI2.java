package com.aionemu.gameserver.ai.instance.tiamatStronghold;

import com.aionemu.gameserver.ai.AbstractDelayedDespawnAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * Tiamat Stronghold 副本 NPC AI：Laksyaka Offering（@AIName "laksyakaoffering"），继承 AggressiveNpcAI2。
 * Tiamat Stronghold instance NPC AI: Laksyaka Offering (@AIName "laksyakaoffering"), extends AggressiveNpcAI2.
 * @author Encom
 */
@AIName("laksyakaoffering")
public class LaksyakaOfferingAI2 extends AbstractDelayedDespawnAI2 {

	private static final int INITIAL_DELAY_MILLIS = 1_000;
	private static final int LIFETIME_MILLIS = 30_000;

	@Override
	public void think() {
	}

	@Override
	protected int initialDelayMillis() {
		return INITIAL_DELAY_MILLIS;
	}

	@Override
	protected int lifetimeMillis(int npcId) {
		return LIFETIME_MILLIS;
	}

	@Override
	protected boolean immobile() {
		return true;
	}

	@Override
	protected boolean deleteOwnerOnDeath() {
		return true;
	}
}
