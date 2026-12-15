package com.aionemu.gameserver.services;

import com.aionemu.gameserver.configs.administration.AdminConfig;
import com.aionemu.gameserver.lifecycle.TestServiceProviders;
import com.aionemu.gameserver.services.instance.*;
import com.aionemu.gameserver.utils.audit.GMService;
import com.aionemu.gameserver.utils.chathandlers.ChatProcessor;
import com.aionemu.testutil.ConfigSnapshot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServiceCollectionImplementationTest {

	@BeforeEach
	void installRetiredServiceProvider() {
		TestServiceProviders.install(GMService.class, new GMService());
	}

	@AfterEach
	void clearRetiredServiceProvider() {
		TestServiceProviders.clear(GMService.class);
	}

	@Test
	void utilityServicesUseJdkMaps() throws Exception {
		assertHashMap(new ChatProcessor(), "commands");
		assertHashMap(new ChatProcessor(), "accessLevel");
		ConfigSnapshot snapshot = ConfigSnapshot.of(AdminConfig.class, "ANNOUNCE_LEVEL_LIST");
		try {
			AdminConfig.ANNOUNCE_LEVEL_LIST = "*";
			assertHashMap(GMService.getInstance(), "gms");
		} finally {
			snapshot.restore();
		}
	}

	@Test
	void serviceListFieldsExposeJdkListInterface() throws Exception {
		assertListField(AdminService.class, "list");
		assertListField(CuringZoneService.class, "curingObjects");
		assertListField(SpringZoneService.class, "springObjects");
		assertListField(AsyunatarService.class, "playersWithCooldown");
		assertListField(DredgionService2.class, "playersWithCooldown");
		assertListField(EngulfedOphidanBridgeService.class, "playersWithCooldown");
		assertListField(GrandArenaTrainingCampService.class, "playersWithCooldown");
		assertListField(HallOfTenacityService.class, "playersWithCooldown");
		assertListField(IDRunService.class, "playersWithCooldown");
		assertListField(IdgelDomeLandmarkService.class, "playersWithCooldown");
		assertListField(IdgelDomeService.class, "playersWithCooldown");
		assertListField(IronWallWarfrontService.class, "playersWithCooldown");
		assertListField(KamarBattlefieldService.class, "playersWithCooldown");
		assertListField(SuspiciousOphidanBridgeService.class, "playersWithCooldown");
	}

	@Test
	void instanceCooldownServicesUseArrayLists() throws Exception {
		assertCooldownList(new AsyunatarService(new AutoGroupService()));
		assertCooldownList(new EngulfedOphidanBridgeService(new AutoGroupService()));
		assertCooldownList(new GrandArenaTrainingCampService(new AutoGroupService()));
		assertCooldownList(new HallOfTenacityService(new AutoGroupService()));
		assertCooldownList(new IDRunService(new AutoGroupService()));
		assertCooldownList(new IdgelDomeLandmarkService(new AutoGroupService()));
		assertCooldownList(new IdgelDomeService(new AutoGroupService()));
		assertCooldownList(new IronWallWarfrontService(new AutoGroupService()));
		assertCooldownList(new KamarBattlefieldService(new AutoGroupService()));
		assertCooldownList(new SuspiciousOphidanBridgeService(new AutoGroupService()));
	}

	private void assertListField(Class<?> type, String fieldName) throws Exception {
		assertEquals(List.class, declaredField(type, fieldName).getType());
	}

	private void assertHashMap(Object target, String fieldName) throws Exception {
		assertFieldImplementation(target, fieldName, HashMap.class);
	}

	private void assertCooldownList(Object target) throws Exception {
		assertFieldImplementation(target, "playersWithCooldown", ArrayList.class);
	}

	private void assertFieldImplementation(Object target, String fieldName, Class<?> expectedType) throws Exception {
		Field field = declaredField(target.getClass(), fieldName);
		field.setAccessible(true);

		assertEquals(expectedType, field.get(target).getClass());
	}

	private static Field declaredField(Class<?> type, String fieldName) throws NoSuchFieldException {
		Class<?> current = type;
		while (current != null) {
			try {
				return current.getDeclaredField(fieldName);
			} catch (NoSuchFieldException ignored) {
				current = current.getSuperclass();
			}
		}
		throw new NoSuchFieldException(fieldName);
	}
}
