package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * 龙王避难所两版共享基类的结构闸门。
 * Gate for the shared base of both Dragon Lord Refuge handlers.
 * <p>收尾清理、十秒离场、主神增益和退出传送必须在基类中唯一实现；两版只保留各自的
 * 清理 NPC 表与剧情/战斗阶段。
 * The encounter cleanup, ten-second exit, Empyrean Lord buffs and exit teleport must exist only in the base;
 * each handler keeps only its cleanup NPC table and its scripted combat phases.</p>
 */
class DragonLordRefugeSharedBaseTest {
	private static final Path SCRIPTS = Path.of("src/main/java/com/aionemu/gameserver/instance/handlers/scripts");
	private static final Path SHARED = SCRIPTS.resolve("AbstractDragonLordRefugeInstance.java");
	private static final Path STORY = SCRIPTS.resolve("DragonLordRefugeInstance.java");
	private static final Path ANGUISHED = SCRIPTS.resolve("AnguishedDragonLordRefugeInstance.java");

	@Test
	void sharedBaseOwnsTheEncounterFinishAndExit() throws IOException {
		String source = Files.readString(SHARED);

		assertTrue(source.contains("private static final long ENCOUNTER_EXIT_DELAY_MILLIS = 10000L;"));
		assertTrue(source.contains("SM_SYSTEM_MESSAGE.IDTIAMAT_TIAMAT_COUNTDOWN_OVER"));
		assertTrue(source.contains("instance.doOnAllPlayers(this::onExitInstance);"));
		assertTrue(source.contains("onInstanceDestroy();"));
		assertTrue(source.contains("TeleportService2.moveToInstanceExit(player, mapId, player.getRace());"));
		assertTrue(source.contains("clearPlayedMovies();"));
	}

	@Test
	void sharedBaseOwnsTheEmpyreanLordBuffs() throws IOException {
		String source = Files.readString(SHARED);

		assertTrue(source.contains("private static final int KAISINEL_LIGHT_SKILL_ID = 20932;"));
		assertTrue(source.contains("private static final int MARCHUTAN_GRACE_SKILL_ID = 20936;"));
		assertTrue(source.contains("protected final void kaisinelLight() {"));
		assertTrue(source.contains("protected final void marchutanGrace() {"));
		assertTrue(source.contains("public void onLeaveInstance(Player player) {"));
		assertTrue(source.contains("public void onPlayerLogOut(Player player) {"));
	}

	@Test
	void eachHandlerKeepsOnlyItsEncounterNpcTable() throws IOException {
		String story = Files.readString(STORY);
		String anguished = Files.readString(ANGUISHED);

		assertTrue(story.contains("return new int[] {219361, 219365, 219366, 219367, 219368};"));
		assertTrue(anguished.contains("return new int[] {236276, 236278, 236279, 236280, 236281};"));
		for (String source : new String[] {story, anguished}) {
			assertFalse(source.contains("IDTIAMAT_TIAMAT_COUNTDOWN_OVER"));
			assertFalse(source.contains("moveToInstanceExit"));
			assertFalse(source.contains("SKILL_DATA.getSkillTemplate(20932)"));
			assertFalse(source.contains("removeEffect(20936)"));
		}
	}

	@Test
	void bothHandlersExtendTheSharedBase() throws IOException {
		String story = Files.readString(STORY);
		String anguished = Files.readString(ANGUISHED);

		assertEquals(-1, story.indexOf("extends GeneralInstanceHandler"));
		assertEquals(-1, anguished.indexOf("extends GeneralInstanceHandler"));
		assertTrue(story.contains("extends AbstractDragonLordRefugeInstance"));
		assertTrue(anguished.contains("extends AbstractDragonLordRefugeInstance"));
	}

	@Test
	void theArrivalSceneIsOwnedByTheBase() throws IOException {
		String shared = Files.readString(SHARED);
		String story = Files.readString(STORY);
		String anguished = Files.readString(ANGUISHED);

		assertTrue(shared.contains("protected final void playEmpyreanLordArrivalScene(Player player)"));
		assertTrue(shared.contains("private static final int LORD_SUMMON_DELAY_MS = 15_000;"));
		assertEquals(1, countElyosMovieCalls(shared));
		for (String source : new String[] {story, anguished}) {
			assertFalse(source.contains("sendMovieOnce(player, elyos ? 882 : 884)"));
			assertFalse(source.contains("sendMsgByRace(1401547"));
			assertTrue(source.contains("playEmpyreanLordArrivalScene(player);"));
		}
	}

	private static int countElyosMovieCalls(String source) {
		String needle = "sendMovieOnce(player, elyos ? ELYOS_ARRIVAL_MOVIE_ID";
		int count = 0;
		int index = source.indexOf(needle);
		while (index >= 0) {
			count++;
			index = source.indexOf(needle, index + needle.length());
		}
		return count;
	}
}
