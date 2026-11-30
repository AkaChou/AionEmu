package com.aionemu.gameserver.ai.classAi;




import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai.classAi.ClassAiSpawnSkills;
import com.aionemu.gameserver.model.actions.PlayerActions;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.Servant;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.templates.spawns.SpawnTemplate;
import com.aionemu.gameserver.spawnengine.SpawnEngine;
import com.aionemu.gameserver.spawnengine.VisibleObjectSpawner;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 职业技能召唤物/陷阱 AI：Priest（@AIName "priest"），继承 AggressiveNpcAI2。
 * Class-skill summon/trap AI: Priest (@AIName "priest"), extends AggressiveNpcAI2.
 *
 * @author Encom
 */
@AIName("priest")
public class PriestAI2 extends AggressiveNpcAI2 {
	private int priestPhase = 0;
	private Future<?> phaseTask;
	private final Object servantLock = new Object();
	private boolean canSpawnServants;
	private boolean canThink = true;
	private final AtomicBoolean isAggred = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		isAggred.compareAndSet(false, true);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (getServantNpcId(getNpcId()) == 0) {
			return;
		}
		if (hpPercentage == 95 && priestPhase < 1) {
			priestPhase = 1;
			startPhaseTask();
		}
		if (hpPercentage == 15 && priestPhase < 2) {
			priestPhase = 2;
			startPhaseTask();
		}
	}

	private void startPhaseTask() {
		synchronized (servantLock) {
			canSpawnServants = true;
			if (phaseTask != null && !phaseTask.isDone()) {
				return;
			}
			phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
				if (isAlreadyDead()) {
					cancelPhaseTask();
				} else {
					List<Player> players = getLifedPlayers();
					if (!players.isEmpty()) {
						int size = players.size();
						if (players.isEmpty()) {
							for (Player p : players) {
								spawnServant(p);
							}
						} else {
							int count = Rnd.get(1, size);
							for (int i = 0; i < count; i++) {
								if (players.isEmpty()) {
									break;
								}
								spawnServant(players.get(Rnd.get(players.size())));
							}
						}
					}
				}
			}, 3000, 15000);
		}
	}

	private void spawnServant(Player player) {
		synchronized (servantLock) {
			int servantNpcId = getServantNpcId(getNpcId());
			if (canSpawnServants && servantNpcId != 0 && !isAlreadyDead()
				&& player.getX() > 0 && player.getY() > 0 && player.getZ() > 0) {
				SpawnTemplate template = SpawnEngine.addNewSingleTimeSpawn(getOwner().getWorldId(), servantNpcId,
					player.getX(), player.getY(), player.getZ(), (byte) 0);
				VisibleObjectSpawner.spawnEnemyServant(template, getOwner().getInstanceId(), getOwner(), getOwner().getLevel());
			}
		}
	}

	static int getServantNpcId(int priestNpcId) {
		return switch (priestNpcId) {
			case 280635 -> 280638;
			case 280636 -> 280639;
			case 280637 -> 280640;
			case 281300 -> 281301;
			default -> 0;
		};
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
		ClassAiSpawnSkills.apply(ClassAiSpawnSkills.Kind.PRIEST, getOwner());
	}

	@Override
	protected void handleDespawned() {
		stopPhaseAndDeleteHelpers();
		super.handleDespawned();
	}

	@Override
	protected void handleBackHome() {
		canThink = true;
		stopPhaseAndDeleteHelpers();
		isAggred.set(false);
		super.handleBackHome();
	}

	private void stopPhaseAndDeleteHelpers() {
		synchronized (servantLock) {
			canSpawnServants = false;
			cancelPhaseTask();
			deleteHelpers();
		}
	}

	private void deleteHelpers() {
		for (Npc npc : getPosition().getWorldMapInstance().getNpcs()) {
			if (isOwnedServant(npc, getOwner())) {
				npc.getController().onDelete();
			}
		}
	}

	static boolean isOwnedServant(Npc npc, Npc owner) {
		return npc instanceof Servant && owner.equals(((Servant) npc).getCreator());
	}

	@Override
	protected void handleDied() {
		stopPhaseAndDeleteHelpers();
		super.handleDied();
	}
}
