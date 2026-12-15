package com.aionemu.gameserver.ai.instance.cradleOfEternity;

import com.aionemu.gameserver.ai.AbstractPeriodicSummonBossAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * Cradle Of Eternity 副本 NPC AI：Fallen Sea Jotun（@AIName "Fallen_Sea_Jotun"），继承 AbstractPeriodicSummonBossAI2。
 * Cradle Of Eternity instance NPC AI: Fallen Sea Jotun (@AIName "Fallen_Sea_Jotun"), extends AbstractPeriodicSummonBossAI2.
 * @author Encom
 */
@AIName("Fallen_Sea_Jotun")
public class Fallen_Sea_JotunAI2 extends AbstractPeriodicSummonBossAI2 {
	private static final int AREA_NPC_ID = 220537;
	private static final int SUMMON_NPC_ID = 220535;
	private static final int GEYSER_SKILL_ID = 23008;
	private static final int GEYSER_SKILL_LEVEL = 60;

	@Override
	protected void runPhaseTick() {
		// 尤顿战斗人员开始集结支援水尤顿。 / Jotun’s combatants started to gather to support the Water Jotun.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_IDEternity_02_Nepilim_Summon_MSG_01, 0);
		// 尤顿战斗人员的支援再次开始。 / The support of the Jotun combatants has started again.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_IDEternity_02_Nepilim_Summon_MSG_03, 10000);
		SkillEngine.getInstance().getSkill(getOwner(), GEYSER_SKILL_ID, GEYSER_SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
		spawnPhaseHelpers(this::spawnNepilimSummon);
	}

	private void spawnNepilimSummon(Player player) {
		final float x = player.getX();
		final float y = player.getY();
		final float z = player.getZ();
		if (x > 0 && y > 0 && z > 0) {
			spawn(AREA_NPC_ID, x, y, z, (byte) 0);
			spawnPhaseHelperAtPlayer(player, SUMMON_NPC_ID);
		}
	}

	@Override
	protected void deletePhaseHelpers(WorldMapInstance instance) {
		deleteNpcs(instance.getNpcs(SUMMON_NPC_ID));
		deleteNpcs(instance.getNpcs(AREA_NPC_ID));
	}
}
