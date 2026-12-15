package com.aionemu.gameserver.ai.rvr;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.World;

/**
 * 战舰入侵中在 75% 生命值时公告并刷新指挥官的低阶首领共用流程。
 * Shared flow for lower-tier warship invasion bosses that announce and spawn a commander at 75% HP.
 */
public abstract class AbstractWarshipCommanderSpawnAI2 extends AggressiveNpcAI2 {

	private static final int SPAWN_HP_PERCENT = 75;

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (getLifeStats().getHpPercentage() <= SPAWN_HP_PERCENT) {
			announceSpawn();
			spawnCommander();
			AI2Actions.deleteOwner(this);
		}
	}

	private void announceSpawn() {
		World.getInstance().doOnAllPlayers(player -> PacketSendUtility.sendPacket(player, spawnMessage()));
	}

	private void spawnCommander() {
		CommanderSpawn spawn = commanderSpawn();
		spawn(commanderNpcId(), spawn.x(), spawn.y(), spawn.z(), spawn.heading());
	}

	/**
	 * 返回需要刷新的指挥官 NPC 模板 ID。
	 * Returns the commander NPC template ID to spawn.
	 */
	protected abstract int commanderNpcId();

	/**
	 * 返回指挥官刷新位置。
	 * Returns the commander spawn point.
	 */
	protected abstract CommanderSpawn commanderSpawn();

	/**
	 * 返回指挥官出现时广播的消息。
	 * Returns the message broadcast when the commander appears.
	 */
	protected abstract SM_SYSTEM_MESSAGE spawnMessage();

	/**
	 * 创建指挥官刷新点。
	 * Creates a commander spawn point.
	 */
	protected static CommanderSpawn commanderSpawn(float x, float y, float z, byte heading) {
		return new CommanderSpawn(x, y, z, heading);
	}

	/**
	 * 指挥官刷新点。
	 * Commander spawn point.
	 */
	protected record CommanderSpawn(float x, float y, float z, byte heading) {
	}
}
