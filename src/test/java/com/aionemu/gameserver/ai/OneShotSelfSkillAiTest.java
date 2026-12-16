package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.beritraInvasion.CannonBallAI2;
import com.aionemu.gameserver.ai.instance.aturamSkyFortress.MagmaTachypshereMineAI2;
import com.aionemu.gameserver.ai.instance.aturamSkyFortress.ShulackBombAI2;
import com.aionemu.gameserver.ai.instance.bastionOfSouls.EarthenFireAI2;
import com.aionemu.gameserver.ai.instance.bastionOfSouls.HailStormAI2;
import com.aionemu.gameserver.ai.instance.bastionOfSouls.IceClusterAI2;
import com.aionemu.gameserver.ai.instance.beshmundirTemple.ExplosiveRootAI2;
import com.aionemu.gameserver.ai.instance.cradleOfEternity.FieryTyphonAI2;
import com.aionemu.gameserver.ai.instance.cradleOfEternity.JotunGruntAI2;
import com.aionemu.gameserver.ai.instance.cradleOfEternity.SeaJotanAI2;
import com.aionemu.gameserver.ai.instance.crucibleChallenge.WeakenedDimensionalVortexAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.CollapsingEarthAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.GravityCrusherAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.GravityTornadoAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.InfinitePainAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.PetrificationCrystalAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.RockslamAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.SphereOfPeaceAI2;
import com.aionemu.gameserver.ai.instance.dragonLordRefuge.ThunderboltWhirlpoolAI2;
import com.aionemu.gameserver.ai.instance.drakenspireDepths.FrigidCrystalAI2;
import com.aionemu.gameserver.ai.instance.dredgionDefense.EresukigalBombAI2;
import com.aionemu.gameserver.ai.instance.engulfedOphidanBridge.OphidanBombAI2;
import com.aionemu.gameserver.ai.instance.fireTemple.StickyTrapAI2;
import com.aionemu.gameserver.ai.instance.rentusBase.InhibitorSikarAI2;
import com.aionemu.gameserver.ai.instance.rentusBase.XastaTrapAI2;
import com.aionemu.gameserver.ai.instance.tiamatStronghold.BlackHoleAI2;
import com.aionemu.gameserver.ai.instance.tiamatStronghold.SardhaGravityDownAI2;
import com.aionemu.gameserver.ai.instance.tiamatStronghold.ShabokhanSinkAI2;
import com.aionemu.gameserver.ai.rvr.RvrBombAI2;
import com.aionemu.gameserver.ai.wealhtheowKeep.ExplosiveSacrificeAI2;
import com.aionemu.gameserver.ai.worlds.cygnea.ExplodingPearlAI2;
import com.aionemu.gameserver.ai.worlds.kaldor.AnohaLavaAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.poll.AIQuestion;

/**
 * 核对一次性自施法 NPC 的注册名、技能和生命周期配置。
 * Verifies registration names, skills and lifecycle settings for one-shot self-skill NPCs.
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

	@Test
	void beritraInvasionSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(CannonBallAI2.class, "cannon_ball", new Effect(21709, 60, 1_000, 10_000, true, true));
	}

	@Test
	void aturamSkyFortressSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(MagmaTachypshereMineAI2.class, "magma_mine", new Effect(21804, 60, 1_000, 10_000, true, true));
		assertNpc(ShulackBombAI2.class, "Shulack_Bomb", new Effect(21709, 1, 1_000, 10_000, true, true));
	}

	@Test
	void beshmundirTempleSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(ExplosiveRootAI2.class, "Explosive_Root", new Effect(18900, 60, 1_000, 10_000, true, true));
		assertEquals(ExplosiveRootAI2.class, ExplosiveRootAI2.class.getDeclaredMethod("deleteAfterLifetime")
			.getDeclaringClass());
	}

	@Test
	void crucibleChallengeSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(WeakenedDimensionalVortexAI2.class, "weakened_dimensional_vortex",
			new Effect(19570, 46, 1_000, 15_000, false, true));
	}

	@Test
	void dredgionDefenseSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(EresukigalBombAI2.class, "Eresukigal_Bomb", new Effect(21709, 60, 1_000, 10_000, true, true));
		assertEquals(EresukigalBombAI2.class, EresukigalBombAI2.class.getDeclaredMethod("deleteAfterLifetime")
			.getDeclaringClass());
	}

	@Test
	void engulfedOphidanBridgeSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(OphidanBombAI2.class, "Ophidan_Bomb", new Effect(21709, 60, 1_000, 10_000, true, true));
		assertEquals(OphidanBombAI2.class, OphidanBombAI2.class.getDeclaredMethod("castAndScheduleLifetime")
			.getDeclaringClass());
	}

	@Test
	void fireTempleSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(StickyTrapAI2.class, "stickytrap", new Effect(16675, 10, 1_000, 9_000, true, true));
	}

	@Test
	void rentusBaseSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(InhibitorSikarAI2.class, "inhibitorsikar", new Effect(19657, 1, 1_000, 15_000, false, true));
		assertNpc(XastaTrapAI2.class, "xastatrap", new Effect(19922, 60, 1_000, 15_000, true, true));
	}

	@Test
	void tiamatStrongholdSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(BlackHoleAI2.class, "blackhole", new Effect(20738, 1, 1_000, 15_000, true, true));
		assertNpc(SardhaGravityDownAI2.class, "sardhagravitydown", new Effect(20737, 1, 1_000, 15_000, true, true));
		assertNpc(ShabokhanSinkAI2.class, "shabokhansink", new Effect(19937, 46, 1_000, 10_000, true, true));
	}

	@Test
	void rvrSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(RvrBombAI2.class, "Rvr_Bomb", new Effect(21709, 60, 1_000, 10_000, true, true));
		assertEquals(RvrBombAI2.class, RvrBombAI2.class.getDeclaredMethod("deleteAfterLifetime")
			.getDeclaringClass());
	}

	@Test
	void wealhtheowKeepSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(ExplosiveSacrificeAI2.class, "explosive_sacrifice",
			new Effect(21760, 46, 0, 5_000, true, true));
	}

	@Test
	void cygneaSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(ExplodingPearlAI2.class, "exploding_pearl", new Effect(19937, 46, 1_000, 10_000, true, true));
		assertEquals(ExplodingPearlAI2.class, ExplodingPearlAI2.class.getDeclaredMethod("pollInstance",
			AIQuestion.class).getDeclaringClass());
	}

	@Test
	void kaldorSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(AnohaLavaAI2.class, "anoha_lava", new Effect(21767, 46, 0, 4_000, true, true));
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
