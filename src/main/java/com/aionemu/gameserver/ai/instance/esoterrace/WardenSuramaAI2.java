package com.aionemu.gameserver.ai.instance.esoterrace;



import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.WorldPosition;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Esoterrace 副本 NPC AI：Warden Surama（@AIName "wardensurama"），继承 AggressiveNpcAI2。
 * Esoterrace instance NPC AI: Warden Surama (@AIName "wardensurama"), extends AggressiveNpcAI2.
 *
 * @author Encom
 */
@AIName("wardensurama")
public class WardenSuramaAI2 extends AggressiveNpcAI2 {
	private static final int WAVE_SKILL_ID = 19332;
	private static final int WAVE_SKILL_LEVEL = 60;
	private static final int DRANA_REACTOR_NPC_ID = 283173;
	private static final int DRANA_CORE_NPC_ID = 283174;
	private static final int[] SUMMONED_NPC_IDS = {
		282171, 282172, 282173, 282174, 282425, 282426, 282427, 282428, 283173
	};

	private final List<Integer> percents = new ArrayList<>();

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		addPercent();
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		for (Integer percent : percents) {
			if (hpPercentage <= percent) {
				switch (percent) {
					case 90:
					case 70:
					case 50:
					case 30:
					case 10:
						sendMsg();
						spawnAirWave();
						startDranaReactor();
						break;
				}
				percents.remove(percent);
				break;
			}
		}
	}

	private void addPercent() {
		percents.clear();
		Collections.addAll(percents, 90, 70, 50, 30, 10);
	}

	private void startDranaReactor() {
		spawn(DRANA_REACTOR_NPC_ID, 1333.9995f, 1176.8633f, 51.493996f, (byte) 37);
		spawn(DRANA_REACTOR_NPC_ID, 1321.4896f, 1190.6715f, 51.493996f, (byte) 76);
		spawn(DRANA_REACTOR_NPC_ID, 1298.6306f, 1179.3395f, 51.493996f, (byte) 92);
		spawn(DRANA_REACTOR_NPC_ID, 1299.0713f, 1164.9993f, 51.493996f, (byte) 98);
		spawn(DRANA_REACTOR_NPC_ID, 1312.0051f, 1151.1003f, 51.493996f, (byte) 113);
		spawn(DRANA_REACTOR_NPC_ID, 1330.9470f, 1164.1063f, 51.493996f, (byte) 41);
		spawn(DRANA_CORE_NPC_ID, 1316.3091f, 1170.6173f, 51.799908f, (byte) 98);
	}

	private void spawnAirWave() {
		SkillEngine.getInstance().getSkill(getOwner(), WAVE_SKILL_ID, WAVE_SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
		spawn(282171, 1316.7438f, 1145.0411f, 51.536953f, (byte) 0, 595);
		spawn(282172, 1342.0642f, 1170.9083f, 51.539276f, (byte) 0, 596);
		spawn(282173, 1316.7826f, 1196.8873f, 51.544514f, (byte) 0, 598);
		spawn(282174, 1290.6938f, 1170.3945f, 51.536175f, (byte) 0, 597);
		spawn(282425, 1304.8906f, 1159.2782f, 51.378143f, (byte) 0, 721);
		spawn(282426, 1328.4050f, 1159.1759f, 51.372219f, (byte) 0, 718);
		spawn(282427, 1328.2821f, 1182.4735f, 51.375172f, (byte) 0, 722);
		spawn(282428, 1304.9152f, 1182.2593f, 51.377087f, (byte) 0, 719);
	}

	private void sendMsg() {
		// 哈，飞吧小守护者……如果你能的话。 / Ha, fly little Daeva... if you can.
		sendMsg(1500201, getObjectId(), false, 0);
		// 我要……杀光你们…… / I'll... kill you all...
		sendMsg(1500197, getObjectId(), false, 5000);
		// 真遗憾……我连提亚马特都骗过了……如今却是个区区守护者…… / It's a shame... I deceived even Tiamat... and now a mere Daeva...
		sendMsg(1500203, getObjectId(), false, 10000);
		// 让你见识真正的力量！ / I'll show you what real power looks like!
		sendMsg(1500202, getObjectId(), false, 15000);
		// 苏卡纳蒸汽喷射产生了上升气流。 / The Surkana Steam Jet has generated an updraft.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDF4Re_Drana_09, 5000);
		// 管理总监苏拉玛使用崩塌大地。 / Management Director Surama uses Collapsing Earth.
		PacketSendUtility.npcSendPacketTime(getOwner(), SM_SYSTEM_MESSAGE.STR_MSG_IDF4Re_Drana_10, 15000);
	}

	@Override
	protected void handleDied() {
		deleteSummonedNpcs();
		// 啊啊…… / Arrggh...
		sendMsg(1500196, getObjectId(), false, 0);
		super.handleDied();
	}

	@Override
	protected void handleBackHome() {
		deleteSummonedNpcs();
		addPercent();
		super.handleBackHome();
	}

	private void deleteSummonedNpcs() {
		WorldPosition position = getPosition();
		if (position == null) {
			return;
		}
		for (int npcId : SUMMONED_NPC_IDS) {
			deleteNpcs(position.getWorldMapInstance().getNpcs(npcId));
		}
	}
}
