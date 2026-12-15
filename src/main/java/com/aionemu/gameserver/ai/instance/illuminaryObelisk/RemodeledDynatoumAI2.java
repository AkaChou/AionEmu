package com.aionemu.gameserver.ai.instance.illuminaryObelisk;

import com.aionemu.gameserver.ai2.AIName;

import java.util.List;

/**
 * Illuminary Obelisk 改造的迪纳图姆的倒计时通告配置。
 * Countdown notice configuration for the Remodeled Dynatoum in Illuminary Obelisk.
 */
@AIName("remodeled_dynatoum")
public class RemodeledDynatoumAI2 extends AbstractDynatoumAI2 {

	private static final int DETONATION_DELAY_MILLIS = 360000;
	private static final List<CountdownNotice> COUNTDOWN_NOTICES = List.of(
		new CountdownNotice(1402425, 0),
		new CountdownNotice(1402426, 60000),
		new CountdownNotice(1402427, 300000),
		new CountdownNotice(1402428, DETONATION_DELAY_MILLIS));

	@Override
	protected List<CountdownNotice> countdownNotices() {
		return COUNTDOWN_NOTICES;
	}

	@Override
	protected int detonationDelayMillis() {
		return DETONATION_DELAY_MILLIS;
	}
}
