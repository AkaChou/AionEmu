package com.aionemu.gameserver.ai.instance.archivesOfEternity;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 永恒档案副本 NPC AI：Peregrine（@AIName "feregran"），继承 AbstractArchivesOfEternityGuideAI2。
 * Archives of Eternity NPC AI: Peregrine (@AIName "feregran"), extends AbstractArchivesOfEternityGuideAI2.
 *
 * @author Encom
 */
@AIName("feregran")
public class PeregrineAI2 extends AbstractArchivesOfEternityGuideAI2 {

	@Override
	protected int guideNpcId() {
		return 806149;
	}
}
