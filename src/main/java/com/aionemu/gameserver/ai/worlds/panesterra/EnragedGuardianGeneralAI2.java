package com.aionemu.gameserver.ai.worlds.panesterra;

import java.util.OptionalInt;

import com.aionemu.gameserver.ai2.AIName;

/**
 * Panesterra 区域 NPC AI：Enraged Guardian General（@AIName "enraged_guardian_general"），
 * 继承 AbstractGuardianGeneralAI2。
 * Panesterra zone NPC AI: Enraged Guardian General (@AIName "enraged_guardian_general"),
 * extends AbstractGuardianGeneralAI2.
 *
 * @author Encom
 */
@AIName("enraged_guardian_general")
public class EnragedGuardianGeneralAI2 extends AbstractGuardianGeneralAI2 {

	@Override
	protected OptionalInt advanceCorridorNpcIdFor(int npcId) {
		return switch (npcId) {
			case 277410 -> OptionalInt.of(ARCADIAN_ADVANCE_CORRIDOR_NPC_ID);
			case 277425 -> OptionalInt.of(UMBRAL_ADVANCE_CORRIDOR_NPC_ID);
			case 277440 -> OptionalInt.of(ETERNUM_ADVANCE_CORRIDOR_NPC_ID);
			case 277455 -> OptionalInt.of(SKYCLASH_ADVANCE_CORRIDOR_NPC_ID);
			default -> OptionalInt.empty();
		};
	}
}
