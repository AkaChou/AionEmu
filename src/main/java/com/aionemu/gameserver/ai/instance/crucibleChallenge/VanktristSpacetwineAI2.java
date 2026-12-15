package com.aionemu.gameserver.ai.instance.crucibleChallenge;

import com.aionemu.gameserver.ai.AbstractVanktristAI2;
import com.aionemu.gameserver.ai2.AIName;

/*
第 6 阶段的唯一对手是 Vanktrist Spacetwine（万克特里斯特·时空酒）。
作为至高试炼场最终 BOSS 的小型弱化部下，
Spacetwine 会使用部分相同技能，但威力不到 9000。
其常用技能包括造成伤害并眩晕的「Young Space Twist」与「Void Flame」。
血量约 75% 时开始使用降低移动速度的「Gravitational Shift」。
不久后会召唤几个 Vortex 协助战斗。
这些是非精英且相对容易击败，建议优先集火。
血量降到 50% 后，「Young Adrift」会加入攻击循环，造成中等伤害且使用频繁。
由于击败 Spacetwine 对推进奖励轮任务至关重要，务必全力以赴，
合理使用药水、DP 与长冷却技能以确保胜利！
The only foe you will face in Stage 6 is Vanktrist Spacetwine.
A smaller, less powerful underling of the Master Boss of the Empyrean Crucible,
Spacetwine employs some of the same abilities, albeit at power levels less than 9000.
The common abilities in Spacetwine's arsenal are Young Space Twist, which deals damage and stuns and Void Flame.
At about 75% health, he will begin to use his Gravitational Shift ability which will slow your movement speed.
Soon after, he will summon a couple Vortexes to assist him.
These are non-elite and relatively easy to defeat, so you may want to focus on them first.
Once he reaches 50%, he will add the Young Adrift skill to his attacks,
which deals moderate damage and is used fairly often.
Since defeating Spacetwine is essential to progressing your bonus round quest, be sure to pull out all the stops,
utilizing potions, DP, and high cooldown skills to make sure you are victorious!
*/

/**
 * 至高试炼场副本的万克特里斯特·时空酒 AI，周期施放重力偏移并生成次元漩涡。
 * Vanktrist Spacetwine AI for Crucible Challenge, periodically casting Gravitational Shift
 * and spawning Dimensional Vortexes.
 * @author Encom
 */
@AIName("vanktrist_spacetwine")
public class VanktristSpacetwineAI2 extends AbstractVanktristAI2 {
}
