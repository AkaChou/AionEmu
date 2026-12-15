package com.aionemu.gameserver.ai.rvr;


import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.skillengine.SkillEngine;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * RvR 相关 NPC AI：Field Gun（@AIName "field_gun"），继承 NpcAI2。
 * RvR-related NPC AI: Field Gun (@AIName "field_gun"), extends NpcAI2.
 * @author Encom
 */
@AIName("field_gun")
public class Field_GunAI2 extends NpcAI2
{

	private final AtomicBoolean canUse = new AtomicBoolean(true);

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
	}

	protected void handleUseItemFinish(Player player) {
		if (canUse.compareAndSet(true, false)) {
			int morphSkill = getMorphSkill();
			SkillEngine.getInstance().getSkill(getOwner(), morphSkill >> 8, morphSkill & 0xFF, player).useWithoutPropSkill();
			AI2Actions.deleteOwner(this);
			AI2Actions.scheduleRespawn(this);
		}
	}

	private int getMorphSkill() {
		return switch (getNpcId()) { // 可以搭乘的贝达扎尔村大炮 / Baltasar Hill Field Gun.
			case 209472, 831339 -> // 可以搭乘的魔族大炮 / Asmodians Field Gun.
				0x4F8D3C; // 可以搭乘的扎马努克旅馆大炮 / Jamanok Inn Field Gun.
			case 209471, 831338 -> // 可以搭乘的天族大炮 / Elyos Field Gun.
				0x4F8C3C;
			default -> 0;
		};
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
