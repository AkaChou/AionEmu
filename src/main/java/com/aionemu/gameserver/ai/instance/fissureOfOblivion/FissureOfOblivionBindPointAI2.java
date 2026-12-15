package com.aionemu.gameserver.ai.instance.fissureOfOblivion;

import java.util.List;

import com.aionemu.gameserver.ai.AbstractProximitySpawnAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 忘却之裂缝绑定点，玩家接近后静默激活并刷新可用传送点。
 * Fissure of Oblivion bind point, activated silently when a player approaches.
 */
@AIName("Fissure_Of_Oblivion_Bind_Point")
public class FissureOfOblivionBindPointAI2 extends AbstractProximitySpawnAI2 {

	private static final float X = 404.32239f;
	private static final float Y = 513.28625f;
	private static final float Z = 342.31073f;

	@Override
	protected List<ProximitySpawn> activationSpawns() {
		return List.of(
			at(ACTIVATION_NPC_ID, X, Y, Z, (byte) 0, 0),
			at(730845, X, Y, Z, (byte) 0, 56));
	}
}
