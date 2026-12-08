package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.Set;

/**
 * 龙脊深渊副本事件处理器。
 * Instance event handler for Drakenspire Depths.
 * @author Encom
 */

@InstanceID(301390000)
public class DrakenspireDepthsInstance extends AbstractDrakenspireDepthsInstance {

		/** death char / death char */
		private int deathChar;
		/** sealscene 种族 / seal scene race */
		private Race sealSceneRace;
		/** drakenspire protector / drakenspire protector */
		private int drakenspireProtector;
	/**
	 * 副本创建时初始化逻辑。
	 * Initialize logic when the instance is created.
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		spawnBreakwallTwinBosses();
		switch (Rnd.get(1, 3)) {
			case 1:
				spawn(236224, 850.943f, 343.2288f, 1723.6771f, (byte) 26); //Rapacious Kadena.
			break;
			case 2:
				spawn(236224, 879.0986f, 276.86612f, 1715.0032f, (byte) 76); //Rapacious Kadena.
			break;
			case 3:
				spawn(236224, 786.0551f, 363.54608f, 1697.079f, (byte) 86); //Rapacious Kadena.
			break;
		} switch (Rnd.get(1, 3)) {
			case 1:
				spawn(236244, 151.88565f, 518.48145f, 1749.5945f, (byte) 9); //Beritra.
			break;
			case 2:
				spawn(236245, 151.88565f, 518.48145f, 1749.5945f, (byte) 9); //Enraged Beritra.
			break;
			case 3:
				spawn(236246, 151.88565f, 518.48145f, 1749.5945f, (byte) 9); //Crazed Beritra.
			break;
		}
	}
	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 * @param npc NPC / npc
	 */

	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
 		if (npcId == 236223) {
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
		if (sealSceneRace == null) {
            sealSceneRace = player.getRace();
            ThreadPoolManager.getInstance().schedule(new Runnable() {
				/**
				 * 处理 run。
				 * Handle run.
				 */
				@Override
				public void run() {
				    spawnIDSealScene01();
				}
			}, 20000);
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
			case 855621: //Magma Glutten.
			case 855622: //Flamekite Geist.
			    despawnNpc(npc);
			break;
			case 236106: //Deathchar Slayer.
			case 236109: //Elite Deathchar Patroler.
			case 236113: //Deathchar Slayer.
			case 236116: //Elite Deathchar Patroler.
				deathChar++;
				if (deathChar == 4) {
				    // 熔岩守护者与热风口守护者共享泉源。 / The Lava Protector and Heatvent Protector are sharing the Fount.
					sendMsgByRace(1402682, Race.PC_ALL, 0);
					// 同时击败两名守护者时泉源被毁，守护者无法再复活。 / When both Protectors are defeated at the same time, the Fount is destroyed and the Protectors can no longer resurrect.
					sendMsgByRace(1402683, Race.PC_ALL, 10000);
					if (player != null) {
				        switch (player.getRace()) {
					        case ELYOS:
							    spawn(209686, 412.57935f, 177.6678f, 1684.2161f, (byte) 0);
							    spawn(209687, 412.36823f, 187.22583f, 1684.2161f, (byte) 0);
						    break;
						    case ASMODIANS:
							    spawn(209751, 412.57935f, 177.6678f, 1684.2161f, (byte) 0);
							    spawn(209752, 412.36823f, 187.22583f, 1684.2161f, (byte) 0);
						    break;
						}
					}
				}
			break;
			case 236221: //Fetid Deathchar Patroler.
				if (player != null) {
				    switch (player.getRace()) {
					    case ELYOS:
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
								    spawn(209684, 498.12088f, 206.94075f, 1688.1917f, (byte) 0);
									spawn(209684, 498.19083f, 215.10863f, 1688.1915f, (byte) 0);
									spawn(209685, 504.2284f, 211.17325f, 1688.1797f, (byte) 1);
								}
							}, 5000);
						break;
						case ASMODIANS:
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
								    spawn(209749, 498.12088f, 206.94075f, 1688.1917f, (byte) 0);
									spawn(209749, 498.19083f, 215.10863f, 1688.1915f, (byte) 0);
									spawn(209750, 504.2284f, 211.17325f, 1688.1797f, (byte) 1);
								}
							}, 5000);
						break;
					}
				}
			break;
			case 236222: //Fetid Deathchar Necromancer.
				if (player != null) {
				    switch (player.getRace()) {
					    case ELYOS:
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
								    spawn(209684, 497.9484f, 147.90346f, 1688.2479f, (byte) 1);
									spawn(209684, 498.11224f, 155.47922f, 1688.2467f, (byte) 0);
									spawn(209685, 504.3097f, 152.23334f, 1688.1984f, (byte) 0);
								}
							}, 5000);
						break;
						case ASMODIANS:
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
								    spawn(209749, 497.9484f, 147.90346f, 1688.2479f, (byte) 1);
									spawn(209749, 498.11224f, 155.47922f, 1688.2467f, (byte) 0);
									spawn(209750, 504.3097f, 152.23334f, 1688.1984f, (byte) 0);
								}
							}, 5000);
						break;
					}
				}
			break;
			case 236225: //Fountless Lava Protector.
			case 236226: //Fountless Heatvent Protector.
				deleteNpc(702404); //Twin's Firewall.
				deleteNpc(702695); //Breakwall Twin's Boss.
				deleteNpc(702696); //Breakwall Twin's Boss.
				// 守护者之泉已被摧毁，他们无法再复活。 / The Protectors' Fount has been destroyed and they will not be resurrected.
				sendMsgByRace(1402688, Race.PC_ALL, 0);
				Npc lavaProtector = instance.getNpc(236225); //Fountless Lava Protector.
			    Npc heatventProtector = instance.getNpc(236226); //Fountless Heatvent Protector.
			    if (isDead(lavaProtector) && isDead(heatventProtector)) {
				    if (player != null) {
				        switch (player.getRace()) {
					        case ELYOS:
							    ThreadPoolManager.getInstance().schedule(new Runnable() {
							        /**
							         * 处理 run。
							         * Handle run.
							         */
							        @Override
								    public void run() {
										spawn(209690, 552.93365f, 155.68227f, 1683.7301f, (byte) 0);
										spawn(209690, 552.90247f, 215.51768f, 1683.7301f, (byte) 0);
										spawn(209693, 552.98486f, 148.64922f, 1683.7301f, (byte) 1);
										spawn(209693, 553.1255f, 208.44653f, 1683.7301f, (byte) 1);
								    }
							    }, 2000);
								ThreadPoolManager.getInstance().schedule(new Runnable() {
								    /**
								     * 处理 run。
								     * Handle run.
								     */
								    @Override
									public void run() {
										// 天族/魔族精锐开始推进。 / The Empyrean Elite started to advance.
										sendMsgByRace(1402994, Race.PC_ALL, 0);
									    spawn(209694, 583.8417f, 177.45332f, 1683.7301f, (byte) 8);
										spawn(209695, 582.48083f, 183.74684f, 1683.7301f, (byte) 116);
										Npc PCGuard_Li_Talk_A = getNpc(209695);
										NpcShoutsService.getInstance().sendMsg(PCGuard_Li_Talk_A, 1402727, PCGuard_Li_Talk_A.getObjectId(), 0, 2000);
										NpcShoutsService.getInstance().sendMsg(PCGuard_Li_Talk_A, 1402728, PCGuard_Li_Talk_A.getObjectId(), 0, 6000);
										NpcShoutsService.getInstance().sendMsg(PCGuard_Li_Talk_A, 1402729, PCGuard_Li_Talk_A.getObjectId(), 0, 10000);
										NpcShoutsService.getInstance().sendMsg(PCGuard_Li_Talk_A, 1402730, PCGuard_Li_Talk_A.getObjectId(), 0, 14000);
									}
								}, 10000);
								ThreadPoolManager.getInstance().schedule(new Runnable() {
								    /**
								     * 处理 run。
								     * Handle run.
								     */
								    @Override
									public void run() {
									    deleteNpc(209694);
										deleteNpc(209695);
										// 消灭恶臭幻焰大师并选择前进路径。 / Eliminate the Fetid Phantomscorch Master and choose a path to proceed.
										sendMsgByRace(1402995, Race.PC_ALL, 0);
										// 获取恶臭幻焰大师携带的十字路口选择钥匙。 / Obtain the Crossroads Choice Key carried by the Fetid Phantomscorch Master.
										sendMsgByRace(1403121, Race.PC_ALL, 10000);
										spawn(209698, 583.8417f, 177.45332f, 1683.7301f, (byte) 8);
										spawn(209700, 582.48083f, 183.74684f, 1683.7301f, (byte) 116);
									}
								}, 15000);
								ThreadPoolManager.getInstance().schedule(new Runnable() {
									/**
									 * 处理 run。
									 * Handle run.
									 */
									@Override
									public void run() {
										Npc Masionel = getNpc(209698);
										// 多亏你，分遣队毫无损失通过。干得好！ / Thanks to you, the Detachment got through without any losses. Excellent work!
										NpcShoutsService.getInstance().sendMsg(Masionel, 1501314, Masionel.getObjectId(), 0, 0);
										// 此地受黑暗力量保护，无法摧毁。 / This place is protected by a dark power. It cannot be destroyed.
										NpcShoutsService.getInstance().sendMsg(Masionel, 1501312, Masionel.getObjectId(), 0, 6000);
										// 让我炸开一条路…… / Just let me blast us a path...
										NpcShoutsService.getInstance().sendMsg(Masionel, 1501310, Masionel.getObjectId(), 0, 12000);
									}
								}, 25000);
								ThreadPoolManager.getInstance().schedule(new Runnable() {
									/**
									 * 处理 run。
									 * Handle run.
									 */
									@Override
									public void run() {
										killNpcs(getNpcs(731580));
										Npc Masionel = getNpc(209698);
										// 分遣队爆破手已打开通往下一区域的道路。 / Detachment Demolisher has opened the path to the next area.
										sendMsgByRace(1402689, Race.PC_ALL, 0);
										// 现在可以通过了。 / We can get through now.
										NpcShoutsService.getInstance().sendMsg(Masionel, 1501311, Masionel.getObjectId(), 0, 0);
										// 请多保重。 / Please take care.
										NpcShoutsService.getInstance().sendMsg(Masionel, 1501313, Masionel.getObjectId(), 0, 6000);
									}
								}, 30000);
							break;
							case ASMODIANS:
							    ThreadPoolManager.getInstance().schedule(new Runnable() {
							        /**
							         * 处理 run。
							         * Handle run.
							         */
							        @Override
								    public void run() {
										spawn(209755, 552.93365f, 155.68227f, 1683.7301f, (byte) 0);
										spawn(209755, 552.90247f, 215.51768f, 1683.7301f, (byte) 0);
										spawn(209758, 552.98486f, 148.64922f, 1683.7301f, (byte) 1);
										spawn(209758, 553.1255f, 208.44653f, 1683.7301f, (byte) 1);
								    }
							    }, 2000);
								ThreadPoolManager.getInstance().schedule(new Runnable() {
								    /**
								     * 处理 run。
								     * Handle run.
								     */
								    @Override
									public void run() {
										// 天族/魔族精锐开始推进。 / The Empyrean Elite started to advance.
										sendMsgByRace(1402994, Race.PC_ALL, 0);
									    spawn(209759, 583.8417f, 177.45332f, 1683.7301f, (byte) 8);
										spawn(209760, 582.48083f, 183.74684f, 1683.7301f, (byte) 116);
										Npc PCGuard_Da_Talk_A = getNpc(209760);
										NpcShoutsService.getInstance().sendMsg(PCGuard_Da_Talk_A, 1402727, PCGuard_Da_Talk_A.getObjectId(), 0, 2000);
										NpcShoutsService.getInstance().sendMsg(PCGuard_Da_Talk_A, 1402728, PCGuard_Da_Talk_A.getObjectId(), 0, 6000);
										NpcShoutsService.getInstance().sendMsg(PCGuard_Da_Talk_A, 1402729, PCGuard_Da_Talk_A.getObjectId(), 0, 10000);
										NpcShoutsService.getInstance().sendMsg(PCGuard_Da_Talk_A, 1402730, PCGuard_Da_Talk_A.getObjectId(), 0, 14000);
									}
								}, 10000);
								ThreadPoolManager.getInstance().schedule(new Runnable() {
								    /**
								     * 处理 run。
								     * Handle run.
								     */
								    @Override
									public void run() {
									    deleteNpc(209759);
										deleteNpc(209760);
										// 消灭恶臭幻焰大师并选择前进路径。 / Eliminate the Fetid Phantomscorch Master and choose a path to proceed.
										sendMsgByRace(1402995, Race.PC_ALL, 0);
										// 获取恶臭幻焰大师携带的十字路口选择钥匙。 / Obtain the Crossroads Choice Key carried by the Fetid Phantomscorch Master.
										sendMsgByRace(1403121, Race.PC_ALL, 10000);
										spawn(209763, 583.8417f, 177.45332f, 1683.7301f, (byte) 8);
										spawn(209765, 582.48083f, 183.74684f, 1683.7301f, (byte) 116);
									}
								}, 15000);
								ThreadPoolManager.getInstance().schedule(new Runnable() {
									/**
									 * 处理 run。
									 * Handle run.
									 */
									@Override
									public void run() {
										Npc Parsia = getNpc(209763);
										// 多亏你，分遣队毫无损失通过。干得好！ / Thanks to you, the Detachment got through without any losses. Excellent work!
										NpcShoutsService.getInstance().sendMsg(Parsia, 1501314, Parsia.getObjectId(), 0, 0);
										// 此地受黑暗力量保护，无法摧毁。 / This place is protected by a dark power. It cannot be destroyed.
										NpcShoutsService.getInstance().sendMsg(Parsia, 1501312, Parsia.getObjectId(), 0, 6000);
										// 让我炸开一条路…… / Just let me blast us a path...
										NpcShoutsService.getInstance().sendMsg(Parsia, 1501310, Parsia.getObjectId(), 0, 12000);
									}
								}, 25000);
								ThreadPoolManager.getInstance().schedule(new Runnable() {
									/**
									 * 处理 run。
									 * Handle run.
									 */
									@Override
									public void run() {
										killNpcs(getNpcs(731580));
										Npc Parsia = getNpc(209763);
										// 分遣队爆破手已打开通往下一区域的道路。 / Detachment Demolisher has opened the path to the next area.
										sendMsgByRace(1402689, Race.PC_ALL, 0);
										// 现在可以通过了。 / We can get through now.
										NpcShoutsService.getInstance().sendMsg(Parsia, 1501311, Parsia.getObjectId(), 0, 0);
										// 请多保重。 / Please take care.
										NpcShoutsService.getInstance().sendMsg(Parsia, 1501313, Parsia.getObjectId(), 0, 6000);
									}
								}, 30000);
							break;
						}
					}
				}
			break;
			case 236159: //Phantomscorch Bonerival.
			case 236162: //Elite Phantomscorch Chimera.
			case 236165: //Phantomscorch Contender.
			    Npc phantomscorchBonerival = instance.getNpc(236159); //Phantomscorch Bonerival.
			    Npc elitePhantomscorchChimera = instance.getNpc(236162); //Elite Phantomscorch Chimera.
				Npc phantomscorchContender = instance.getNpc(236165); //Phantomscorch Contender.
			    if (isDead(phantomscorchBonerival) &&
				    isDead(elitePhantomscorchChimera) &&
					isDead(phantomscorchContender)) {
					if (player != null) {
				        switch (player.getRace()) {
					        case ELYOS:
							    ThreadPoolManager.getInstance().schedule(new Runnable() {
							        /**
							         * 处理 run。
							         * Handle run.
							         */
							        @Override
								    public void run() {
								        // 奥里桑开始通过飞升压制升空。 / Orissan begins to Ascend through Ascension Dominance.
										sendMsgByRace(1402693, Race.PC_ALL, 0);
										// 奥里桑已通过飞升压制升空。 / Orissan has Ascended through Ascension Dominance.
										sendMsgByRace(1402694, Race.PC_ALL, 8000);
										// 在下一次飞升压制开始前击杀奥里桑。 / Slay Orissan before the next Ascension Dominance begins.
										sendMsgByRace(1402698, Race.PC_ALL, 16000);
										spawn(209704, 821.6019f, 523.7112f, 1706.6428f, (byte) 33);
										spawn(209705, 815.1346f, 522.75665f, 1706.7778f, (byte) 32);
								    }
							    }, 2000);
						    break;
						    case ASMODIANS:
							    ThreadPoolManager.getInstance().schedule(new Runnable() {
							        /**
							         * 处理 run。
							         * Handle run.
							         */
							        @Override
								    public void run() {
								        // 奥里桑开始通过飞升压制升空。 / Orissan begins to Ascend through Ascension Dominance.
										sendMsgByRace(1402693, Race.PC_ALL, 0);
										// 奥里桑已通过飞升压制升空。 / Orissan has Ascended through Ascension Dominance.
										sendMsgByRace(1402694, Race.PC_ALL, 8000);
										// 在下一次飞升压制开始前击杀奥里桑。 / Slay Orissan before the next Ascension Dominance begins.
										sendMsgByRace(1402698, Race.PC_ALL, 16000);
										spawn(209769, 821.6019f, 523.7112f, 1706.6428f, (byte) 33);
										spawn(209770, 815.1346f, 522.75665f, 1706.7778f, (byte) 32);
								    }
							    }, 2000);
						    break;
						}
					}
			    }
			break;
			case 236229: //Orissan.
			case 236232: //Reverted Orissan.
				if (player != null) {
				    switch (player.getRace()) {
					    case ELYOS:
							sendMovieOnce(player, 914);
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
							}, 10000);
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
								}
							}, 15000);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
									spawnAdvanceSquadWithDialogue(209712, 209713);
								}
							}, 20000);
							scheduleDetachmentAdvanceDialogue(209712);
							scheduleDetachmentClosingDialogue(209712, Race.PC_ALL, 50000);
						break;
						case ASMODIANS:
							sendMovieOnce(player, 914);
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
							}, 10000);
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
								}
							}, 15000);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
									spawnAdvanceSquadWithDialogue(209777, 209778);
								}
							}, 20000);
							scheduleDetachmentAdvanceDialogue(209777);
							scheduleDetachmentClosingDialogue(209777, Race.PC_ALL, 50000);
						break;
				    }
				}
			break;
			case 236166: //Phantomscorch Bonerival.
				if (player != null) {
				    switch (player.getRace()) {
					    case ELYOS:
							scheduleSiegeGuardBatches(new int[]{209722, 209722},
								new int[]{209720, 209721, 209731, 209731}, 5000L, 10000L);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
								    spawnElyosSealWave();
								}
							}, 12000);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
									spawnEmpyreanSiegeWeapon(sealSceneRace);
									// 主神的风暴加农正在为天火风暴充能。 / The Empyrean Lord's Stormcannon is being charged for the Empyrean Firestorm.
									sendMsgByRace(1402703, Race.PC_ALL, 0);
									// 保护分遣队及其攻城武器免受古赫纳军团攻击。 / Defend the Detachment and its siege weapons from the Guhena Legion.
									sendMsgByRace(1402705, Race.PC_ALL, 5000);
									// 若分遣队损失过多士兵，将无法在对抗贝里特拉时协助。 / If the Detachment loses too many soldiers, they will not be able to assist during the battle against Beritra.
									sendMsgByRace(1402706, Race.PC_ALL, 10000);
								}
							}, 15000);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
									spawnWaveDoor();
									// 古赫纳军团发现入侵者，即将进攻。 / The Guhena Legion has detected intruders and will begin attacking.
									sendMsgByRace(1402704, Race.PC_ALL, 0);
								}
							}, 25000);
							scheduleRaidSealProgression(Race.PC_ALL);
						break;
						case ASMODIANS:
							scheduleSiegeGuardBatches(new int[]{209787, 209787},
								new int[]{209785, 209786, 209796, 209796}, 5000L, 10000L);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
								    spawnAsmodianSealWave();
								}
							}, 12000);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
									spawnEmpyreanSiegeWeapon(sealSceneRace);
									// 主神的风暴加农正在为天火风暴充能。 / The Empyrean Lord's Stormcannon is being charged for the Empyrean Firestorm.
									sendMsgByRace(1402703, Race.PC_ALL, 0);
									// 保护分遣队及其攻城武器免受古赫纳军团攻击。 / Defend the Detachment and its siege weapons from the Guhena Legion.
									sendMsgByRace(1402705, Race.PC_ALL, 5000);
									// 若分遣队损失过多士兵，将无法在对抗贝里特拉时协助。 / If the Detachment loses too many soldiers, they will not be able to assist during the battle against Beritra.
									sendMsgByRace(1402706, Race.PC_ALL, 10000);
								}
							}, 15000);
							ThreadPoolManager.getInstance().schedule(new Runnable() {
							    /**
							     * 处理 run。
							     * Handle run.
							     */
							    @Override
								public void run() {
								    spawnWaveDoor();
									// 古赫纳军团发现入侵者，即将进攻。 / The Guhena Legion has detected intruders and will begin attacking.
									sendMsgByRace(1402704, Race.PC_ALL, 0);
								}
							}, 25000);
							scheduleRaidSealProgression(Race.PC_ALL);
						break;
					}
				}
			break;
			case 236235: //Flamesquelch Command Destroyer.
				despawnNpc(npc);
				if (player != null && (player.getRace() == Race.ELYOS || player.getRace() == Race.ASMODIANS)) {
					scheduleFourthRaidWave(Race.PC_ALL);
				}
			break;
			case 236236: //Flamesquelch Command Destroyer.
				despawnNpc(npc);
				if (player != null && (player.getRace() == Race.ELYOS || player.getRace() == Race.ASMODIANS)) {
					scheduleFifthRaidWave(Race.PC_ALL, 0, 0);
				}
			break;
			case 236237: //Flamesquelch Command Sorcerer.
				despawnNpc(npc);
				if (player != null && (player.getRace() == Race.ELYOS || player.getRace() == Race.ASMODIANS)) {
					scheduleInstanceTask(() -> {
						startRaidSeal3();
						startRaidSeal4();
						// 分遣队损失严重，仅能有限协助。 / The Detachment has suffered heavy losses and can only assist in limited capacity.
						sendMsgByRace(1402713, Race.PC_ALL, 0);
					}, 15000);
				}
			break;
			case 236238: //Flamesquelch Command Burnsmark.
			    despawnNpc(npc);
				if (player != null) {
				    switch (player.getRace()) {
				        case ELYOS:
						    // 灭焰军团因指挥官阵亡而陷入混乱。 / The Flamesquelch Legion is in disaray from the loss of its commanders.
							sendMsgByRace(1403007, Race.PC_ALL, 0);
						    // 分遣队有所损失，但仍几乎可全力协助。 / The Detachment has suffered some losses, but can assist at almost full capacity.
							sendMsgByRace(1402714, Race.PC_ALL, 5000);
							// 你成功保护了分遣队。他们将在对抗贝里特拉时协助你。 / You have successfully protected the Detachment. They will assist you during the battle against Beritra.
							sendMsgByRace(1402715, Race.PC_ALL, 10000);
							scheduleDetachmentRelicScene(209720);
						break;
						case ASMODIANS:
						    // 灭焰军团因指挥官阵亡而陷入混乱。 / The Flamesquelch Legion is in disaray from the loss of its commanders.
							sendMsgByRace(1403007, Race.PC_ALL, 0);
						    // 分遣队有所损失，但仍几乎可全力协助。 / The Detachment has suffered some losses, but can assist at almost full capacity.
							sendMsgByRace(1402714, Race.PC_ALL, 5000);
							// 你成功保护了分遣队。他们将在对抗贝里特拉时协助你。 / You have successfully protected the Detachment. They will assist you during the battle against Beritra.
							sendMsgByRace(1402715, Race.PC_ALL, 10000);
							scheduleDetachmentRelicScene(209785);
						break;
					}
				}
			break;
			case 236204: //Flamesquelch Destoyer.
			case 236205: //Flamesquelch Burnsmark.
			case 236206: //Flamesquelch Rangerblaze.
			case 236216: //Elite Flamesquelch Destroyer.
			case 236217: //Elite Flamesquelch Burnsmark.
			case 236218: //Elite Flamesquelch Rangerblaze.
			case 236219: //Elite Flamesquelch Sorcerer.
			case 236220: //Elite Flamesquelch Extinguisher.
			    despawnNpc(npc);
			break;
			case 855460: //Drakenspire Protector.
			case 855461: //Drakenspire Protector.
			case 855462: //Drakenspire Protector.
			case 855463: //Drakenspire Protector.
			case 855464: //Drakenspire Protector.
			case 855465: //Drakenspire Protector.
				drakenspireProtector++;
				handleProtectorKill();
				despawnNpc(npc);
			break;
			/* 若玩家提前击杀贝里特拉将被移出副本：须先移除 3 枚封印才能挑战龙形态。
	 * If the player kills Beritra early they are removed from the instance: the 3 seals must be removed
	 * before the dragon form can be fought. */
			case 236244: //Beritra.
			case 236245: //Enraged Beritra.
			case 236246: //Crazed Beritra.
			    despawnNpc(npc);
				sendMsg("[EPIC FAIL]: You should not kill <Beritra>, you had to remove the 3 seal :( ");
				ThreadPoolManager.getInstance().schedule(new Runnable() {
					/**
					 * 处理 run。
					 * Handle run.
					 */
					@Override
					public void run() {
						if (!isInstanceDestroyed) {
							for (Player player: instance.getPlayersInside()) {
								onExitInstance(player);
							}
						}
					}
				}, 10000);
			break;
			case 236247: //Beritra [Dragon Form]
				despawnNpc(npc);
				if (player != null) {
					Race sceneRace = player.getRace();
					if (sceneRace == Race.ELYOS || sceneRace == Race.ASMODIANS) {
						sendMovieOnce(player, 916);
						playDrakenspireEnding(sceneRace, 10000, sceneRace == Race.ASMODIANS ? 209804 : 209739, true);
					}
				}
			break;
		}
	}

	/**
	 * 处理龙脊保护者死亡后的贝里特拉封印削弱。
	 * Handle the Beritra seal weakening after a Drakenspire Protector dies.
	 */
	private void handleProtectorKill() {
		Npc beritra = instance.getNpc(236244);
		int beritraNpcId = 236244;
		if (beritra == null) {
			beritra = instance.getNpc(236245);
			beritraNpcId = 236245;
		}
		if (beritra == null) {
			beritra = instance.getNpc(236246);
			beritraNpcId = 236246;
		}
		if (beritra == null) {
			return;
		}
		if (drakenspireProtector == 2) {
			beritra.getEffectController().removeEffect(21610); //Dark Affinity.
		} else if (drakenspireProtector == 4) {
			beritra.getEffectController().removeEffect(21611); //Wall Of Blades.
		} else if (drakenspireProtector == 6) {
			deleteNpc(beritraNpcId);
			killNpcs(getNpcs(702695));
			killNpcs(getNpcs(702697));
			killNpcs(getNpcs(702699));
			beritra.getEffectController().removeEffect(21612); //Everlasting Life.
			spawn(236247, 127.77517f, 508.3428f, 1749.8322f, (byte) 8); //Beritra [Dragon Form]
			startDrakenspireTimer();
			instance.doOnAllPlayers(member -> {
				if (member.isOnline()) {
					sendRelicCountdown(member);
				}
			});
		}
	}

	private void spawnIDSealScene01() {
		// 与盟友一起挺进龙脊深渊。 / Advance into Drakenspire Depths with your allies.
		sendMsgByRace(1402991, Race.PC_ALL, 10000);
		// 选择前进路径。 / Choose a path to proceed.
		sendMsgByRace(1402992, Race.PC_ALL, 60000);
        final int pcGuard1 = sealSceneRace == Race.ASMODIANS ? 209744 : 209679;
		final int pcGuard2 = sealSceneRace == Race.ASMODIANS ? 209744 : 209679;
        final int pcGuard3 = sealSceneRace == Race.ASMODIANS ? 209745 : 209680;
        final int pcGuard4 = sealSceneRace == Race.ASMODIANS ? 209746 : 209681;
		spawn(pcGuard1, 353.3932f, 185.61818f, 1684.2164f, (byte) 1);
		spawn(pcGuard2, 353.4143f, 179.24579f, 1684.2164f, (byte) 0);
        spawn(pcGuard3, 349.18713f, 192.32655f, 1684.2164f, (byte) 119);
        spawn(pcGuard4, 349.34637f, 173.6827f, 1684.2164f, (byte) 1);
    }

	protected int relicEntranceNpcId() {
		return 804697;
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
	    raidSeal((Npc)spawn(236204, 632.9971f, 788.14307f, 1596.5493f, (byte) 28));
		raidSeal((Npc)spawn(236204, 637.02356f, 787.7114f, 1596.4082f, (byte) 29));
		raidSeal((Npc)spawn(236205, 686.8446f, 823.1334f, 1610.0796f, (byte) 46));
		raidSeal((Npc)spawn(236205, 689.8247f, 826.4868f, 1610.1107f, (byte) 46));
	}
	/**
	 * 处理 startRaidSeal2。
	 * Handle startRaidSeal2.
	 */

	public void startRaidSeal2() {
	    raidSeal((Npc)spawn(236206, 632.9971f, 788.14307f, 1596.5493f, (byte) 28));
		raidSeal((Npc)spawn(236206, 637.02356f, 787.7114f, 1596.4082f, (byte) 29));
		raidSeal((Npc)spawn(236235, 635.31866f, 789.59717f, 1596.6062f, (byte) 30));
	}
	/**
	 * 处理 startRaidSeal2_1。
	 * Handle startRaidSeal2_1.
	 */

	public void startRaidSeal2_1() {
		raidSeal((Npc)spawn(236206, 632.9971f, 788.14307f, 1596.5493f, (byte) 28));
		raidSeal((Npc)spawn(236206, 637.02356f, 787.7114f, 1596.4082f, (byte) 29));
		raidSeal((Npc)spawn(236206, 635.31866f, 789.59717f, 1596.6062f, (byte) 30));
	}
	/**
	 * 处理 startRaidSeal3。
	 * Handle startRaidSeal3.
	 */

	public void startRaidSeal3() {
	    raidSeal((Npc)spawn(236216, 686.8446f, 823.1334f, 1610.0796f, (byte) 46));
		raidSeal((Npc)spawn(236216, 689.8247f, 826.4868f, 1610.1107f, (byte) 46));
		raidSeal((Npc)spawn(236216, 579.17377f, 823.6274f, 1609.9344f, (byte) 14));
		raidSeal((Npc)spawn(236216, 582.5257f, 820.4343f, 1609.9154f, (byte) 15));
	}
	/**
	 * 处理 startRaidSeal4。
	 * Handle startRaidSeal4.
	 */

	public void startRaidSeal4() {
		raidSeal((Npc)spawn(236220, 632.9971f, 788.14307f, 1596.5493f, (byte) 28));
		raidSeal((Npc)spawn(236220, 637.02356f, 787.7114f, 1596.4082f, (byte) 29));
		raidSeal((Npc)spawn(236220, 635.31866f, 789.59717f, 1596.6062f, (byte) 30));
	}
	/**
	 * 处理 startRaidSeal5。
	 * Handle startRaidSeal5.
	 */

	public void startRaidSeal5() {
		raidSeal((Npc)spawn(236218, 574.2141f, 879.9431f, 1600.7627f, (byte) 0));
		raidSeal((Npc)spawn(236218, 574.22955f, 875.5384f, 1601.1173f, (byte) 0));
		raidSeal((Npc)spawn(236219, 703.2663f, 874.8648f, 1604.521f, (byte) 59));
		raidSeal((Npc)spawn(236219, 703.3903f, 880.198f, 1604.7985f, (byte) 62));
		raidSeal((Npc)spawn(236236, 702.1438f, 877.7707f, 1604.4375f, (byte) 59));
	}
	/**
	 * 处理 startRaidSeal6。
	 * Handle startRaidSeal6.
	 */

	public void startRaidSeal6() {
		raidSeal((Npc)spawn(236217, 576.9567f, 939.24054f, 1620.987f, (byte) 104));
		raidSeal((Npc)spawn(236217, 573.4911f, 935.99945f, 1621.0607f, (byte) 104));
		raidSeal((Npc)spawn(236237, 575.50415f, 937.4111f, 1620.9528f, (byte) 106));
		raidSeal((Npc)spawn(236217, 687.77435f, 933.2536f, 1617.8989f, (byte) 68));
		raidSeal((Npc)spawn(236217, 689.8956f, 929.0121f, 1617.4075f, (byte) 68));
		raidSeal((Npc)spawn(236238, 688.66656f, 931.058f, 1617.5339f, (byte) 72));
	}






	}
