package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 核对哈拉梅尔过场动画的共享发送助手。
 * Verifies the shared movie sender used by Haramel.
 */
class HaramelInstanceTest {

	@Test
	void sendMovieIgnoresMissingDamageOwner() throws Exception {
		HaramelInstance instance = new HaramelInstance();
		Method sendMovie = GeneralInstanceHandler.class.getDeclaredMethod("sendMovieOnce", Player.class, int.class);
		sendMovie.setAccessible(true);

		Object sent = assertDoesNotThrow(() -> sendMovie.invoke(instance, null, 457));

		assertEquals(Boolean.FALSE, sent);
		assertTrue(movies(instance).isEmpty());
		assertFalse(playedMovie(instance, 457));
	}

	private boolean playedMovie(HaramelInstance instance, int movie) throws Exception {
		Method hasPlayedMovie = GeneralInstanceHandler.class.getDeclaredMethod("hasPlayedMovie", int.class);
		hasPlayedMovie.setAccessible(true);
		return (Boolean) hasPlayedMovie.invoke(instance, movie);
	}

	@SuppressWarnings("unchecked")
	private Set<Integer> movies(HaramelInstance instance) throws Exception {
		Field field = GeneralInstanceHandler.class.getDeclaredField("playedMovies");
		field.setAccessible(true);
		return (Set<Integer>) field.get(instance);
	}
}
