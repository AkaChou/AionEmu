package com.aionemu.gameserver.ai.classAi;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai.classAi.ClassAiSpawnSkills;
import com.aionemu.gameserver.model.actions.PlayerActions;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 职业技能召唤物/陷阱 AI：Mage（@AIName "mage"），继承 AggressiveNpcAI2。
 * Class-skill summon/trap AI: Mage (@AIName "mage"), extends AggressiveNpcAI2.
 *
 * @author Encom
 */
@AIName("mage")
public class MageAI2 extends AggressiveNpcAI2 {
	private int magePhase = 0;
	private Future<?> phaseTask;
	private boolean canThink = true;
	private final AtomicBoolean isAggred = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		isAggred.compareAndSet(false, true);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage == 95 && magePhase < 1) {
			magePhase = 1;
			startPhaseTask();
		}
		if (hpPercentage == 15 && magePhase < 2) {
			magePhase = 2;
			startPhaseTask();
		}
	}

	private void startPhaseTask() {
		phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			} else {
				List<Player> players = getLifedPlayers();
				if (!players.isEmpty()) {
					int size = players.size();
					if (players.isEmpty()) {
						for (Player p : players) {
							spawnSpirit(p);
						}
					} else {
						int count = Rnd.get(1, size);
						for (int i = 0; i < count; i++) {
							if (players.isEmpty()) {
								break;
							}
							spawnSpirit(players.get(Rnd.get(players.size())));
						}
					}
				}
			}
		}, 3000, 15000);
	}

	private void spawnSpirit(Player player) {
		final float x = player.getX();
		final float y = player.getY();
		final float z = player.getZ();
		if (x > 0 && y > 0 && z > 0) {
			ThreadPoolManager.getInstance().schedule(() -> {
				if (!isAlreadyDead()) {
					switch (Rnd.get(1, 4)) {
						case 1:
							spawn(285470, x, y, z, (byte) 0); //Water Spirit.
							break;
						case 2:
							spawn(285473, x, y, z, (byte) 0); //Fire Spirit.
							break;
						case 3:
							spawn(285469, x, y, z, (byte) 0); //Earth Spirit.
							break;
						case 4:
							spawn(285471, x, y, z, (byte) 0); //Wind Spirit.
							break;
					}
				}
			}, 1000);
		}
	}

	@Override
	public boolean canThink() {
		return canThink;
	}

	private List<Player> getLifedPlayers() {
		List<Player> players = new ArrayList<>();
		for (Player player : getKnownList().getKnownPlayers().values()) {
			if (!PlayerActions.isAlreadyDead(player)) {
				players.add(player);
			}
		}
		return players;
	}

	private void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isDone()) {
			phaseTask.cancel(true);
		}
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		ClassAiSpawnSkills.apply(ClassAiSpawnSkills.Kind.MAGE, getOwner());
	}

	@Override
	protected void handleDespawned() {
		cancelPhaseTask();
		super.handleDespawned();
	}

	@Override
	protected void handleBackHome() {
		canThink = true;
		deleteHelpers();
		cancelPhaseTask();
		isAggred.set(false);
		super.handleBackHome();
	}

	private void deleteHelpers() {
		despawnNpc(285470); //Water Spirit.
		despawnNpc(285473); //Fire Spirit.
		despawnNpc(285469); //Earth Spirit.
		despawnNpc(285471); //Wind Spirit.
	}

	@Override
	protected void handleDied() {
		deleteHelpers();
		cancelPhaseTask();
		despawnNpc(285470); //Water Spirit.
		despawnNpc(285473); //Fire Spirit.
		despawnNpc(285469); //Earth Spirit.
		despawnNpc(285471); //Wind Spirit.
		super.handleDied();
	}

}
