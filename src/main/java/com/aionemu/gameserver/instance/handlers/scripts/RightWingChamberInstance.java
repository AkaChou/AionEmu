package com.aionemu.gameserver.instance.handlers.scripts;

import java.util.ArrayList;
import java.util.List;

import com.aionemu.gameserver.instance.handlers.GeneralInstanceHandler;
import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_QUEST_ACTION;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 右翼密室副本事件处理器。
 * Instance event handler for Right Wing Chamber.
 * @author Encom
 */
@InstanceID(300090000)
public class RightWingChamberInstance extends GeneralInstanceHandler {
	private static final int TREASURE_BOX_NPC_ID = 700471;
	private static final int BOX_TIMER_SECONDS = 900;
	private static final int EXIT_DELAY_MS = 910_000;
	private static final int BOX_REMOVAL_DELAY_MS = 900_000;
	private static final int ALL_BOXES_MISSING_DELAY_MS = 4_000;
	private static final List<TreasureBoxPosition> TREASURE_BOX_POSITIONS = List.of(
		new TreasureBoxPosition(231.73753f, 227.93089f, 104.71777f),
		new TreasureBoxPosition(236.99757f, 263.49643f, 104.71777f),
		new TreasureBoxPosition(317.27744f, 175.38466f, 104.71777f),
		new TreasureBoxPosition(252.82173f, 189.68864f, 104.71777f),
		new TreasureBoxPosition(227.95578f, 261.40512f, 104.71777f),
		new TreasureBoxPosition(296.99759f, 195.86714f, 104.71777f),
		new TreasureBoxPosition(272.4028f, 274.64877f, 104.71777f),
		new TreasureBoxPosition(206.99757f, 193.50139f, 104.71777f),
		new TreasureBoxPosition(286.99759f, 227.0141f, 104.71777f),
		new TreasureBoxPosition(249.06851f, 239.85635f, 104.71777f),
		new TreasureBoxPosition(247.50642f, 167.74895f, 104.71777f),
		new TreasureBoxPosition(278.04263f, 163.91827f, 104.71777f),
		new TreasureBoxPosition(291.91599f, 277.2468f, 104.71777f),
		new TreasureBoxPosition(322.4664f, 245.91565f, 104.71777f),
		new TreasureBoxPosition(262.92972f, 143.87341f, 104.71777f),
		new TreasureBoxPosition(265.76846f, 286.30405f, 104.71452f),
		new TreasureBoxPosition(324.21567f, 247.67709f, 104.71777f),
		new TreasureBoxPosition(208.17552f, 216.23126f, 104.71777f),
		new TreasureBoxPosition(288.5665f, 158.84013f, 104.71777f),
		new TreasureBoxPosition(260.87411f, 235.07755f, 104.7138f),
		new TreasureBoxPosition(196.78035f, 205.36314f, 104.71777f),
		new TreasureBoxPosition(281.89609f, 188.39912f, 104.71777f),
		new TreasureBoxPosition(289.43814f, 167.92781f, 104.71777f),
		new TreasureBoxPosition(292.82162f, 264.27817f, 104.71777f),
		new TreasureBoxPosition(244.81511f, 282.16879f, 104.71452f),
		new TreasureBoxPosition(207.90291f, 214.01634f, 104.71777f),
		new TreasureBoxPosition(256.0322f, 199.54347f, 104.71777f),
		new TreasureBoxPosition(279.02621f, 223.20438f, 104.71777f),
		new TreasureBoxPosition(305.07681f, 183.13441f, 104.71777f),
		new TreasureBoxPosition(274.97446f, 152.21568f, 104.71777f),
		new TreasureBoxPosition(315.31979f, 206.69179f, 104.71777f),
		new TreasureBoxPosition(234.13031f, 208.9537f, 104.71777f),
		new TreasureBoxPosition(272.51724f, 248.91733f, 104.71777f),
		new TreasureBoxPosition(287.2659f, 181.1086f, 104.71777f),
		new TreasureBoxPosition(293.12595f, 239.04901f, 104.71777f),
		new TreasureBoxPosition(238.65863f, 213.50137f, 104.71777f),
		new TreasureBoxPosition(303.61697f, 259.99002f, 104.71777f),
		new TreasureBoxPosition(203.57285f, 240.41481f, 104.71777f),
		new TreasureBoxPosition(288.76791f, 245.76738f, 104.71777f),
		new TreasureBoxPosition(256.08817f, 245.48064f, 104.71777f),
		new TreasureBoxPosition(226.99582f, 168.10304f, 104.71777f),
		new TreasureBoxPosition(266.21896f, 173.60332f, 104.71777f),
		new TreasureBoxPosition(261.03098f, 162.87076f, 104.71777f),
		new TreasureBoxPosition(209.85797f, 231.00948f, 104.7138f),
		new TreasureBoxPosition(216.99397f, 193.50139f, 104.71777f),
		new TreasureBoxPosition(247.0006f, 153.50571f, 104.71777f),
		new TreasureBoxPosition(275.16562f, 204.3246f, 104.71777f),
		new TreasureBoxPosition(207.84865f, 178.02254f, 104.71777f),
		new TreasureBoxPosition(294.49319f, 198.21326f, 104.71777f),
		new TreasureBoxPosition(280.90457f, 251.30917f, 104.71452f),
		new TreasureBoxPosition(286.99759f, 213.50139f, 104.71777f),
		new TreasureBoxPosition(247.77362f, 196.16948f, 104.71777f),
		new TreasureBoxPosition(276.3541f, 241.02629f, 104.71777f),
		new TreasureBoxPosition(284.69919f, 272.09042f, 104.71777f),
		new TreasureBoxPosition(315.8649f, 258.07578f, 104.71777f),
		new TreasureBoxPosition(279.43375f, 195.55321f, 104.71777f),
		new TreasureBoxPosition(334.3577f, 211.83925f, 104.71777f),
		new TreasureBoxPosition(249.21669f, 209.87109f, 104.71777f),
		new TreasureBoxPosition(216.99483f, 213.50139f, 104.71777f),
		new TreasureBoxPosition(297.05496f, 161.79532f, 104.71777f),
		new TreasureBoxPosition(327.4451f, 213.50139f, 104.71777f),
		new TreasureBoxPosition(307.00107f, 207.93672f, 104.71777f),
		new TreasureBoxPosition(284.59f, 229.68991f, 104.71777f),
		new TreasureBoxPosition(266.9006f, 212.89882f, 104.71777f),
		new TreasureBoxPosition(266.90134f, 260.07059f, 104.71452f),
		new TreasureBoxPosition(247.0006f, 253.50137f, 104.71452f),
		new TreasureBoxPosition(258.38638f, 233.32773f, 104.7138f),
		new TreasureBoxPosition(316.99283f, 263.49911f, 104.71777f),
		new TreasureBoxPosition(271.86032f, 224.75293f, 104.71777f),
		new TreasureBoxPosition(194.75903f, 208.34169f, 104.71777f),
		new TreasureBoxPosition(247.46281f, 180.91096f, 104.71777f),
		new TreasureBoxPosition(246.07719f, 207.27487f, 104.71777f),
		new TreasureBoxPosition(255.17043f, 255.14981f, 104.71452f),
		new TreasureBoxPosition(275.16507f, 208.84822f, 104.71777f),
		new TreasureBoxPosition(255.21681f, 151.22867f, 104.71777f),
		new TreasureBoxPosition(273.87778f, 236.17476f, 104.7138f),
		new TreasureBoxPosition(318.55533f, 179.28625f, 104.71777f),
		new TreasureBoxPosition(306.72372f, 250.17752f, 104.71777f),
		new TreasureBoxPosition(239.67795f, 234.51668f, 104.7138f),
		new TreasureBoxPosition(261.99649f, 287.45389f, 104.71452f),
		new TreasureBoxPosition(332.71445f, 222.77109f, 104.71777f),
		new TreasureBoxPosition(193.05125f, 220.26607f, 104.71777f),
		new TreasureBoxPosition(307.00107f, 211.48532f, 104.71777f),
		new TreasureBoxPosition(267.03714f, 188.97569f, 104.71777f),
		new TreasureBoxPosition(206.99413f, 253.50137f, 104.71452f),
		new TreasureBoxPosition(306.83066f, 164.92036f, 104.71777f),
		new TreasureBoxPosition(276.99667f, 283.50436f, 104.71452f),
		new TreasureBoxPosition(316.87729f, 192.1488f, 104.71777f),
		new TreasureBoxPosition(230.38156f, 241.39223f, 104.71777f),
		new TreasureBoxPosition(256.31332f, 223.59155f, 104.71777f),
		new TreasureBoxPosition(287.98056f, 254.04358f, 104.71777f),
		new TreasureBoxPosition(216.82956f, 248.84976f, 104.71777f),
		new TreasureBoxPosition(293.57925f, 189.34985f, 104.71777f),
		new TreasureBoxPosition(259.54117f, 263.90353f, 104.71452f),
		new TreasureBoxPosition(298.13449f, 174.24188f, 104.71777f),
		new TreasureBoxPosition(236.99757f, 156.46873f, 104.71777f),
		new TreasureBoxPosition(216.99483f, 163.49989f, 104.71777f),
		new TreasureBoxPosition(210.29207f, 198.55447f, 104.71777f),
		new TreasureBoxPosition(264.25473f, 161.79749f, 104.71777f),
		new TreasureBoxPosition(328.17856f, 234.85568f, 104.71777f),
		new TreasureBoxPosition(307.00107f, 230.88341f, 104.71777f),
		new TreasureBoxPosition(263.06723f, 274.47568f, 104.71452f),
		new TreasureBoxPosition(258.57303f, 214.15033f, 104.71777f),
		new TreasureBoxPosition(234.76421f, 245.85658f, 104.71777f),
		new TreasureBoxPosition(304.09531f, 229.81836f, 104.71777f),
		new TreasureBoxPosition(229.09982f, 225.93761f, 104.71777f),
		new TreasureBoxPosition(299.85745f, 218.48045f, 104.71777f),
		new TreasureBoxPosition(221.16797f, 176.00925f, 104.71777f),
		new TreasureBoxPosition(325.76743f, 195.0495f, 104.71777f),
		new TreasureBoxPosition(298.18954f, 245.28854f, 104.71777f),
		new TreasureBoxPosition(235.29192f, 251.91757f, 104.71452f),
		new TreasureBoxPosition(307.59671f, 170.9375f, 104.71777f),
		new TreasureBoxPosition(235.06235f, 185.98874f, 104.71777f),
		new TreasureBoxPosition(219.20956f, 221.34203f, 104.71777f),
		new TreasureBoxPosition(264.38736f, 200.31575f, 104.71777f),
		new TreasureBoxPosition(240.47816f, 278.56345f, 104.71452f),
		new TreasureBoxPosition(226.21344f, 189.20557f, 104.71777f),
		new TreasureBoxPosition(260.00919f, 175.66891f, 104.71777f),
		new TreasureBoxPosition(235.93323f, 181.53033f, 104.71777f),
		new TreasureBoxPosition(298.14182f, 213.77261f, 104.71777f),
		new TreasureBoxPosition(219.61308f, 227.06232f, 104.7138f),
		new TreasureBoxPosition(198.96434f, 236.58838f, 104.7138f),
		new TreasureBoxPosition(219.81798f, 183.50502f, 104.71777f),
		new TreasureBoxPosition(262.44193f, 218.30005f, 104.71777f),
		new TreasureBoxPosition(244.15779f, 233.42017f, 104.7138f),
		new TreasureBoxPosition(251.12874f, 273.34256f, 104.71452f),
		new TreasureBoxPosition(268.33786f, 250.07753f, 104.71452f),
		new TreasureBoxPosition(245.11807f, 222.28328f, 104.71777f),
		new TreasureBoxPosition(222.63193f, 202.37735f, 104.71777f),
		new TreasureBoxPosition(285.39462f, 202.28313f, 104.71777f),
		new TreasureBoxPosition(257.00235f, 183.50502f, 104.71777f),
		new TreasureBoxPosition(235.61336f, 206.10374f, 104.71777f),
		new TreasureBoxPosition(223.27577f, 258.16458f, 104.71452f),
		new TreasureBoxPosition(212.30345f, 268.06534f, 104.71452f));

	/** 是否启动计时器 / whether the countdown has started */
	private boolean countdownStarted;
	/** 古代宝箱 / ancient treasure boxes */
	private final List<Npc> ancientTreasureBoxes = new ArrayList<>();

	/**
	 * 玩家进入副本时处理。
	 * Handle a player entering the instance.
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(final Player player) {
		super.onInstanceCreate(instance);
		if (countdownStarted) {
			return;
		}
		countdownStarted = true;
		scheduleInstanceExit();
		instance.doOnAllPlayers(member -> {
			if (member.isOnline()) {
				PacketSendUtility.sendPacket(member, new SM_QUEST_ACTION(0, BOX_TIMER_SECONDS));
			}
		});
		for (TreasureBoxPosition position : TREASURE_BOX_POSITIONS) {
			ancientTreasureBoxes.add((Npc) spawn(TREASURE_BOX_NPC_ID, position.x(), position.y(), position.z(),
				(byte) 0));
		}
		ThreadPoolManager.getInstance().schedule(() -> {
			sendInstanceMessage(1400245);
			ThreadPoolManager.getInstance().schedule(() -> sendInstanceMessage(1400244), ALL_BOXES_MISSING_DELAY_MS);
			for (Npc treasureBox : ancientTreasureBoxes) {
				treasureBox.getController().onDelete();
			}
		}, BOX_REMOVAL_DELAY_MS);
	}

	private void scheduleInstanceExit() {
		ThreadPoolManager.getInstance().schedule(() -> {
			instance.doOnAllPlayers(this::onExitInstance);
			onInstanceDestroy();
		}, EXIT_DELAY_MS);
	}

	private void sendInstanceMessage(int messageId) {
		SM_SYSTEM_MESSAGE message = new SM_SYSTEM_MESSAGE(messageId);
		instance.doOnAllPlayers(member -> PacketSendUtility.sendPacket(member, message));
	}

	/**
	 * 副本销毁时清理资源。
	 * Clean up resources when the instance is destroyed.
	 */
	@Override
	public void onInstanceDestroy() {
		isInstanceDestroyed = true;
	}

	/**
	 * 玩家请求退出副本时处理。
	 * Handle a player exit request.
	 * @param player 玩家 / player
	 */
	@Override
	public void onExitInstance(Player player) {
		TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
	}

	/**
	 * 古代宝箱刷新位置。
	 * Ancient treasure-box spawn position.
	 * @param x X 坐标 / X coordinate
	 * @param y Y 坐标 / Y coordinate
	 * @param z Z 坐标 / Z coordinate
	 */
	private record TreasureBoxPosition(float x, float y, float z) {
	}
}
