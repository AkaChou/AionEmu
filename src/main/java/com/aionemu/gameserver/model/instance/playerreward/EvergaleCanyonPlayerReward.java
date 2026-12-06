package com.aionemu.gameserver.model.instance.playerreward;

import com.aionemu.gameserver.model.Race;
import lombok.Getter;
import lombok.Setter;

/**
 * EvergaleCanyon 玩家奖励，用于副本相关逻辑。
 * Evergale Canyon Player Reward for instance logic.
 */

@Getter
@Setter
public class EvergaleCanyonPlayerReward extends BattlefieldPlayerReward {
	/** 返回 broken spinel / Returns the broken spinel */
	private int brokenSpinel;
	private int idEternityWarStigma;
	/** 返回 coin id eternity war 01 / Returns the coin id eternity war 01 */
	private int coinIdEternityWar01;
	/** 返回 cash minion contract 01 / Returns the cash minion contract 01 */
	private int cashMinionContract01;

	public EvergaleCanyonPlayerReward(Integer object, int timeBonus, byte buffId, Race race) {
		super(object, timeBonus, buffId, race);
	}

	/** 返回 id eternity war stigma / Returns the id eternity war stigma */
	public int getIDEternityWarStigma() {
		return idEternityWarStigma;
	}

	/** 设置 id eternity war stigma / Sets the id eternity war stigma */
	public void setIDEternityWarStigma(int reward) {
		this.idEternityWarStigma = reward;
	}

}
