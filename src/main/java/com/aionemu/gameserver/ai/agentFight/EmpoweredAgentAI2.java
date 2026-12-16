package com.aionemu.gameserver.ai.agentFight;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.AionObject;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.AgentService;
import com.aionemu.gameserver.services.BaseService;
import com.aionemu.gameserver.services.HTMLService;
import com.aionemu.gameserver.services.abyss.AbyssPointsService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.world.World;

/**
 * 代理人战争中强化形态玛斯塔里乌斯与维勒共用的阶段公告、死亡清理和能量施加流程。
 * Shared phase announcements, death cleanup and energy application flow for empowered Mastarius and Veille
 * in the Agent Fight.
 */
@AIName("empowered_mastarius, empowered_veille")
public class EmpoweredAgentAI2 extends AggressiveNpcAI2 {

	private static final int FIFTY_PERCENT_HP = 50;
	private static final int TEN_PERCENT_HP = 10;
	private static final int FIRST_PHASE = 1;
	private static final int SECOND_PHASE = 2;
	private static final int VICTORY_SALUTE_SKILL_ID = 20410;
	private static final int GP_REWARD = 500;
	private static final int GUIDE_RANGE = 15;
	private static final int AGENT_FIGHT_ID = 1;
	private static final int CAPTURE_BASE_ID = 90;
	private static final int JUSIN_START_DELAY_MILLIS = 20_000;
	private static final SM_SYSTEM_MESSAGE HP_FIFTY_MESSAGE = SM_SYSTEM_MESSAGE.STR_MSG_LDF4_Jusin_Hp50;
	private static final SM_SYSTEM_MESSAGE HP_TEN_MESSAGE = SM_SYSTEM_MESSAGE.STR_MSG_LDF4_Jusin_Hp10;

	private static final Map<Integer, AgentProfile> PROFILES = Map.of(
		235065, new AgentProfile(SM_SYSTEM_MESSAGE.STR_FIELDABYSS_DARKBOSS_ATTACKED, 1400323,
			List.of(296913, 296914), 12119, Race.ELYOS, Race.ELYOS),
		235064, new AgentProfile(SM_SYSTEM_MESSAGE.STR_FIELDABYSS_LIGHTBOSS_ATTACKED, 1400324,
			List.of(296907, 296908), 12120, Race.ASMODIANS, Race.ASMODIANS));

	private final AtomicBoolean isAggred = new AtomicBoolean(false);
	private int phase;

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		AgentProfile profile = PROFILES.get(getNpcId());
		if (profile != null && isAggred.compareAndSet(false, true)) {
			announce(profile.underAttackMessage());
		}
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage == FIFTY_PERCENT_HP && phase < FIRST_PHASE) {
			phase = FIRST_PHASE;
			announceJusinOdSpawn();
			announce(HP_FIFTY_MESSAGE);
		}
		if (hpPercentage == TEN_PERCENT_HP && phase < SECOND_PHASE) {
			phase = SECOND_PHASE;
			announce(HP_TEN_MESSAGE);
		}
	}

	@Override
	protected void handleDied() {
		AgentProfile profile = PROFILES.get(getNpcId());
		if (profile == null) {
			super.handleDied();
			return;
		}
		if (getPosition() != null) {
			addGpPlayer();
			sendAgentGuide();
		}
		for (int concentratorNpcId : profile.concentratorNpcIds()) {
			despawnNpc(concentratorNpcId);
		}
		applyEnergy(profile);
		announceKilled(profile);
		announce(SM_SYSTEM_MESSAGE.STR_MSG_LDF4_Advance_GodElite_time_03);
		AgentService.getInstance().stopAgentFight(AGENT_FIGHT_ID);
		BaseService.getInstance().capture(CAPTURE_BASE_ID, profile.captureRace());
		super.handleDied();
	}

	private void sendAgentGuide() {
		World.getInstance().doOnAllPlayers(player -> {
			if (MathUtil.isIn3dRange(player, getOwner(), GUIDE_RANGE)) {
				HTMLService.sendGuideHtml(player, "Agent_Fight");
			}
		});
	}

	private void addGpPlayer() {
		World.getInstance().doOnAllPlayers(player -> {
			if (MathUtil.isIn3dRange(player, getOwner(), GUIDE_RANGE)) {
				AbyssPointsService.addGp(player, GP_REWARD);
			}
		});
	}

	private void announceKilled(AgentProfile profile) {
		World.getInstance().doOnAllPlayers(player -> {
			AionObject winner = getAggroList().getMostDamage();
			if (winner instanceof Creature kill) {
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(profile.killedMessageId(),
					kill.getRace().getRaceDescriptionId(), kill.getName()));
			}
		});
	}

	private void announce(SM_SYSTEM_MESSAGE message) {
		World.getInstance().doOnAllPlayers(player -> PacketSendUtility.sendPacket(player, message));
	}

	private void announceJusinOdSpawn() {
		World.getInstance().doOnAllPlayers(player -> {
			PacketSendUtility.playerSendPacketTime(player, SM_SYSTEM_MESSAGE.STR_MSG_LDF4_Jusin_OdSpawn, 0);
			PacketSendUtility.playerSendPacketTime(player, SM_SYSTEM_MESSAGE.STR_MSG_LDF4_Jusin_OdStart,
				JUSIN_START_DELAY_MILLIS);
		});
	}

	private void applyEnergy(AgentProfile profile) {
		World.getInstance().doOnAllPlayers(player -> {
			if (player.getCommonData().getRace() == profile.energyRace()) {
				SkillEngine.getInstance().applyEffectDirectly(profile.energySkillId(), player, player, 0);
				SkillEngine.getInstance().applyEffectDirectly(VICTORY_SALUTE_SKILL_ID, player, player, 0);
			}
		});
	}

	/**
	 * 单个强化代理人的受击公告、死亡公告、能量技能和阵营配置。
	 * Under-attack announcement, death announcement, energy skill and faction configuration for one empowered agent.
	 */
	private record AgentProfile(SM_SYSTEM_MESSAGE underAttackMessage, int killedMessageId,
		List<Integer> concentratorNpcIds, int energySkillId, Race energyRace, Race captureRace) {
	}
}
