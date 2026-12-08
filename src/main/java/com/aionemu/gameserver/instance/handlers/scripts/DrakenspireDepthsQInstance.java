package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.gameserver.controllers.effect.PlayerEffectController;
import com.aionemu.gameserver.dataholders.DataManager;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.items.storage.Storage;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_ACTION;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.skillengine.model.Effect;
import com.aionemu.gameserver.skillengine.model.SkillTemplate;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.Set;

/**
 * 龙脊深渊任务副本事件处理器。
 * Instance event handler for Drakenspire Depths Q.
 * @author Encom
 */

@InstanceID(301520000)
public class DrakenspireDepthsQInstance extends AbstractDrakenspireDepthsInstance {

		/** death char q / death char q */
		private int deathCharQ;
		/** sealscene 种族 q / seal scene race q */
		private Race sealSceneRaceQ;
	/** 不灭之奥里萨（变身前形态）/ Immortal Orissan (pre-transform form). */
	private static final int IMMORTAL_ORISSAN_NPC_ID = 237230;
	/** 虚脱的奥里萨（任务 15300/25300 唯一认可的击杀目标）/ Exhausted Orissan (the only accepted quest kill target). */
	private static final int EXHAUSTED_ORISSAN_NPC_ID = 237231;
	/**
	 * 副本创建时初始化逻辑。
	 * Initialize logic when the instance is created.
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		spawn(237237, 151.88565f, 518.48145f, 1749.5945f, (byte) 9); //Beritra.
		spawnBreakwallTwinBosses();
	}
	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 * @param npc NPC / npc
	 */

	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
 		if (npcId == 237224) {
 			//Fetid Phantomscorch Chimera.
 			dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000219, 1));
 		}
	}

	/**
	 * 玩家进入副本时处理。
	 * Handle a player entering the instance.
	 * @param player 玩家 / player
	 */
	@Override
    public void onEnterInstance(Player player) {
		if (sealSceneRaceQ == null) {
            sealSceneRaceQ = player.getRace();
            ThreadPoolManager.getInstance().schedule(new Runnable() {
				/**
				 * 处理 run。
				 * Handle run.
				 */
				@Override
				public void run() {
				    spawnIDSealScene01();
				}
			}, 0);
        } switch (player.getRace()) {
			case ELYOS:
				kaisinelLight();
				// 代理人的存在提升了你的战斗技能。 / The Agent's presence has boosted your combat skills.
				sendMsgByRace(1403030, Race.ELYOS, 10000);
				// 代理人的存在大幅提升了你的战斗技能。 / The Agent's presence has greatly boosted your combat skills.
				sendMsgByRace(1403123, Race.ELYOS, 20000);
				// 开始 / Start
				spawn(209823, 351.19638f, 192.30641f, 1684.2166f, (byte) 90); // Detachment Entry Soldier
				spawn(209823, 347.11496f, 192.31288f, 1684.2166f, (byte) 90); // Detachment Entry Soldier
				spawn(209824, 353.4427f, 182.63031f, 1684.2166f, (byte) 60); // Detachment Entry Leader
				spawn(209881, 351.18042f, 173.7679f, 1684.2166f, (byte) 30); // Detachment Demolisher
				spawn(209881, 347.099f, 173.77437f, 1684.2166f, (byte) 30); // Detachment Demolisher
				// 启动攻击者 / Start Attacker
				spawn(209821, 392.2124f, 175.88617f, 1684.216f, (byte) 0); // Kaisinel Elite Mage
				spawn(209825, 423.92587f, 179.96892f, 1682.2166f, (byte) 0); // Kaisinel Elite Combatant
				spawn(209825, 403.4316f, 180.21465f, 1684.216f, (byte) 90); // Kaisinel Elite Combatant
				spawn(209825, 403.47638f, 186.16238f, 1684.216f, (byte) 30); // Kaisinel Elite Combatant
				spawn(209825, 435.78302f, 177.08868f, 1682.2167f, (byte) 0); // Kaisinel Elite Combatant
				spawn(209826, 392.62598f, 190.2562f, 1684.216f, (byte) 0); // Kaisinel Elite Archer
				spawn(209826, 431.28027f, 179.74289f, 1682.2166f, (byte) 45); // Kaisinel Elite Archer
				spawn(209827, 437.78033f, 184.66359f, 1682.2167f, (byte) 45); // Kaisinel Elite Mage
				spawn(209828, 407.54904f, 190.72981f, 1684.216f, (byte) 60); // Kaisinel Elite Priest
				spawn(209828, 407.55682f, 175.88617f, 1684.216f, (byte) 60); // Kaisinel Elite Priest
				spawn(209828, 426.9866f, 186.64618f, 1682.2166f, (byte) 0); // Kaisinel Elite Priest
				spawn(209828, 436.94476f, 194.55673f, 1682.2168f, (byte) 90); // Kaisinel Elite Priest
			break;
			case ASMODIANS:
				marchutanGrace();
				// 代理人的存在提升了你的战斗技能。 / The Agent's presence has boosted your combat skills.
				sendMsgByRace(1403030, Race.ASMODIANS, 10000);
				// 代理人的存在大幅提升了你的战斗技能。 / The Agent's presence has greatly boosted your combat skills.
				sendMsgByRace(1403123, Race.ASMODIANS, 20000);
				// 开始 / Start
				spawn(209840, 351.19638f, 192.30641f, 1684.2166f, (byte) 90); // Detachment Entry Soldier
				spawn(209840, 347.11496f, 192.31288f, 1684.2166f, (byte) 90); // Detachment Entry Soldier
				spawn(209841, 353.4427f, 182.63031f, 1684.2166f, (byte) 60); // Detachment Entry Leader
				spawn(209900, 351.18042f, 173.7679f, 1684.2166f, (byte) 30); // Detachment Demolisher
				spawn(209900, 347.099f, 173.77437f, 1684.2166f, (byte) 30); // Detachment Demolisher
				// 启动攻击者 / Start Attacker
				spawn(209844, 392.2124f, 175.88617f, 1684.216f, (byte) 0); // Marchutan Elite Mage
				spawn(209842, 423.92587f, 179.96892f, 1682.2166f, (byte) 0); // Marchutan Elite Combatant
				spawn(209842, 403.4316f, 180.21465f, 1684.216f, (byte) 90); // Marchutan Elite Combatant
				spawn(209842, 403.47638f, 186.16238f, 1684.216f, (byte) 30); // Marchutan Elite Combatant
				spawn(209842, 435.78302f, 177.08868f, 1682.2167f, (byte) 0); // Marchutan Elite Combatant
				spawn(209843, 392.62598f, 190.2562f, 1684.216f, (byte) 0); // Marchutan Elite Archer
				spawn(209843, 431.28027f, 179.74289f, 1682.2166f, (byte) 45); // Marchutan Elite Archer
				spawn(209850, 437.78033f, 184.66359f, 1682.2167f, (byte) 45); // Marchutan Elite Mage
				spawn(209845, 407.54904f, 190.72981f, 1684.216f, (byte) 60); // Marchutan Elite Priest
				spawn(209845, 407.55682f, 175.88617f, 1684.216f, (byte) 60); // Marchutan Elite Priest
				spawn(209845, 426.9866f, 186.64618f, 1682.2166f, (byte) 0); // Marchutan Elite Priest
				spawn(209845, 436.94476f, 194.55673f, 1682.2168f, (byte) 90); // Marchutan Elite Priest
			break;
		}
    }

	/**
	 * 处理死亡事件。
	 * Handle a death event.
	 * @param npc NPC / npc
	 */
	@Override
	public void onDie(Npc npc) {
		Player player = npc.getAggroList().getMostPlayerDamage();
		switch (npc.getObjectTemplate().getTemplateId()) {
			case 237206: //Deathchar Slayer.
			case 237207: //Deathchar Slayer.
				deathCharQ++;
				if (deathCharQ == 4) {
					if (sealSceneRaceQ != null || player != null) {
				        switch (resolveSceneRace(player)) {
					        case ELYOS:
							    // 摧毁熔岩守护者或热风口守护者之一。 / Destroy either the Lava Protector or the Heatvent Protector.
								sendMsgByRace(1402993, Race.ELYOS, 2000);
								// 天族/魔族精锐开始推进。 / The Empyrean Elite started to advance.
								sendMsgByRace(1402994, Race.ELYOS, 4000);
							    spawn(209686, 412.57935f, 177.6678f, 1684.2161f, (byte) 0);
							    spawn(209687, 412.36823f, 187.22583f, 1684.2161f, (byte) 0);
						    break;
						    case ASMODIANS:
							    // 摧毁熔岩守护者或热风口守护者之一。 / Destroy either the Lava Protector or the Heatvent Protector.
								sendMsgByRace(1402993, Race.ASMODIANS, 2000);
								// 天族/魔族精锐开始推进。 / The Empyrean Elite started to advance.
								sendMsgByRace(1402994, Race.ASMODIANS, 4000);
							    spawn(209751, 412.57935f, 177.6678f, 1684.2161f, (byte) 0);
							    spawn(209752, 412.36823f, 187.22583f, 1684.2161f, (byte) 0);
						    break;
						}
					}
				}
			break;
			case 237222: //Fetid Deathchar Patroler.
				if (sealSceneRaceQ != null || player != null) {
				    switch (resolveSceneRace(player)) {
					    case ELYOS:
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
									// 天族/魔族精锐开始推进。 / The Empyrean Elite started to advance.
									sendMsgByRace(1402994, Race.ELYOS, 0);
								    spawn(209684, 498.12088f, 206.94075f, 1688.1917f, (byte) 0);
									spawn(209684, 498.19083f, 215.10863f, 1688.1915f, (byte) 0);
									spawn(209685, 504.2284f, 211.17325f, 1688.1797f, (byte) 1);
								}
							}, 0);
						break;
						case ASMODIANS:
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
									// 天族/魔族精锐开始推进。 / The Empyrean Elite started to advance.
									sendMsgByRace(1402994, Race.ASMODIANS, 0);
								    spawn(209749, 498.12088f, 206.94075f, 1688.1917f, (byte) 0);
									spawn(209749, 498.19083f, 215.10863f, 1688.1915f, (byte) 0);
									spawn(209750, 504.2284f, 211.17325f, 1688.1797f, (byte) 1);
								}
							}, 0);
						break;
					}
				}
			break;
			case 237223: //Fetid Deathchar Necromancer.
				if (sealSceneRaceQ != null || player != null) {
				    switch (resolveSceneRace(player)) {
					    case ELYOS:
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
									// 天族/魔族精锐开始推进。 / The Empyrean Elite started to advance.
									sendMsgByRace(1402994, Race.ELYOS, 0);
								    spawn(209684, 497.9484f, 147.90346f, 1688.2479f, (byte) 1);
									spawn(209684, 498.11224f, 155.47922f, 1688.2467f, (byte) 0);
									spawn(209685, 504.3097f, 152.23334f, 1688.1984f, (byte) 0);
								}
							}, 0);
						break;
						case ASMODIANS:
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
									// 天族/魔族精锐开始推进。 / The Empyrean Elite started to advance.
									sendMsgByRace(1402994, Race.ASMODIANS, 0);
								    spawn(209749, 497.9484f, 147.90346f, 1688.2479f, (byte) 1);
									spawn(209749, 498.11224f, 155.47922f, 1688.2467f, (byte) 0);
									spawn(209750, 504.3097f, 152.23334f, 1688.1984f, (byte) 0);
								}
							}, 0);
						break;
					}
				}
			break;
			case 237224: //Fetid Phantomscorch Chimera.
				// 打开大门，主神使者将推进。 / Open the gate and the Empyrean Herald will advance.
				sendMsgByRace(1402996, Race.PC_ALL, 0);
				// 主神使者正向贪婪的卡德纳推进，需要你的协助。 / The Empyrean Herald is advancing on Rapacious Kadena and requires your assistance.
				sendMsgByRace(1402997, Race.PC_ALL, 5000);
		    break;
			case 237228: //Lava Protector.
			case 237229: //Heatvent Protector.
				deleteNpc(702404); //Twin's Firewall.
				deleteNpc(702695); //Breakwall Twin's Boss.
				deleteNpc(702696); //Breakwall Twin's Boss.
				    if (sealSceneRaceQ != null || player != null) {
				        switch (resolveSceneRace(player)) {
					        case ELYOS:
							    deleteNpc(237228);
							    deleteNpc(237229);
								spawn(209690, 552.93365f, 155.68227f, 1683.7301f, (byte) 0);
								spawn(209690, 552.90247f, 215.51768f, 1683.7301f, (byte) 0);
								spawn(209693, 552.98486f, 148.64922f, 1683.7301f, (byte) 1);
								spawn(209693, 553.1255f, 208.44653f, 1683.7301f, (byte) 1);
								// 天族/魔族精锐开始推进。 / The Empyrean Elite started to advance.
								sendMsgByRace(1402994, Race.ELYOS, 0);
								spawn(209695, 582.48083f, 183.74684f, 1683.7301f, (byte) 116);
								Npc PCGuard_Li_Talk_A = getNpc(209695);
								NpcShoutsService.getInstance().sendMsg(PCGuard_Li_Talk_A, 1402727, PCGuard_Li_Talk_A.getObjectId(), 0, 2000);
								NpcShoutsService.getInstance().sendMsg(PCGuard_Li_Talk_A, 1402728, PCGuard_Li_Talk_A.getObjectId(), 0, 6000);
								NpcShoutsService.getInstance().sendMsg(PCGuard_Li_Talk_A, 1402729, PCGuard_Li_Talk_A.getObjectId(), 0, 10000);
								NpcShoutsService.getInstance().sendMsg(PCGuard_Li_Talk_A, 1402730, PCGuard_Li_Talk_A.getObjectId(), 0, 14000);
									deleteNpc(209695);
									// 消灭恶臭幻焰大师并选择前进路径。 / Eliminate the Fetid Phantomscorch Master and choose a path to proceed.
									sendMsgByRace(1402995, Race.ELYOS, 0);
									// 获取恶臭幻焰大师携带的十字路口选择钥匙。 / Obtain the Crossroads Choice Key carried by the Fetid Phantomscorch Master.
									sendMsgByRace(1403121, Race.ELYOS, 10000);
									spawn(209700, 582.48083f, 183.74684f, 1683.7301f, (byte) 116);
									spawn(209863, 582.5062f, 180.2349f, 1683.7301f, (byte) 1); //Masionel.
									Npc Masionel = getNpc(209863);
									// 多亏你，分遣队毫无损失通过。干得好！ / Thanks to you, the Detachment got through without any losses. Excellent work!
									NpcShoutsService.getInstance().sendMsg(Masionel, 1501314, Masionel.getObjectId(), 0, 0);
									// 此地受黑暗力量保护，无法摧毁。 / This place is protected by a dark power. It cannot be destroyed.
									NpcShoutsService.getInstance().sendMsg(Masionel, 1501312, Masionel.getObjectId(), 0, 6000);
									// 让我炸开一条路…… / Just let me blast us a path...
									NpcShoutsService.getInstance().sendMsg(Masionel, 1501310, Masionel.getObjectId(), 0, 12000);
							    ThreadPoolManager.getInstance().schedule(new Runnable() {
									/**
									 * 处理 run。
									 * Handle run.
									 */
									@Override
									public void run() {
									killNpcs(getNpcs(731580));
									Npc Masionel = getNpc(209863);
									// 分遣队爆破手已打开通往下一区域的道路。 / Detachment Demolisher has opened the path to the next area.
									sendMsgByRace(1402689, Race.ELYOS, 0);
									// 现在可以通过了。 / We can get through now.
									NpcShoutsService.getInstance().sendMsg(Masionel, 1501311, Masionel.getObjectId(), 0, 0);
									// 请多保重。 / Please take care.
									NpcShoutsService.getInstance().sendMsg(Masionel, 1501313, Masionel.getObjectId(), 0, 6000);
									}
								}, 10000);
							break;
							case ASMODIANS:
						            deleteNpc(237228);
							        deleteNpc(237229);
									spawn(209755, 552.93365f, 155.68227f, 1683.7301f, (byte) 0);
									spawn(209755, 552.90247f, 215.51768f, 1683.7301f, (byte) 0);
									spawn(209758, 552.98486f, 148.64922f, 1683.7301f, (byte) 1);
									spawn(209758, 553.1255f, 208.44653f, 1683.7301f, (byte) 1);
									// 天族/魔族精锐开始推进。 / The Empyrean Elite started to advance.
									sendMsgByRace(1402994, Race.ASMODIANS, 0);
									spawn(209760, 582.48083f, 183.74684f, 1683.7301f, (byte) 116);
									Npc PCGuard_Da_Talk_A = getNpc(209760);
									NpcShoutsService.getInstance().sendMsg(PCGuard_Da_Talk_A, 1402727, PCGuard_Da_Talk_A.getObjectId(), 0, 2000);
									NpcShoutsService.getInstance().sendMsg(PCGuard_Da_Talk_A, 1402728, PCGuard_Da_Talk_A.getObjectId(), 0, 6000);
									NpcShoutsService.getInstance().sendMsg(PCGuard_Da_Talk_A, 1402729, PCGuard_Da_Talk_A.getObjectId(), 0, 10000);
									NpcShoutsService.getInstance().sendMsg(PCGuard_Da_Talk_A, 1402730, PCGuard_Da_Talk_A.getObjectId(), 0, 14000);
									deleteNpc(209760);
									// 消灭恶臭幻焰大师并选择前进路径。 / Eliminate the Fetid Phantomscorch Master and choose a path to proceed.
									sendMsgByRace(1402995, Race.ASMODIANS, 0);
									// 获取恶臭幻焰大师携带的十字路口选择钥匙。 / Obtain the Crossroads Choice Key carried by the Fetid Phantomscorch Master.
									sendMsgByRace(1403121, Race.ASMODIANS, 10000);
									spawn(209765, 582.48083f, 183.74684f, 1683.7301f, (byte) 116);
									spawn(209883, 582.5062f, 180.2349f, 1683.7301f, (byte) 1); //Parsia.
									Npc Parsia = getNpc(209883);
									// 多亏你，分遣队毫无损失通过。干得好！ / Thanks to you, the Detachment got through without any losses. Excellent work!
									NpcShoutsService.getInstance().sendMsg(Parsia, 1501314, Parsia.getObjectId(), 0, 0);
									// 此地受黑暗力量保护，无法摧毁。 / This place is protected by a dark power. It cannot be destroyed.
									NpcShoutsService.getInstance().sendMsg(Parsia, 1501312, Parsia.getObjectId(), 0, 6000);
									// 让我炸开一条路…… / Just let me blast us a path...
									NpcShoutsService.getInstance().sendMsg(Parsia, 1501310, Parsia.getObjectId(), 0, 12000);
								ThreadPoolManager.getInstance().schedule(new Runnable() {
									/**
									 * 处理 run。
									 * Handle run.
									 */
									@Override
									public void run() {
									killNpcs(getNpcs(731580));
									Npc Parsia = getNpc(209883);
									// 分遣队爆破手已打开通往下一区域的道路。 / Detachment Demolisher has opened the path to the next area.
									sendMsgByRace(1402689, Race.ASMODIANS, 0);
									// 现在可以通过了。 / We can get through now.
									NpcShoutsService.getInstance().sendMsg(Parsia, 1501311, Parsia.getObjectId(), 0, 0);
									// 请多保重。 / Please take care.
									NpcShoutsService.getInstance().sendMsg(Parsia, 1501313, Parsia.getObjectId(), 0, 6000);
								    }
								}, 10000);
							break;
						}
					}
			break;
			case 237213: //Frantic Phantomscorch Bonerival.
			case 237214: //Frantic Phantomscorch Chimera.
			    Npc phantomscorchBonerival = instance.getNpc(237213); //Frantic Phantomscorch Bonerival.
			    Npc elitePhantomscorchChimera = instance.getNpc(237214); //Frantic Phantomscorch Chimera.
			    if (isDead(phantomscorchBonerival) &&
				    isDead(elitePhantomscorchChimera)) {
					if (sealSceneRaceQ != null || player != null) {
				        switch (resolveSceneRace(player)) {
					        case ELYOS:
							    ThreadPoolManager.getInstance().schedule(new Runnable() {
							        /**
							         * 处理 run。
							         * Handle run.
							         */
							        @Override
								    public void run() {
								        // 天族/魔族精锐开始推进。 / The Empyrean Elite started to advance.
										sendMsgByRace(1402994, Race.ELYOS, 0);
										// 主神使者正向奥里桑推进，需要你的协助。 / The Empyrean Herald is advancing on Orissan and requires your assistance.
										sendMsgByRace(1402998, Race.ELYOS, 8000);
										// 与主神使者并肩击杀奥里桑。 / Slay Orissan with the Empyrean Herald.
										sendMsgByRace(1402999, Race.ELYOS, 16000);
										spawn(209704, 821.6019f, 523.7112f, 1706.6428f, (byte) 33);
										spawn(209705, 815.1346f, 522.75665f, 1706.7778f, (byte) 32);
								    }
							    }, 0);
						    break;
						    case ASMODIANS:
							    ThreadPoolManager.getInstance().schedule(new Runnable() {
							        /**
							         * 处理 run。
							         * Handle run.
							         */
							        @Override
								    public void run() {
								        // 天族/魔族精锐开始推进。 / The Empyrean Elite started to advance.
										sendMsgByRace(1402994, Race.ASMODIANS, 0);
										// 主神使者正向奥里桑推进，需要你的协助。 / The Empyrean Herald is advancing on Orissan and requires your assistance.
										sendMsgByRace(1402998, Race.ASMODIANS, 8000);
										// 与主神使者并肩击杀奥里桑。 / Slay Orissan with the Empyrean Herald.
										sendMsgByRace(1402999, Race.ASMODIANS, 16000);
										spawn(209769, 821.6019f, 523.7112f, 1706.6428f, (byte) 33);
										spawn(209770, 815.1346f, 522.75665f, 1706.7778f, (byte) 32);
								    }
							    }, 0);
						    break;
						}
					}
			    }
			break;
			case IMMORTAL_ORISSAN_NPC_ID: //Immortal Orissan.
				// 不灭之奥里萨（237230）死亡后必须出现任务击杀目标 237231：原版 pattern 的 on_die / 异常状态分支
				// 与模板 AI 都会生成它，但 pattern 未接管或子对象被提前清掉时目标会缺失，任务 15300/25300 就会
				// 永久停在「消灭盘龙巢穴的奥里萨(0/1)」。这里做一次延迟幂等兜底，原版生成成功时不会多刷。
				// The quest kill target 237231 must exist after the immortal form dies: the retail pattern's
				// on_die / abnormal-state branches and the template AI all spawn it, but when the pattern did not take
				// over the quest stays stuck at (0/1). This delayed idempotent fallback never duplicates a working spawn.
				ensureExhaustedOrissanSpawned(npc);
			break;
			case 237231: //Exhausted Orissan.
				if (sealSceneRaceQ != null || player != null) {
				    switch (resolveSceneRace(player)) {
					    case ELYOS:
						    sendMovieOnce(player, 920);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
								    spawn(209706, 810.4212f, 550.19934f, 1701.044f, (byte) 31);
									spawn(209707, 818.40704f, 552.7704f, 1701.044f, (byte) 36);
								}
							}, 0);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
								    spawn(209710, 807.78894f, 578.7186f, 1701.0446f, (byte) 34);
									spawn(209710, 815.84827f, 579.7431f, 1701.0446f, (byte) 30);
									spawn(209711, 814.1693f, 588.4347f, 1701.0449f, (byte) 34);
									spawn(209711, 806.99536f, 587.9815f, 1701.0448f, (byte) 30);
									// 爆破手喊话与生成同批执行，避免 0ms 并发任务取用时拿不到 NPC。 / Speak in the spawning task so the 0ms tasks cannot race.
									Npc bomber = getNpc(209711); // 分遣队爆破手 / Detachment Demolisher.
									// 多亏你，分遣队毫无损失通过。干得好！ / Thanks to you, the Detachment got through without any losses. Excellent work!
									NpcShoutsService.getInstance().sendMsg(bomber, 1501314, bomber.getObjectId(), 0, 0);
									// 此地受黑暗力量保护，无法摧毁。 / This place is protected by a dark power. It cannot be destroyed.
									NpcShoutsService.getInstance().sendMsg(bomber, 1501312, bomber.getObjectId(), 0, 6000);
									// 让我炸开一条路…… / Just let me blast us a path...
									NpcShoutsService.getInstance().sendMsg(bomber, 1501310, bomber.getObjectId(), 0, 12000);
								}
							}, 0);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
									spawnAdvanceSquadWithDialogue(805363, 209713); // 基里奥斯 / Killios.
								}
							}, 0);
							scheduleDetachmentClosingDialogue(209711, Race.ELYOS, 10000);
						break;
						case ASMODIANS:
						    sendMovieOnce(player, 917);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
								    spawn(209771, 810.4212f, 550.19934f, 1701.044f, (byte) 31);
									spawn(209772, 818.40704f, 552.7704f, 1701.044f, (byte) 36);
								}
							}, 0);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
								    spawn(209775, 807.78894f, 578.7186f, 1701.0446f, (byte) 34);
									spawn(209775, 815.84827f, 579.7431f, 1701.0446f, (byte) 30);
									spawn(209776, 814.1693f, 588.4347f, 1701.0449f, (byte) 34);
									spawn(209776, 806.99536f, 587.9815f, 1701.0448f, (byte) 30);
									// 爆破手喊话与生成同批执行，避免 0ms 并发任务取用时拿不到 NPC。 / Speak in the spawning task so the 0ms tasks cannot race.
									Npc bomber = getNpc(209776); // 分遣队爆破手 / Detachment Demolisher.
									// 多亏你，分遣队毫无损失通过。干得好！ / Thanks to you, the Detachment got through without any losses. Excellent work!
									NpcShoutsService.getInstance().sendMsg(bomber, 1501314, bomber.getObjectId(), 0, 0);
									// 此地受黑暗力量保护，无法摧毁。 / This place is protected by a dark power. It cannot be destroyed.
									NpcShoutsService.getInstance().sendMsg(bomber, 1501312, bomber.getObjectId(), 0, 6000);
									// 让我炸开一条路…… / Just let me blast us a path...
									NpcShoutsService.getInstance().sendMsg(bomber, 1501310, bomber.getObjectId(), 0, 12000);
								}
							}, 0);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
									spawnAdvanceSquadWithDialogue(805366, 209778); // 阿伊玛 / Aimah.
								}
							}, 0);
							scheduleDetachmentClosingDialogue(209776, Race.ASMODIANS, 10000);
						break;
				    }
				}
			break;
			case 237216: //Grave Cavity Rendclaw.
				if (sealSceneRaceQ != null || player != null) {
				    switch (resolveSceneRace(player)) {
					    case ELYOS:
							scheduleSiegeGuardBatches(new int[]{209722, 209722},
								new int[]{209720, 209721, 209731, 209731}, 0L, 0L);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
								    spawnElyosSealWave();
								}
							}, 0);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
									spawnEmpyreanSiegeWeapon(resolveSceneRace(player));
									// 主神使者的攻城武器已被召唤。 / The Empyrean Herald's Siege Weapon has been summoned.
									sendMsgByRace(1403001, Race.ELYOS, 0);
									// 保护分遣队及其攻城武器免受古赫纳军团攻击。 / Defend the Detachment and its siege weapons from the Guhena Legion.
									sendMsgByRace(1402705, Race.ELYOS, 5000);
									// 若分遣队损失过多士兵，将无法在对抗贝里特拉时协助。 / If the Detachment loses too many soldiers, they will not be able to assist during the battle against Beritra.
									sendMsgByRace(1402706, Race.ELYOS, 10000);
								}
							}, 0);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
									spawnWaveDoor();
									// 灭焰军团已在该区域出现。 / The Flamesquelch Legion has been sighted in the area.
									sendMsgByRace(1403005, Race.ELYOS, 0);
									// 消灭五名灭焰指挥官以迫使其撤退。 / Eliminate five Flamesquelch commanders to incite a retreat.
									sendMsgByRace(1403006, Race.ELYOS, 5000);
								}
							}, 25000);
							scheduleRaidSealProgression(Race.ELYOS);
						break;
						case ASMODIANS:
							scheduleSiegeGuardBatches(new int[]{209787, 209787},
								new int[]{209785, 209786, 209796, 209796}, 0L, 0L);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
								    spawnAsmodianSealWave();
								}
							}, 0);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
									spawnEmpyreanSiegeWeapon(resolveSceneRace(player));
									// 主神使者的攻城武器已被召唤。 / The Empyrean Herald's Siege Weapon has been summoned.
									sendMsgByRace(1403001, Race.ASMODIANS, 0);
									// 保护分遣队及其攻城武器免受古赫纳军团攻击。 / Defend the Detachment and its siege weapons from the Guhena Legion.
									sendMsgByRace(1402705, Race.ASMODIANS, 5000);
									// 若分遣队损失过多士兵，将无法在对抗贝里特拉时协助。 / If the Detachment loses too many soldiers, they will not be able to assist during the battle against Beritra.
									sendMsgByRace(1402706, Race.ASMODIANS, 10000);
								}
							}, 0);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
								    spawnWaveDoor();
									// 灭焰军团已在该区域出现。 / The Flamesquelch Legion has been sighted in the area.
									sendMsgByRace(1403005, Race.ASMODIANS, 0);
									// 消灭五名灭焰指挥官以迫使其撤退。 / Eliminate five Flamesquelch commanders to incite a retreat.
									sendMsgByRace(1403006, Race.ASMODIANS, 5000);
								}
							}, 25000);
							scheduleRaidSealProgression(Race.ASMODIANS);
						break;
					}
				}
			break;
			case 237232: //Flamesquelch Command Destroyer.
				despawnNpc(npc);
				{
					Race sceneRace = resolveSceneRace(player);
					if (sceneRace == Race.ELYOS || sceneRace == Race.ASMODIANS) {
						scheduleFourthRaidWave(sceneRace);
					}
				}
			break;
			case 237233: //Flamesquelch Command Sorcerer.
				despawnNpc(npc);
				{
					Race sceneRace = resolveSceneRace(player);
					if (sceneRace == Race.ELYOS || sceneRace == Race.ASMODIANS) {
						// 指挥官维尔沙已出现。消灭维尔沙后灭焰军团将溃散。 / Commander Virtsha appeared. Eliminate Virtsha and the Flamesquelch Legion will scatter.
						scheduleFifthRaidWave(sceneRace, 1403035, 5000);
					}
				}
			break;
			case 237234: //Flamesquelch Command Burnsmark.
				despawnNpc(npc);
				{
					Race sceneRace = resolveSceneRace(player);
					if (sceneRace == Race.ELYOS || sceneRace == Race.ASMODIANS) {
						scheduleInstanceTask(() -> {
							startRaidSeal3();
							startRaidSeal4();
							// 分遣队损失严重，仅能有限协助。 / The Detachment has suffered heavy losses and can only assist in limited capacity.
							sendMsgByRace(1402713, sceneRace, 0);
						}, 15000);
					}
				}
			break;
			case 237236: //Commander Virtsha.
			    despawnNpc(npc);
				if (sealSceneRaceQ != null || player != null) {
				    switch (resolveSceneRace(player)) {
				        case ELYOS:
						    // 灭焰军团因指挥官阵亡而陷入混乱。 / The Flamesquelch Legion is in disaray from the loss of its commanders.
							sendMsgByRace(1403007, Race.PC_ALL, 0);
						    // 分遣队有所损失，但仍几乎可全力协助。 / The Detachment has suffered some losses, but can assist at almost full capacity.
							sendMsgByRace(1402714, Race.PC_ALL, 5000);
							// 你成功保护了分遣队。他们将在对抗贝里特拉时协助你。 / You have successfully protected the Detachment. They will assist you during the battle against Beritra.
							sendMsgByRace(1402715, Race.PC_ALL, 10000);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
								/**
								 * 处理 run。
								 * Handle run.
								 */
								@Override
								public void run() {
									Npc Masionel = getNpc(209720);
									// 多亏你，分遣队毫无损失通过。干得好！ / Thanks to you, the Detachment got through without any losses. Excellent work!
									NpcShoutsService.getInstance().sendMsg(Masionel, 1501314, Masionel.getObjectId(), 0, 0);
									// 此地受黑暗力量保护，无法摧毁。 / This place is protected by a dark power. It cannot be destroyed.
									NpcShoutsService.getInstance().sendMsg(Masionel, 1501312, Masionel.getObjectId(), 0, 6000);
									// 黑暗阻挡了道路。是时候使用主神的攻城武器了。 / Darkness blocks our path It is time to use the Empyrean Lord's siege weapon.
									NpcShoutsService.getInstance().sendMsg(Masionel, 1501318, Masionel.getObjectId(), 0, 12000);
								}
							}, 15000);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
								/**
								 * 处理 run。
								 * Handle run.
								 */
								@Override
								public void run() {
									spawnRelicEntrance();
									killNpcs(getNpcs(700545));
									Npc Masionel = getNpc(209720);
									// 主神的风暴加农已轰开黑暗封印。 / The Empyrean Lord's Stormcannon has blown open the Seal of Darkness.
									sendMsgByRace(1402711, Race.PC_ALL, 0);
									// 与主神使者并肩对抗贝里特拉。 / Fight Beritra with the Empyrean Herald.
									sendMsgByRace(1403002, Race.PC_ALL, 5000);
									// 与主神使者并肩击杀贝里特拉。 / Align yourself with the Empyrean Herald to slay Beritra.
									sendMsgByRace(1403011, Race.PC_ALL, 10000);
									// 爆破手已打开通往下一区域的道路。 / The Demolisher has opened the path to the next area.
									sendMsgByRace(1403009, Race.PC_ALL, 15000);
									// 充能完成！开火！！ / Charge complete! Fire!!
									NpcShoutsService.getInstance().sendMsg(Masionel, 1501320, Masionel.getObjectId(), 0, 0);
									// 谢谢。现在，让我们把战斗带给贝里特拉！ / Thank you. Now, let's bring the fight to Beritra!
									NpcShoutsService.getInstance().sendMsg(Masionel, 1501321, Masionel.getObjectId(), 0, 6000);
								}
							}, 30000);
						break;
						case ASMODIANS:
						    // 灭焰军团因指挥官阵亡而陷入混乱。 / The Flamesquelch Legion is in disaray from the loss of its commanders.
							sendMsgByRace(1403007, Race.PC_ALL, 0);
						    // 分遣队有所损失，但仍几乎可全力协助。 / The Detachment has suffered some losses, but can assist at almost full capacity.
							sendMsgByRace(1402714, Race.PC_ALL, 5000);
							// 你成功保护了分遣队。他们将在对抗贝里特拉时协助你。 / You have successfully protected the Detachment. They will assist you during the battle against Beritra.
							sendMsgByRace(1402715, Race.PC_ALL, 10000);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
								/**
								 * 处理 run。
								 * Handle run.
								 */
								@Override
								public void run() {
									Npc Parsia = getNpc(209785);
									// 多亏你，分遣队毫无损失通过。干得好！ / Thanks to you, the Detachment got through without any losses. Excellent work!
									NpcShoutsService.getInstance().sendMsg(Parsia, 1501314, Parsia.getObjectId(), 0, 0);
									// 此地受黑暗力量保护，无法摧毁。 / This place is protected by a dark power. It cannot be destroyed.
									NpcShoutsService.getInstance().sendMsg(Parsia, 1501312, Parsia.getObjectId(), 0, 6000);
									// 黑暗阻挡了道路。是时候使用主神的攻城武器了。 / Darkness blocks our path It is time to use the Empyrean Lord's siege weapon.
									NpcShoutsService.getInstance().sendMsg(Parsia, 1501318, Parsia.getObjectId(), 0, 12000);
								}
							}, 15000);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
								/**
								 * 处理 run。
								 * Handle run.
								 */
								@Override
								public void run() {
									spawnRelicEntrance();
									killNpcs(getNpcs(700545));
									Npc Parsia = getNpc(209785);
									// 主神的风暴加农已轰开黑暗封印。 / The Empyrean Lord's Stormcannon has blown open the Seal of Darkness.
									sendMsgByRace(1402711, Race.PC_ALL, 0);
									// 与主神使者并肩对抗贝里特拉。 / Fight Beritra with the Empyrean Herald.
									sendMsgByRace(1403002, Race.PC_ALL, 5000);
									// 与主神使者并肩击杀贝里特拉。 / Align yourself with the Empyrean Herald to slay Beritra.
									sendMsgByRace(1403011, Race.PC_ALL, 10000);
									// 爆破手已打开通往下一区域的道路。 / The Demolisher has opened the path to the next area.
									sendMsgByRace(1403009, Race.PC_ALL, 15000);
									// 充能完成！开火！！ / Charge complete! Fire!!
									NpcShoutsService.getInstance().sendMsg(Parsia, 1501320, Parsia.getObjectId(), 0, 0);
									// 谢谢。现在，让我们把战斗带给贝里特拉！ / Thank you. Now, let's bring the fight to Beritra!
									NpcShoutsService.getInstance().sendMsg(Parsia, 1501321, Parsia.getObjectId(), 0, 6000);
								}
							}, 30000);
						break;
					}
				}
			break;
			case 237217: //Elite Flamesquelch Destroyer.
			case 237218: //Elite Flamesquelch Burnsmark.
			case 237219: //Elite Flamesquelch Rangerblaze.
			case 237220: //Elite Flamesquelch Sorcerer.
			case 237235: //Flamesquelch Command Extinguisher.
			    despawnNpc(npc);
			break;
			case 237237: //Beritra.
			    despawnNpc(npc);
			    spawn(237238, 127.77517f, 508.3428f, 1749.8322f, (byte) 8); //Beritra [Dragon Form]
			    instance.doOnAllPlayers(member -> {
					if (member.isOnline()) {
						startDrakenspireTimer();
						killNpcs(getNpcs(702695));
						killNpcs(getNpcs(702697));
						killNpcs(getNpcs(702699));
						PacketSendUtility.sendPacket(member, new SM_QUEST_ACTION(0, 420)); //7 Minutes.
					}
			    });
			break;
			case 237238: //Beritra [Dragon Form]
				despawnNpc(npc);
				{
					Race sceneRace = resolveSceneRace(player);
					if (sceneRace == Race.ELYOS || sceneRace == Race.ASMODIANS) {
						sendMovieOnce(player, sceneRace == Race.ASMODIANS ? 922 : 919);
						playDrakenspireEnding(sceneRace, 1000,
							sceneRace == Race.ASMODIANS ? 209804 : 209739, false);
					}
				}
			break;
		}
	}

	private void kaisinelLight() {
		for (Player p: instance.getPlayersInside()) {
			SkillTemplate st =  DataManager.SKILL_DATA.getSkillTemplate(22778); //Kaisinel's Light.
			Effect e = new Effect(p, p, st, 1, st.getEffectsDuration(9));
			e.initialize();
			e.applyEffect();
		}
	}
	private void marchutanGrace() {
		for (Player p: instance.getPlayersInside()) {
			SkillTemplate st =  DataManager.SKILL_DATA.getSkillTemplate(22779); //Marchutan's Grace.
			Effect e = new Effect(p, p, st, 1, st.getEffectsDuration(9));
			e.initialize();
			e.applyEffect();
		}
	}

	private void removeEffects(Player player) {
		PlayerEffectController effectController = player.getEffectController();
		effectController.removeEffect(22778); //Kaisinel's Light.
		effectController.removeEffect(22779); //Marchutan's Grace.
	}
	/**
	 * 移除相关物品。
	 * Remove related items.
	 * @param player 玩家 / player
	 */

	public void removeItems(Player player) {
        Storage storage = player.getInventory();
        storage.decreaseByItemId(185000219, storage.getItemCountByItemId(185000219)); //Crossroads Choice Key.
    }

	/**
	 * 玩家离开副本时处理。
	 * Handle a player leaving the instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onLeaveInstance(Player player) {
		removeItems(player);
		removeEffects(player);
	}

	/**
	 * 玩家从该副本登出时处理。
	 * Handle a player logging out from this instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogOut(Player player) {
		removeItems(player);
		removeEffects(player);
	}

	private void spawnIDSealScene01() {
		// 与盟友一起挺进龙脊深渊。 / Advance into Drakenspire Depths with your allies.
		sendMsgByRace(1402991, Race.PC_ALL, 10000);
		// 选择前进路径。 / Choose a path to proceed.
		sendMsgByRace(1402992, Race.PC_ALL, 60000);
    }

	/**
	 * 幂等补生成任务击杀目标「虚脱的奥里萨」。
	 * Idempotently spawns the quest kill target, the Exhausted Orissan.
	 * <p>237230 的死亡处理链由原版 pattern（{@code IDSeal_Q_Oritsa_01} 的 {@code on_die}）或模板 AI 负责生成
	 * 237231，两者都在本实例 {@code onDie} 之后才执行；因此这里延迟一拍再检查，只有目标仍缺失时才补刷，
	 * 保证任务 15300/25300 的击杀步骤不会被卡住，同时不会与正常生成叠加出第二只。
	 * The death chain of 237230 (retail {@code on_die} or the template AI) spawns 237231 after this instance
	 * {@code onDie} runs, so the check is delayed by one beat and only fires while the target is still missing: the kill
	 * step of quests 15300/25300 can no longer stall and a working spawn is never duplicated.</p>
	 * @param immortal 死亡的不灭之奥里萨 / the dead Immortal Orissan
	 */
	private void ensureExhaustedOrissanSpawned(Npc immortal) {
		final float x = immortal.getX();
		final float y = immortal.getY();
		final float z = immortal.getZ();
		final byte heading = immortal.getHeading();
		ThreadPoolManager.getInstance().schedule(new Runnable() {
			/**
			 * 处理 run。
			 * Handle run.
			 */
			@Override
			public void run() {
				if (isInstanceDestroyed) {
					return;
				}
				Npc questTarget = getNpc(EXHAUSTED_ORISSAN_NPC_ID);
				// 已死亡但未消退的残骸不算「目标存在」，否则击杀步骤会继续卡在 0/1。
				// A corpse that has not decayed yet is not a living target, otherwise the kill step stays at 0/1.
				if (questTarget != null && !questTarget.getLifeStats().isAlreadyDead()) {
					return;
				}
				spawn(EXHAUSTED_ORISSAN_NPC_ID, x, y, z, heading);
			}
		}, 1500);
	}

	/**
	 * 解析死亡场景使用的阵营；副本记录的阵营优先，缺失时回退到击杀者。
	 * Resolve the race used by a death scene, preferring the recorded instance race and falling back to the killer.
	 *
	 * @param player 击杀者，可为 {@code null} / killer, possibly {@code null}
	 * @return 场景阵营，无法解析时为 {@link Race#PC_ALL} / scene race, or {@link Race#PC_ALL} when it cannot be resolved
	 */
	private Race resolveSceneRace(Player player) {
		if (sealSceneRaceQ != null) {
			return sealSceneRaceQ;
		}
		return player == null ? Race.PC_ALL : player.getRace();
	}

	protected int relicEntranceNpcId() {
		return 805377;
	}

	private void raidSeal(final Npc npc) {
		if (npc == null) {
			return;
		}
		scheduleRushToPlayers(npc);
	}
	/**
	 * 处理 startRaidSeal1。
	 * Handle startRaidSeal1.
	 */

	public void startRaidSeal1() {
	    raidSeal((Npc)spawn(237217, 632.9971f, 788.14307f, 1596.5493f, (byte) 28));
		raidSeal((Npc)spawn(237217, 637.02356f, 787.7114f, 1596.4082f, (byte) 29));
		raidSeal((Npc)spawn(237218, 686.8446f, 823.1334f, 1610.0796f, (byte) 46));
		raidSeal((Npc)spawn(237218, 689.8247f, 826.4868f, 1610.1107f, (byte) 46));
	}
	/**
	 * 处理 startRaidSeal2。
	 * Handle startRaidSeal2.
	 */

	public void startRaidSeal2() {
	    raidSeal((Npc)spawn(237219, 632.9971f, 788.14307f, 1596.5493f, (byte) 28));
		raidSeal((Npc)spawn(237219, 637.02356f, 787.7114f, 1596.4082f, (byte) 29));
		raidSeal((Npc)spawn(237232, 635.31866f, 789.59717f, 1596.6062f, (byte) 30));
	}
	/**
	 * 处理 startRaidSeal2_1。
	 * Handle startRaidSeal2_1.
	 */

	public void startRaidSeal2_1() {
		raidSeal((Npc)spawn(237219, 632.9971f, 788.14307f, 1596.5493f, (byte) 28));
		raidSeal((Npc)spawn(237219, 637.02356f, 787.7114f, 1596.4082f, (byte) 29));
		raidSeal((Npc)spawn(237219, 635.31866f, 789.59717f, 1596.6062f, (byte) 30));
	}
	/**
	 * 处理 startRaidSeal3。
	 * Handle startRaidSeal3.
	 */

	public void startRaidSeal3() {
	    raidSeal((Npc)spawn(237217, 686.8446f, 823.1334f, 1610.0796f, (byte) 46));
		raidSeal((Npc)spawn(237217, 689.8247f, 826.4868f, 1610.1107f, (byte) 46));
		raidSeal((Npc)spawn(237217, 579.17377f, 823.6274f, 1609.9344f, (byte) 14));
		raidSeal((Npc)spawn(237217, 582.5257f, 820.4343f, 1609.9154f, (byte) 15));
	}
	/**
	 * 处理 startRaidSeal4。
	 * Handle startRaidSeal4.
	 */

	public void startRaidSeal4() {
		raidSeal((Npc)spawn(237217, 632.9971f, 788.14307f, 1596.5493f, (byte) 28));
		raidSeal((Npc)spawn(237218, 637.02356f, 787.7114f, 1596.4082f, (byte) 29));
		raidSeal((Npc)spawn(237235, 635.31866f, 789.59717f, 1596.6062f, (byte) 30));
	}
	/**
	 * 处理 startRaidSeal5。
	 * Handle startRaidSeal5.
	 */

	public void startRaidSeal5() {
		raidSeal((Npc)spawn(237219, 574.2141f, 879.9431f, 1600.7627f, (byte) 0));
		raidSeal((Npc)spawn(237219, 574.22955f, 875.5384f, 1601.1173f, (byte) 0));
		raidSeal((Npc)spawn(237220, 703.2663f, 874.8648f, 1604.521f, (byte) 59));
		raidSeal((Npc)spawn(237220, 703.3903f, 880.198f, 1604.7985f, (byte) 62));
		raidSeal((Npc)spawn(237233, 702.1438f, 877.7707f, 1604.4375f, (byte) 59));
	}
	/**
	 * 处理 startRaidSeal6。
	 * Handle startRaidSeal6.
	 */

	public void startRaidSeal6() {
		raidSeal((Npc)spawn(237218, 576.9567f, 939.24054f, 1620.987f, (byte) 104));
		raidSeal((Npc)spawn(237218, 573.4911f, 935.99945f, 1621.0607f, (byte) 104));
		raidSeal((Npc)spawn(237234, 575.50415f, 937.4111f, 1620.9528f, (byte) 106));
		raidSeal((Npc)spawn(237218, 687.77435f, 933.2536f, 1617.8989f, (byte) 68));
		raidSeal((Npc)spawn(237218, 689.8956f, 929.0121f, 1617.4075f, (byte) 68));
		raidSeal((Npc)spawn(237236, 688.66656f, 931.058f, 1617.5339f, (byte) 72));
	}






	}
