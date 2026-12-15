package com.aionemu.gameserver.ai.instance.empyreanCrucible;

import java.util.List;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 永恒之塔试炼 NPC AI：天族祭司首领（@AIName "priest_elyos_preceptor"），
 * 继承 AbstractPriestPreceptorAI2。
 * Empyrean Crucible NPC AI: Elyos priest preceptor (@AIName "priest_elyos_preceptor"),
 * extends AbstractPriestPreceptorAI2.
 *
 * @author Encom
 */
@AIName("priest_elyos_preceptor")
public class PriestElyosPreceptorAI2 extends AbstractPriestPreceptorAI2 {

	private static final List<Integer> SUMMON_NPC_IDS = List.of(282366, 282367, 282368);

	@Override
	protected List<Integer> summonNpcIds() {
		return SUMMON_NPC_IDS;
	}
}
