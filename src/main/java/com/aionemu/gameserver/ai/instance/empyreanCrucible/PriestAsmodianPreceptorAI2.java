package com.aionemu.gameserver.ai.instance.empyreanCrucible;

import java.util.List;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 永恒之塔试炼 NPC AI：魔族祭司首领（@AIName "priest_asmodians_preceptor"），继承 AbstractPriestPreceptorAI2。
 * Empyrean Crucible NPC AI: Asmodian priest preceptor (@AIName "priest_asmodians_preceptor"),
 * extends AbstractPriestPreceptorAI2.
 *
 * @author Encom
 */
@AIName("priest_asmodians_preceptor")
public class PriestAsmodianPreceptorAI2 extends AbstractPriestPreceptorAI2 {

	private static final List<Integer> SUMMON_NPC_IDS = List.of(282369, 282370, 282371);

	@Override
	protected List<Integer> summonNpcIds() {
		return SUMMON_NPC_IDS;
	}
}
