package com.aionemu.gameserver.ai.worlds.panesterra;

import java.util.OptionalInt;

import com.aionemu.gameserver.ai2.AIName;

/**
 * Panesterra 区域 NPC AI：Guardian General（@AIName "guardian_general"），继承 AbstractGuardianGeneralAI2。
 * Panesterra zone NPC AI: Guardian General (@AIName "guardian_general"), extends AbstractGuardianGeneralAI2.
 *
 * @author Encom
 */
@AIName("guardian_general")
public class GuardianGeneralAI2 extends AbstractGuardianGeneralAI2 {

	@Override
	protected OptionalInt advanceCorridorNpcIdFor(int npcId) {
		return switch (npcId) {
			case 277400, 277405 -> OptionalInt.of(ARCADIAN_ADVANCE_CORRIDOR_NPC_ID);
			case 277415, 277420 -> OptionalInt.of(UMBRAL_ADVANCE_CORRIDOR_NPC_ID);
			case 277430, 277435 -> OptionalInt.of(ETERNUM_ADVANCE_CORRIDOR_NPC_ID);
			case 277445, 277450 -> OptionalInt.of(SKYCLASH_ADVANCE_CORRIDOR_NPC_ID);
			default -> OptionalInt.empty();
		};
	}
}
