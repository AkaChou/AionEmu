package com.aionemu.gameserver.ai.event.conquestOffering;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.services.HTMLService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.World;
import com.aionemu.gameserver.world.WorldPosition;

/**
 * 征服供奉活动首领共用的防御增益、指南和秘密传送门流程。
 * Shared defense buff, guide and secret portal flow for Conquest Offering bosses.
 */
public abstract class AbstractConquestOfferingBossAI2 extends AggressiveNpcAI2 {

	private static final int DEFENSE_SKILL_ID = 21923;
	private static final int SKILL_LEVEL = 1;
	private static final int GUIDE_RANGE = 15;
	private static final int SECRET_PORTAL_SPAWN_DELAY_MILLIS = 15_000;
	private static final int SECRET_PORTAL_REMOVE_DELAY_MILLIS = 300_000;
	private static final byte SECRET_PORTAL_HEADING = 0;
	private static final String GUIDE_HTML = "Conquest_Offering";

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		boostDefense();
	}

	@Override
	protected void handleDied() {
		WorldPosition position = getPosition();
		if (position != null) {
			sendGuide();
		}
		if (Rnd.get(2) == 0) {
			spawnSecretPortal();
		}
		super.handleDied();
	}

	private void spawnSecretPortal() {
		int portalNpcId = secretPortalNpcId();
		ThreadPoolManager.getInstance().schedule(() -> spawn(
			portalNpcId, getOwner().getX(), getOwner().getY(), getOwner().getZ(),
			SECRET_PORTAL_HEADING), SECRET_PORTAL_SPAWN_DELAY_MILLIS);
		ThreadPoolManager.getInstance().schedule(
			() -> despawnNpc(portalNpcId), SECRET_PORTAL_REMOVE_DELAY_MILLIS);
	}

	private void boostDefense() {
		SkillEngine.getInstance()
			.getSkill(getOwner(), DEFENSE_SKILL_ID, SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
	}

	private void sendGuide() {
		World.getInstance().doOnAllPlayers(player -> {
			if (MathUtil.isIn3dRange(player, getOwner(), GUIDE_RANGE)) {
				HTMLService.sendGuideHtml(player, GUIDE_HTML);
			}
		});
	}

	/**
	 * 返回活动首领死亡后可能生成的秘密传送门 NPC 模板 ID。
	 * Returns the secret portal NPC template ID that may spawn after the event boss dies.
	 */
	protected abstract int secretPortalNpcId();
}
