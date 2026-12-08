package com.aionemu.gameserver.instance.handlers.scripts;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.controllers.effect.PlayerEffectController;
import com.aionemu.gameserver.instance.handlers.TimedScoreInstance;
import com.aionemu.gameserver.model.DescriptionId;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.StaticDoor;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.InstanceScoreType;
import com.aionemu.gameserver.model.instance.instancereward.FissureOfOblivionReward;
import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;
import com.aionemu.gameserver.model.instance.playerreward.FissureOfOblivionPlayerReward;
import com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.drop.DropRegistrationService;
import com.aionemu.gameserver.services.item.ItemService;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.utils.PacketSendUtility;
import com.aionemu.gameserver.utils.ThreadPoolManager;
import com.aionemu.gameserver.world.WorldMapInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Future;

/**
 * 遗忘裂隙两版副本共用的生命周期、计时、结算与入场流程。
 * Shared lifecycle, timing, settlement and entry flow for both Fissure of Oblivion instances.
 *
 * @author Encom
 */
public abstract class AbstractFissureOfOblivionInstance extends TimedScoreInstance<FissureOfOblivionReward> {
	private static final int PREPARATION_DELAY_MS = 60_000;
	private static final int BATTLE_DURATION_MS = 1_800_000;
	private static final int ENTRANCE_DOOR_ID = 34;
	private static final int ENTRANCE_NOTICE_ID = 1403698;
	private static final int MONSTER_KILL_NOTICE_ID = 1400237;
	private static final int PROGRESS_EFFECT_ID = 4831;
	private static final int REWARD_ITEM_ID = 186000448;
	private static final int[] REMOVED_EFFECT_IDS = {4808, 4813, 4818, 4824, 4831, 4834, 4835, 4836};
	private static final int MONSTER_LEVEL_BASE = 244454;
	private static final int MONSTER_LEVEL_STEP = 41;
	private static final int MONSTER_LEVEL_COUNT = 10;

	/** 普通怪击杀分数 / regular-monster kill points */
	protected static final int MONSTER_KILL_POINTS = 250;
	/** 守卫怪击杀分数 / guard-monster kill points */
	protected static final int GUARD_KILL_POINTS = 550;
	/** 最终 Boss 击杀分数 / final-boss kill points */
	protected static final int FINAL_BOSS_KILL_POINTS = 1500;

	/** 最终 Boss 各等级族的闭区间 / inclusive ranges for each final-boss level family */
	protected static final int[][] FINAL_BOSS_RANGES = {
		{244490, 244494}, {244531, 244535}, {244572, 244576}, {244613, 244617},
		{244654, 244658}, {244695, 244699}, {244736, 244740}, {244777, 244781},
		{244818, 244822}, {244859, 244863}
	};

	/** 主副本 250 分击杀区间 / main-map 250-point kill ranges */
	protected static final int[][] MAIN_REGULAR_KILL_RANGES = {
		{244470, 244481}, {244511, 244522}, {244552, 244563}, {244593, 244604}, {244634, 244645},
		{244675, 244686}, {244716, 244727}, {244757, 244768}, {244798, 244809}, {244839, 244850},
		{245577, 245696}
	};

	/** 主副本 550 分击杀区间 / main-map 550-point kill ranges */
	protected static final int[][] MAIN_GUARD_KILL_RANGES = {
		{244482, 244484}, {244523, 244525}, {244564, 244566}, {244605, 244607}, {244646, 244648},
		{244687, 244689}, {244728, 244730}, {244769, 244771}, {244810, 244812}, {244851, 244853},
		{244892, 244894}, {244923, 244925}, {244954, 244956}, {244985, 244987}, {245016, 245018},
		{245047, 245049}, {245078, 245080}, {245109, 245111}, {245140, 245142}, {245171, 245173}
	};

	/** 奖励怪随机奖励物品 / random rewards from bonus monsters */
	protected static final DropChoice[] BONUS_REWARD_DROPS = {
		new DropChoice(188055607, 1), new DropChoice(188055608, 1), new DropChoice(188055609, 1),
		new DropChoice(188055610, 1), new DropChoice(188055611, 1)
	};

	/** 奖励怪随机消耗品 / random consumables from bonus monsters */
	protected static final DropChoice[] BONUS_CONSUMABLE_DROPS = {
		new DropChoice(190080005, 3), new DropChoice(190080006, 3), new DropChoice(190080007, 3),
		new DropChoice(190080008, 3), new DropChoice(190200000, 50)
	};

	/** 两版共用的奖励怪刷新坐标 / bonus-monster spawn points shared by both maps */
	protected static final SpawnPoint[] SPAWN_BONUS_MONSTER = {
		new SpawnPoint(761.54095f, 562.17f, 341.0512f, (byte) 90),
		new SpawnPoint(476.94467f, 549.22363f, 345.6048f, (byte) 90),
		new SpawnPoint(609.2811f, 707.6352f, 355.10846f, (byte) 93)
	};

	/** 两版共用的空间裂隙刷新坐标 / warp spawn points shared by both maps */
	protected static final SpawnPoint[] SPAWN_WARP = {
		new SpawnPoint(725.0f, 515.0f, 338.24844f, (byte) 1, 0),
		new SpawnPoint(722.0f, 513.0f, 338.24844f, (byte) 2, 2000),
		new SpawnPoint(722.0f, 517.3f, 338.24844f, (byte) 0, 2000),
		new SpawnPoint(725.0f, 502.0f, 338.24844f, (byte) 2, 2000),
		new SpawnPoint(722.7f, 499.3f, 338.37372f, (byte) 1, 2000),
		new SpawnPoint(722.0f, 503.0f, 338.24844f, (byte) 2, 2000),
		new SpawnPoint(703.0f, 514.0f, 338.24844f, (byte) 4, 2000),
		new SpawnPoint(700.0f, 516.0f, 338.24844f, (byte) 2, 2000),
		new SpawnPoint(697.0f, 515.0f, 338.24844f, (byte) 2, 2000),
		new SpawnPoint(703.0f, 503.0f, 338.24844f, (byte) 2, 2000),
		new SpawnPoint(699.0f, 506.0f, 338.24844f, (byte) 2, 2000),
		new SpawnPoint(696.0f, 504.0f, 338.24844f, (byte) 2, 2000),
		new SpawnPoint(672.0f, 523.0f, 338.24844f, (byte) 1, 2000),
		new SpawnPoint(669.0f, 520.0f, 338.24844f, (byte) 2, 2000),
		new SpawnPoint(668.1f, 525.2f, 338.24844f, (byte) 0, 2000),
		new SpawnPoint(664.9f, 520.7f, 338.24844f, (byte) 115, 2000),
		new SpawnPoint(674.0f, 509.6f, 338.24844f, (byte) 0, 2000),
		new SpawnPoint(671.0f, 512.0f, 338.24844f, (byte) 2, 2000),
		new SpawnPoint(667.2f, 510.0f, 338.24844f, (byte) 1, 2000)
	};

	/** 两版共用的空间裂隙 NPC 表 / warp NPC table shared by both maps */
	protected static final int[][] NPC_IDS_WARP = {
		{245577, 245578, 245579, 245580, 245581, 245582, 245583, 245584, 245585, 245586, 245587, 245588},
		{245589, 245590, 245591, 245592, 245593, 245594, 245595, 245596, 245597, 245598, 245599, 245600},
		{245601, 245602, 245603, 245604, 245605, 245606, 245607, 245608, 245609, 245610, 245611, 245612},
		{245613, 245614, 245615, 245616, 245617, 245618, 245619, 245620, 245621, 245622, 245623, 245624},
		{245625, 245626, 245627, 245628, 245629, 245630, 245631, 245632, 245633, 245634, 245635, 245636},
		{245637, 245638, 245639, 245640, 245641, 245642, 245643, 245644, 245645, 245646, 245647, 245648},
		{245649, 245650, 245651, 245652, 245653, 245654, 245655, 245656, 245657, 245658, 245659, 245660},
		{245661, 245662, 245663, 245664, 245665, 245666, 245667, 245668, 245669, 245670, 245671, 245672},
		{245673, 245674, 245675, 245676, 245677, 245678, 245679, 245680, 245681, 245682, 245683, 245684},
		{245685, 245686, 245687, 245688, 245689, 245690, 245691, 245692, 245693, 245694, 245695, 245696}
	};

	/** 天族精锐 NPC / Eresh high monsters */
	protected static final int[][] NPC_IDS_HIGH_ERESH = {
		{244470, 244471, 244472, 244473},
		{244511, 244512, 244513, 244514},
		{244552, 244553, 244554, 244555},
		{244593, 244594, 244595, 244596},
		{244634, 244635, 244636, 244637},
		{244675, 244676, 244677, 244678},
		{244716, 244717, 244718, 244719},
		{244757, 244758, 244759, 244760},
		{244798, 244799, 244800, 244801},
		{244839, 244840, 244841, 244842}
	};

	/** 魔族精锐 NPC / Vritra high monsters */
	protected static final int[][] NPC_IDS_HIGH_VRITRA = {
		{244474, 244475, 244476, 244477},
		{244515, 244516, 244517, 244518},
		{244556, 244557, 244558, 244559},
		{244597, 244598, 244599, 244600},
		{244638, 244639, 244640, 244641},
		{244679, 244680, 244681, 244682},
		{244720, 244721, 244722, 244723},
		{244761, 244762, 244763, 244764},
		{244802, 244803, 244804, 244805},
		{244843, 244844, 244845, 244846}
	};

	/** 龙族精锐 NPC / Tiamat high monsters */
	protected static final int[][] NPC_IDS_HIGH_TIAMAT = {
		{244478, 244479, 244480, 244481},
		{244519, 244520, 244521, 244522},
		{244560, 244561, 244562, 244563},
		{244601, 244602, 244603, 244604},
		{244642, 244643, 244644, 244645},
		{244683, 244684, 244685, 244686},
		{244724, 244725, 244726, 244727},
		{244765, 244766, 244767, 244768},
		{244806, 244807, 244808, 244809},
		{244847, 244848, 244849, 244850}
	};

	/** 天族守卫 NPC / Eresh guards */
	protected static final int[][] NPC_IDS_GUARD_ERESH = {
		{244458, 244459, 244460, 244461},
		{244499, 244500, 244501, 244502},
		{244540, 244541, 244542, 244543},
		{244581, 244582, 244583, 244584},
		{244622, 244623, 244624, 244625},
		{244663, 244664, 244665, 244666},
		{244704, 244705, 244706, 244707},
		{244745, 244746, 244747, 244748},
		{244786, 244787, 244788, 244789},
		{244827, 244828, 244829, 244830}
	};

	/** 魔族守卫 NPC / Vritra guards */
	protected static final int[][] NPC_IDS_GUARD_VRITRA = {
		{244462, 244463, 244464, 244465},
		{244503, 244504, 244505, 244506},
		{244544, 244545, 244546, 244547},
		{244585, 244586, 244587, 244588},
		{244626, 244627, 244628, 244629},
		{244667, 244668, 244669, 244670},
		{244708, 244709, 244710, 244711},
		{244749, 244750, 244751, 244752},
		{244790, 244791, 244792, 244793},
		{244831, 244832, 244833, 244834}
	};

	/** 龙族守卫 NPC / Tiamat guards */
	protected static final int[][] NPC_IDS_GUARD_TIAMAT = {
		{244466, 244467, 244468, 244469},
		{244507, 244508, 244509, 244510},
		{244548, 244549, 244550, 244551},
		{244589, 244590, 244591, 244592},
		{244630, 244631, 244632, 244633},
		{244671, 244672, 244673, 244674},
		{244712, 244713, 244714, 244715},
		{244753, 244754, 244755, 244756},
		{244794, 244795, 244796, 244797},
		{244835, 244836, 244837, 244838}
	};

	/** 守护者 NPC / Deva guards */
	protected static final int[][] NPC_IDS_DEVA_GUARD = {
		{244485, 244486, 244487, 244488},
		{244526, 244527, 244528, 244529},
		{244567, 244568, 244569, 244570},
		{244608, 244609, 244610, 244611},
		{244649, 244650, 244651, 244652},
		{244690, 244691, 244692, 244693},
		{244731, 244732, 244733, 244734},
		{244772, 244773, 244774, 244775},
		{244813, 244814, 244815, 244816},
		{244854, 244855, 244856, 244857}
	};

	/** 天族蹒跚怪 NPC / Eresh stumble monsters */
	protected static final int[][] NPC_IDS_STUMBLE_ERESH = {
		{244864, 244865, 244866, 244867},
		{244895, 244896, 244897, 244898},
		{244926, 244927, 244928, 244929},
		{244957, 244958, 244959, 244960},
		{244988, 244989, 244990, 244991},
		{245019, 245020, 245021, 245022},
		{245050, 245051, 245052, 245053},
		{245081, 245082, 245083, 245084},
		{245112, 245113, 245114, 245115},
		{245143, 245144, 245145, 245146}
	};

	/** 魔族蹒跚怪 NPC / Vritra stumble monsters */
	protected static final int[][] NPC_IDS_STUMBLE_VRITRA = {
		{244868, 244869, 244870, 244871},
		{244899, 244900, 244901, 244902},
		{244930, 244931, 244932, 244933},
		{244961, 244962, 244963, 244964},
		{244992, 244993, 244994, 244995},
		{245023, 245024, 245025, 245026},
		{245054, 245055, 245056, 245057},
		{245085, 245086, 245087, 245088},
		{245116, 245117, 245118, 245119},
		{245147, 245148, 245149, 245150}
	};

	/** 龙族蹒跚怪 NPC / Tiamat stumble monsters */
	protected static final int[][] NPC_IDS_STUMBLE_TIAMAT = {
		{244872, 244873, 244874, 244875},
		{244903, 244904, 244905, 244906},
		{244934, 244935, 244936, 244937},
		{244965, 244966, 244967, 244968},
		{244996, 244997, 244998, 244999},
		{245027, 245028, 245029, 245030},
		{245058, 245059, 245060, 245061},
		{245089, 245090, 245091, 245092},
		{245120, 245121, 245122, 245123},
		{245151, 245152, 245153, 245154}
	};

	/** 守护者蹒跚怪 NPC / Deva stumble monsters */
	protected static final int[][] NPC_IDS_DEVA_STUMBLE = {
		{244876, 244877, 244878, 244879},
		{244907, 244908, 244909, 244910},
		{244938, 244939, 244940, 244941},
		{244969, 244970, 244971, 244972},
		{245000, 245001, 245002, 245003},
		{245031, 245032, 245033, 245034},
		{245062, 245063, 245064, 245065},
		{245093, 245094, 245095, 245096},
		{245124, 245125, 245126, 245127},
		{245155, 245156, 245157, 245158}
	};

	/** 弓星 NPC / ranger monsters */
	protected static final int[][] NPC_IDS_RANGER = {
		{245697, 245698, 245699},
		{245703, 245704, 245705},
		{245709, 245710, 245711},
		{245715, 245716, 245717},
		{245721, 245722, 245723},
		{245727, 245728, 245729},
		{245733, 245734, 245735},
		{245739, 245740, 245741},
		{245745, 245746, 245747},
		{245751, 245752, 245753}
	};

	/** 掉落龙族 NPC / drop-dragon monsters */
	protected static final int[][] NPC_IDS_DROP_DRAGON = {
		{244892, 244893, 244894},
		{244923, 244924, 244925},
		{244954, 244955, 244956},
		{244985, 244986, 244987},
		{245016, 245017, 245018},
		{245047, 245048, 245049},
		{245078, 245079, 245080},
		{245109, 245110, 245111},
		{245140, 245141, 245142},
		{245171, 245172, 245173}
	};

	/** 两版共用的精锐怪坐标 / high-monster spawn points shared by both maps */
	protected static final SpawnPoint[] SPAWN_HIGH_MAIN = {
		new SpawnPoint(587.9679f, 620.0452f, 331.7278f, (byte) 15),
		new SpawnPoint(574.8497f, 668.79987f, 306.13416f, (byte) 78),
		new SpawnPoint(579.0743f, 665.09393f, 306.088f, (byte) 77),
		new SpawnPoint(577.0f, 667.0f, 306.1446f, (byte) 77),
		new SpawnPoint(592.84674f, 627.5482f, 331.72772f, (byte) 30),
		new SpawnPoint(575.2141f, 664.8451f, 306.0879f, (byte) 78),
		new SpawnPoint(590.92944f, 620.8617f, 331.72787f, (byte) 21),
		new SpawnPoint(587.0f, 626.0f, 331.80182f, (byte) 21),
		new SpawnPoint(559.017f, 619.6899f, 326.24957f, (byte) 1),
		new SpawnPoint(584.7248f, 623.8249f, 331.80182f, (byte) 10),
		new SpawnPoint(553.0f, 618.0f, 326.2498f, (byte) 10),
		new SpawnPoint(578.6354f, 669.4132f, 306.0881f, (byte) 79),
		new SpawnPoint(552.9948f, 622.4288f, 326.2497f, (byte) 0),
		new SpawnPoint(557.20746f, 616.5142f, 326.2497f, (byte) 0),
		new SpawnPoint(558.10596f, 623.51215f, 326.3014f, (byte) 116),
		new SpawnPoint(467.57324f, 477.38986f, 345.70047f, (byte) 84),
		new SpawnPoint(482.65543f, 498.34192f, 342.22174f, (byte) 87)
	};

	/** 两版共用的守卫坐标 / guard spawn points shared by both maps */
	protected static final SpawnPoint[] SPAWN_GUARD_MAIN = {
		new SpawnPoint(796.0f, 502.0f, 340.625f, (byte) 0),
		new SpawnPoint(854.7336f, 485.80002f, 348.83334f, (byte) 102),
		new SpawnPoint(799.1453f, 507.0006f, 340.83063f, (byte) 119),
		new SpawnPoint(796.0f, 518.0f, 340.0f, (byte) 119),
		new SpawnPoint(862.7976f, 493.89987f, 349.12473f, (byte) 98),
		new SpawnPoint(608.63324f, 559.0327f, 352.1944f, (byte) 112),
		new SpawnPoint(593.5001f, 674.01624f, 350.85538f, (byte) 0),
		new SpawnPoint(537.9779f, 494.51947f, 322.0f, (byte) 30),
		new SpawnPoint(851.19464f, 483.77264f, 348.9846f, (byte) 103),
		new SpawnPoint(536.33435f, 487.47772f, 322.0f, (byte) 30),
		new SpawnPoint(604.0555f, 636.776f, 352.5063f, (byte) 94),
		new SpawnPoint(530.9891f, 501.1546f, 321.87363f, (byte) 31),
		new SpawnPoint(799.2242f, 521.97736f, 340.47952f, (byte) 118),
		new SpawnPoint(530.97894f, 492.33932f, 322.0f, (byte) 31),
		new SpawnPoint(858.3547f, 491.6155f, 348.8165f, (byte) 104),
		new SpawnPoint(607.52203f, 555.99097f, 352.1944f, (byte) 119),
		new SpawnPoint(544.9966f, 497.9999f, 322.0f, (byte) 30),
		new SpawnPoint(527.03064f, 492.47556f, 322.0f, (byte) 31),
		new SpawnPoint(640.6056f, 514.0086f, 339.61542f, (byte) 1),
		new SpawnPoint(632.79755f, 516.58496f, 339.61548f, (byte) 1),
		new SpawnPoint(633.14124f, 511.15356f, 339.61548f, (byte) 2),
		new SpawnPoint(632.80096f, 522.824f, 339.61545f, (byte) 113),
		new SpawnPoint(534.67413f, 483.98718f, 322.0f, (byte) 30),
		new SpawnPoint(637.7931f, 525.1838f, 339.61545f, (byte) 107),
		new SpawnPoint(537.44684f, 507.10223f, 322.0f, (byte) 30),
		new SpawnPoint(790.6567f, 503.19193f, 339.64206f, (byte) 2),
		new SpawnPoint(612.65625f, 645.03973f, 352.49344f, (byte) 91),
		new SpawnPoint(606.4433f, 558.1034f, 352.1944f, (byte) 113),
		new SpawnPoint(794.0673f, 521.59106f, 339.63763f, (byte) 115),
		new SpawnPoint(790.0854f, 507.5921f, 339.28082f, (byte) 3),
		new SpawnPoint(609.1728f, 561.4424f, 352.20877f, (byte) 108),
		new SpawnPoint(546.9983f, 509.095f, 321.93762f, (byte) 30),
		new SpawnPoint(528.00977f, 501.40976f, 321.6244f, (byte) 30),
		new SpawnPoint(791.13544f, 525.8589f, 339.43713f, (byte) 0),
		new SpawnPoint(526.723f, 485.72604f, 321.79556f, (byte) 31),
		new SpawnPoint(548.0f, 489.0f, 321.5f, (byte) 31),
		new SpawnPoint(792.1176f, 505.79953f, 339.52722f, (byte) 3),
		new SpawnPoint(541.7361f, 485.9917f, 322.0f, (byte) 30),
		new SpawnPoint(543.99554f, 490.13123f, 322.0f, (byte) 30),
		new SpawnPoint(791.39966f, 518.47125f, 339.42496f, (byte) 0),
		new SpawnPoint(641.4397f, 520.0093f, 339.61542f, (byte) 119)
	};

	/** 两版共用的守护者坐标 / Deva-guard spawn points shared by both maps */
	protected static final SpawnPoint[] SPAWN_DEVA_GUARD = {
		new SpawnPoint(543.9115f, 491.4599f, 322.04422f, (byte) 91),
		new SpawnPoint(547.9682f, 490.34494f, 321.50793f, (byte) 90),
		new SpawnPoint(534.53534f, 485.35455f, 322.0f, (byte) 89),
		new SpawnPoint(541.57935f, 487.14307f, 322.0f, (byte) 89),
		new SpawnPoint(516.4117f, 585.5329f, 321.97427f, (byte) 90),
		new SpawnPoint(499.82422f, 585.81537f, 322.02252f, (byte) 92),
		new SpawnPoint(501.61078f, 555.0141f, 321.84106f, (byte) 12)
	};

	/** 两版共用的守护者 AS 坐标 / Deva-guard AS spawn points */
	protected static final SpawnPoint[] SPAWN_DEVA_GUARD_AS = {
		new SpawnPoint(855.63855f, 484.74774f, 349.08722f, (byte) 45),
		new SpawnPoint(852.21844f, 482.80756f, 349.41986f, (byte) 44),
		new SpawnPoint(864.0118f, 492.74384f, 349.56552f, (byte) 46),
		new SpawnPoint(508.17993f, 587.8108f, 322.56973f, (byte) 90),
		new SpawnPoint(526.8684f, 493.7475f, 322.0f, (byte) 91),
		new SpawnPoint(537.37225f, 508.5786f, 322.0f, (byte) 90),
		new SpawnPoint(512.8187f, 590.4575f, 322.56216f, (byte) 90),
		new SpawnPoint(504.50745f, 590.3867f, 322.56216f, (byte) 90),
		new SpawnPoint(482.3006f, 496.94232f, 342.22174f, (byte) 27),
		new SpawnPoint(594.4832f, 673.60126f, 350.85538f, (byte) 54),
		new SpawnPoint(634.298f, 511.2995f, 339.61545f, (byte) 61),
		new SpawnPoint(530.982f, 493.62543f, 322.0f, (byte) 90),
		new SpawnPoint(641.9954f, 514.2143f, 339.61542f, (byte) 61),
		new SpawnPoint(505.45636f, 584.90186f, 322.0f, (byte) 90),
		new SpawnPoint(510.66394f, 584.80176f, 322.0f, (byte) 90),
		new SpawnPoint(859.2291f, 490.53555f, 348.98047f, (byte) 45),
		new SpawnPoint(604.1567f, 635.69995f, 352.53815f, (byte) 30),
		new SpawnPoint(467.0f, 476.0f, 345.70047f, (byte) 32),
		new SpawnPoint(536.2914f, 488.65588f, 322.0f, (byte) 90),
		new SpawnPoint(639.6124f, 525.6597f, 339.61542f, (byte) 62),
		new SpawnPoint(885.47394f, 464.9668f, 351.0f, (byte) 66),
		new SpawnPoint(642.88293f, 520.17224f, 339.61542f, (byte) 60),
		new SpawnPoint(546.91925f, 510.66574f, 321.94254f, (byte) 91),
		new SpawnPoint(527.7633f, 502.87167f, 321.6398f, (byte) 91),
		new SpawnPoint(885.5619f, 456.29126f, 351.02737f, (byte) 55)
	};

	/** 两版共用的守护者 WI 坐标 / Deva-guard WI spawn points */
	protected static final SpawnPoint[] SPAWN_DEVA_GUARD_WI = {
		new SpawnPoint(513.0236f, 593.86285f, 322.56216f, (byte) 90),
		new SpawnPoint(501.3256f, 593.69885f, 322.56216f, (byte) 90),
		new SpawnPoint(633.75323f, 516.50934f, 339.61545f, (byte) 61),
		new SpawnPoint(544.93945f, 499.1886f, 322.0f, (byte) 91),
		new SpawnPoint(530.8947f, 502.38684f, 321.86185f, (byte) 91),
		new SpawnPoint(634.5065f, 522.0903f, 339.61545f, (byte) 53),
		new SpawnPoint(885.382f, 460.77805f, 351.0f, (byte) 60),
		new SpawnPoint(612.8048f, 643.80194f, 352.46414f, (byte) 30),
		new SpawnPoint(538.00024f, 495.57394f, 322.0f, (byte) 90),
		new SpawnPoint(526.9178f, 486.92227f, 321.87527f, (byte) 85)
	};

	/** 两版共用的守护者 RA 坐标 / Deva-guard RA spawn points */
	protected static final SpawnPoint[] SPAWN_DEVA_GUARD_RA = {
		new SpawnPoint(529.87f, 545.5564f, 321.85876f, (byte) 95),
		new SpawnPoint(526.1612f, 545.1311f, 321.58078f, (byte) 88),
		new SpawnPoint(546.40234f, 523.6142f, 321.97485f, (byte) 87),
		new SpawnPoint(549.9647f, 524.9884f, 321.9978f, (byte) 95),
		new SpawnPoint(520.9293f, 586.19006f, 321.94193f, (byte) 95),
		new SpawnPoint(495.259f, 586.9457f, 322.0659f, (byte) 81),
		new SpawnPoint(505.0709f, 552.7453f, 322.0f, (byte) 28)
	};

	/** 两版共用的蹒跚怪坐标 / stumble-monster spawn points */
	protected static final SpawnPoint[] SPAWN_STUMBLE_MAIN = {
		new SpawnPoint(856.45654f, 530.1012f, 346.1631f, (byte) 86),
		new SpawnPoint(504.76083f, 513.9777f, 339.63126f, (byte) 61),
		new SpawnPoint(809.2487f, 476.4447f, 340.87885f, (byte) 29)
	};

	/** 两版共用的守护者蹒跚怪坐标 / Deva stumble spawn points */
	protected static final SpawnPoint[] SPAWN_DEVA_STUMBLE = {
		new SpawnPoint(677.0f, 516.0f, 338.24844f, (byte) 43),
		new SpawnPoint(505.28098f, 648.23944f, 317.08282f, (byte) 113),
		new SpawnPoint(507.24606f, 628.40027f, 318.4649f, (byte) 61),
		new SpawnPoint(504.39532f, 615.5569f, 320.3689f, (byte) 61),
		new SpawnPoint(504.10117f, 601.42255f, 322.4643f, (byte) 60),
		new SpawnPoint(513.7057f, 643.4998f, 317.10632f, (byte) 11),
		new SpawnPoint(511.02466f, 614.0008f, 320.5996f, (byte) 0),
		new SpawnPoint(503.81223f, 640.00806f, 317.11395f, (byte) 40),
		new SpawnPoint(531.7686f, 642.5042f, 317.08282f, (byte) 112),
		new SpawnPoint(522.0014f, 648.79095f, 317.08282f, (byte) 55)
	};

	/** 两版共用的掉落龙族坐标 / drop-dragon spawn points */
	protected static final SpawnPoint[] SPAWN_DROP_DRAGON = {
		new SpawnPoint(622.6814f, 551.9144f, 346.06897f, (byte) 105),
		new SpawnPoint(607.8992f, 674.06934f, 352.29062f, (byte) 90)
	};

	/** 两版共用的弓星坐标 / ranger spawn points */
	protected static final SpawnPoint[] SPAWN_RANGER = {
		new SpawnPoint(543.0933f, 557.8653f, 322.0f, (byte) 70),
		new SpawnPoint(550.4571f, 546.09937f, 322.0f, (byte) 61),
		new SpawnPoint(550.2217f, 539.29755f, 322.0f, (byte) 59),
		new SpawnPoint(543.0761f, 534.39087f, 322.0f, (byte) 43),
		new SpawnPoint(534.18945f, 534.63385f, 321.875f, (byte) 21),
		new SpawnPoint(522.56396f, 467.8957f, 322.0f, (byte) 37),
		new SpawnPoint(527.70734f, 475.95486f, 322.0f, (byte) 7),
		new SpawnPoint(509.6404f, 476.19836f, 322.0f, (byte) 118),
		new SpawnPoint(501.61966f, 467.60513f, 322.0f, (byte) 5),
		new SpawnPoint(503.2415f, 446.9365f, 321.8276f, (byte) 18),
		new SpawnPoint(542.8608f, 472.11404f, 322.0f, (byte) 51),
		new SpawnPoint(539.9602f, 467.72766f, 322.0f, (byte) 50),
		new SpawnPoint(516.02167f, 453.723f, 321.875f, (byte) 60),
		new SpawnPoint(466.30823f, 509.6083f, 342.1901f, (byte) 0),
		new SpawnPoint(466.1356f, 516.46765f, 342.1901f, (byte) 0),
		new SpawnPoint(468.7195f, 513.0958f, 342.1901f, (byte) 0),
		new SpawnPoint(446.91077f, 509.62943f, 342.2713f, (byte) 1),
		new SpawnPoint(446.86057f, 517.2843f, 342.27173f, (byte) 0),
		new SpawnPoint(449.71277f, 513.23883f, 342.24753f, (byte) 0),
		new SpawnPoint(427.54434f, 509.3018f, 342.43564f, (byte) 0),
		new SpawnPoint(427.4629f, 517.19116f, 342.43634f, (byte) 0),
		new SpawnPoint(430.6331f, 513.1085f, 342.40942f, (byte) 0),
		new SpawnPoint(483.40283f, 475.9793f, 345.70047f, (byte) 81),
		new SpawnPoint(469.33865f, 454.01733f, 345.70047f, (byte) 4),
		new SpawnPoint(482.78824f, 526.4342f, 342.234f, (byte) 78),
		new SpawnPoint(502.18372f, 508.00098f, 339.63123f, (byte) 39),
		new SpawnPoint(497.84283f, 521.77655f, 339.63815f, (byte) 77),
		new SpawnPoint(508.98663f, 527.061f, 339.63126f, (byte) 76),
		new SpawnPoint(502.5523f, 649.1053f, 317.08282f, (byte) 109),
		new SpawnPoint(522.4196f, 650.3398f, 317.08282f, (byte) 99),
		new SpawnPoint(540.84265f, 652.0684f, 316.16275f, (byte) 100),
		new SpawnPoint(540.5331f, 637.4856f, 316.17746f, (byte) 17),
		new SpawnPoint(514.6148f, 641.9673f, 317.10098f, (byte) 33),
		new SpawnPoint(539.03076f, 536.819f, 322.0f, (byte) 30)
	};

	/** 门口怪物坐标 / door-mob spawn point */
	protected static final SpawnPoint DOOR_MOB_SPAWN =
		new SpawnPoint(510.39917f, 458.81943f, 322.0f, (byte) 21);

	private long battleStartedAtMs;
	private boolean monstersSpawned;
	private final List<Future<?>> scheduledTasks = new ArrayList<>();
	private final int[] killCounters = new int[MONSTER_LEVEL_COUNT];

	/** 门映射 / door map */
	protected Map<Integer, StaticDoor> doors;

	/**
	 * 返回当前等级与随机档位对应的奖励怪模板 ID。
	 * Return the bonus-monster template id for the level and random slot.
	 *
	 * @param levelIndex 等级下标 / level index
	 * @param slot 随机档位下标 / random slot index
	 * @return 奖励怪模板 ID / bonus-monster template id
	 */
	protected abstract int bonusMonsterId(int levelIndex, int slot);

	/**
	 * 按玩家等级刷出两版共用的怪物序列。
	 * Spawn the monster sequence shared by both maps for the player's level.
	 *
	 * @param player 玩家 / player
	 */
	protected final void spawnByPlayerLevel(Player player) {
		int playerLevel = player.getLevel();
		if (!acceptsPlayerLevel(playerLevel)) {
			return;
		}
		int level = Math.clamp(playerLevel, 66, 75);
		int index = levelIndex(level);
		spawnMonsters(index);
		onMonstersSpawned();
	}

	/**
	 * 怪物刷出后的扩展点。
	 * Extension point after monsters have spawned.
	 */
	protected void onMonstersSpawned() {
	}

	/**
	 * 判断是否按该玩家等级刷怪。
	 * Decide whether monsters should spawn for this player level.
	 *
	 * @param level 玩家等级 / player level
	 * @return 是否刷怪 / whether to spawn
	 */
	protected boolean acceptsPlayerLevel(int level) {
		return true;
	}

	private void spawnMonsters(int index) {
		spawnGroup(NPC_IDS_RANGER[index][Rnd.get(3)], SPAWN_RANGER);
		spawnGroup(NPC_IDS_DROP_DRAGON[index][Rnd.get(3)], SPAWN_DROP_DRAGON);
		spawnGroup(bonusMonsterId(index, Rnd.get(4)), SPAWN_BONUS_MONSTER);

		int[] devaGuards = NPC_IDS_DEVA_GUARD[index];
		spawnGroup(devaGuards[0], SPAWN_DEVA_GUARD);
		spawnGroup(devaGuards[1], SPAWN_DEVA_GUARD_AS);
		spawnGroup(devaGuards[2], SPAWN_DEVA_GUARD_WI);
		spawnGroup(devaGuards[3], SPAWN_DEVA_GUARD_RA);

		int[][][] stumbles = {NPC_IDS_STUMBLE_ERESH, NPC_IDS_STUMBLE_VRITRA, NPC_IDS_STUMBLE_TIAMAT};
		spawnGroup(stumbles[Rnd.get(stumbles.length)][index][Rnd.get(4)], SPAWN_STUMBLE_MAIN);
		spawnGroup(NPC_IDS_DEVA_STUMBLE[index][Rnd.get(4)], SPAWN_DEVA_STUMBLE);

		int[][][] highMonsters = {NPC_IDS_HIGH_ERESH, NPC_IDS_HIGH_VRITRA, NPC_IDS_HIGH_TIAMAT};
		spawnGroup(highMonsters[Rnd.get(highMonsters.length)][index][Rnd.get(4)], SPAWN_HIGH_MAIN);

		int[][][] guards = {NPC_IDS_GUARD_ERESH, NPC_IDS_GUARD_VRITRA, NPC_IDS_GUARD_TIAMAT};
		spawnGroup(guards[Rnd.get(guards.length)][index][Rnd.get(4)], SPAWN_GUARD_MAIN);

		spawn(devaGuards[1 + Rnd.get(3)], DOOR_MOB_SPAWN.x(), DOOR_MOB_SPAWN.y(), DOOR_MOB_SPAWN.z(),
			DOOR_MOB_SPAWN.heading());
	}

	private void spawnGroup(int npcId, SpawnPoint[] points) {
		for (SpawnPoint point : points) {
			spawn(npcId, point.x(), point.y(), point.z(), point.heading());
		}
	}

	/**
	 * 判断 NPC 是否为该地图的奖励怪。
	 * Test whether the NPC is a bonus monster on this map.
	 *
	 * @param npcId NPC 模板 ID / NPC template id
	 * @return 是否为奖励怪 / whether it is a bonus monster
	 */
	protected abstract boolean isBonusMonster(int npcId);

	/**
	 * 判断 NPC 是否获得该地图的额外消耗品掉落。
	 * Test whether the NPC receives this map's extra consumable drop.
	 *
	 * @param npcId NPC 模板 ID / NPC template id
	 * @return 是否获得额外掉落 / whether it receives the extra drop
	 */
	protected boolean isConsumableDropNpc(int npcId) {
		return false;
	}

	/**
	 * 返回奖励怪是否同时掉落消耗品。
	 * Return whether bonus monsters also drop a consumable.
	 *
	 * @return 是否掉落消耗品 / whether a consumable drops
	 */
	protected boolean bonusMonstersDropConsumables() {
		return false;
	}

	/**
	 * NPC 掉落表注册时处理。
	 * Handle NPC drop-table registration.
	 *
	 * @param npc NPC / npc
	 */
	@Override
	public void onDropRegistered(Npc npc) {
		Set<DropItem> dropItems = DropRegistrationService.getInstance().getCurrentDropMap().get(npc.getObjectId());
		int npcId = npc.getNpcId();
		if (isBonusMonster(npcId)) {
			addRandomDrop(dropItems, npcId, BONUS_REWARD_DROPS);
			if (bonusMonstersDropConsumables()) {
				addRandomDrop(dropItems, npcId, BONUS_CONSUMABLE_DROPS);
			}
		}
		if (isConsumableDropNpc(npcId)) {
			addRandomDrop(dropItems, npcId, BONUS_CONSUMABLE_DROPS);
		}
	}

	/**
	 * 根据 NPC 模板 ID 返回其怪物等级。
	 * Return the monster level for the given NPC template id.
	 *
	 * @param npcId NPC 模板 ID / NPC template id
	 * @return 66–75，非任务怪返回 0 / 66-75, or 0 for non-wave NPCs
	 */
	protected final int monsterLevelFor(int npcId) {
		int offset = npcId - MONSTER_LEVEL_BASE;
		if (offset < 0 || offset >= MONSTER_LEVEL_COUNT * MONSTER_LEVEL_STEP ||
			offset % MONSTER_LEVEL_STEP >= 4) {
			return 0;
		}
		return 66 + offset / MONSTER_LEVEL_STEP;
	}

	/**
	 * 返回等级对应的数组下标。
	 * Return the array index for a monster level.
	 *
	 * @param level 怪物等级 / monster level
	 * @return 0–9 / 0-9
	 */
	protected final int levelIndex(int level) {
		return level - 66;
	}

	/**
	 * 记录任务怪击杀并按 4/8/12 推进房间清理。
	 * Record a wave-monster kill and advance room cleanup at 4/8/12.
	 *
	 * @param monsterLevel 怪物等级 / monster level
	 */
	protected final void handleMonsterKill(int monsterLevel) {
		int index = levelIndex(monsterLevel);
		killCounters[index]++;
		int kills = killCounters[index];
		if (kills == 4) {
			ThreadPoolManager.getInstance().schedule(() -> {
				spawnRandomWarp(monsterLevel);
				clearRoomController(245402);
				spawn(245416, 855.54144f, 465.55255f, 351.57367f, (byte) 0, 54);
			}, 5000);
		} else if (kills == 8) {
			ThreadPoolManager.getInstance().schedule(() -> {
				clearRoomController(245403);
				spawn(245417, 594.41882f, 564.05542f, 352.56454f, (byte) 0, 58);
				spawn(245418, 522.48053f, 573.51971f, 321.80389f, (byte) 0, 55);
			}, 5000);
		} else if (kills == 12) {
			ThreadPoolManager.getInstance().schedule(
				() -> clearRoomController(245404), 5000);
		}
	}

	/**
	 * 清除房间控制器；子类可追加删除全部同模板实体。
	 * Clear a room controller; subclasses may also delete all entities of that template.
	 *
	 * @param controllerId 控制器模板 ID / controller template id
	 */
	protected void clearRoomController(int controllerId) {
		killNpcs(getNpcs(controllerId));
	}

	/**
	 * 按等级随机刷出空间裂隙怪物。
	 * Spawn the level's random warp monsters.
	 *
	 * @param level 怪物等级 / monster level
	 */
	protected final void spawnRandomWarp(int level) {
		int index = levelIndex(level);
		int familyOffset = Rnd.get(3) * 4;
		int npcId = NPC_IDS_WARP[index][familyOffset + Rnd.get(4)];
		for (SpawnPoint point : SPAWN_WARP) {
			sp(npcId, point.x(), point.y(), point.z(), point.heading(), point.delay());
		}
	}

	/**
	 * 删除最终 Boss 的控制器；两版保留各自的删除范围。
	 * Remove the final boss controllers; each map keeps its own deletion scope.
	 */
	protected abstract void deleteFinalBossControllers();

	/**
	 * 最终 Boss 死亡后延迟结束副本。
	 * End the instance shortly after the final boss dies.
	 */
	protected final void finishFinalBoss() {
		ThreadPoolManager.getInstance().schedule(
			() -> instance.doOnAllPlayers(this::stopInstance), 3000);
	}

	/**
	 * 记录击杀、加分并按需广播。
	 * Record the kill, add points and broadcast when scoring is active.
	 *
	 * @param npc 死亡 NPC / dead NPC
	 * @param points 本次分数 / points earned
	 */
	protected final void awardKill(Npc npc, int points) {
		if (instanceReward.getInstanceScoreType().isStartProgress()) {
			instanceReward.addNpcKill();
			instanceReward.addPoints(points);
			sendPacket(npc.getObjectTemplate().getNameId(), points);
		}
	}

	/**
	 * 两版共用的击杀结算入口。
	 * Shared kill-settlement entry point for both maps.
	 *
	 * @param npc 死亡 NPC / dead NPC
	 */
	@Override
	public final void onDie(Npc npc) {
		int npcId = npc.getNpcId();
		int points = 0;
		int monsterLevel = monsterLevelFor(npcId);
		if (monsterLevel > 0) {
			handleMonsterKill(monsterLevel);
			points = MONSTER_KILL_POINTS;
			despawnNpc(npc);
		}
		if (isRegularKill(npcId)) {
			points = MONSTER_KILL_POINTS;
			despawnNpc(npc);
		}
		if (isGuardKill(npcId)) {
			points = GUARD_KILL_POINTS;
			despawnNpc(npc);
			doors.get(183).setOpen(true);
		}
		if (inAnyRange(npcId, FINAL_BOSS_RANGES)) {
			points = FINAL_BOSS_KILL_POINTS;
			despawnNpc(npc);
			deleteFinalBossControllers();
			finishFinalBoss();
		}
		awardKill(npc, points);
	}

	/**
	 * 判断 NPC 是否属于普通击杀组。
	 * Test whether the NPC belongs to the regular-kill group.
	 *
	 * @param npcId NPC 模板 ID / NPC template id
	 * @return 是否普通击杀 / whether it is a regular kill
	 */
	protected boolean isRegularKill(int npcId) {
		return inAnyRange(npcId, MAIN_REGULAR_KILL_RANGES);
	}

	/**
	 * 判断 NPC 是否属于守卫击杀组。
	 * Test whether the NPC belongs to the guard-kill group.
	 *
	 * @param npcId NPC 模板 ID / NPC template id
	 * @return 是否守卫击杀 / whether it is a guard kill
	 */
	protected boolean isGuardKill(int npcId) {
		return inAnyRange(npcId, MAIN_GUARD_KILL_RANGES);
	}

	/**
	 * 登记延迟任务，供实例销毁时统一取消。
	 * Registers delayed tasks so instance teardown can cancel them.
	 *
	 * @param task 调度任务 / scheduled task
	 * @return 同一任务 / the same task
	 */
	@Override
	protected Future<?> trackScheduledTask(final Future<?> task) {
		scheduledTasks.add(task);
		return task;
	}

	/**
	 * 返回玩家奖励记录。
	 * Return the player's reward record.
	 *
	 * @param object 玩家对象 ID / player object id
	 * @return 玩家奖励 / player reward
	 */
	protected FissureOfOblivionPlayerReward getPlayerReward(Integer object) {
		return (FissureOfOblivionPlayerReward) instanceReward.getPlayerReward(object);
	}

	/**
	 * 为本场副本登记玩家奖励。
	 * Register a player reward for this instance.
	 *
	 * @param player 玩家 / player
	 */
	protected void addPlayerReward(Player player) {
		instanceReward.addPlayerReward(new FissureOfOblivionPlayerReward(player.getObjectId()));
	}

	/**
	 * 返回本副本奖励对象。
	 * Return this instance's reward object.
	 *
	 * @return 奖励对象 / reward object
	 */
	@Override
	public InstanceReward<?> getInstanceReward() {
		return instanceReward;
	}

	/**
	 * 广播击杀提示与当前副本分数。
	 * Broadcast the kill notice and the current instance score.
	 *
	 * @param nameId NPC 名称 ID，0 表示只发分数 / NPC name id, 0 for score only
	 * @param point 本次获得分数 / points earned
	 */
	protected final void sendPacket(final int nameId, final int point) {
		instance.doOnAllPlayers(member -> {
			if (nameId != 0) {
				PacketSendUtility.sendPacket(member,
					new SM_SYSTEM_MESSAGE(MONSTER_KILL_NOTICE_ID, new DescriptionId(nameId * 2 + 1), point));
			}
			PacketSendUtility.sendPacket(member, new SM_INSTANCE_SCORE(remainingBattleTimeMs(), instanceReward, null));
		});
	}

	/**
	 * 将随机掉落注册到当前 NPC 的掉落集合。
	 * Register a randomly selected drop on the current NPC's drop set.
	 *
	 * @param dropItems 掉落集合 / drop set
	 * @param npcId NPC 模板 ID / NPC template id
	 * @param choices 候选物品及数量 / candidate items and quantities
	 */
	protected static void addRandomDrop(Set<DropItem> dropItems, int npcId, DropChoice[] choices) {
		DropChoice choice = choices[Rnd.get(choices.length)];
		dropItems.add(DropRegistrationService.getInstance().regDropItem(
			1, 0, npcId, choice.itemId(), choice.quantity()));
	}

	/**
	 * 判断 NPC ID 是否出现在二维 ID 表中。
	 * Test whether a two-dimensional id table contains the NPC id.
	 *
	 * @param npcId NPC 模板 ID / NPC template id
	 * @param table ID 表 / id table
	 * @return 是否命中 / whether the id is present
	 */
	protected static boolean containsNpcId(int npcId, int[][] table) {
		for (int[] idsByLevel : table) {
			for (int id : idsByLevel) {
				if (id == npcId) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * 判断 NPC ID 是否落在任一闭区间内。
	 * Test whether the NPC id falls inside any of the given inclusive ranges.
	 *
	 * @param npcId NPC 模板 ID / NPC template id
	 * @param ranges 闭区间表 / inclusive ranges
	 * @return 是否命中 / whether a range matches
	 */
	protected static boolean inAnyRange(int npcId, int[][] ranges) {
		for (int[] range : ranges) {
			if (npcId >= range[0] && npcId <= range[1]) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 掉落候选物品及其数量。
	 * A candidate drop item and its quantity.
	 *
	 * @param itemId 物品 ID / item id
	 * @param quantity 数量 / quantity
	 */
	protected record DropChoice(int itemId, int quantity) {
	}

	/**
	 * 玩家打开入口门时启动战斗计时。
	 * Start the battle clock when a player opens the entrance door.
	 *
	 * @param player 玩家 / player
	 * @param doorId 门 ID / door id
	 */
	@Override
	public void onOpenDoor(Player player, int doorId) {
		if (doorId == ENTRANCE_DOOR_ID) {
			startInstanceTask();
			doors.get(ENTRANCE_DOOR_ID).setOpen(true);
			sendMsgByRace(ENTRANCE_NOTICE_ID, Race.PC_ALL, 5000);
			if (canStartBattleFromDoor()) {
				startMainInstanceTimer();
			}
		}
	}

	/**
	 * 玩家进入副本时登记奖励、启动准备计时并按首个玩家等级刷怪。
	 * Register the reward, start preparation and spawn for the first player's level.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onEnterInstance(final Player player) {
		if (!instanceReward.containPlayer(player.getObjectId())) {
			addPlayerReward(player);
		}
		FissureOfOblivionPlayerReward playerReward = getPlayerReward(player.getObjectId());
		if (playerReward.isRewarded()) {
			doReward(player);
		}
		startPreparationTimer(PREPARATION_DELAY_MS, this::startMainInstanceTimer);
		if (!monstersSpawned) {
			spawnByPlayerLevel(player);
			monstersSpawned = true;
		}
		SkillEngine.getInstance().applyEffectDirectly(PROGRESS_EFFECT_ID, player, player, BATTLE_DURATION_MS);
	}

	private void startMainInstanceTimer() {
		cancelRunningPreparation();
		battleStartedAtMs = System.currentTimeMillis();
		instanceReward.setInstanceScoreType(InstanceScoreType.START_PROGRESS);
		sendPacket(0, 0);
	}

	/**
	 * 停止计时并结算当前玩家。
	 * Stop the clock and settle the player.
	 *
	 * @param player 玩家 / player
	 */
	protected final void stopInstance(Player player) {
		cancelScheduledTasks(scheduledTasks);
		instanceReward.setRank(6);
		instanceReward.setRank(rankForPoints(instanceReward.getPoints()));
		instanceReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
		doReward(player);
		sendPacket(0, 0);
	}

	/**
	 * 结算并发放奖励。
	 * Settle and grant rewards.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void doReward(Player player) {
		FissureOfOblivionPlayerReward playerReward = getPlayerReward(player.getObjectId());
		if (!playerReward.isRewarded()) {
			playerReward.setRewarded();
			int amount = switch (instanceReward.getRank()) {
				case 1 -> 5;
				case 2 -> 4;
				case 3 -> 3;
				case 4 -> 2;
				case 5 -> 1;
				default -> 0;
			};
			if (amount > 0) {
				playerReward.setFrozenMarbleOfMemory(amount);
				ItemService.addItem(player, REWARD_ITEM_ID, amount);
			}
		}
	}

	/**
	 * 副本创建时初始化奖励和门映射。
	 * Initialise the reward and door map when the instance is created.
	 *
	 * @param instance 世界地图实例 / world-map instance
	 */
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		instanceReward = new FissureOfOblivionReward(mapId, instanceId);
		instanceReward.setInstanceScoreType(InstanceScoreType.PREPARING);
		doors = instance.getDoors();
	}

	/**
	 * 副本销毁时清理任务、奖励和门映射。
	 * Clean up tasks, rewards and doors when the instance is destroyed.
	 */
	@Override
	public void onInstanceDestroy() {
		cancelPreparationOnDestroy();
		cancelScheduledTasks(scheduledTasks);
		isInstanceDestroyed = true;
		instanceReward.clear();
		doors.clear();
	}

	/**
	 * 玩家从该副本登出时处理。
	 * Handle a player logging out from this instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onPlayerLogOut(Player player) {
		removeEffects(player);
	}

	/**
	 * 玩家离开副本时处理。
	 * Handle a player leaving the instance.
	 *
	 * @param player 玩家 / player
	 */
	@Override
	public void onLeaveInstance(Player player) {
		removeEffects(player);
	}

	private void startInstanceTask() {
		trackScheduledTask(ThreadPoolManager.getInstance().schedule(
			() -> instance.doOnAllPlayers(this::stopInstance), BATTLE_DURATION_MS));
	}

	private int remainingBattleTimeMs() {
		return BATTLE_DURATION_MS - (int) (System.currentTimeMillis() - battleStartedAtMs);
	}

	private static int rankForPoints(int totalPoints) {
		if (totalPoints >= 23550) {
			return 1;
		}
		if (totalPoints >= 21200) {
			return 2;
		}
		if (totalPoints >= 17700) {
			return 3;
		}
		if (totalPoints >= 14100) {
			return 4;
		}
		return totalPoints >= 9400 ? 5 : 6;
	}

	private static void removeEffects(Player player) {
		PlayerEffectController effectController = player.getEffectController();
		for (int effectId : REMOVED_EFFECT_IDS) {
			effectController.removeEffect(effectId);
		}
	}

	/**
	 * 副本内一个刷怪坐标及可选延迟。
	 * A spawn coordinate inside the instance with an optional delay.
	 */
	protected record SpawnPoint(float x, float y, float z, byte heading, int delay) {
		/**
		 * 允许跨包子类构造刷怪坐标。
		 * Allow subclasses in other packages to construct spawn coordinates.
		 */
		public SpawnPoint {
		}

		public SpawnPoint(float x, float y, float z, byte heading) {
			this(x, y, z, heading, 0);
		}
	}
}
