package com.aionemu.gameserver.instance.handlers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * 核对副本处理器共享的随机掉落注册助手。
 * Verifies the random-drop registration helper shared by instance handlers.
 */
class SharedRandomDropTest {
	private static final String SCRIPTS = "src/main/java/com/aionemu/gameserver/instance/handlers/scripts/";
	private static final List<Path> CALLERS = List.of(
		Path.of(SCRIPTS + "AbstractShugoEmperorVaultInstance.java"),
		Path.of(SCRIPTS + "SealedDanuarMysticariumInstance.java"),
		Path.of(SCRIPTS + "SealedArgentManorInstance.java"));
	private static final List<Path> OPPORTUNITY_BUNDLE_CALLERS = List.of(
		Path.of(SCRIPTS + "AnguishedDragonLordRefugeInstance.java"),
		Path.of(SCRIPTS + "DragonLordRefugeInstance.java"),
		Path.of(SCRIPTS + "InfinityShardInstance.java"),
		Path.of(SCRIPTS + "SauroSupplyBaseInstance.java"),
		Path.of(SCRIPTS + "TheEternalBastionInstance.java"),
		Path.of(SCRIPTS + "TiamatStrongholdInstance.java"),
		Path.of(SCRIPTS + "danuarReliquary/DanuarReliquaryInstance.java"),
		Path.of(SCRIPTS + "ophidanBridge/AbstractOphidanBridgeInstance.java"));

	@Test
	void helperKeepsProtectedStaticContract() throws NoSuchMethodException {
		Method helper = GeneralInstanceHandler.class.getDeclaredMethod("addRandomDrop",
			Set.class, int.class, List.class);

		assertTrue(Modifier.isProtected(helper.getModifiers()));
		assertTrue(Modifier.isStatic(helper.getModifiers()));
	}

	@Test
	void standardTablesKeepTheirOriginalQuantities() {
		assertEquals(2, quantityOf(GeneralInstanceHandler.MINION_CONTRACT_DROPS_TWO_EACH, 190080005));
		assertEquals(2, quantityOf(GeneralInstanceHandler.MINION_CONTRACT_DROPS_TWO_EACH, 190080008));
		assertEquals(50, quantityOf(GeneralInstanceHandler.MINION_CONTRACT_DROPS_TWO_EACH, 190200000));

		assertEquals(3, quantityOf(GeneralInstanceHandler.MINION_CONTRACT_DROPS_THREE_EACH, 190080005));
		assertEquals(50, quantityOf(GeneralInstanceHandler.MINION_CONTRACT_DROPS_THREE_EACH, 190200000));

		assertEquals(5, quantityOf(GeneralInstanceHandler.MINION_CONTRACT_DROPS_FIVE_EACH, 190080005));
		assertEquals(150, quantityOf(GeneralInstanceHandler.MINION_CONTRACT_DROPS_FIVE_EACH, 190200000));

		assertEquals(5, quantityOf(GeneralInstanceHandler.MINION_CONTRACT_ONLY_DROPS_FIVE_EACH, 190080008));
		assertTrue(GeneralInstanceHandler.MINION_CONTRACT_ONLY_DROPS_FIVE_EACH.stream()
			.noneMatch(choice -> choice.itemId() == 190200000));

		assertEquals(2, quantityOf(GeneralInstanceHandler.BLUE_IDIAN_DROPS, 166050017));
		assertEquals(2, quantityOf(GeneralInstanceHandler.BLUE_IDIAN_DROPS, 166050022));
	}

	@Test
	void callersUseTheSharedHelperWithoutLocalCopies() throws IOException {
		for (Path caller : CALLERS) {
			String source = Files.readString(caller);

			assertTrue(source.contains("addRandomDrop(dropItems, npcId"), caller.toString());
			assertFalse(source.contains("private static void addRandomDrop"), caller.toString());
		}
	}

	@Test
	void playerDropHelperKeepsSequentialIndices() throws NoSuchMethodException, IOException {
		Method helper = GeneralInstanceHandler.class.getDeclaredMethod("addPlayerDrop",
			Set.class, int.class, int.class, int.class, int.class, long.class);

		assertTrue(Modifier.isProtected(helper.getModifiers()));
		assertFalse(Modifier.isStatic(helper.getModifiers()));

		String source = Files.readString(Path.of(SCRIPTS + "AbstractDivineTowerInstance.java"));

		assertTrue(source.contains("addPlayerDrop("));
		assertFalse(source.contains("index++"));
	}

	@Test
	void opportunityBundleDropsLiveInOneProtectedHelper() throws NoSuchMethodException, IOException {
		Method helper = GeneralInstanceHandler.class.getDeclaredMethod("addOpportunityBundleDrops",
			Set.class, int.class);

		assertTrue(Modifier.isProtected(helper.getModifiers()));
		assertTrue(Modifier.isStatic(helper.getModifiers()));

		for (Path caller : OPPORTUNITY_BUNDLE_CALLERS) {
			String source = Files.readString(caller);

			assertTrue(source.contains("addOpportunityBundleDrops(dropItems, npcId)"), caller.toString());
			assertFalse(source.contains("186000051, 30"), caller.toString());
		}
	}

	private static int quantityOf(List<GeneralInstanceHandler.DropChoice> choices, int itemId) {
		return choices.stream()
			.filter(choice -> choice.itemId() == itemId)
			.mapToInt(GeneralInstanceHandler.DropChoice::quantity)
			.findFirst()
			.orElseThrow(() -> new AssertionError("missing item " + itemId));
	}
}
