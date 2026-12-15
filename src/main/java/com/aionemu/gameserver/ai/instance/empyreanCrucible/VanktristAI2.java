package com.aionemu.gameserver.ai.instance.empyreanCrucible;

import com.aionemu.gameserver.ai.AbstractVanktristAI2;
import com.aionemu.gameserver.ai2.AIName;

/*
The only foe you will face in Stage 10 is Vanktrist.
A smaller, less powerful underling of the Master Boss of the Empyrean Crucible,
Vanktrist employs some of the same abilities, albeit at power levels less than 9000.
The common abilities in Vanktrist's arsenal are Young Space Twist, which deals damage and stuns and Void Flame.
At about 75% health, he will begin to use his Gravitational Shift ability which will slow your movement speed.
Soon after, he will summon a couple Vortexes to assist him.
These are non-elite and relatively easy to defeat, so you may want to focus on them first.
Once he reaches 50%, he will add the Young Adrift skill to his attacks,
which deals moderate damage and is used fairly often.
Since defeating Vanktrist is essential to progressing your bonus round quest, be sure to pull out all the stops,
utilizing potions, DP, and high cooldown skills to make sure you are victorious!
*/

/**
 * 天界试炼场副本的万克特里斯特 AI，周期施放重力偏移并生成次元漩涡。
 * Vanktrist AI for Empyrean Crucible, periodically casting Gravitational Shift and spawning Dimensional Vortexes.
 * @author Encom
 */
@AIName("vanktrist")
public class VanktristAI2 extends AbstractVanktristAI2 {
}
