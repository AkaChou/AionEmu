package com.aionemu.gameserver.instance.handlers.scripts.ophidanBridge;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.List;
import java.util.Set;

/**
 * 奥菲丹桥普通版与幸运版共用的初始化、掉落和死亡结算。
 * Shared initialization, drops and death settlement for both Ophidan Bridge maps.
 * <p>两版唯一的玩法差异是幸运版在 Velkur 死亡时额外随机刷出一个修道院箱子；
 * 子类通过 {@link #spawnBonusReward(Npc)} 决定是否加入这一步。
 * The only gameplay difference is the Lucky map's extra random Abbey Box after a Velkur death;
 * subclasses decide through {@link #spawnBonusReward(Npc)} whether to add that step.</p>
 */
public abstract class AbstractOphidanBridgeInstance extends GeneralInstanceHandler {
	/** 逃犯首领候选 / fugitive-leader candidates */
	private static final List<OphidanSpawnPoint> FUGITIVE_LEADERS = List.of(
		new OphidanSpawnPoint(235780, 751.4241f, 527.29016f, 576.37476f, (byte) 33),
		new OphidanSpawnPoint(235781, 751.4241f, 527.29016f, 576.37476f, (byte) 33),
		new OphidanSpawnPoint(235782, 751.4241f, 527.29016f, 576.37476f, (byte) 33));
	/** Velkur 候选 / Velkur candidates */
	private static final List<OphidanSpawnPoint> VELKURS = List.of(
		new OphidanSpawnPoint(235768, 318.23724f, 488.92276f, 607.64343f, (byte) 1),
		new OphidanSpawnPoint(235769, 318.23724f, 488.92276f, 607.64343f, (byte) 1),
		new OphidanSpawnPoint(235770, 318.23724f, 488.92276f, 607.64343f, (byte) 1),
		new OphidanSpawnPoint(235771, 318.23724f, 488.92276f, 607.64343f, (byte) 1));
	/** 中段驻地防御候选 / central post-defense candidates */
	private static final List<OphidanSpawnPoint> POST_DEFENDERS = List.of(
		new OphidanSpawnPoint(235721, 673.0f, 472.0f, 599.3125f, (byte) 0),
		new OphidanSpawnPoint(235726, 673.0f, 472.0f, 599.3125f, (byte) 0),
		new OphidanSpawnPoint(235727, 673.0f, 472.0f, 599.3125f, (byte) 0));
	/** 北线防御候选 / north-line defense candidates */
	private static final List<OphidanSpawnPoint> NORTH_DEFENDERS = List.of(
		new OphidanSpawnPoint(235728, 531.0988f, 437.3993f, 620.25f, (byte) 109),
		new OphidanSpawnPoint(235730, 531.0988f, 437.3993f, 620.25f, (byte) 109),
		new OphidanSpawnPoint(235731, 531.0988f, 437.3993f, 620.25f, (byte) 109));
	/** 南线防御候选 / south-line defense candidates */
	private static final List<OphidanSpawnPoint> SOUTH_DEFENDERS = List.of(
		new OphidanSpawnPoint(235735, 608.1635f, 558.9905f, 590.57214f, (byte) 110),
		new OphidanSpawnPoint(235736, 608.1635f, 558.9905f, 590.57214f, (byte) 110),
		new OphidanSpawnPoint(235737, 608.1635f, 558.9905f, 590.57214f, (byte) 110),
		new OphidanSpawnPoint(235738, 608.1635f, 558.9905f, 590.57214f, (byte) 110),
		new OphidanSpawnPoint(235740, 608.1635f, 558.9905f, 590.57214f, (byte) 110));
	/** 西侧驻地防御候选 / western post-defense candidates */
	private static final List<OphidanSpawnPoint> WEST_DEFENDERS = List.of(
		new OphidanSpawnPoint(235742, 480.99368f, 524.84326f, 597.43713f, (byte) 10),
		new OphidanSpawnPoint(235743, 480.99368f, 524.84326f, 597.43713f, (byte) 10),
		new OphidanSpawnPoint(235745, 480.99368f, 524.84326f, 597.43713f, (byte) 10),
		new OphidanSpawnPoint(235746, 480.99368f, 524.84326f, 597.43713f, (byte) 10),
		new OphidanSpawnPoint(235747, 480.99368f, 524.84326f, 597.43713f, (byte) 10),
		new OphidanSpawnPoint(235748, 480.99368f, 524.84326f, 597.43713f, (byte) 10));
	/** 驻地守卫候选 / post-guard candidates */
	private static final List<OphidanSpawnPoint> POST_GUARDS = List.of(
		new OphidanSpawnPoint(235772, 672.9581f, 468.63168f, 599.4349f, (byte) 1),
		new OphidanSpawnPoint(235773, 672.9581f, 468.63168f, 599.4349f, (byte) 1),
		new OphidanSpawnPoint(235774, 672.9581f, 468.63168f, 599.4349f, (byte) 1),
		new OphidanSpawnPoint(235775, 672.9581f, 468.63168f, 599.4349f, (byte) 1));
	/** 桥面守卫候选 / bridge-guard candidates */
	private static final List<OphidanSpawnPoint> BRIDGE_GUARDS = List.of(
		new OphidanSpawnPoint(235776, 552.2419f, 512.9514f, 610.10693f, (byte) 26),
		new OphidanSpawnPoint(235777, 552.2419f, 512.9514f, 610.10693f, (byte) 26),
		new OphidanSpawnPoint(235778, 552.2419f, 512.9514f, 610.10693f, (byte) 26),
		new OphidanSpawnPoint(235779, 552.2419f, 512.9514f, 610.10693f, (byte) 26));
	/** 逃犯首领携带的阵营碎片 / faction shard carried by the fugitive leaders */
	private static final int ELYOS_FUGITIVE_SHARD = 182215759;
	private static final int ASMODIAN_FUGITIVE_SHARD = 182215760;
	/** 逃犯首领的额外随机奖励 / extra random rewards from the fugitive leaders */
	private static final List<DropChoice> FUGITIVE_REWARD_DROPS = List.of(
		dropChoice(188053708, 1),
		dropChoice(188053709, 1),
		dropChoice(188053710, 1));
	/** 奥菲丹桥出口 / Ophidan Bridge exit */
	private static final int EXIT_NPC_ID = 730868;
	private static final float EXIT_X = 350.18478f;
	private static final float EXIT_Y = 490.73065f;
	private static final float EXIT_Z = 606.34015f;
	private static final byte EXIT_HEADING = 1;
	/** 奥菲丹桥机会礼包 / Ophidan Bridge opportunity bundle */
	private static final int OPPORTUNITY_BUNDLE_NPC_ID = 802180;
	private static final float OPPORTUNITY_BUNDLE_X = 350.39514f;
	private static final float OPPORTUNITY_BUNDLE_Y = 486.26636f;
	private static final float OPPORTUNITY_BUNDLE_Z = 606.75397f;
	private static final byte OPPORTUNITY_BUNDLE_HEADING = 32;

	/**
	 * 带朝向的固定刷怪点。
	 * A fixed spawn position with its heading.
	 * @param npcId NPC 模板 / NPC template
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 * @param heading 朝向 / heading
	 */
	protected record OphidanSpawnPoint(int npcId, float x, float y, float z, byte heading) {
	}

	/**
	 * 副本创建时刷出两版共用的全部固定点位。
	 * Spawns every shared fixed position when the instance is created.
	 *
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		spawnRandom(FUGITIVE_LEADERS);
		spawnRandom(VELKURS);
		spawnRandom(POST_DEFENDERS);
		spawnRandom(NORTH_DEFENDERS);
		spawnRandom(SOUTH_DEFENDERS);
		spawnRandom(WEST_DEFENDERS);
		spawnRandom(POST_GUARDS);
		spawnRandom(BRIDGE_GUARDS);
	}

	private void spawnRandom(List<OphidanSpawnPoint> positions) {
		OphidanSpawnPoint position = positions.get(Rnd.get(positions.size()));
		spawn(position.npcId(), position.x(), position.y(), position.z(), position.heading());
	}

	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 *
	 * @param npc 目标 NPC / target NPC
	 */
	@Override
	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		int index = dropItems.size() + 1;
		switch (npcId) {
			case 235759, 235763, 235767:
				for (Player player : instance.getPlayersInside()) {
					if (!player.isOnline()) {
						continue;
					}
					Race race = player.getCommonData().getRace();
					if (race == Race.ELYOS) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(
							index++, player.getObjectId(), npcId, ELYOS_FUGITIVE_SHARD, 1));
					} else if (race == Race.ASMODIANS) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(
							index++, player.getObjectId(), npcId, ASMODIAN_FUGITIVE_SHARD, 1));
					}
					addRandomDrop(dropItems, player.getObjectId(), npcId, FUGITIVE_REWARD_DROPS);
				}
				break;
			case 235768, 235769, 235770, 235771:
				for (Player player : instance.getPlayersInside()) {
					if (player.isOnline()) {
						dropItems.add(DropRegistrationService.getInstance().regDropItem(
							index++, player.getObjectId(), npcId, 188053789, 1));
						dropItems.add(DropRegistrationService.getInstance().regDropItem(
							index++, player.getObjectId(), npcId, 188052612, 1));
					}
				}
				break;
			case 702658:
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 188053579, 1));
				break;
			case 702659:
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 188053580, 1));
				break;
			case OPPORTUNITY_BUNDLE_NPC_ID:
				addOpportunityDrops(dropItems, npcId);
				break;
		}
	}

	private static void addOpportunityDrops(Set<DropItem> dropItems, int npcId) {
		dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 186000051, 30));
		dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 186000052, 30));
		dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 186000236, 50));
		dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 186000237, 50));
	}

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 *
	 * @param npc 目标 NPC / target NPC
	 */
	@Override
	public final void onDie(Npc npc) {
		switch (npc.getObjectTemplate().getTemplateId()) {
			case 235768, 235769, 235770, 235771:
				spawnBonusReward(npc);
				spawn(EXIT_NPC_ID, EXIT_X, EXIT_Y, EXIT_Z, EXIT_HEADING);
				spawn(OPPORTUNITY_BUNDLE_NPC_ID, OPPORTUNITY_BUNDLE_X, OPPORTUNITY_BUNDLE_Y,
					OPPORTUNITY_BUNDLE_Z, OPPORTUNITY_BUNDLE_HEADING);
				break;
			case 235786:
				despawnNpc(npc);
				break;
		}
	}

	/**
	 * 两版默认不追加额外奖励。
	 * No extra reward by default.
	 *
	 * @param npc 死亡 NPC / dead NPC
	 */
	protected void spawnBonusReward(Npc npc) {
	}
}
