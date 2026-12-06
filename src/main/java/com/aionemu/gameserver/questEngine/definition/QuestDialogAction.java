package com.aionemu.gameserver.questEngine.definition;

import java.util.HashMap;
import java.util.Map;

/**
 * 由 Aion 5.8 客户端 HyperLinks.xml 与活动任务 XML 引用生成。
 * Generated from Aion 5.8 client HyperLinks.xml and active quest XML references.
 */
public enum QuestDialogAction {
	USE_OBJECT(-1),
	SELECTED_QUEST_REWARD1(8),
	SELECTED_QUEST_REWARD2(9),
	SELECTED_QUEST_REWARD3(10),
	SELECTED_QUEST_REWARD4(11),
	SELECTED_QUEST_REWARD5(12),
	SELECTED_QUEST_REWARD6(13),
	SELECTED_QUEST_REWARD7(14),
	SELECTED_QUEST_REWARD8(15),
	SELECTED_QUEST_REWARD9(16),
	SELECTED_QUEST_REWARD10(17),
	SELECTED_QUEST_REWARD11(18),
	SELECTED_QUEST_REWARD12(19),
	SELECTED_QUEST_REWARD13(20),
	SELECTED_QUEST_REWARD14(21),
	SELECTED_QUEST_REWARD15(22),
	SELECTED_QUEST_NOREWARD(23),
	QUEST_SELECT(31),
	CHECK_USER_HAS_QUEST_ITEM(39),
	EXCHANGE_COIN(59),
	SELECTED_QUEST_AUTO_REWARD(108),
	SELECTED_QUEST_AUTO_REWARD1(110),
	SELECTED_QUEST_AUTO_REWARD2(111),
	SELECTED_QUEST_AUTO_REWARD3(112),
	SELECTED_QUEST_AUTO_REWARD4(113),
	SELECTED_QUEST_AUTO_REWARD5(114),
	SELECTED_QUEST_AUTO_REWARD6(115),
	QUEST_ACCEPT_1(1002),
	QUEST_REFUSE_1(1003),
	QUEST_REFUSE_2(1004),
	ASK_QUEST_ACCEPT(1007),
	FINISH_DIALOG(1008),
	SELECT_QUEST_REWARD(1009),
	SELECT1(1011),
	SELECT1_1(1012),
	SELECT1_1_1(1013),
	SELECT1_1_1_1(1014),
	SELECT1_1_1_2(1019),
	SELECT1_1_2(1034),
	SELECT1_1_3(1055),
	SELECT1_1_4(1076),
	SELECT1_2(1097),
	SELECT1_2_1(1098),
	SELECT1_2_2(1119),
	SELECT1_2_3(1140),
	SELECT1_2_4(1161),
	SELECT1_3(1182),
	SELECT1_3_1(1183),
	SELECT1_3_2(1204),
	SELECT1_3_3(1225),
	SELECT1_3_4(1246),
	SELECT1_4(1267),
	SELECT1_4_1(1268),
	SELECT1_4_2(1289),
	SELECT1_4_3(1310),
	SELECT1_4_4(1331),
	SELECT2(1352),
	SELECT2_1(1353),
	SELECT2_1_1(1354),
	SELECT2_1_1_1(1355),
	SELECT2_1_1_1_1(1356),
	SELECT2_1_1_2(1360),
	SELECT2_1_1_3(1365),
	SELECT2_1_1_4(1370),
	SELECT2_1_2(1375),
	SELECT2_1_3(1396),
	SELECT2_1_4(1417),
	SELECT2_2(1438),
	SELECT2_2_1(1439),
	SELECT2_2_1_1(1440),
	SELECT2_3(1523),
	SELECT2_3_1(1524),
	SELECT2_3_1_1(1525),
	SELECT2_4(1608),
	SELECT3(1693),
	SELECT3_1(1694),
	SELECT3_1_1(1695),
	SELECT3_1_1_1(1696),
	SELECT3_1_1_2(1701),
	SELECT3_1_1_3(1706),
	SELECT3_1_1_4(1711),
	SELECT3_1_2(1716),
	SELECT3_1_3(1737),
	SELECT3_1_4(1758),
	SELECT3_2(1779),
	SELECT3_2_1(1780),
	SELECT3_3(1864),
	SELECT3_3_1(1865),
	SELECT3_3_1_1(1866),
	SELECT3_4_1(1950),
	SELECT3_4_1_1(1951),
	SELECT4(2034),
	SELECT4_1(2035),
	SELECT4_1_1(2036),
	SELECT4_1_1_1(2037),
	SELECT4_1_1_1_1(2038),
	SELECT4_1_1_2(2042),
	SELECT4_1_1_3(2047),
	SELECT4_1_1_4(2052),
	SELECT4_1_2(2057),
	SELECT4_1_3(2078),
	SELECT4_1_4(2099),
	SELECT4_2(2120),
	SELECT4_2_1(2121),
	SELECT4_3(2205),
	SELECT4_4_1_1(2292),
	SELECT5(2375),
	SELECT5_1(2376),
	SELECT5_1_1(2377),
	SELECT5_1_1_1(2378),
	SELECT5_1_1_1_1(2379),
	SELECT5_2(2461),
	SELECT5_2_1(2462),
	SELECT5_2_1_1(2463),
	SELECT5_3(2546),
	SELECT5_3_1(2547),
	SELECT5_3_2(2568),
	SELECT5_4(2631),
	SELECT5_4_1(2632),
	SELECT5_4_2(2653),
	SELECT6(2716),
	SELECT6_1(2717),
	SELECT6_1_1(2718),
	SELECT6_1_1_1(2719),
	SELECT6_1_1_1_1(2720),
	SELECT6_2(2802),
	SELECT6_2_1(2803),
	SELECT7_1(3058),
	SELECT7_1_1(3059),
	SELECT7_1_1_1(3060),
	SELECT7_1_1_1_1(3061),
	SELECT7_2(3143),
	SELECT7_2_1(3144),
	SELECT8_1(3399),
	SELECT8_1_1(3400),
	SELECT8_2(3484),
	SELECT8_2_1(3485),
	SELECT8_3_1(3570),
	SELECT8_3_2(3591),
	SELECT8_3_3(3612),
	SELECT9(3739),
	SELECT9_1(3740),
	SELECT9_1_1(3741),
	SELECT9_1_1_1(3742),
	SELECT9_1_1_1_1(3743),
	SELECT9_2(3825),
	SELECT9_2_1(3826),
	SELECT9_3_1(3911),
	SELECT9_3_2(3932),
	SELECT10_1(4081),
	SELECT10_1_1(4082),
	SELECT10_2(4166),
	SELECT10_2_1(4167),
	SELECT_NONE_1(4763),
	SELECT_NONE_1_1(4764),
	SELECT_NONE_1_1_1(4765),
	SELECT_NONE_2(4848),
	SELECT1_1_5(5103),
	SELECT1_2_5(5104),
	SELECT1_3_5(5105),
	SELECT1_4_5(5106),
	SELECT11_1(6501),
	SELECT11_1_1(6502),
	SELECT12_1(6842),
	SELECT12_1_1(6843),
	SELECT13_1(7183),
	SELECT14(7523),
	SELECT14_1(7524),
	SETPRO1(10000),
	SETPRO2(10001),
	SETPRO3(10002),
	SETPRO4(10003),
	SETPRO5(10004),
	SETPRO6(10005),
	SETPRO7(10006),
	SETPRO8(10007),
	SETPRO9(10008),
	SETPRO10(10009),
	SETPRO11(10010),
	SETPRO12(10011),
	SETPRO13(10012),
	SETPRO14(10013),
	SETPRO15(10014),
	SETPRO16(10015),
	SETPRO17(10016),
	SETPRO20(10019),
	SETPRO21(10020),
	SETPRO30(10029),
	SETPRO31(10030),
	SETPRO40(10039),
	SETPRO41(10040),
	SET_SUCCEED(10255),
	QUEST_ACCEPT_SIMPLE(20000),
	QUEST_REFUSE_SIMPLE(20001),
	CHECK_USER_HAS_QUEST_ITEM_SIMPLE(20002);

	// 按 id 的静态查找表：fromId 在任务目录编译期被高频调用，早先的 Arrays.stream(values())
	// 每次调用都会克隆整个枚举数组并分配 Stream 管线（一次启动窗口内实测约 200MB 分配）。
	// Static id lookup: fromId is hot during catalog compilation, and the previous
	// Arrays.stream(values()) cloned the whole enum array and allocated a Stream pipeline per call
	// (~200MB of allocation inside one startup window).
	private static final Map<Integer, QuestDialogAction> BY_ID = buildById();

	private final int id;

	QuestDialogAction(int id) {
		this.id = id;
	}

	public int id() {
		return id;
	}

	public static QuestDialogAction fromId(int id) {
		QuestDialogAction value = BY_ID.get(id);
		if (value == null) {
			throw new IllegalArgumentException("unknown QuestDialogAction id " + id);
		}
		return value;
	}

	/**
	 * 按 id 查动作，未登记返回 null（客户端页 id 与按钮动作共用编号空间：页 id 只有作为按钮发出时
	 * 才是动作，登记表外的 id 没有路由可挂）。
	 * Looks an action up by id, returning null for unregistered ids (client page ids and button
	 * actions share a numbering space: a page id is an action only when a button sends it, and an id
	 * outside the registry has no route to hang on).
	 * @param id 对话动作 ID / dialog action id
	 * @return 动作或 null / the action, or null
	 */
	public static QuestDialogAction findId(int id) {
		return BY_ID.get(id);
	}

	/**
	 * 交付检查按钮动作族：{@code CHECK_USER_HAS_QUEST_ITEM}(39) 与
	 * {@code CHECK_USER_HAS_QUEST_ITEM_SIMPLE}(20002) 是不同客户端修订对同一次交付检查的两种按钮编码
	 * （同一任务页只会出现其一）。native 车道必须按族判定，只认 39 会让 20002 页的按钮静默落空。
	 * The turn-in check button family: 39 and 20002 are two encodings of the same delivery check across
	 * client revisions (a task page carries only one of them). The native lanes must match the family;
	 * matching only 39 silently drops every 20002 button.
	 * @param dialogId 对话动作 ID / dialog action id
	 * @return 是否为交付检查按钮 / whether it is a turn-in check button
	 */
	public static boolean isItemCheckAction(int dialogId) {
		return dialogId == CHECK_USER_HAS_QUEST_ITEM.id()
			|| dialogId == CHECK_USER_HAS_QUEST_ITEM_SIMPLE.id();
	}

	/** 奖励窗口自动确认的可选槽位数（SELECTED_QUEST_AUTO_REWARD1..15 = 110..124）。 / Auto-confirm selectable slot count. */
	public static final int AUTO_REWARD_SLOT_COUNT = 15;

	/**
	 * 原版对话平面的「继续说话」按钮（{@code HACTION_SELECT<n>}，动作 id = 目标页 id）：小于
	 * {@link #ASK_QUEST_ACCEPT} 且属于选择对话续页族的动作。
	 * <p>
	 * 该动作族在客户端是<b>页内导航</b>：{@code QUEST_Q1174.html} 的 select1 只有一个
	 * {@code HACTION_SELECT1_1} 按钮，由客户端本地翻到 select1_1（接取入口 1007 在那一页），服务端
	 * 回发该页本身不产生新页——但原版对话平面收到它后要按主线槽位下发阶段页（见
	 * {@link QuestDialogPage#mainLineSlot(int)}）。
	 * <p>
	 * The retail "keep talking" button ({@code HACTION_SELECT<n>}, whose action id is the target page
	 * id): a selection continuation page action below {@link #ASK_QUEST_ACCEPT}. The client navigates
	 * these locally (a quest page's select1 carries one continuation button and nothing else), so an
	 * echo of the same page is no visible step; the retail dialog plane answers with the main-line
	 * stage page instead.
	 * <p>
	 * 注意：{@code 4} 同时是 {@code DialogAction.OPEN_STIGMA_WINDOW}。无任务上下文的 NPC 对话选项
	 * 必须由 {@code DialogService} 按真实动作处理，不能一律当作页内导航吞掉。
	 * Note: {@code 4} is also {@code DialogAction.OPEN_STIGMA_WINDOW}. A context-less npc dialog
	 * option must be handled as the real action by {@code DialogService}, never swallowed as
	 * page-local navigation.
	 * @param actionId 对话动作 ID / dialog action id
	 * @return 是否为续页动作 / whether it is a selection continuation act
	 */
	public static boolean isSelectionContinuationAction(int actionId) {
		// 页 id 动作：页 4（接取）与主线页 SELECT⟨n⟩（1011=1、1352=2、…）及其子页。
		// 4 也是 OPEN_STIGMA_WINDOW，调用方必须按上下文区分。
		// Page-id acts: page 4 (accept) and the main-line pages SELECT<n> (1011=1, 1352=2, ...).
		// 4 is also OPEN_STIGMA_WINDOW, so callers must disambiguate by context.
		return actionId == QuestDialogPage.SHOW_ASK_QUEST_ACCEPT_WINDOW.id()
			|| (actionId > 0 && actionId <= QuestDialogPage.SELECT1.id()
				&& QuestDialogPage.mainLineSlot(actionId) > 0);
	}

	/**
	 * 判断是否为客户端奖励窗口的确认动作（SELECTED_QUEST_REWARD1..SELECTED_QUEST_NOREWARD，
	 * 以及自动确认通道 SELECTED_QUEST_AUTO_REWARD 与 SELECTED_QUEST_AUTO_REWARD1..15）。
	 * Returns whether the id is a client reward-window confirmation action
	 * (SELECTED_QUEST_REWARD1..SELECTED_QUEST_NOREWARD, plus the auto-confirm channel
	 * SELECTED_QUEST_AUTO_REWARD and SELECTED_QUEST_AUTO_REWARD1..15).
	 * <p>这些动作由全局奖励窗口发出，客户端可能携带上一个交互对象；服务端必须按
	 * questId + action 解析，不能把该对象当作完成 NPC 绑定。</p>
	 * <p>These actions come from the global reward window and may carry the previously
	 * interacted object; the server must resolve them by questId + action instead of treating
	 * that object as the completion NPC binding.</p>
	 * @param actionId 对话动作 ID / dialog action id
	 * @return 是否为奖励窗口确认动作 / whether it is a reward-window confirmation action
	 */
	public static boolean isRewardWindowAction(int actionId) {
		return (actionId >= SELECTED_QUEST_REWARD1.id() && actionId <= SELECTED_QUEST_NOREWARD.id())
			|| actionId == SELECTED_QUEST_AUTO_REWARD.id()
			|| (actionId >= SELECTED_QUEST_AUTO_REWARD1.id()
				&& actionId <= SELECTED_QUEST_AUTO_REWARD1.id() + AUTO_REWARD_SLOT_COUNT - 1);
	}

	/**
	 * 普通奖励按钮对应从零开始的选项，其他动作使用默认下标 0。
	 * Maps numbered reward buttons to zero-based choices and all other actions to the default index.
	 */
	public static int rewardOptionIndex(int actionId) {
		int first = SELECTED_QUEST_REWARD1.id();
		return actionId >= first && actionId <= SELECTED_QUEST_REWARD15.id() ? actionId - first : 0;
	}

	private static Map<Integer, QuestDialogAction> buildById() {
		Map<Integer, QuestDialogAction> byId = new HashMap<>();
		for (QuestDialogAction value : values()) {
			// 同一枚举不允许重复 id；保留 putIfAbsent 以固定"先声明者优先"的语义。
			// Duplicate ids are not expected; putIfAbsent keeps the first-declared-wins semantics.
			byId.putIfAbsent(value.id, value);
		}
		return Map.copyOf(byId);
	}
}
