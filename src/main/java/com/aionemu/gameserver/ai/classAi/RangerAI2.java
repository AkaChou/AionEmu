package com.aionemu.gameserver.ai.classAi;




import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai.classAi.ClassAiSpawnSkills;
import com.aionemu.gameserver.model.actions.PlayerActions;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldPosition;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 职业技能召唤物/陷阱 AI：Ranger（@AIName "ranger"），继承 AggressiveNpcAI2。
 * Class-skill summon/trap AI: Ranger (@AIName "ranger"), extends AggressiveNpcAI2.
 *
 * @author Encom
 */
@AIName("ranger")
public class RangerAI2 extends AggressiveNpcAI2 {
	private int rangerPhase = 0;
	private Future<?> phaseTask;
	private final AtomicBoolean isAggred = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		isAggred.compareAndSet(false, true);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage == 95 && rangerPhase < 1) {
			rangerPhase = 1;
			startPhaseTask();
		}
		if (hpPercentage == 15 && rangerPhase < 2) {
			rangerPhase = 2;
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
							spawnTrap(p);
						}
					} else {
						int count = Rnd.get(1, size);
						for (int i = 0; i < count; i++) {
							if (players.isEmpty()) {
								break;
							}
							spawnTrap(players.get(Rnd.get(players.size())));
						}
					}
				}
			}
		}, 3000, 15000);
	}

	private void spawnTrap(Player player) {
		final float x = player.getX();
		final float y = player.getY();
		final float z = player.getZ();
		if (x > 0 && y > 0 && z > 0) {
			ThreadPoolManager.getInstance().schedule(() -> {
				if (!isAlreadyDead()) {
					switch (Rnd.get(1, 4)) {
						case 1:
							spawn(282372, x, y, z, (byte) 0); //Spike Bite Trap I.
							break;
						case 2:
							spawn(294706, x, y, z, (byte) 0); //Trap Of Slowing III.
							break;
						case 3:
							spawn(294707, x, y, z, (byte) 0); //Sleep Trap I.
							break;
						case 4:
							spawn(294708, x, y, z, (byte) 0); //Explosive I.
							break;
					}
				}
			}, 1000);
		}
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
		ClassAiSpawnSkills.apply(ClassAiSpawnSkills.Kind.RANGER, getOwner());
	}

	@Override
	protected void handleDespawned() {
		cancelPhaseTask();
		super.handleDespawned();
	}

	@Override
	protected void handleBackHome() {
		cancelPhaseTask();
		isAggred.set(false);
		super.handleBackHome();
	}

	@Override
	protected void handleDied() {
		final WorldPosition p = getPosition();
		if (p != null) {
			deleteNpcs(p.getWorldMapInstance().getNpcs(282372)); //Spike Bite Trap I.
			deleteNpcs(p.getWorldMapInstance().getNpcs(294706)); //Trap Of Slowing III.
			deleteNpcs(p.getWorldMapInstance().getNpcs(294707)); //Sleep Trap I.
			deleteNpcs(p.getWorldMapInstance().getNpcs(294708)); //Explosive I.
		}
		super.handleDied();
	}

	private void deleteNpcs(List<Npc> npcs) {
		for (Npc npc : npcs) {
			if (npc != null) {
				npc.getController().onDelete();
			}
		}
	}
}
