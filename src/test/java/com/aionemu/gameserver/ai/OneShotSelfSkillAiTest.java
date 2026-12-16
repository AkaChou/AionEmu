package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.instance.bastionOfSouls.EarthenFireAI2;
import com.aionemu.gameserver.ai.instance.bastionOfSouls.HailStormAI2;
import com.aionemu.gameserver.ai.instance.bastionOfSouls.IceClusterAI2;
import com.aionemu.gameserver.ai.instance.cradleOfEternity.FieryTyphonAI2;
import com.aionemu.gameserver.ai.instance.cradleOfEternity.JotunGruntAI2;
import com.aionemu.gameserver.ai.instance.cradleOfEternity.SeaJotanAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.CollapsingEarthAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.GravityCrusherAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.GravityTornadoAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.InfinitePainAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.PetrificationCrystalAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.RockslamAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.SphereOfPeaceAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.ThunderboltWhirlpoolAI2;
import com.aionemu.gameserver.ai.instance.drakenspireDepths.FrigidCrystalAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对龙主避难所两版一次性自施法 NPC 的注册名、技能和生命周期配置。
 * Verifies registration names, skills and lifecycle settings for both Dragon Lord Refuge one-shot self-skill NPCs.
 */
class OneShotSelfSkillAiTest {

	@Test
	void dragonLordRefugeSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(CollapsingEarthAI2.class, "collapsing_earth", new Effect(20172, 60, 1_000, 9_000, true, true));
		assertNpc(GravityCrusherAI2.class, "gravity_crusher", new Effect(20967, 60, 1_000, 10_000, false, true));
		assertNpc(GravityTornadoAI2.class, "gravity_tornado", new Effect(20966, 60, 1_000, 10_000, true, false));
		assertNpc(InfinitePainAI2.class, "infinite_pain", new Effect(20969, 60, 1_000, 10_000, true, false));
		assertNpc(PetrificationCrystalAI2.class, "petrification_crystal",
			new Effect(20159, 60, 1_000, 10_000, true, true));
		assertNpc(RockslamAI2.class, "rockslam", new Effect(20968, 60, 1_000, 10_000, true, false));
		assertNpc(SphereOfPeaceAI2.class, "sphere_of_peace", new Effect(20167, 60, 1_000, 9_000, true, true));
		assertNpc(ThunderboltWhirlpoolAI2.class, "thunderbolt_whirlpool",
			new Effect(20156, 60, 1_000, 9_000, true, true));
	}

	@Test
	void anguishedDragonLordRefugeSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge.CollapsingEarthAI2.class,
			"anguished_dragon_lord_refuge_collapsing_earth", new Effect(20172, 60, 1_000, 9_000, true, true));
		assertNpc(com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge.GravityCrusherAI2.class,
			"anguished_dragon_lord_refuge_gravity_crusher", new Effect(20967, 60, 1_000, 10_000, false, true));
		assertNpc(com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge.GravityTornadoAI2.class,
			"anguished_dragon_lord_refuge_gravity_tornado", new Effect(20966, 60, 1_000, 10_000, true, false));
		assertNpc(com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge.InfinitePainAI2.class,
			"anguished_dragon_lord_refuge_infinite_pain", new Effect(20969, 60, 1_000, 10_000, true, false));
		assertNpc(com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge.PetrificationCrystalAI2.class,
			"anguished_dragon_lord_refuge_petrification_crystal",
			new Effect(20159, 60, 1_000, 10_000, true, true));
		assertNpc(com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge.RockslamAI2.class,
			"anguished_dragon_lord_refuge_rockslam", new Effect(20969, 60, 1_000, 10_000, true, false));
		assertNpc(com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge.SphereOfPeaceAI2.class,
			"anguished_dragon_lord_refuge_sphere_of_peace", new Effect(20167, 60, 1_000, 9_000, true, true));
		assertNpc(com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge.ThunderboltWhirlpoolAI2.class,
			"anguished_dragon_lord_refuge_thunderbolt_whirlpool",
			new Effect(20156, 60, 1_000, 9_000, true, true));
	}

	@Test
	void cradleOfEternitySettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(FieryTyphonAI2.class, "Fiery_Typhon", new Effect(23035, 60, 0, 10_000, true, false));
		assertNpc(JotunGruntAI2.class, "Jotun_Grunt", new Effect(23014, 60, 0, 10_000, true, true));
		assertNpc(SeaJotanAI2.class, "Sea_Jotan", new Effect(20969, 60, 1_000, 10_000, true, false));
		assertEquals(JotunGruntAI2.class, JotunGruntAI2.class.getDeclaredMethod("deleteAfterLifetime").getDeclaringClass());
	}

	@Test
	void bastionOfSoulsSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(EarthenFireAI2.class, "IDAb1_Ere_Smigol_Area", new Effect(17655, 60, 1_000, 10_000, true, false));
		assertNpc(HailStormAI2.class, "IDAb1_Ere_Boss_Final_HailStorm",
			new Effect(17648, 60, 1_000, 10_000, true, false));
		assertNpc(IceClusterAI2.class, "IDAb1_Ere_Boss_Final_Ice", new Effect(21638, 60, 0, 2_500, true, true));
	}

	@Test
	void drakenspireDepthsSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(FrigidCrystalAI2.class, "frigid_crystal", new Effect(21638, 46, 0, 2_500, true, true));
	}

	private static void assertNpc(Class<? extends AbstractOneShotSelfSkillAI2> type, String registrationName,
		Effect expected) throws ReflectiveOperationException {
		AbstractOneShotSelfSkillAI2 ai = type.getDeclaredConstructor().newInstance();
		assertEquals(AbstractOneShotSelfSkillAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		assertEquals(expected, Effect.from(ai.effect()));
	}

	private record Effect(int skillId, int skillLevel, int castDelayMillis, int lifetimeMillis, boolean immobile,
		boolean deleteOwnerOnDeath) {

		private static Effect from(AbstractOneShotSelfSkillAI2.OneShotEffect effect) {
			return new Effect(effect.skillId(), effect.skillLevel(), effect.castDelayMillis(),
				effect.lifetimeMillis(), effect.immobile(), effect.deleteOwnerOnDeath());
		}
	}
}
