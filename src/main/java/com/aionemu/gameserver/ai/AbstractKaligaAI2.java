package com.aionemu.gameserver.ai;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.utils.MathUtil;

/**
 * 克罗梅德与试炼挑战中三种卡利加首领共用的接近对白、首击喊话和鲜血之翼周期流程。
 * Shared approach dialogue, first-aggro shouts and Bloodwing cycle for the three Kaliga bosses
 * in Kromedes Trial and Crucible Challenge.
 */
public abstract class AbstractKaligaAI2 extends AbstractShortCycleSummonBossAI2 {

	private static final int APPROACH_SKILL_ID = 19246;
	private static final int APPROACH_SKILL_LEVEL = 60;
	private static final int APPROACH_DISTANCE = 25;
	private static final int FIRST_AGGRO_MESSAGE_ID = 1500174;
	private static final int CHALLENGE_MESSAGE_ID = 1500170;
	private static final int CHALLENGE_MESSAGE_DELAY_MILLIS = 4000;
	private static final DialogueLine[] APPROACH_DIALOGUE = {
		// 这是我的第一次审判！ / This is my first judgment!
		new DialogueLine(1500171, 3000),
		// 这是我的第二次审判！ / This is my second judgment!
		new DialogueLine(1500172, 6000),
		// 趁还来得及，求饶吧！ / Beg for forgiveness, before it's too late!
		new DialogueLine(1500173, 9000),
		// 这正是那些想要超越自我者所需！
		// This is precisely what those who seek to climb above themselves need!
		new DialogueLine(1500162, 12000),
		// 你变强了，克罗梅德。但仍不足以与我抗衡！
		// You have grown powerful, Kromede. But still not enough to contend with me!
		new DialogueLine(1500163, 15000),
		// 你还有很长的路。我将召唤一个最适合你的对手。
		// You still have a long way to go. I will summon an opponent who will suit you perfectly.
		new DialogueLine(1500166, 18000),
		// 那么，我们重新开始？ / So, shall we start again, then ?
		new DialogueLine(1500168, 21000),
		// 真正的战斗现在开始。 / The real battle begins now.
		new DialogueLine(1500169, 24000)
	};

	private final AtomicBoolean approachDialogueStarted = new AtomicBoolean(false);

	@Override
	protected void handleCreatureMoved(Creature creature) {
		if (creature instanceof Player player && MathUtil.getDistance(getOwner(), player) <= APPROACH_DISTANCE
			&& approachDialogueStarted.compareAndSet(false, true)) {
			useBossSkill(APPROACH_SKILL_ID, APPROACH_SKILL_LEVEL);
			for (DialogueLine line : APPROACH_DIALOGUE) {
				sendInstanceMessage(line.messageId(), line.delayMillis());
			}
		}
	}

	@Override
	protected int phaseHealthPercent() {
		return 90;
	}

	@Override
	protected void onFirstAggro() {
		// 蠢货！这是我的最终审判！ / You fool! This is my last judgment!
		sendInstanceMessage(FIRST_AGGRO_MESSAGE_ID, 0);
		// 你敢挑战我？真令人兴奋！ / You dare challenge me ? How exciting !
		sendInstanceMessage(CHALLENGE_MESSAGE_ID, CHALLENGE_MESSAGE_DELAY_MILLIS);
	}

	@Override
	protected void runPhaseTick() {
		sendBossMessage(periodicMessageId());
		spawnRandomPhaseHelpers(this::spawnBloodwing);
	}

	private void spawnBloodwing(Player player) {
		spawnPhaseHelperAtPlayer(player, bloodwingNpcId());
	}

	@Override
	protected List<Integer> phaseHelperNpcIds() {
		return List.of(bloodwingNpcId());
	}

	@Override
	protected boolean cancelsPhaseTaskBeforeHelperCleanup() {
		return false;
	}

	protected abstract int periodicMessageId();

	protected abstract int bloodwingNpcId();

	/**
	 * 接近对白中的一条延迟消息。
	 * One delayed message in the approach dialogue.
	 */
	private record DialogueLine(int messageId, int delayMillis) {
	}
}
