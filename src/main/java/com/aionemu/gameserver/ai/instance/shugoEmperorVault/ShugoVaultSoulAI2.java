package com.aionemu.gameserver.ai.instance.shugoEmperorVault;

import java.util.List;
import java.util.Map;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.controllers.effect.PlayerEffectController;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_DIALOG_WINDOW;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 术古皇陵三座英灵祭坛共用的灵魂增益选择和对话流程。
 * Shared soul-buff selection and dialog flow for the three Shugo Emperor Vault soul altars.
 */
@AIName("templarerk, gladiatorerk, sorcererk")
public class ShugoVaultSoulAI2 extends NpcAI2 {

	private static final int OPEN_DIALOG_ID = 1011;
	private static final int SELECT_DIALOG_ID = 10000;
	private static final int CLOSE_DIALOG_ID = 0;
	private static final int EFFECT_DURATION_MILLIS = 1_200_000;

	private static final Map<Integer, SoulEffect> SOUL_EFFECTS = Map.of(
		833491, new SoulEffect(Race.ELYOS, List.of(21830, 21831), 21829),
		833492, new SoulEffect(Race.ELYOS, List.of(21829, 21831), 21830),
		833493, new SoulEffect(Race.ELYOS, List.of(21829, 21830), 21831),
		833494, new SoulEffect(Race.ASMODIANS, List.of(21833, 21834), 21832),
		833495, new SoulEffect(Race.ASMODIANS, List.of(21832, 21834), 21833),
		833496, new SoulEffect(Race.ASMODIANS, List.of(21832, 21833), 21834));

	@Override
	protected void handleDialogStart(Player player) {
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), OPEN_DIALOG_ID));
	}

	/**
	 * 处理对话选择：在阵营匹配时移除另外两种灵魂效果并施加对应增益。
	 * Handles dialog selection: removes the other two soul effects and applies the matching buff when the race fits.
	 */
	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		if (dialogId == SELECT_DIALOG_ID) {
			applySoulEffect(player);
		}
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), CLOSE_DIALOG_ID));
		return true;
	}

	private void applySoulEffect(Player player) {
		SoulEffect soulEffect = SOUL_EFFECTS.get(getNpcId());
		if (soulEffect == null || player.getCommonData().getRace() != soulEffect.race()) {
			return;
		}
		PlayerEffectController effectController = player.getEffectController();
		for (int removedEffectId : soulEffect.removedEffectIds()) {
			effectController.removeEffect(removedEffectId);
		}
		SkillEngine.getInstance().applyEffectDirectly(soulEffect.appliedEffectId(), player, player,
			EFFECT_DURATION_MILLIS);
	}

	/**
	 * 单个祭坛的适用阵营、移除效果和施加效果配置。
	 * Required race, removed effects and applied effect configuration for one altar.
	 */
	private record SoulEffect(Race race, List<Integer> removedEffectIds, int appliedEffectId) {
	}
}
