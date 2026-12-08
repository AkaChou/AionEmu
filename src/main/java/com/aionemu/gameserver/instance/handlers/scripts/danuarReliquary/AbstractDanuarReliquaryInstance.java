package com.aionemu.gameserver.instance.handlers.scripts.danuarReliquary;

import java.util.List;
import java.util.Set;
import java.util.concurrent.Future;

import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_ACTION;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 达努亚尔圣物匣的三个变体共享首领进度、十五分钟炸弹倒计时与出口结算。
 * The three Danuar Reliquary variants share boss progress, the fifteen-minute bomb countdown and the exit flow.
 * <p>通用理念击杀需要 3 次，克隆莫多尔第 5 次击杀后出现最终首领；差异由子类提供首领模板、
 * 奖励箱物品和出口位置。</p>
 * <p>Three Idean kills are required in every variant, and the fifth Clone Modor kill spawns the final boss.
 * Subclasses supply the boss templates, reward-box items and exit positions.</p>
 */
abstract class AbstractDanuarReliquaryInstance extends GeneralInstanceHandler {
	private static final int RELIQUARY_BOX_NPC_ID = 701795;
	private static final int IDEAN_KILLS_TO_START_TIMER = 3;
	private static final int CLONE_KILLS_BEFORE_FINAL_BOSS = 5;
	private static final int BOMB_WARNING_DELAY_MS = 5_000;
	private static final int TEN_MINUTES_MS = 600_000;
	private static final int FIFTEEN_MINUTES_MS = 900_000;
	private static final int BOMB_WARNING_MESSAGE = 1401676;
	private static final int TEN_MINUTES_MESSAGE = 1401677;
	private static final int FIFTEEN_MINUTES_MESSAGE = 1401678;
	private static final List<Integer> SUPPORT_NPC_IDS = List.of(
		284380, 284381, 284382, 284659, 284660, 284662, 284663, 284664);
	private static final List<Integer> IDEAN_NPC_IDS = List.of(284377, 284378, 284379);
	private static final float BOSS_SPAWN_X = 256.45197f;
	private static final float BOSS_SPAWN_Y = 257.91986f;
	private static final float BOSS_SPAWN_Z = 241.78688f;
	private static final byte BOSS_SPAWN_HEADING = (byte) 90;
	private static final float BOX_SPAWN_X = 256.39725f;
	private static final float BOX_SPAWN_Y = 255.52034f;
	private static final float BOX_SPAWN_Z = 241.78006f;

	private int ideanKills;
	private int cloneKills;
	private Future<?> bombTask;

	/**
	 * 返回理念三连完成后出现的首个首领。
	 * Returns the first boss that appears when all three Ideans are defeated.
	 *
	 * @return 首领 NPC 模板 / boss NPC template
	 */
	protected abstract int firstBossNpcId();

	/**
	 * 返回克隆莫多尔第五次击杀后出现的最终首领及其关联的克隆 NPC。
	 * Returns the final boss after the fifth Clone Modor kill and the clone NPC it replaces.
	 *
	 * @return 最终首领与克隆 NPC / final boss and clone NPC
	 */
	protected abstract FinalBoss finalBoss();

	/**
	 * 返回每个在线玩家获得的宝箱物品。
	 * Returns the box items granted to every online player.
	 *
	 * @return 宝箱物品 ID / box item ids
	 */
	protected abstract int[] rewardedBoxItems();

	/**
	 * 返回副本出口 NPC。
	 * Returns the instance exit NPC.
	 *
	 * @return 出口 NPC 模板 / exit NPC template
	 */
	protected abstract int exitNpcId();

	/**
	 * 返回最终首领被击败后的额外奖励实例 NPC；无额外奖励时返回 0。
	 * Returns the extra reward instance NPC spawned after the final boss, or 0 when there is none.
	 *
	 * @return 额外奖励 NPC 模板或 0 / extra reward NPC template, or 0
	 */
	protected int extraRewardNpcId() {
		return 0;
	}

	@Override
	public final void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		int index = dropItems.size() + 1;
		if (npcId == RELIQUARY_BOX_NPC_ID) {
			for (Player player : instance.getPlayersInside()) {
				if (player.isOnline()) {
					for (int itemId : rewardedBoxItems()) {
						dropItems.add(DropRegistrationService.getInstance()
							.regDropItem(index++, player.getObjectId(), npcId, itemId, 1));
					}
				}
			}
		} else if (npcId == extraRewardNpcId()) {
			registerExtraRewardDrops(dropItems, npcId);
		}
	}

	/**
	 * 注册最终首领奖励实例的掉落；默认没有额外掉落。
	 * Register drops from the final boss reward instance; none by default.
	 *
	 * @param dropItems 当前掉落集合 / current drop set
	 * @param npcId 奖励实例 NPC 模板 / reward-instance NPC template
	 */
	protected void registerExtraRewardDrops(Set<DropItem> dropItems, int npcId) {
	}

	@Override
	public final void onDie(Npc npc) {
		int npcId = npc.getObjectTemplate().getTemplateId();
		if (SUPPORT_NPC_IDS.contains(npcId)) {
			despawnNpc(npc);
		} else if (IDEAN_NPC_IDS.contains(npcId)) {
			handleIdeanDeath(npc);
		} else if (npcId == finalBoss().cloneNpcId()) {
			handleCloneDeath(npc);
		} else if (npcId == finalBoss().npcId()) {
			completeReliquary();
		}
	}

	private void handleIdeanDeath(Npc npc) {
		ideanKills++;
		if (ideanKills == IDEAN_KILLS_TO_START_TIMER) {
			spawn(firstBossNpcId(), BOSS_SPAWN_X, BOSS_SPAWN_Y, BOSS_SPAWN_Z, BOSS_SPAWN_HEADING);
			instance.doOnAllPlayers(member -> {
				if (member.isOnline()) {
					startBombCountdown();
					PacketSendUtility.sendPacket(member, new SM_QUEST_ACTION(0, FIFTEEN_MINUTES_MS / 1_000));
				}
			});
		}
		despawnNpc(npc);
	}

	private void handleCloneDeath(Npc npc) {
		cloneKills++;
		if (cloneKills == CLONE_KILLS_BEFORE_FINAL_BOSS) {
			spawn(finalBoss().npcId(), BOSS_SPAWN_X, BOSS_SPAWN_Y, BOSS_SPAWN_Z, BOSS_SPAWN_HEADING);
		}
		despawnNpc(npc);
	}

	/**
	 * 公告炸弹倒计时并在十五分钟后把所有在线玩家移出副本。
	 * Announces the bomb countdown and moves every online player out after fifteen minutes.
	 */
	private void startBombCountdown() {
		sendMsgByRace(BOMB_WARNING_MESSAGE, Race.PC_ALL, BOMB_WARNING_DELAY_MS);
		sendMessage(TEN_MINUTES_MESSAGE, TEN_MINUTES_MS);
		sendMessage(FIFTEEN_MINUTES_MESSAGE, FIFTEEN_MINUTES_MS);
		instance.doOnAllPlayers(member -> {
			if (member.isOnline()) {
				bombTask = ThreadPoolManager.getInstance().schedule(() -> {
					instance.doOnAllPlayers(this::onExitInstance);
					onInstanceDestroy();
				}, FIFTEEN_MINUTES_MS);
			}
		});
	}

	private void completeReliquary() {
		if (bombTask != null) {
			bombTask.cancel(true);
		}
		spawn(exitNpcId(), BOSS_SPAWN_X, BOSS_SPAWN_Y, BOSS_SPAWN_Z, BOSS_SPAWN_HEADING);
		spawn(RELIQUARY_BOX_NPC_ID, BOX_SPAWN_X, BOX_SPAWN_Y, BOX_SPAWN_Z, BOSS_SPAWN_HEADING);
		if (extraRewardNpcId() != 0) {
			spawn(extraRewardNpcId(), 251.97578f, 256.2998f, 241.7948f, (byte) 68);
		}
		instance.doOnAllPlayers(member -> {
			if (member.isOnline()) {
				PacketSendUtility.sendPacket(member, new SM_QUEST_ACTION(0, 0));
			}
		});
	}

	@Override
	public void onInstanceDestroy() {
		isInstanceDestroyed = true;
	}

	@Override
	public void onExitInstance(Player player) {
		TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
	}

	/**
	 * 最终首领及其克隆 NPC。
	 * Final boss and its clone NPC.
	 *
	 * @param cloneNpcId 克隆 NPC 模板 / clone NPC template
	 * @param npcId 最终首领模板 / final boss template
	 */
	protected record FinalBoss(int cloneNpcId, int npcId) {
	}
}
