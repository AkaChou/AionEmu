package com.aionemu.gameserver.network.aion.serverpackets;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.instancereward.ContaminatedUnderpathReward;
import com.aionemu.gameserver.model.instance.instancereward.DarkPoetaReward;
import com.aionemu.gameserver.model.instance.instancereward.DredgionReward;
import com.aionemu.gameserver.model.instance.instancereward.EngulfedOphidanBridgeReward;
import com.aionemu.gameserver.model.instance.instancereward.EternalBastionReward;
import com.aionemu.gameserver.model.instance.instancereward.EvergaleCanyonReward;
import com.aionemu.gameserver.model.instance.instancereward.FissureOfOblivionReward;
import com.aionemu.gameserver.model.instance.instancereward.HallOfTenacityReward;
import com.aionemu.gameserver.model.instance.instancereward.HarmonyArenaReward;
import com.aionemu.gameserver.model.instance.instancereward.IDEventDefReward;
import com.aionemu.gameserver.model.instance.instancereward.IdgelDomeReward;
import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;
import com.aionemu.gameserver.model.instance.instancereward.IronWallWarfrontReward;
import com.aionemu.gameserver.model.instance.instancereward.KamarBattlefieldReward;
import com.aionemu.gameserver.model.instance.instancereward.LandMarkReward;
import com.aionemu.gameserver.model.instance.instancereward.PvPArenaReward;
import com.aionemu.gameserver.model.instance.instancereward.RankedInstanceReward;
import com.aionemu.gameserver.model.instance.instancereward.SealedArgentManorReward;
import com.aionemu.gameserver.model.instance.instancereward.SecretMunitionsFactoryReward;
import com.aionemu.gameserver.model.instance.instancereward.ShugoEmperorVaultReward;
import com.aionemu.gameserver.model.instance.instancereward.SmolderingReward;
import com.aionemu.gameserver.model.instance.instancereward.StonespearReachReward;
import com.aionemu.gameserver.model.instance.playerreward.ContaminatedUnderpathPlayerReward;
import com.aionemu.gameserver.model.instance.playerreward.CruciblePlayerReward;
import com.aionemu.gameserver.model.instance.playerreward.EternalBastionPlayerReward;
import com.aionemu.gameserver.model.instance.playerreward.FissureOfOblivionPlayerReward;
import com.aionemu.gameserver.model.instance.playerreward.IDEventDefPlayerReward;
import com.aionemu.gameserver.model.instance.playerreward.InstancePlayerReward;
import com.aionemu.gameserver.model.instance.playerreward.SealedArgentManorPlayerReward;
import com.aionemu.gameserver.model.instance.playerreward.SecretMunitionsFactoryPlayerReward;
import com.aionemu.gameserver.model.instance.playerreward.ShugoEmperorVaultPlayerReward;
import com.aionemu.gameserver.model.instance.playerreward.SmolderingPlayerReward;
import com.aionemu.gameserver.model.instance.playerreward.StonespearReachPlayerReward;
import com.aionemu.gameserver.network.aion.AionConnection;

/**
 * 按地图固定计分包的完整字节，包含共用 writer 的别名和未知地图。
 * Pins complete scoreboard packets for individual maps, aliases and an unknown map.
 */
class SMInstanceScoreMapTest {
	private static final int OWNER_ID = 4711;
	private static final int INSTANCE_TIME = 1234567;

	@ParameterizedTest(name = "map {0}, type {1}")
	@CsvSource(textBlock = """
		300450000, 2, 2a543e0a2523f7321ff842cb6e60026518a2f7302451c9660bcba16ad094004b
		300570000, 2, d5ec83baea52852500fc53346a57ff05bd11484fe944c6cb1675601c87b869e1
		301100000, 2, 77154987779dc1a092faabcf19abe3c379b9b28a30046e89b4b200b850c4763e
		300110000, 0, fba933aa73805efbbfcce2556d3e9ea2031b1a5661b27fe4478b74ed56ab6d89
		300210000, 0, 5e54debbaf234e1558518ae4d3c6aa33c6f28d758175c6bf8ad8b21c175ff227
		300440000, 0, af61cf4cbd8372da5eee26938b8b08e09a2c8fcc24e7679a5aa85240f102549e
		301650000, 0, 2896579054e7023e546885ccc9b422bef0329ae7479c8385e110337285e22663
		301120000, 3, dbe30d5a94eb5311adf9bda38ee490da9b2d323f1d5fb7b116b270c0653dab48
		301210000, 3, a04bbeb3daab5132fe56c56b0fe3a4a55c15597a13cc1d36363064a2c10cdd02
		301670000, 3, 643383e42f13eff8c05da678b295c2f544f8fa6ed3825f4398ed33d9e2558571
		301220000, 3, 102b8e6452a5820f3b9e425075c3fb19da7c283ffaf10c60f03f4b0bf3cf2a48
		301310000, 3, 5859bd6ebd2eaf77314334ad0b619d2c7a2384254780c03d043a127a4ae10d63
		301680000, 3, 7a9a7f901cdbb52f577734387d08195a8db1f188bafc44c8cf247ea1f265584c
		302350000, 3, 1fe918e0ab3b3f4364e10db403a288f3142cde805b44a4741faaf5a27756fb6b
		300300000, 0, 8b7d8e6a546757f0f926c8bfe72f132965902c294c8c10dfbb53f240559a26b1
		300320000, 0, e22ee0abd6dd8d77ee3ffe3e15a4eab070554a3cef38e3859ad91c942bdb97ad
		300040000, 0, 505d78a8f828a116db45d4f89c30a78a38cc62384f7e0bdb87114ecfa76c7ccc
		300540000, 0, 84c91e986b61d551c714530305e60f1bb4db0236524e9af54ad2a5432d5ad44d
		301400000, 0, 337bf7de694a45b6542b196b17cf0018a6ef2085c39ee1bf02b08eaaee6b2f89
		301590000, 0, 81d687f91818fab9aac4a2737125763bb4094655c0bf06910de05fd1c02ab91e
		301500000, 0, 42bb30e69a021bfa2dec8a021a8840cd9f9e6a049b9fc72e01744cee05665f7f
		301510000, 0, f67fe1d575f062f107a8cd9fe9443bb1e5f265a3c36e1cd9adcb5a6b4662c97c
		301630000, 0, bae2e2eaa65efa29f8d63a6a9c379475f0ec5ae431b4361b98a65975c931ee0a
		301631000, 0, b167a4266640d486bb302343eeca4fea386e1335039722ba820c76a42f350cd2
		301632000, 0, 7453c1f8061fba3c5830d6ebdfc4262e8c58847cc4e73018a06b592883d070e9
		301640000, 0, c9753e53db399044c7ee893a4c46667d78c59d1cc1dff421c3d2f49938d59d96
		302000000, 0, 0fa7f63ebc1a1cadcbddfa85cce11c8fa178ac9148a2c3ad4254614ae9d4fc2e
		302100000, 0, bb905d0e86b47d7b5efb09f51b3f93b4aa440e92ad08fd30065607aa67833b05
		302110000, 0, 71891ef77ebcd911d030e1d5cf4c16b5dd02d9988a9bdbfb1bacfd269784c841
		300350000, 0, bc06ddc1a6c593e03c9068035a68e2760a6191b63ff4ab85db1b0ed191a1439c
		300360000, 0, 46daa3ada7eca68734ca584f48d67b82cbc2a24049806763cd0a3d12174a6fca
		300420000, 0, 69a07fcff54a38718344bad8a3f7f798a3327495d4ed229897f7ac6b4531fdb5
		300430000, 0, 07e65585f5299f1569723079c4663eae9d1c0e7a6d1049fc79857d2319d4a81f
		300550000, 0, 8bf7de27fbbddf60e0f832829960bfa9a224e01eb3f9852ea9c8d566eca80a06
		302310000, 5, 1be4fe580f5ebc710832779fa4792750a59ef0e92181663755611c6b12376199
		302320000, 0, ba2548beb64bb519e748d26ce1bf25e70c1bff51f99eef79a1b760a7b3f9bb25
		-1, 0, d31f48d6bc8bd98056bd952ccd48e85fec6ca8d413a36053848f67bf83f83cbb
		""")
	void preservesPacketBytes(int mapId, int type, String expected)
			throws ReflectiveOperationException, NoSuchAlgorithmException {
		AionConnection connection = SMInstanceScoreFissureTest.connection(OWNER_ID);
		InstanceReward<?> reward = reward(mapId);
		SM_INSTANCE_SCORE packet = switch (mapId) {
			case 302310000 -> new SM_INSTANCE_SCORE(type, connection.getActivePlayer(), null, INSTANCE_TIME, reward);
			case 301120000, 301210000, 301670000, 301220000, 301310000, 301680000, 302350000 ->
				new SM_INSTANCE_SCORE(type, INSTANCE_TIME, reward, null, 41, 2);
			default -> new SM_INSTANCE_SCORE(type, INSTANCE_TIME, reward, List.of(), true);
		};
		ByteBuffer bytes = encode(packet, connection);
		MessageDigest sha = MessageDigest.getInstance("SHA-256");
		sha.update(bytes);
		String actual = HexFormat.of().formatHex(sha.digest());
		assertEquals(expected, actual);
	}

	@ParameterizedTest(name = "bonus slots for map {0} at {1} points")
	@CsvSource(textBlock = """
		300540000, 59999, 0 0 0 0 0 0 0 0
		300540000, 60000, 188052595 2 186000242 3 188052598 0 0 0
		300540000, 89999, 188052595 2 186000242 3 188052598 0 0 0
		300540000, 90000, 188052595 2 186000242 3 188052598 188052594 4 186000242 3 188052596
		301510000, 11499, 0 0 0 0 0 0 0 0
		301510000, 11500, 188054115 2 188054116 0 0 0
		301510000, 15999, 188054115 2 188054116 0 0 0
		301510000, 16000, 188054115 2 188054116 188054114 4
		301630000, 49, 0 0 0 0 0 0 0 0
		301630000, 50, 188057960 2 188055599 0 0 0
		301630000, 548999, 188057960 2 188055599 0 0 0
		301630000, 549000, 188057960 2 188055599 188055598 4
		301631000, 219999, 0 0 0 0 0 0 0 0
		301631000, 220000, 188054115 2 0 0 0
		301631000, 499999, 188054115 2 0 0 0
		301631000, 500000, 188054115 2 188058265 4
		301640000, 878599, 0 0 0 0 0 0 0 0
		301640000, 878600, 188055648 2 188055647 188055475 4
		""")
	void preservesBonusSlotsAtThresholds(int mapId, int points, String expectedSlots) throws ReflectiveOperationException {
		RankedInstanceReward<?> reward = (RankedInstanceReward<?>) reward(mapId);
		reward.addPoints(points);
		reward.addNpcKill();
		reward.setRank(2);
		switch (reward.getInstanceRewards().getFirst()) {
			case EternalBastionPlayerReward player -> {
				player.setHighGradeMaterialBox(2);
				player.setCeramium(3);
				player.setHighestGradeMaterialBox(4);
				player.setScoreAP(9);
			}
			case SealedArgentManorPlayerReward player -> {
				player.setArgentManorBox(2);
				player.setGreaterArgentManorBox(4);
				player.setScoreAP(9);
			}
			case ContaminatedUnderpathPlayerReward player -> {
				player.setContaminatedUnderpathSpecialPouch(2);
				player.setContaminatedPremiumRewardBundle(4);
				player.setScoreAP(9);
			}
			case IDEventDefPlayerReward player -> {
				player.setWrapCashIDEventDefLiveARank(2);
				player.setWrapCashIDEventDefLiveSRank(4);
				player.setScoreAP(9);
			}
			case SecretMunitionsFactoryPlayerReward player -> {
				player.setMechaturerkSpecialTreasureBox(2);
				player.setMechaturerkSecretBox(4);
				player.setScoreAP(9);
			}
			default -> throw new AssertionError(mapId);
		}

		SM_INSTANCE_SCORE packet = new SM_INSTANCE_SCORE(0, INSTANCE_TIME, reward, List.of(), true);
		ByteBuffer bytes = encode(packet, SMInstanceScoreFissureTest.connection(OWNER_ID));
		int[] header = { mapId, INSTANCE_TIME, InstanceScoreType.END_PROGRESS.getId(), points, 1, 0, 2, 0, 9, 0, 0, 0 };
		for (int word : header) {
			assertEquals(word, bytes.getInt());
		}
		int[] expected = Arrays.stream(expectedSlots.split(" ")).mapToInt(Integer::parseInt).toArray();
		assertEquals(expected.length * Integer.BYTES, bytes.remaining());
		int[] actual = new int[expected.length];
		bytes.asIntBuffer().get(actual);
		assertArrayEquals(expected, actual);
	}

	private static ByteBuffer encode(SM_INSTANCE_SCORE packet, AionConnection connection) {
		ByteBuffer bytes = ByteBuffer.allocate(8192);
		packet.setBuf(bytes);
		packet.writeImpl(connection);
		return bytes.flip();
	}

	private static InstanceReward<?> reward(int mapId) {
		return switch (mapId) {
			case 300450000, 300570000, 301100000 ->
				new HarmonyArenaReward(mapId, 1, null);
			case 300110000, 300210000, 300440000, 301650000 ->
				new DredgionReward(mapId, 1);
			case 301120000 ->
				new KamarBattlefieldReward(mapId, 1, null);
			case 301210000, 301670000 ->
				new EngulfedOphidanBridgeReward(mapId, 1, null);
			case 301220000 ->
				new IronWallWarfrontReward(mapId, 1, null);
			case 301310000 ->
				new IdgelDomeReward(mapId, 1, null);
			case 301680000 ->
				new LandMarkReward(mapId, 1, null);
			case 302350000 ->
				new EvergaleCanyonReward(mapId, 1, null);
			case 300300000, 300320000 ->
				populated(new InstanceReward<>(mapId, 1), new CruciblePlayerReward(OWNER_ID));
			case 300040000 ->
				new DarkPoetaReward(mapId, 1);
			case 300540000 ->
				populated(new EternalBastionReward(mapId, 1), new EternalBastionPlayerReward(OWNER_ID));
			case 301400000, 301590000 ->
				populated(new ShugoEmperorVaultReward(mapId, 1), new ShugoEmperorVaultPlayerReward(OWNER_ID));
			case 301500000 ->
				populated(new StonespearReachReward(mapId, 1), new StonespearReachPlayerReward(OWNER_ID));
			case 301510000 ->
				populated(new SealedArgentManorReward(mapId, 1), new SealedArgentManorPlayerReward(OWNER_ID));
			case 301630000 ->
				populated(new ContaminatedUnderpathReward(mapId, 1), new ContaminatedUnderpathPlayerReward(OWNER_ID));
			case 301631000, 301632000 ->
				populated(new IDEventDefReward(mapId, 1), new IDEventDefPlayerReward(OWNER_ID));
			case 301640000 ->
				populated(new SecretMunitionsFactoryReward(mapId, 1), new SecretMunitionsFactoryPlayerReward(OWNER_ID));
			case 302000000 ->
				populated(new SmolderingReward(mapId, 1), new SmolderingPlayerReward(OWNER_ID));
			case 302100000, 302110000 ->
				populated(new FissureOfOblivionReward(mapId, 1), new FissureOfOblivionPlayerReward(OWNER_ID));
			case 300350000, 300360000, 300420000, 300430000, 300550000 ->
				new PvPArenaReward(mapId, 1, null);
			case 302310000 ->
				new InstanceReward<>(mapId, 1);
			case 302320000 ->
				new HallOfTenacityReward(mapId, 1, null);
			default -> new InstanceReward<>(mapId, 1);
		};
	}

	private static <T extends InstancePlayerReward> InstanceReward<T> populated(InstanceReward<T> reward, T player) {
		player.addPoints(3821);
		reward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
		reward.addPlayerReward(player);
		return reward;
	}
}
