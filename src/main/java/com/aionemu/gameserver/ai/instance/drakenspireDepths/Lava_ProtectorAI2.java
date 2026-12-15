package com.aionemu.gameserver.ai.instance.drakenspireDepths;


import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;
import com.aionemu.gameserver.world.WorldPosition;

import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Drakenspire Depths 副本 NPC AI：Lava Protector（@AIName "lava_protector"），继承 AggressiveNpcAI2。
 * Drakenspire Depths instance NPC AI: Lava Protector (@AIName "lava_protector"), extends AggressiveNpcAI2.
 *
 * @author Encom
 */
@AIName("lava_protector")
public class Lava_ProtectorAI2 extends AggressiveNpcAI2 {
	private static final int MAGMA_GLUTTEN_NPC_ID = 855621;
	private static final int HELPER_SPAWN_DELAY_MILLIS = 3000;
	private static final int PLAYERS_FOR_RANDOM_SELECTION = 6;
	private static final int MINIMUM_RANDOM_SELECTIONS = 6;

	private boolean canThink = true;
	private Future<?> magmaGluttenTask;
	private Future<?> lavaProtectorTask;
	private final AtomicBoolean isAggred = new AtomicBoolean(false);
	private final AtomicBoolean isStartedEvent = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (isAggred.compareAndSet(false, true)) {
			if (getNpcId() == 236227) { //Lava Protector.
				lavaProtectorTask = ThreadPoolManager.getInstance().schedule(() -> {
					AI2Actions.deleteOwner(Lava_ProtectorAI2.this);
					// 多亏分遣队突击小队的牺牲，守护者之泉已被摧毁。 / Thanks to the sacrifice of the Detachment's Rush Squad, the Protectors' Fount has been destroyed.
					PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDSeal_Twin_06, 0);
				}, 300000);
			}
		}
		checkPercentage(getLifeStats().getHpPercentage());
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		if (getNpcId() == 236227) {
			shareSource();
		}
	}

	private void shareSource() {
		SkillEngine.getInstance().getSkill(getOwner(), 20769, 1, getOwner()).useNoAnimationSkill(); //Lava Protector.
		SkillEngine.getInstance().getSkill(getOwner(), 21643, 1, getOwner()).useNoAnimationSkill(); //Share Source.
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage <= 50) {
			if (isStartedEvent.compareAndSet(false, true)) {
				startMagmaGluttenTask();
			}
		}
		if (hpPercentage <= 30) {
			if (isStartedEvent.compareAndSet(false, true)) {
				startMagmaGluttenTask();
			}
		}
	}

	private void startMagmaGluttenTask() {
		magmaGluttenTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelMagmaGluttenTask();
				cancelLavaProtectorTask();
			} else {
				SkillEngine.getInstance().getSkill(getOwner(), 21645, 60, getOwner()).useNoAnimationSkill(); //Raging Hellfire.
				forEachLivingPlayerOrRandomSubset(PLAYERS_FOR_RANDOM_SELECTION, MINIMUM_RANDOM_SELECTIONS,
					this::spawnMagmaGlutten);
			}
		}, 20000, 40000);
	}

	private void spawnMagmaGlutten(Player player) {
		spawnNpcAtPlayerWithDelay(player, MAGMA_GLUTTEN_NPC_ID, HELPER_SPAWN_DELAY_MILLIS);
	}

	@Override
	public boolean canThink() {
		return canThink;
	}

	private void cancelMagmaGluttenTask() {
		if (magmaGluttenTask != null && !magmaGluttenTask.isDone()) {
			magmaGluttenTask.cancel(true);
		}
	}

	private void cancelLavaProtectorTask() {
		if (lavaProtectorTask != null && !lavaProtectorTask.isDone()) {
			lavaProtectorTask.cancel(true);
		}
	}

	private void deleteHelpers() {
		WorldMapInstance instance = getPosition().getWorldMapInstance();
		if (instance != null) {
			deleteNpcs(instance.getNpcs(MAGMA_GLUTTEN_NPC_ID));
			deleteNpcs(instance.getNpcs(855709));
		}
	}

	@Override
	protected void handleDied() {
		cancelMagmaGluttenTask();
		cancelLavaProtectorTask();
		final WorldPosition p = getPosition();
		if (p != null) {
			deleteNpcs(p.getWorldMapInstance().getNpcs(MAGMA_GLUTTEN_NPC_ID));
			deleteNpcs(p.getWorldMapInstance().getNpcs(855709));
		}
		spawn(833053, 534.01245f, 209.25974f, 1681.8224f, (byte) 46); //Treasure Box.
		spawn(833055, 528.0497f, 215.08281f, 1681.8224f, (byte) 105); //Treasure Box.
		super.handleDied();
	}


	@Override
	protected void handleDespawned() {
		cancelMagmaGluttenTask();
		cancelLavaProtectorTask();
		super.handleDespawned();
	}

	@Override
	protected void handleBackHome() {
		canThink = true;
		cancelMagmaGluttenTask();
		cancelLavaProtectorTask();
		deleteHelpers();
		isAggred.set(false);
		isStartedEvent.set(false);
		super.handleBackHome();
	}
}
