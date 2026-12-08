package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * 核对伦图斯基地与占领版共用炮台、补给和桥梁流程，同时保留各自的 NPC 模板。
 * Verifies both Rentus maps share guns, supplies and bridge flow while retaining their own NPC templates.
 */
class RentusBaseSharedFlowTest {
	private static final String SCRIPTS = "src/main/java/com/aionemu/gameserver/instance/handlers/scripts/";

	@Test
	void bothMapsUseTheAbstractSharedBase() {
		assertTrue(Modifier.isAbstract(AbstractRentusBaseInstance.class.getModifiers()));
		assertEquals(AbstractRentusBaseInstance.class, RentusBaseInstance.class.getSuperclass());
		assertEquals(AbstractRentusBaseInstance.class, OccupiedRentusBaseInstance.class.getSuperclass());
	}

	@Test
	void mapsKeepTheirOwnVashartiAndLieutenantTemplates() throws IOException {
		String rentus = Files.readString(Path.of(SCRIPTS + "RentusBaseInstance.java"));
		String occupied = Files.readString(Path.of(SCRIPTS + "OccupiedRentusBaseInstance.java"));

		assertTrue(rentus.contains("VASHARTI_NPC_ID = 217313"));
		assertTrue(rentus.contains("new LieutenantPair(217315, 217316)"));
		assertTrue(occupied.contains("VASHARTI_NPC_ID = 236300"));
		assertTrue(occupied.contains("new LieutenantPair(236299, 236301)"));
	}

	@Test
	void sharedFlowKeepsSixGunsAndRemovesCopies() throws IOException {
		String base = Files.readString(Path.of(SCRIPTS + "AbstractRentusBaseInstance.java"));
		String rentus = Files.readString(Path.of(SCRIPTS + "RentusBaseInstance.java"));
		String occupied = Files.readString(Path.of(SCRIPTS + "OccupiedRentusBaseInstance.java"));

		assertEquals(6, occurrencesOfGunSpawn(base));
		assertFalse(rentus.contains("spawnDirectFiringGunIDYun"));
		assertFalse(occupied.contains("spawnOccupiedDirectFiringGunIDYun"));
		assertFalse(rentus.contains("reianSecureBridge"));
		assertFalse(occupied.contains("reianOccupiedSecureBridge"));
	}

	@Test
	void occupiedMapPlaysTheMovieBeforeItsBridgeReinforcements() throws IOException {
		String base = Files.readString(Path.of(SCRIPTS + "AbstractRentusBaseInstance.java"));
		String occupied = Files.readString(Path.of(SCRIPTS + "OccupiedRentusBaseInstance.java"));

		assertTrue(base.indexOf("reianSecureBridge();") < base.indexOf("sendMovieOnce(player, EXIT_MOVIE_ID)"));
		assertTrue(occupied.indexOf("sendMovieOnce(player, 481)") < occupied.indexOf("reianSecureBridge();"));
	}

	private static int occurrencesOfGunSpawn(String source) {
		int count = 0;
		String needle = "new GunSpawn(";
		int index = source.indexOf(needle);
		while (index >= 0) {
			count++;
			index = source.indexOf(needle, index + needle.length());
		}
		return count;
	}
}
