package com.aionemu.gameserver.ai.housing;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.World;

/**
 * 房屋相关 NPC AI：Agrint（@AIName "agrint"），继承 AggressiveNpcAI2。
 * Housing-related NPC AI: Agrint (@AIName "agrint"), extends AggressiveNpcAI2.
 *
 * @author Encom
 */
@AIName("agrint")
public class AgrintAI2 extends AggressiveNpcAI2 {
	private static final int SPAWN_COUNT = 6;
	private static final int MIN_SPAWN_DISTANCE = 1;
	private static final int MAX_SPAWN_DISTANCE = 5;

	private final boolean canThink = true;

	@Override
	public boolean canThink() {
		return canThink;
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		switch (getNpcId()) {
			case 218850: //春之奥格林特。 / Spring Agrint.
				announceSpringAgrint();
				break;
			case 218851: //夏之奥格林特。 / Summer Agrint.
				announceSummerAgrint();
				break;
			case 218852: //秋之奥格林特。 / Fall Agrint.
				announceFallAgrint();
				break;
			case 218853: //冬之奥格林特。 / Winter Agrint.
				announceWinterAgrint();
				break;
		}
	}

	@Override
	protected void handleDied() {
		switch (getNpcId()) {
			// 阿格林特 奥利尔。 / AGRINT ORIEL.
			case 218850: //春之奥格林特。 / Spring Agrint.
				spawnUmbronite(218866); //Vernal Umbronite.
				spawnUmbronite(218867); //Sprout Umbronite.
				break;
			case 218851: //夏之奥格林特。 / Summer Agrint.
				spawnUmbronite(218868); //Sweltering Umbronite.
				spawnUmbronite(218869); //Rain Umbronite.
				break;
			case 218852: //秋之奥格林特。 / Fall Agrint.
				spawnUmbronite(218870); //Maple Umbronite.
				spawnUmbronite(218871); //Dusk Umbronite.
				break;
			case 218853: //冬之奥格林特。 / Winter Agrint.
				spawnUmbronite(218872); //Ice Umbronite.
				spawnUmbronite(218873); //Snowflower Umbronite.
				break;
			// 阿格林特 佩尔农。 / AGRINT PERNON.
			case 218862: //春之奥格林特。 / Spring Agrint.
				spawnUmbronite(218882); //Vernal Umbronite.
				spawnUmbronite(218883); //Sprout Umbronite.
				break;
			case 218863: //夏之奥格林特。 / Summer Agrint.
				spawnUmbronite(218884); //Sweltering Umbronite.
				spawnUmbronite(218885); //Rain Umbronite.
				break;
			case 218864: //秋之奥格林特。 / Fall Agrint.
				spawnUmbronite(218886); //Maple Umbronite.
				spawnUmbronite(218887); //Dusk Umbronite.
				break;
			case 218865: //冬之奥格林特。 / Winter Agrint.
				spawnUmbronite(218888); //Ice Umbronite.
				spawnUmbronite(218889); //Snowflower Umbronite.
				break;
		}
		super.handleDied();
	}

	private void announceSpringAgrint() {
		World.getInstance().doOnAllPlayers(player -> PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_HF_SpringAgrintAppear));
	}

	private void announceSummerAgrint() {
		World.getInstance().doOnAllPlayers(player -> PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_HF_SummerAgrintAppear));
	}

	private void announceFallAgrint() {
		World.getInstance().doOnAllPlayers(player -> PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_HF_FallAgrintAppear));
	}

	private void announceWinterAgrint() {
		World.getInstance().doOnAllPlayers(player -> PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_HF_WinterAgrintAppear));
	}

	private void spawnUmbronite(int npcId) {
		for (int i = 0; i < SPAWN_COUNT; i++) {
			spawnAtRandomDirection(npcId, Rnd.get(MIN_SPAWN_DISTANCE, MAX_SPAWN_DISTANCE));
		}
	}

	@Override
	public int modifyOwnerDamage(int damage) {
		return 1;
	}

	@Override
	public int modifyDamage(int damage) {
		return 1;
	}
}
