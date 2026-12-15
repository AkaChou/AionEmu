package com.aionemu.gameserver.ai;


import com.aionemu.gameserver.ai2.AIName;

/**
 * 主动攻击且优先技能的 NPC AI：首轮攻击意图优先选择技能。
 * Aggressive NPC AI that prefers a skill attack as the first attack intention.
 * @author Encom
 */
@AIName("aggressive_first_skill")
public class AggressiveFirstSkillAI2 extends AggressiveNpcAI2
{
	/**
	 * 处理归位完成事件。
	 * Handle back-home.
	 */
	@Override
	protected void handleBackHome() {
		super.handleBackHome();
		useSpawnedSkill();
	}
	
	/**
	 * 处理重生完成事件。
	 * Handle post-respawn.
	 */
	@Override
	protected void handleRespawned() {
		super.handleRespawned();
		useSpawnedSkill();
	}
	
	/**
	 * 处理生成完成事件。
	 * Handle post-spawn.
	 */
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		useSpawnedSkill();
	}
}
