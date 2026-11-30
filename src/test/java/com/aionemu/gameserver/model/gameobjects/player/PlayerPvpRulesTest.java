package com.aionemu.gameserver.model.gameobjects.player;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.objenesis.ObjenesisStd;

import com.aionemu.gameserver.model.NpcType;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.TribeClass;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.templates.npc.AbyssNpcType;
import com.aionemu.gameserver.model.templates.npc.NpcTemplate;

class PlayerPvpRulesTest {

	private final ObjenesisStd objenesis = new ObjenesisStd();

	@Test
	void adminEnmitySuppressesEnemyRelationButKeepsAggroIcon() {
		TestPlayer player = player(Race.ELYOS, 2, false, 1);
		TestPlayer enemy = player(Race.ASMODIANS, 2, false, 2);

		assertFalse(PlayerPvpRules.isEnemyFrom(player, enemy));
		assertTrue(PlayerPvpRules.isAggroIconTo(player, enemy));
	}

	@Test
	void banditKeepsAggroIcon() {
		TestPlayer player = player(Race.ELYOS, 0, true, 1);
		TestPlayer enemy = player(Race.ELYOS, 0, false, 2);

		assertTrue(PlayerPvpRules.isAggroIconTo(player, enemy));
	}

	@Test
	void differentRaceShowsAggroIcon() {
		TestPlayer player = player(Race.ELYOS, 0, false, 1);
		TestPlayer enemy = player(Race.ASMODIANS, 0, false, 2);

		assertTrue(PlayerPvpRules.isAggroIconTo(player, enemy));
	}

	@Test
	void friendlyCastleDoorIsNotHostile() {
		TestNpc door = npc(Race.PC_LIGHT_CASTLE_DOOR, TribeClass.GENERAL, NpcType.ATTACKABLE, AbyssNpcType.NONE);

		assertFalse(PlayerPvpRules.checkSiegeRelations(player(Race.ELYOS, 0, false, 1), door));
	}

	@Test
	void enemyGeneralIsHostile() {
		TestNpc general = npc(Race.GCHIEF_DARK, TribeClass.GENERAL_DARK, NpcType.ATTACKABLE, AbyssNpcType.NONE);

		assertTrue(PlayerPvpRules.checkSiegeRelations(player(Race.ELYOS, 0, false, 1), general));
	}

	@Test
	void artifactIsNeverHostile() {
		TestNpc artifact = npc(Race.ASMODIANS, TribeClass.GENERAL, NpcType.ATTACKABLE, AbyssNpcType.ARTIFACT);

		assertFalse(PlayerPvpRules.checkSiegeRelations(player(Race.ELYOS, 0, false, 1), artifact));
	}

	@Test
	void friendlyDragonNonAttackableIsNotHostile() {
		TestNpc dragon = npc(Race.DRAKAN, TribeClass.GENERAL, NpcType.NON_ATTACKABLE, AbyssNpcType.NONE);

		assertFalse(PlayerPvpRules.checkSiegeRelations(player(Race.ELYOS, 0, false, 1), dragon));
	}

	@Test
	void useAllTribeIsNotAggroTarget() {
		TestNpc npc = npc(Race.ASMODIANS, TribeClass.USEALL, NpcType.ATTACKABLE, AbyssNpcType.NONE);

		assertFalse(PlayerPvpRules.isAggroIconTo(player(Race.ELYOS, 0, false, 1), npc));
	}

	@Test
	void peaceAndInvulnerableNpcsAreNotAggroTargets() {
		TestPlayer player = player(Race.ELYOS, 0, false, 1);
		TestNpc peace = npc(Race.ASMODIANS, TribeClass.GENERAL, NpcType.PEACE, AbyssNpcType.NONE);
		TestNpc invulnerable = npc(Race.ASMODIANS, TribeClass.GENERAL, NpcType.INVULNERABLE, AbyssNpcType.NONE);

		assertFalse(PlayerPvpRules.isAggroIconTo(player, peace));
		assertFalse(PlayerPvpRules.isAggroIconTo(player, invulnerable));
	}

	@Test
	void adminEnmityOneForcesAggroIcon() {
		TestPlayer player = player(Race.ELYOS, 1, false, 1);
		TestNpc npc = npc(Race.ELYOS, TribeClass.USEALL, NpcType.ATTACKABLE, AbyssNpcType.NONE);

		assertTrue(PlayerPvpRules.isAggroIconTo(player, npc));
	}

	private TestPlayer player(Race race, int adminEnmity, boolean bandit, int objectId) {
		TestPlayer player = objenesis.newInstance(TestPlayer.class);
		player.race = race;
		player.adminEnmity = adminEnmity;
		player.bandit = bandit;
		player.objectId = objectId;
		return player;
	}

	private TestNpc npc(Race race, TribeClass tribe, NpcType npcType, AbyssNpcType abyssNpcType) {
		TestNpc npc = objenesis.newInstance(TestNpc.class);
		npc.race = race;
		npc.tribe = tribe;
		npc.npcType = npcType;
		npc.template = new TestNpcTemplate(npcType, abyssNpcType);
		return npc;
	}

	private static final class TestPlayer extends Player {
		private Race race;
		private int adminEnmity;
		private boolean bandit;
		private Integer objectId;

		private TestPlayer() {
			super(null, null, null, null);
		}

		@Override
		public Race getRace() {
			return race;
		}

		@Override
		public int getAdminEnmity() {
			return adminEnmity;
		}

		@Override
		public boolean isBandit() {
			return bandit;
		}

		@Override
		public Integer getObjectId() {
			return objectId;
		}
	}

	private static final class TestNpc extends Npc {
		private Race race;
		private TribeClass tribe;
		private NpcType npcType;
		private TestNpcTemplate template;

		private TestNpc() {
			super(0, null, null, null);
		}

		@Override
		public Race getRace() {
			return race;
		}

		@Override
		public TribeClass getTribe() {
			return tribe;
		}

		@Override
		public NpcType getNpcType() {
			return npcType;
		}

		@Override
		public NpcTemplate getObjectTemplate() {
			return template;
		}
	}

	private static final class TestNpcTemplate extends NpcTemplate {
		private final NpcType npcType;
		private final AbyssNpcType abyssNpcType;

		private TestNpcTemplate(NpcType npcType, AbyssNpcType abyssNpcType) {
			this.npcType = npcType;
			this.abyssNpcType = abyssNpcType;
		}

		@Override
		public NpcType getNpcType() {
			return npcType;
		}

		@Override
		public AbyssNpcType getAbyssNpcType() {
			return abyssNpcType;
		}
	}
}
