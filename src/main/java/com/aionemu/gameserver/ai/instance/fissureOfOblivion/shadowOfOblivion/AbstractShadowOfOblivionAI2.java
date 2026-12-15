package com.aionemu.gameserver.ai.instance.fissureOfOblivion.shadowOfOblivion;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 遗忘之影在低生命值时的变身、公告和生成流程。
 * Transformation, announcement and spawn flow shared by Shadow of Oblivion at low health.
 */
abstract class AbstractShadowOfOblivionAI2 extends AggressiveNpcAI2 {

	private static final int TRANSFORMATION_HP_PERCENT = 70;
	private static final int TRANSFORMATION_SKILL_ID = 18277;
	private static final int TRANSFORMATION_SKILL_LEVEL = 60;
	private static final int TRANSFORMATION_MESSAGE_ID = 1403699;

	private final int[] transformationNpcIds;

	/**
	 * 保存该地图变身后可随机生成的 NPC。
	 * Stores the NPCs this map can spawn randomly after transformation.
	 *
	 * @param transformationNpcIds 变身 NPC ID / transformation NPC ids
	 */
	protected AbstractShadowOfOblivionAI2(int[] transformationNpcIds) {
		this.transformationNpcIds = transformationNpcIds;
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (getLifeStats().getHpPercentage() <= TRANSFORMATION_HP_PERCENT) {
			transformIntoRandomShadow();
			announceTransformation();
			AI2Actions.deleteOwner(this);
		}
	}

	private void transformIntoRandomShadow() {
		SkillEngine.getInstance()
			.getSkill(getOwner(), TRANSFORMATION_SKILL_ID, TRANSFORMATION_SKILL_LEVEL, getOwner())
			.useNoAnimationSkill();
		spawn(Rnd.get(transformationNpcIds), getOwner().getX(), getOwner().getY(), getOwner().getZ(),
			getOwner().getHeading());
	}

	private void announceTransformation() {
		getPosition().getWorldMapInstance().doOnAllPlayers(player -> {
			if (player.isOnline()) {
				// 遗忘之影正在变身。 / Shadow of Oblivion is transforming.
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(TRANSFORMATION_MESSAGE_ID));
			}
		});
	}
}
