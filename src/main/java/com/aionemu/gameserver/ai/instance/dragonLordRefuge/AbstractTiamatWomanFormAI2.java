package com.aionemu.gameserver.ai.instance.dragonLordRefuge;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 龙主避难所蒂亚马特女性形态的共用入场广播和卡林迪登场流程。
 * Shared entrance broadcasts and Calindi reveal flow for Tiamat's woman form in Dragon Lord Refuge.
 */
public abstract class AbstractTiamatWomanFormAI2 extends AggressiveNpcAI2 {

	private static final int INTRO_DELAY_MILLIS = 1000;
	private static final int BOSS_SPAWN_DELAY_MILLIS = 35000;
	private static final int CHARGE_RELICS_SKILL_ID = 20917;
	private static final int RELIC_NPC_ID = 283174;

	private final int revealedBossNpcId;

	/**
	 * 固定入场序列结束后生成的 boss。
	 * Fixes the boss spawned after the entrance sequence.
	 *
	 * @param revealedBossNpcId 登场的 boss NPC ID / revealed boss NPC id
	 */
	protected AbstractTiamatWomanFormAI2(int revealedBossNpcId) {
		this.revealedBossNpcId = revealedBossNpcId;
	}

	@Override
	public void think() {
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		ThreadPoolManager.getInstance().schedule(() -> {
			scheduleBossReveal();
			// 你……在威胁我？你们就是这样开玩笑的吗？ / Are you... threatening me? Is this what passes for a joke among you people?.
			sendMessage(1500613, 3000);
			// 别担心。悲剧全是你们的。 / Don't worry. The tragedy will be all yours.
			sendMessage(1500614, 9000);
			// 你将感受到前所未有的绝望！ / You will feel despair such as you have never felt!
			sendMessage(1500615, 15000);
			// 在让卡林迪摧毁你之前，先让你瞥见族人的末日。 / Before I let Calindi destroy you, I will show you a glimpse of your people's ruin.
			sendMessage(1500616, 21000);
			// 我……是的。我们很感激。没有你的帮助不知该怎么办…… / I... yes. We are grateful. I don't know what we'd have done without your help...
			sendMessage(1500617, 27000);
			SkillEngine.getInstance().getSkill(getOwner(), CHARGE_RELICS_SKILL_ID, 1, getOwner()).useNoAnimationSkill();
		}, INTRO_DELAY_MILLIS);
	}

	private void scheduleBossReveal() {
		ThreadPoolManager.getInstance().schedule(() -> {
			spawn(revealedBossNpcId, 470.5909f, 515.02856f, 417.40436f, (byte) 119);
			spawn(RELIC_NPC_ID, 457.7215f, 514.4464f, 417.53998f, (byte) 0);
			AI2Actions.deleteOwner(this);
		}, BOSS_SPAWN_DELAY_MILLIS);
	}

	private void sendMessage(int messageId, int delayMillis) {
		NpcShoutsService.getInstance().sendMsg(getPosition().getWorldMapInstance(), messageId, getObjectId(), false, 0,
			delayMillis);
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}
}
