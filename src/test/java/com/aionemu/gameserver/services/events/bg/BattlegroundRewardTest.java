package com.aionemu.gameserver.services.events.bg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 核对背景战场奖励表的等级边界、物品顺序、AP 与 GP。
 * Verifies level boundaries, item order, AP and GP in the battleground reward tables.
 */
class BattlegroundRewardTest {

	private static final Path BG_DIRECTORY =
		Path.of("src/main/java/com/aionemu/gameserver/services/events/bg");

	@Test
	void winnerBandsPreserveEveryReward() throws ReflectiveOperationException {
		assertBands("WINNER_BANDS", List.of(
			band(10, 50, items(186000030, 5, 186000031, 5, 166030005, 2, 166020000, 2,
				188100335, 100, 188710113, 1), 1000, 5),
			band(51, 65, items(186000096, 5, 186000147, 5, 186000223, 5, 166030005, 2,
				166020000, 2, 188100335, 200, 188710113, 1), 3000, 10),
			band(66, 83, items(166030005, 1, 166020000, 1), 5000, 25)));
	}

	@Test
	void drawBandsKeepTheLowLevelSmallMatchDifference() throws ReflectiveOperationException {
		assertBands("DRAW_BANDS", List.of(
			band(10, 50, items(186000030, 2, 186000031, 2, 166030005, 1, 166020000, 1,
				188100335, 50), 500, 3),
			band(51, 65, items(186000096, 2, 186000147, 2, 186000223, 2, 166030005, 1,
				166020000, 1, 188100335, 100), 1500, 5),
			band(66, 83, items(166030005, 1, 166020000, 1), 2500, 15)));
		assertBands("SMALL_DRAW_BANDS", List.of(
			band(10, 50, items(186000030, 2, 186000031, 2, 166030005, 1, 166020000, 1,
				188100335, 50), 500, 2),
			band(51, 65, items(186000096, 2, 186000147, 2, 186000223, 2, 166030005, 1,
				166020000, 1, 188100335, 100), 1500, 5),
			band(66, 83, items(166030005, 1, 166020000, 1), 2500, 15)));
	}

	@Test
	void loserBandsKeepTeamOnlyMidGpAndHighLevelBloodRewards() throws ReflectiveOperationException {
		assertBands("SOLO_LOSER_BANDS", List.of(
			band(10, 50, items(186000030, 2, 186000031, 2, 166030005, 1, 166020000, 1,
				188100335, 50), 500, 3),
			band(51, 65, items(186000096, 2, 186000147, 2, 186000223, 2, 166030005, 1,
				166020000, 1, 188100335, 50), 1500, 5),
			band(66, 83, items(166030005, 1, 166020000, 1), 2500, 15)));
		assertBands("TEAM_LOSER_BANDS", List.of(
			band(10, 50, items(186000030, 2, 186000031, 2, 166030005, 1, 166020000, 1,
				188100335, 50), 500, 3),
			band(51, 65, items(186000096, 2, 186000147, 2, 186000223, 2, 166030005, 1,
				166020000, 1, 188100335, 50), 1500, 7),
			band(66, 83, items(186000236, 2, 186000414, 2, 166030005, 1, 166020000, 1,
				188100335, 50), 2500, 15)));
	}

	@Test
	void allBackgroundBattlegroundsUseTheSharedRewardTable() throws IOException {
		assertSources("DeathmatchBg.java", List.of("BattlegroundReward.grantWinner(pl)"));
		assertSources("SoloSurvivorBg.java", List.of(
			"BattlegroundReward.grantDraw(pl, false)",
			"BattlegroundReward.grantWinner(pl)",
			"BattlegroundReward.grantLoser(pl, false)"));
		assertSources("TwoTeamBg.java", List.of(
			"BattlegroundReward.grantDraw(pl, false)",
			"BattlegroundReward.grantWinner(pl)",
			"BattlegroundReward.grantLoser(pl, true)"));
		assertSources("TwoTeamSmallBg.java", List.of(
			"BattlegroundReward.grantDraw(pl, true)",
			"BattlegroundReward.grantWinner(pl)",
			"BattlegroundReward.grantLoser(pl, true)"));
	}

	private static void assertSources(String fileName, List<String> calls) throws IOException {
		String source = Files.readString(BG_DIRECTORY.resolve(fileName));
		for (String call : calls) {
			assertTrue(source.contains(call), fileName + " should call " + call);
		}
		assertFalse(source.contains("services.item.ItemService"), fileName);
		assertFalse(source.contains("services.abyss.AbyssPointsService"), fileName);
		assertFalse(source.contains("186000030"), fileName);
	}

	private static void assertBands(String fieldName, List<BandView> expected)
		throws ReflectiveOperationException {
		Field field = BattlegroundReward.class.getDeclaredField(fieldName);
		field.setAccessible(true);
		List<?> actual = (List<?>) field.get(null);
		assertEquals(expected, views(actual));
	}

	private static List<BandView> views(List<?> bands) throws ReflectiveOperationException {
		List<BandView> result = new ArrayList<>();
		for (Object band : bands) {
			List<?> items = (List<?>) property(band, "items");
			List<ItemView> itemViews = new ArrayList<>();
			for (Object item : items) {
				itemViews.add(new ItemView((Integer) property(item, "itemId"),
					((Number) property(item, "count")).longValue()));
			}
			result.add(new BandView((Integer) property(band, "minLevel"),
				(Integer) property(band, "maxLevel"), itemViews,
				(Integer) property(band, "abyssPoints"), (Integer) property(band, "gp")));
		}
		return result;
	}

	private static Object property(Object value, String name) throws ReflectiveOperationException {
		Method accessor = value.getClass().getDeclaredMethod(name);
		accessor.setAccessible(true);
		return accessor.invoke(value);
	}

	private static BandView band(int minLevel, int maxLevel, List<ItemView> items,
		int abyssPoints, int gp) {
		return new BandView(minLevel, maxLevel, items, abyssPoints, gp);
	}

	private static List<ItemView> items(int... values) {
		List<ItemView> result = new ArrayList<>();
		for (int index = 0; index < values.length; index += 2) {
			result.add(new ItemView(values[index], values[index + 1]));
		}
		return List.copyOf(result);
	}

	private record BandView(int minLevel, int maxLevel, List<ItemView> items,
		int abyssPoints, int gp) {
	}

	private record ItemView(int itemId, long count) {
	}
}
