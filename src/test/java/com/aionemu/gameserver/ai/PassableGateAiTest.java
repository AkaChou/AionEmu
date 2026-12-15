package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.siege.CastleGateAI2;
import com.aionemu.gameserver.ai.worlds.panesterra.ExteriorGateAI2;
import com.aionemu.gameserver.ai.worlds.panesterra.SoulAnchorBarrierAI2;
import com.aionemu.gameserver.ai.worlds.panesterra.TempleGateAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对四类可通行城门的等级、传送距离、摧毁通告与注册名。
 * Verifies level, travel distance, destruction notices and registration names for all passable gates.
 */
class PassableGateAiTest {

	@Test
	void gatesKeepTheirPassageAndDestructionConfiguration() throws ReflectiveOperationException {
		List<GateConfig> gates = List.of(
			new GateConfig(CastleGateAI2.class, "castle_gate", 45, 10.0D, true),
			new GateConfig(ExteriorGateAI2.class, "Exterior_Gate", 65, 10.0D, true),
			new GateConfig(SoulAnchorBarrierAI2.class, "Soul_Anchor_Barrier", 65, 35.0D, true),
			new GateConfig(TempleGateAI2.class, "Temple_Gate", 65, 18.0D, false));

		for (GateConfig gate : gates) {
			assertEquals(AbstractPassableGateAI2.class, gate.type().getSuperclass());
			assertEquals(gate.registrationName(), gate.type().getAnnotation(AIName.class).value());
			assertEquals(gate.requiredLevel(), invoke(gate.type(), "requiredLevel"));
			assertEquals(gate.travelDistance(), invoke(gate.type(), "travelDistance"));
			assertEquals(gate.broadcastsDestruction(), invoke(gate.type(), "broadcastsDestruction"));
		}
	}

	private static Object invoke(Class<?> type, String methodName) throws ReflectiveOperationException {
		Object gate = type.getDeclaredConstructor().newInstance();
		Method method = type.getDeclaredMethod(methodName);
		method.setAccessible(true);
		return method.invoke(gate);
	}

	private record GateConfig(Class<? extends AbstractPassableGateAI2> type, String registrationName,
		int requiredLevel, double travelDistance, boolean broadcastsDestruction) {
	}
}
