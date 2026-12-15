package com.aionemu.gameserver.ai.instance.illuminaryObelisk;

import com.aionemu.gameserver.ai2.AIName;

import java.util.List;

/**
 * Illuminary Obelisk 试验武器迪纳图姆的倒计时通告配置。
 * Countdown notice configuration for the Test Weapon Dynatoum in Illuminary Obelisk.
 */
@AIName("test_weapon_dynatoum")
public class TestWeaponDynatoumAI2 extends AbstractDynatoumAI2 {

	private static final int DETONATION_DELAY_MILLIS = 360000;
	private static final List<CountdownNotice> COUNTDOWN_NOTICES = List.of(
		new CountdownNotice(1402143, 0),
		new CountdownNotice(1402144, 60000),
		new CountdownNotice(1402145, 300000),
		new CountdownNotice(1402146, DETONATION_DELAY_MILLIS));

	@Override
	protected List<CountdownNotice> countdownNotices() {
		return COUNTDOWN_NOTICES;
	}

	@Override
	protected int detonationDelayMillis() {
		return DETONATION_DELAY_MILLIS;
	}
}
